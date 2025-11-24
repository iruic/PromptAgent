package com.example.ai.service;

import com.example.ai.dto.*;
import com.example.ai.entity.ConversationSession;
import com.example.ai.entity.ConversationMessage;
import com.example.ai.repository.ConversationSessionRepository;
import com.example.ai.repository.ConversationMessageRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.message.AiMessage; // 新增：导入AiMessage
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Service
public class ChatServiceImpl implements ChatService {

    // 日志记录
    private static final Logger log = LoggerFactory.getLogger(ChatServiceImpl.class);
    private final OpenAiChatModel aiNonStreamingModel;
    private final OpenAiStreamingChatModel aiStreamingModel;

    // 注入会话和消息的 Repository
    private final ConversationSessionRepository sessionRepository;
    private final ConversationMessageRepository messageRepository;

    // 注入JSON序列化工具
    private final ObjectMapper objectMapper;

    // -------------------------- 修复：构造方法（移除DeepSeekConfig依赖，直接注入模型） --------------------------
    @Autowired
    public ChatServiceImpl(OpenAiChatModel aiNonStreamingModel,
                           OpenAiStreamingChatModel aiStreamingModel,
                           ConversationSessionRepository sessionRepository,
                           ConversationMessageRepository messageRepository,
                           ObjectMapper objectMapper) {
        this.aiNonStreamingModel = aiNonStreamingModel;
        this.aiStreamingModel = aiStreamingModel;
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * 创建新会话（原逻辑不变，依赖实体类自动填充时间）
     */
    @Override
    @Transactional
    public SessionCreateResponse createSession(SessionCreateRequest request) {
        // 构建会话实体（无需手动设置createdAt/updatedAt/lastActiveTime，实体类@PrePersist自动处理）
        ConversationSession session = new ConversationSession();
        session.setPhone(request.getPhone());
        session.setSessionTitle(request.getSessionName());
        session.setOldUserId(request.getOldUserId());
        session.setStatus(ConversationSession.Constants.STATUS_ACTIVE);

        // 保存会话到数据库
        ConversationSession savedSession = sessionRepository.save(session);

        // 构建响应
        SessionCreateResponse response = new SessionCreateResponse();
        response.setSessionId(savedSession.getId().toString());
        response.setMessage("会话创建成功");
        response.setCreateTime(savedSession.getCreatedAt());
        return response;
    }

    /**
     * 获取会话列表（原逻辑不变）
     */
    @Override
    public SessionListResponse getSessionList(String phone) {
        List<ConversationSession> activeSessions = sessionRepository
                .findByPhoneAndStatusOrderByUpdatedAtDesc(phone, ConversationSession.Constants.STATUS_ACTIVE);

        List<SessionDTO> sessionDTOs = activeSessions.stream().map(session -> {
            SessionDTO dto = new SessionDTO();
            dto.setSessionId(session.getId().toString());
            dto.setSessionName(session.getSessionTitle());
            dto.setUpdateTime(session.getUpdatedAt());
            dto.setStatus(session.getStatus());
            return dto;
        }).collect(Collectors.toList());

        SessionListResponse response = new SessionListResponse();
        response.setSessionList(sessionDTOs);
        response.setTotal(sessionDTOs.size());
        response.setPhone(phone);
        return response;
    }

    /**
     * 获取会话历史消息（原逻辑不变）
     */
    @Override
    public ChatHistoryResponse getChatHistory(String sessionId) {
        Long sessionIdLong = parseSessionId(sessionId);

        List<ConversationMessage> historyMessages = messageRepository
                .findBySessionIdOrderBySequenceAsc(sessionIdLong);

        List<MessageDTO> messageDTOs = historyMessages.stream().map(message -> {
            MessageDTO dto = new MessageDTO();
            dto.setMessageId(message.getId().toString());
            dto.setContent(message.getContent());
            dto.setSender(message.getSenderType() == ConversationMessage.Constants.SENDER_TYPE_USER
                    ? "USER" : "AI");
            dto.setCreateTime(message.getCreatedAt());
            dto.setMessageType(message.getMessageType());
            dto.setSequence(message.getSequence());
            return dto;
        }).collect(Collectors.toList());

        ChatHistoryResponse response = new ChatHistoryResponse();
        response.setSessionId(sessionId);
        response.setMessages(messageDTOs);
        response.setTotal(messageDTOs.size());
        return response;
    }

    /**
     * 构建AI对话上下文（核心优化：添加历史消息截断，避免Token超限）
     */
    private List<ChatMessage> buildChatContext(Long sessionId) {
        // 1. 查询该会话的所有历史消息（按时间升序）
        List<ConversationMessage> historyMessages = messageRepository
                .findBySessionIdOrderBySequenceAsc(sessionId);

        // 2. 上下文截断：保留最近10轮对话（每轮=用户+AI，可根据模型Token限制调整）
        final int MAX_CONTEXT_ROUNDS = 10; // 最大保留轮次（根据模型Token上限调整）
        int singleRoundSize = 2; // 每轮对话包含「1条用户消息+1条AI消息」
        int maxContextSize = MAX_CONTEXT_ROUNDS * singleRoundSize;
        // 计算起始索引：若历史消息数超过上限，从后往前截取
        int startIndex = Math.max(0, historyMessages.size() - maxContextSize);
        List<ConversationMessage> truncatedHistory = historyMessages.subList(startIndex, historyMessages.size());

        // 3. 转换为LangChain4j的ChatMessage列表（严格按「用户→AI→用户」顺序）
        List<ChatMessage> chatMessages = new ArrayList<>();
        for (ConversationMessage msg : truncatedHistory) {
            if (msg.getSenderType() == ConversationMessage.Constants.SENDER_TYPE_USER) {
                chatMessages.add(UserMessage.userMessage(msg.getContent()));
            } else if (msg.getSenderType() == ConversationMessage.Constants.SENDER_TYPE_AI) {
                chatMessages.add(AiMessage.from(msg.getContent())); // 修复：正确创建AI消息
            }
        }

        log.debug("构建对话上下文：会话ID={}，原始历史消息数={}，截断后消息数={}",
                sessionId, historyMessages.size(), chatMessages.size());
        return chatMessages;
    }

    /**
     * 处理普通聊天（非流式）- 核心修改：传入完整上下文实现对话补全
     */
    @Override
    @Transactional
    public ChatMessageResponse processChat(ChatMessageRequest request) {
        // 1. 校验会话ID和有效性
        Long sessionId = parseSessionId(request.getSessionId());
        ConversationSession session = getValidSession(sessionId);

        // 2. 处理消息类型
        String messageType = request.getMessageType() == null || request.getMessageType().trim().isEmpty()
                ? "TEXT" : request.getMessageType().trim();

        // 3. 保存用户消息
        ConversationMessage userMessage = saveUserMessage(session, request.getMessage(), messageType);

        // 4. 构建「完整上下文」（历史消息 + 当前用户消息）
        List<ChatMessage> chatContext = buildChatContext(sessionId);
        chatContext.add(UserMessage.userMessage(request.getMessage())); // 追加当前用户消息
        log.info("非流式对话上下文：会话ID={}，总消息数={}", sessionId, chatContext.size());

        // 5. 调用AI模型（传入上下文，实现对话补全）
        String aiResponseContent;
        try {
            // 修复：用上下文列表调用模型，而非单条消息
            ChatResponse aiChatResponse = aiNonStreamingModel.chat(chatContext);
            aiResponseContent = aiChatResponse.aiMessage().text();; // 提取AI响应内容
            log.info("AI非流式补全响应（会话ID：{}）：{}", sessionId, aiResponseContent);
        } catch (NoSuchMethodError e) {
            log.warn("LangChain4j版本兼容问题，降级处理：{}", e.getMessage());
            aiResponseContent = handleWithFallback(request.getMessage());
        } catch (Exception e) {
            log.error("AI非流式调用失败（会话ID：{}）", sessionId, e);
            throw new RuntimeException("AI服务暂不可用，请稍后重试", e);
        }

        // 6. 保存AI消息+更新会话
        ConversationMessage aiMessage = saveAiMessage(session, aiResponseContent, userMessage.getSequence() + 1);
        updateSessionLastActiveTime(session);

        // 7. 构建响应
        ChatMessageResponse response = new ChatMessageResponse();
        response.setSessionId(sessionId.toString());
        response.setMessageId(aiMessage.getId().toString());
        response.setContent(aiMessage.getContent());
        response.setCreateTime(aiMessage.getCreatedAt());
        response.setTimestamp(aiMessage.getCreatedAt()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli());
        response.setMessageType(aiMessage.getMessageType());
        response.setResponseStatus(aiMessage.getResponseStatus());

        return response;
    }

    /**
     * 更新会话最后活跃时间（原逻辑不变）
     */
    private void updateSessionLastActiveTime(ConversationSession session) {
        session.setLastActiveTime(LocalDateTime.now());
        sessionRepository.save(session);
        log.info("会话活跃时间更新 | 会话ID：{} | 时间：{}", session.getId(), session.getLastActiveTime());
    }

    /**
     * 降级处理方法（原逻辑不变）
     */
    private String handleWithFallback(String userMessage) {
        return "抱歉，AI服务暂时遇到技术问题。您的问题是：" + userMessage + "。请稍后重试或联系技术支持。";
    }

    /**
     * 处理流式聊天 - 核心修改：传入完整上下文实现对话补全
     */
    @Override
    @Transactional
    public void processStreamChat(ChatStreamRequest request, SseEmitter emitter) {
        // 1. 设置SSE超时（3分钟）
        try {
            long timeoutMillis = 180000L;
            if (emitter.getTimeout() <= 0) {
                try {
                    SseEmitter.class.getMethod("setTimeout", long.class).invoke(emitter, timeoutMillis);
                } catch (Exception e) {
                    log.warn("Spring版本不支持setTimeout()，使用默认超时");
                }
            }
        } catch (Exception e) {
            log.error("设置SSE超时失败", e);
            completeEmitterWithError(emitter, "流式连接初始化失败：" + e.getMessage());
            return;
        }

        // 2. 存储完整AI响应
        final CopyOnWriteArrayList<String> fullResponseChunks = new CopyOnWriteArrayList<>();

        // 3. 校验会话和保存用户消息
        Long sessionId;
        ConversationSession session;
        final ConversationMessage userMessage;
        try {
            sessionId = parseSessionId(request.getSessionId());
            session = getValidSession(sessionId);
            String messageType = request.getMessageType() == null ? "TEXT" : request.getMessageType().trim();
            userMessage = saveUserMessage(session, request.getContent(), messageType);
        } catch (Exception e) {
            log.error("流式聊天初始化失败（会话ID：{}）", request.getSessionId(), e);
            completeEmitterWithError(emitter, "会话初始化失败：" + e.getMessage());
            return;
        }

        // 4. SSE事件监听
        emitter.onTimeout(() -> {
            log.error("流式聊天超时（会话ID：{}）", request.getSessionId());
            completeEmitterWithError(emitter, "请求超时，请重试");
        });
        emitter.onCompletion(() -> {
            log.info("流式聊天连接关闭（会话ID：{}）", request.getSessionId());
        });

        try {
            // 5. 构建「完整上下文」（历史消息 + 当前用户消息）
            List<ChatMessage> chatContext = buildChatContext(sessionId);
            chatContext.add(UserMessage.userMessage(request.getContent())); // 追加当前用户消息
            log.info("流式对话上下文：会话ID={}，总消息数={}", sessionId, chatContext.size());

            // 6. 调用流式AI模型（传入上下文）
            aiStreamingModel.chat(chatContext, new StreamingChatResponseHandler() {
                /**
                 * 接收流式部分响应
                 */
                @Override
                public void onPartialResponse(String partialResponse) {
                    try {
                        fullResponseChunks.add(partialResponse);
                        // 用DTO封装响应
                        ChatStreamResponseDTO partialDto = ChatStreamResponseDTO.partial(partialResponse);
                        // 序列化JSON（复用注入的objectMapper，无需重复创建）
                        String jsonData = objectMapper.writeValueAsString(partialDto);

                        // 发送SSE事件
                        emitter.send(SseEmitter.event()
                                .data(jsonData)
                                .id(String.valueOf(System.currentTimeMillis()))
                                .name("message"));
                        log.debug("流式部分响应（会话ID：{}）：{}", sessionId, jsonData);
                    } catch (JsonProcessingException e) {
                        log.error("流式响应JSON序列化失败（会话ID：{}）", sessionId, e);
                        completeEmitterWithError(emitter, "响应格式错误：" + e.getMessage());
                    } catch (Exception e) {
                        log.error("发送流式响应失败（会话ID：{}）", sessionId, e);
                        emitter.completeWithError(e);
                    }
                }

                /**
                 * 流式响应完成
                 */
                @Override
                public void onCompleteResponse(ChatResponse chatResponse) {
                    try {
                        String fullResponse = String.join("", fullResponseChunks);
                        // 保存AI消息+更新会话
                        saveAiMessage(session, fullResponse, userMessage.getSequence() + 1);
                        updateSessionLastActiveTime(session);

                        // 封装完成响应
                        ChatStreamResponseDTO completeDto = ChatStreamResponseDTO.complete(fullResponse);
                        String jsonData = objectMapper.writeValueAsString(completeDto);

                        // 发送完成事件
                        emitter.send(SseEmitter.event()
                                .data(jsonData)
                                .id("complete")
                                .name("complete"));
                        log.info("流式响应完成（会话ID：{}）", sessionId);
                        emitter.complete();
                    } catch (Exception e) {
                        log.error("处理流式完成事件失败（会话ID：{}）", sessionId, e);
                        emitter.completeWithError(e);
                    }
                }

                @Override
                public void onError(Throwable throwable) {
                    log.error("流式聊天处理错误（会话ID：{}）", request.getSessionId(), throwable);
                    completeEmitterWithError(emitter, "处理消息时发生错误：" + throwable.getMessage());
                }
            });
        } catch (Exception e) {
            log.error("启动流式聊天失败（会话ID：{}）", request.getSessionId(), e);
            completeEmitterWithError(emitter, "启动聊天失败：" + e.getMessage());
        }
    }

    /**
     * 处理SSE错误关闭（原逻辑不变）
     */
    private void completeEmitterWithError(SseEmitter emitter, String errorMsg) {
        try {
            ChatStreamResponseDTO errorDto = ChatStreamResponseDTO.error(errorMsg);
            String jsonData = objectMapper.writeValueAsString(errorDto);

            emitter.send(SseEmitter.event()
                    .name("error")
                    .data(jsonData)
                    .id(String.valueOf(System.currentTimeMillis())));
            log.warn("发送流式错误响应：{}", jsonData);
        } catch (JsonProcessingException e) {
            log.error("错误响应JSON序列化失败", e);
            try {
                emitter.send(SseEmitter.event()
                        .name("error")
                        .data("错误处理异常：" + e.getMessage())
                        .id(String.valueOf(System.currentTimeMillis())));
            } catch (IOException ex) {
                log.error("降级发送错误响应失败", ex);
            }
        } catch (IOException e) {
            log.error("SSE发送错误事件失败", e);
        } finally {
            emitter.completeWithError(new RuntimeException(errorMsg));
        }
    }

    @Override
    @Transactional
    public void deleteSession(String sessionId, String phone) {
        Long sessionIdLong = parseSessionId(sessionId);
        Optional<ConversationSession> sessionOptional = sessionRepository.findById(sessionIdLong);

        if (sessionOptional.isPresent()) {
            ConversationSession session = sessionOptional.get();
            // 检查手机号是否匹配
            if (Objects.equals(phone, session.getPhone())) {
                // 确认STATUS_DELETED是int类型且值为0或1（符合数据库约束）
                session.setStatus(ConversationSession.Constants.STATUS_DELETED);
                session.setEndTime(LocalDateTime.now());
                sessionRepository.save(session);
                log.info("会话逻辑删除成功（会话ID：{}）", sessionId);
            } else {
                // 手机号不匹配的单独处理
                log.warn("手机号不匹配，无法删除会话（会话ID：{}，当前手机号：{}，会话绑定手机号：{}）",
                        sessionId, phone, session.getPhone());
                throw new IllegalArgumentException("手机号不匹配，无法删除会话");
            }
        } else {
            // 仅当会话不存在时的处理
            log.warn("删除的会话不存在（会话ID：{}）", sessionId);
            throw new IllegalArgumentException("会话不存在，无法删除");
        }
    }

    /**
     * 修改会话名（原逻辑不变）
     */
    @Override
    public SessionRenameResponse renameSession(SessionRenameRequest request, String phone) {
        Long sessionId = parseSessionId(request.getSessionId());

        ConversationSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("会话不存在或已删除"));

        if (!phone.equals(session.getPhone())) {
            throw new IllegalArgumentException("无权限修改此会话");
        }

        session.setSessionTitle(request.getNewSessionName());
        sessionRepository.save(session); // 触发@PreUpdate自动更新updatedAt

        SessionRenameResponse response = new SessionRenameResponse();
        response.setSessionId(request.getSessionId());
        response.setSessionName(request.getNewSessionName());
        response.setUpdatedAt(session.getUpdatedAt());
        response.setStatus(session.getStatus());

        return response;
    }

