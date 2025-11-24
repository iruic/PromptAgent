package com.example.ai.repository;

import com.example.ai.entity.ConversationSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 会话数据访问层，继承 JpaRepository 提供基础 CRUD，扩展自定义查询方法
 */
@Repository
public interface ConversationSessionRepository extends JpaRepository<ConversationSession, Long> {

    /**
     * 按手机号查询「活跃状态」的会话，按更新时间倒序（最新会话在前）
     * 适配：ChatServiceImpl.getSessionList() 方法
     *
     * @param phone 用户手机号
     * @return 活跃会话列表
     */
    List<ConversationSession> findByPhoneAndStatusOrderByUpdatedAtDesc(
            String phone,
            Integer status
    );

    /**
     * 按会话ID查询「非删除状态」的会话（避免查询已逻辑删除的会话）
     * 适配：ChatServiceImpl.getValidSession() 方法，确保会话未被删除
     *
     * @param id 会话ID（Long类型，与实体一致）
     * @return 非删除状态的会话（Optional 避免空指针）
     */
    @Query("SELECT s FROM ConversationSession s WHERE s.id = :id AND s.status != :deletedStatus")
    Optional<ConversationSession> findByIdAndNotDeleted(
            @Param("id") Long id,
            @Param("deletedStatus") Integer deletedStatus
    );

    /**
     * 统计用户的活跃会话数量（用于前端显示未归档会话数）
     * 扩展方法：可用于会话列表页的「活跃会话数」展示
     *
     * @param phone 用户手机号
     * @return 活跃会话总数
     */
    long countByPhoneAndStatus(String phone, Integer status);
}