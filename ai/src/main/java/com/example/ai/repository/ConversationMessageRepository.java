package com.example.ai.repository;

import com.example.ai.entity.ConversationMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 消息数据访问层，继承 JpaRepository 提供基础 CRUD，扩展自定义查询方法
 */
@Repository
public interface ConversationMessageRepository extends JpaRepository<ConversationMessage, Long> {

    /**
     * 按会话ID查询消息，按「消息序号」升序（确保消息顺序与发送顺序一致）
     * 适配：ChatServiceImpl.getChatHistory() 方法，获取会话历史消息
     *
     * @param sessionId 会话ID（Long类型，与实体一致）
     * @return 会话内的消息列表（按序号排序）
     */
    List<ConversationMessage> findBySessionIdOrderBySequenceAsc(Long sessionId);

    /**
     * 查询指定会话的「最大消息序号」（用于生成下一条消息的序号，避免重复）
     * 适配：ChatServiceImpl.saveUserMessage() 方法，确保 sequence 递增
     *
     * @param sessionId 会话ID
     * @return 最大序号（可能为 null，如会话无消息时）
     */
    @Query("SELECT MAX(m.sequence) FROM ConversationMessage m WHERE m.sessionId = :sessionId")
    Optional<Integer> findMaxSequenceBySessionId(@Param("sessionId") Long sessionId);

    /**
     * 按会话ID和发送者类型查询消息（用于构建AI对话上下文时筛选用户/AI消息）
     * 适配：ChatServiceImpl.buildChatContext() 方法，获取历史上下文
     *
     * @param sessionId  会话ID
     * @param senderType 发送者类型（1=用户，2=AI，对应 ConversationMessage.Constants）
     * @return 指定类型的消息列表（按序号升序）
     */
    List<ConversationMessage> findBySessionIdAndSenderTypeOrderBySequenceAsc(
            Long sessionId,
            Integer senderType
    );

    /**
     * 批量删除指定会话的所有消息（用于会话彻底删除场景，可选扩展）
     * 扩展方法：若业务需要「物理删除会话及消息」，可调用此方法
     *
     * @param sessionId 会话ID
     */
    void deleteBySessionId(Long sessionId);
}