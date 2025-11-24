package com.example.user;

import com.example.user.dto.UserLoginDTO;
import com.example.user.dto.UserRegisterDTO;
import com.example.user.entity.User;
import com.example.user.exception.BusinessException;
import com.example.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    void testRegisterAndLoginSuccess() {
        // 准备注册数据
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setPhone("13812345678");
        registerDTO.setUsername("serviceTestUser");
        registerDTO.setPassword("Service@123");
        registerDTO.setConfirmPassword("Service@123");
        registerDTO.setEmail("service@test.com");

        // 测试注册
        String registerMsg = userService.register(registerDTO);
        assertNotNull(registerMsg);

        // 测试登录
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setPhone("13812345678");
        loginDTO.setPassword("Service@123");

        User user = userService.login(loginDTO);
        assertNotNull(user);
        assertEquals(registerDTO.getPhone(), user.getPhone());
        assertEquals(registerDTO.getUsername(), user.getUsername());
    }

    @Test
    void testRegisterDuplicatePhone() {
        // 第一次注册
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setPhone("13912345678");
        registerDTO.setUsername("duplicatePhoneUser1");
        registerDTO.setPassword("Duplicate@123");
        registerDTO.setConfirmPassword("Duplicate@123");
        userService.register(registerDTO);

        // 第二次使用相同手机号注册，预期抛出异常
        UserRegisterDTO duplicateRegisterDTO = new UserRegisterDTO();
        duplicateRegisterDTO.setPhone("13912345678");
        duplicateRegisterDTO.setUsername("duplicatePhoneUser2");
        duplicateRegisterDTO.setPassword("Duplicate@123");
        duplicateRegisterDTO.setConfirmPassword("Duplicate@123");

        assertThrows(BusinessException.class, () -> {
            userService.register(duplicateRegisterDTO);
        });
    }

    @Test
    void testLoginWithWrongPassword() {
        // 先注册
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setPhone("13712345678");
        registerDTO.setUsername("wrongPwdUser");
        registerDTO.setPassword("Correct@123");
        registerDTO.setConfirmPassword("Correct@123");
        userService.register(registerDTO);

        // 使用错误密码登录
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setPhone("13712345678");
        loginDTO.setPassword("Wrong@123");

        assertThrows(BusinessException.class, () -> {
            userService.login(loginDTO);
        });
    }
}