    // ------------------------------ 私有工具方法（原逻辑不变） ------------------------------
    /**
     * 解析会话ID
     */
    private Long parseSessionId(String sessionId) {
        try {
            return Long.parseLong(sessionId);
        } catch (NumberFormatException e) {
            log.error("会话ID格式无效：{}", sessionId);
            throw new IllegalArgumentException("会话ID格式错误（需为数字）", e);
        }
    }

    /**
     * 获取有效的会话
     */
    private ConversationSession getValidSession(Long sessionId) {
        Optional<ConversationSession> sessionOptional = sessionRepository.findById(sessionId);
        if (!sessionOptional.isPresent()) {
            log.error("会话不存在（会话ID：{}）", sessionId);
            throw new IllegalArgumentException("会话不存在");
        }
        ConversationSession session = sessionOptional.get();
        if (session.getStatus() != ConversationSession.Constants.STATUS_ACTIVE) {
            log.error("会话非活跃状态（会话ID：{}，状态：{}）", sessionId, session.getStatus());
            throw new IllegalArgumentException("会话已关闭或删除，无法继续聊天");
        }
        return session;
    }

    /**
     * 保存用户消息到数据库
     */
    private ConversationMessage saveUserMessage(ConversationSession session, String content, String messageType) {
        Integer maxSequence = messageRepository.findMaxSequenceBySessionId(session.getId())
                .orElse(0);
        int nextSequence = maxSequence + 1;

        ConversationMessage userMessage = new ConversationMessage();
        userMessage.setSessionId(session.getId());
        userMessage.setPhone(session.getPhone());
        userMessage.setOldUserId(session.getOldUserId());
        userMessage.setSenderType(ConversationMessage.Constants.SENDER_TYPE_USER);
        userMessage.setMessageType(messageType);
        userMessage.setContent(content);
        userMessage.setSequence(nextSequence);
        userMessage.setCreatedAt(LocalDateTime.now()); // 或通过@PrePersist自动填充

        ConversationMessage savedUserMessage = messageRepository.save(userMessage);
        log.info("用户消息保存成功（会话ID：{}，消息ID：{}）", session.getId(), savedUserMessage.getId());
        return savedUserMessage;
    }

