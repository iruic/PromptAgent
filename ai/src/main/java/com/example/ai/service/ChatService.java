package com.example.ai.service;
import com.example.ai.dto.SessionRenameRequest;
import com.example.ai.dto.SessionRenameResponse;
import com.example.ai.dto.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface ChatService {

    /**
     * 创建新会话
     * @param request 会话创建请求
     * @return 会话创建响应
     */
    SessionCreateResponse createSession(SessionCreateRequest request);

    /**
     * 获取会话列表
     * @param phone 用户手机号
     * @return 会话列表响应
     */
    SessionListResponse getSessionList(String phone);
    /**
     * 修改会话名
     * @param request 前端请求（包含sessionId、新名称）
     * @param phone 从Token解析的用户手机号（用于权限校验）
     * @return 修改后的会话信息
     * @throws IllegalArgumentException 业务异常（会话不存在、无权限等）
     */
    SessionRenameResponse renameSession(SessionRenameRequest request, String phone);
    /**
     * 获取会话历史消息
     * @param sessionId 会话ID
     * @return 会话历史响应
     */
    ChatHistoryResponse getChatHistory(String sessionId);

    /**
     * 处理普通聊天消息
     * @param request 聊天消息请求
     * @return 聊天消息响应
     */
    ChatMessageResponse processChat(ChatMessageRequest request);

    /**
     * 处理流式聊天消息
     * @param request 流式聊天请求
     * @param emitter SSE发射器
     */
    void processStreamChat(ChatStreamRequest request, SseEmitter emitter);

    /**
     * 删除会话
     * @param sessionId 会话ID
     */
    void deleteSession(String sessionId,String phone);



}
