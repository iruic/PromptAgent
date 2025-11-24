package com.example.user;


import com.example.user.entity.User;
import com.example.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    /**
     * 测试获取user表的第一条数据
     */
    @Test
    public void testGetFirstUser() {
        // 查询所有用户并按ID升序排序，取第一条
        List<User> users = userRepository.findAll();

        if (!users.isEmpty()) {
            User firstUser = users.get(0);
            System.out.println("第一条用户数据：");
            System.out.println("ID: " + firstUser.getId());
            System.out.println("手机号: " + firstUser.getPhone());
            System.out.println("用户名: " + firstUser.getUsername());
            System.out.println("角色: " + firstUser.getRole());
            System.out.println("状态: " + firstUser.getStatus());
            System.out.println("创建时间: " + firstUser.getCreatedAt());

            // 断言验证
            assertNotNull(firstUser.getId());
            assertNotNull(firstUser.getPhone());
            assertNotNull(firstUser.getUsername());
            assertNotNull(firstUser.getPassword());
        } else {
            System.out.println("用户表中没有数据");
        }
    }
}