    /**
     * 保存AI消息到数据库
     */
    private ConversationMessage saveAiMessage(ConversationSession session, String content, int sequence) {
        // 空安全校验
        if (session == null) {
            String errorMsg = "保存AI消息失败：所属会话实体为null";
            log.error(errorMsg);
            throw new RuntimeException(errorMsg);
        }
        if (content == null || content.trim().isEmpty()) {
            log.warn("AI消息内容为空（会话ID：{}），保存默认文本", session.getId());
            content = "[AI响应内容为空]";
        }
        if (sequence <= 0) {
            String errorMsg = String.format("保存AI消息失败：非法序号（会话ID：%s，序号：%d）",
                    session.getId(), sequence);
            log.error(errorMsg);
            throw new RuntimeException(errorMsg);
        }

        ConversationMessage aiMessage = new ConversationMessage();
        aiMessage.setSessionId(session.getId());
        aiMessage.setPhone(session.getPhone());
        aiMessage.setOldUserId(session.getOldUserId());
        aiMessage.setSenderType(ConversationMessage.Constants.SENDER_TYPE_AI);
        aiMessage.setMessageType(ConversationMessage.Constants.MESSAGE_TYPE_TEXT);
        aiMessage.setContent(content.trim());
        aiMessage.setSequence(sequence);
        aiMessage.setResponseStatus(ConversationMessage.Constants.RESPONSE_STATUS_SUCCESS);
        aiMessage.setCreatedAt(LocalDateTime.now()); // 或通过@PrePersist自动填充

        try {
            ConversationMessage savedAiMessage = messageRepository.save(aiMessage);
            log.info("AI消息保存成功：会话ID={}，消息ID={}，序号={}，内容长度={}字符",
                    session.getId(), savedAiMessage.getId(), sequence, content.length());
            return savedAiMessage;
        } catch (DataAccessException e) {
            String errorMsg = String.format("AI消息保存到数据库失败（会话ID：%s，序号：%d）",
                    session.getId(), sequence);
            log.error(errorMsg, e);
            throw new RuntimeException(errorMsg + "，原因：" + e.getMessage(), e);
        } catch (Exception e) {
            String errorMsg = String.format("AI消息保存未知错误（会话ID：%s，序号：%d）",
                    session.getId(), sequence);
            log.error(errorMsg, e);
            throw new RuntimeException(errorMsg + "，原因：" + e.getMessage(), e);
        }
    }
}