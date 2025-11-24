package com.example.user.repository;


import com.example.user.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // 根据手机号查询用户
    Optional<User> findByPhone(String phone);

    // 检查手机号是否已存在
    boolean existsByPhone(String phone);

    boolean existsByUsername(String username);
}
