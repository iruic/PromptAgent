package com.example.ai.controller;

import com.example.ai.common.Result;
import com.example.ai.dto.*;
import com.example.ai.entity.ConversationSession;
import com.example.ai.service.AuthService;
import com.example.ai.service.ChatService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@RestController
@Tag(name = "ai", description = "聊天控制器")
@RequestMapping("/chat")
@RequiredArgsConstructor // 替代手动构造方法，依赖注入更简洁
public class ChatController {

    private final AuthService authService;
    private final ChatService chatService;

    // ------------------------------ 1. 获取会话列表------------------------------
    @PostMapping("/sessions") // 原@GetMapping，改为@PostMapping接收请求体
    public Result<SessionListResponse> getSessionList(
            @Valid @RequestBody TokenRequestDTO request) { // 接收通用TokenDTO
        log.info("获取用户会话列表，token：{}", maskToken(request.getToken())); // 脱敏日志

        // 1. 令牌验证（直接用请求体的token）
        Result<Boolean> tokenValidation = validateToken(request.getToken());
        if (!tokenValidation.isSuccess()) {
            return Result.of(tokenValidation.getCode(), tokenValidation.getMessage(), null);
        }

        // 2. 业务逻辑（从token解析手机号）
        try {
            String phone = authService.getPhoneFromToken(request.getToken());
            SessionListResponse response = chatService.getSessionList(phone);
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取会话列表失败", e);
            return Result.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    // ------------------------------ 2. 获取会话历史（原@RequestParam，现改为DTO）------------------------------
    @PostMapping("/history") // 原@GetMapping，改为@PostMapping接收请求体
    public Result<ChatHistoryResponse> getChatHistory(
            @Valid @RequestBody ChatHistoryRequest request) { // 接收包含token的历史请求DTO
        log.info("获取会话历史，sessionId：{}，token：{}",
                request.getSessionId(), maskToken(request.getToken()));

        // 1. 令牌验证
        Result<Boolean> tokenValidation = validateToken(request.getToken());
        if (!tokenValidation.isSuccess()) {
            return Result.of(tokenValidation.getCode(), tokenValidation.getMessage(), null);
        }

        // 2. 业务逻辑
        try {
            ChatHistoryResponse response = chatService.getChatHistory(request.getSessionId());
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取会话历史失败，sessionId：{}", request.getSessionId(), e);
            return Result.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    // ------------------------------ 3. 普通聊天（原请求体+请求头，现仅请求体）------------------------------
    @PostMapping("/message")
    public Result<ChatMessageResponse> sendMessage(
            @Valid @RequestBody ChatMessageRequest request) { // 请求体已包含token
        log.info("发送普通消息，sessionId：{}，消息长度：{}，token：{}",
                request.getSessionId(), request.getMessage().length(), maskToken(request.getToken()));

        // 1. 令牌验证
        Result<Boolean> tokenValidation = validateToken(request.getToken());
        if (!tokenValidation.isSuccess()) {
            return Result.of(tokenValidation.getCode(), tokenValidation.getMessage(), null);
        }

        // 2. 业务逻辑（原参数验证保留）
        try {
            ChatMessageResponse response = chatService.processChat(request);
            return Result.success(response);
        } catch (Exception e) {
            log.error("普通消息处理失败，sessionId：{}", request.getSessionId(), e);
            return Result.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "AI服务处理失败：" + e.getMessage());
        }
    }

    // ------------------------------ 4. 流式聊天------------------------------
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(
            @Valid @RequestBody ChatStreamRequest request) { // 请求体包含token
        log.info("发送流式消息，sessionId：{}，消息长度：{}，token：{}",
                request.getSessionId(), request.getMessage().length(), maskToken(request.getToken()));

        // 1. 初始化SSE
        SseEmitter emitter = new SseEmitter(3 * 60 * 1000L); // 3分钟超时

        // 2. 令牌验证
        Result<Boolean> tokenValidation = validateToken(request.getToken());
        if (!tokenValidation.isSuccess()) {
            try {
                emitter.send(SseEmitter.event()
                        .data(Result.error(tokenValidation.getCode(), tokenValidation.getMessage())));
                emitter.completeWithError(new RuntimeException(tokenValidation.getMessage()));
            } catch (Exception e) {
                log.error("流式聊天token验证失败后发送错误事件异常", e);
            }
            return emitter;
        }

        // 3. 业务逻辑（传递request给service，service从request取token/会话ID等）
        try {
            chatService.processStreamChat(request, emitter);
        } catch (Exception e) {
            log.error("流式聊天处理初始化失败，sessionId：{}", request.getSessionId(), e);
            completeEmitterWithError(emitter, "流式聊天初始化失败：" + e.getMessage());
        }

        return emitter;
    }

    // ------------------------------ 5. 删除会话（原@RequestParam，现改为DTO）------------------------------
    @PostMapping("/session/delete") // 原@DeleteMapping，改为@PostMapping接收请求体
    public Result<Void> deleteSession(
            @Valid @RequestBody SessionDeleteRequest request) { // 包含token和sessionId
        log.info("删除会话，sessionId：{}，token：{}",
                request.getSessionId(), maskToken(request.getToken()));

        // 1. 令牌验证
        Result<Boolean> tokenValidation = validateToken(request.getToken());
        if (!tokenValidation.isSuccess()) {
            return Result.of(tokenValidation.getCode(), tokenValidation.getMessage(), null);
        }

        // 2. 业务逻辑
        try {
            chatService.deleteSession(request.getSessionId(),request.getPhone());
            return Result.success("会话删除成功", null);
        } catch (Exception e) {
            log.error("删除会话失败，sessionId：{}", request.getSessionId(), e);
            return Result.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    // ------------------------------ 6. 令牌校验接口（原请求头，现改为请求体）------------------------------
    @PostMapping("/token/check") // 原@GetMapping，改为@PostMapping
    public Result<TokenCheckResponse> checkToken(
            @Valid @RequestBody TokenRequestDTO request) { // 接收token
        log.info("校验令牌，token：{}", maskToken(request.getToken()));

        try {
            TokenCheckResponse response = authService.checkToken(request.getToken());
            return Result.success(response);
        } catch (Exception e) {
            log.error("令牌校验失败", e);
            return Result.error(HttpStatus.UNAUTHORIZED.value(), e.getMessage());
        }
    }
    // ------------------------------ 7. 创建新会话 ------------------------------
    @PostMapping("/session") // 接口路径：/chat/session，对应业务目标
    public Result<SessionDTO> createSession(
            @Valid @RequestBody SessionCreateByTokenRequest request) { // 新DTO接收请求
        // 日志记录（脱敏token，避免敏感信息泄露）
        log.info("创建新会话，会话名称：{}，oldUserId：{}，token：{}",
                request.getSessionName(), request.getOldUserId(), maskToken(request.getToken()));

        // 1. 令牌校验（复用现有工具方法，确保token有效）
        Result<Boolean> tokenValidation = validateToken(request.getToken());
        if (!tokenValidation.isSuccess()) {
            log.warn("创建会话失败：token校验不通过，token：{}", maskToken(request.getToken()));
            return Result.of(tokenValidation.getCode(), tokenValidation.getMessage(), null);
        }

        try {
            // 2. 从Token解析手机号（权威来源，覆盖请求体中的phone，避免前端传参篡改）
            String phone = authService.getPhoneFromToken(request.getToken());
            if (phone == null || phone.trim().isEmpty()) {
                log.error("创建会话失败：从token解析手机号为空，token：{}", maskToken(request.getToken()));
                return Result.error(HttpStatus.BAD_REQUEST.value(), "从令牌解析用户信息失败，请重新登录");
            }

            // 3. 转换为Service层所需的请求DTO（Service的createSession需要SessionCreateRequest）
            SessionCreateRequest serviceRequest = new SessionCreateRequest();
            serviceRequest.setPhone(phone); // 用Token解析的手机号（权威）
            serviceRequest.setSessionName(request.getSessionName()); // 前端传递的会话名称
            serviceRequest.setOldUserId(0); // 前端传递的旧用户ID

            // 4. 调用Service创建会话（复用现有业务逻辑，无需重复写数据库操作）
            SessionCreateResponse serviceResponse = chatService.createSession(serviceRequest);
            if (serviceResponse == null || serviceResponse.getSessionId() == null) {
                log.error("创建会话失败：Service返回空响应，phone：{}，sessionName：{}",
                        phone, request.getSessionName());
                return Result.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "会话创建失败，服务端返回空数据");
            }

            // 5. 转换Service响应为前端所需的SessionDTO（按SessionDTO字段映射）
            SessionDTO sessionDTO = new SessionDTO();
            sessionDTO.setSessionId(serviceResponse.getSessionId()); // 会话ID（String类型，避免前端Long精度丢失）
            sessionDTO.setSessionName(request.getSessionName()); // 会话名称（与请求一致）
            sessionDTO.setUpdateTime(serviceResponse.getCreateTime()); // 创建时间=初始更新时间（新会话无后续更新）
            sessionDTO.setStatus(ConversationSession.Constants.STATUS_ACTIVE); // 新会话默认“活跃”状态（需确保Constants可访问）

            // 6. 返回成功结果（包含完整的会话详情DTO）
            log.info("创建会话成功，sessionId：{}，phone：{}", serviceResponse.getSessionId(), phone);
            return Result.success(sessionDTO);

        } catch (Exception e) {
            // 全局异常捕获（覆盖解析Token失败、Service业务异常等场景）
            log.error("创建会话异常，sessionName：{}，token：{}",
                    request.getSessionName(), maskToken(request.getToken()), e);
            return Result.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "会话创建失败：" + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }
    // ------------------------------ 8. 修改会话名 ------------------------------
    @PostMapping("/session/rename")
    public Result<SessionRenameResponse> renameSession(
            @Valid @RequestBody SessionRenameRequest request) { // 接收修改请求
        log.info("修改会话名，sessionId：{}，新名称：{}，token：{}",
                request.getSessionId(), request.getNewSessionName(), maskToken(request.getToken()));

        // 1. 令牌验证（复用现有工具方法，确保登录态有效）
        Result<Boolean> tokenValidation = validateToken(request.getToken());
        if (!tokenValidation.isSuccess()) {
            return Result.of(tokenValidation.getCode(), tokenValidation.getMessage(), null);
        }

        try {
            // 2. 从Token解析手机号（权威用户标识，防止越权修改）
            String phone = authService.getPhoneFromToken(request.getToken());
            if (phone == null || phone.trim().isEmpty()) {
                log.error("修改会话名失败：从token解析手机号为空，token：{}", maskToken(request.getToken()));
                return Result.error(HttpStatus.BAD_REQUEST.value(), "用户信息无效，请重新登录");
            }

            // 3. 调用Service处理修改逻辑
            SessionRenameResponse response = chatService.renameSession(request, phone);
            return Result.success(response);

        } catch (IllegalArgumentException e) {
            // 处理“会话不存在”“无权限”等业务异常
            log.warn("修改会话名业务异常：{}，sessionId：{}", e.getMessage(), request.getSessionId());
            return Result.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            // 处理系统异常
            log.error("修改会话名系统异常，sessionId：{}", request.getSessionId(), e);
            return Result.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "修改会话名失败：" + e.getMessage());
        }
    }
    // ------------------------------ 私有工具方法 ------------------------------
    /**
     * 令牌验证（简化：直接用请求体的token，无需解析Bearer头）
     */
    private Result<Boolean> validateToken(String token) {
        // 1. 空校验（DTO的@NotBlank已保证，但二次防御）
        if (token == null || token.trim().isEmpty()) {
            return Result.error(HttpStatus.UNAUTHORIZED.value(), "请求体中token字段不能为空");
        }

        // 2. 调用AuthService验证
        Result<Boolean> tokenResult = authService.validateToken(token.trim());
        // 若验证失败（token无效/过期），返回错误
        if (!tokenResult.isSuccess() || !tokenResult.getData()) {
            return Result.error(HttpStatus.UNAUTHORIZED.value(), tokenResult.getMessage());
        }

        return Result.success(true);
    }

    /**
     * SSE错误处理（复用原逻辑）
     */
    private void completeEmitterWithError(SseEmitter emitter, String errorMsg) {
        try {
            emitter.send(SseEmitter.event()
                    .name("error")
                    .data(Result.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), errorMsg))
                    .id(String.valueOf(System.currentTimeMillis())));
        } catch (Exception e) {
            log.error("SSE发送错误事件失败", e);
        } finally {
            emitter.completeWithError(new RuntimeException(errorMsg));
        }
    }

    /**
     * 令牌脱敏（日志安全，避免泄露完整token）
     */
    private String maskToken(String token) {
        if (token == null || token.length() <= 8) {
            return "******";
        }
        return token.substring(0, 4) + "******" + token.substring(token.length() - 4);
    }
}