package com.example.user.service;


import com.example.user.dto.UserLoginDTO;
import com.example.user.dto.UserRegisterDTO;
import com.example.user.entity.User;
import com.example.user.exception.BusinessException;
import com.example.user.repository.UserRepository;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.regex.Pattern;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 手机号正则表达式
    private static final String PHONE_REGEX = "^1[3-9][0-9]{9}$";

    @Override
    @Transactional
    public String register(UserRegisterDTO registerDTO) {
        try {
            // 1. 验证手机号格式
            if (!Pattern.matches(PHONE_REGEX, registerDTO.getPhone())) {
                throw new BusinessException("手机号格式不正确");
            }


            if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
                throw new BusinessException("密码和确认密码不一致");
            }

            // 3. 检查手机号是否已注册
            if (userRepository.existsByPhone(registerDTO.getPhone())) {
                throw new BusinessException("该手机号已注册");
            }

            // 4. 处理用户名：如果为空则自动生成
            String username;
            if (registerDTO.getUsername() == null || registerDTO.getUsername().trim().isEmpty()) {
                // 使用"user+手机号"作为用户名
                username = "user" + registerDTO.getPhone();

                // 检查生成的用户名是否已存在，如果存在则添加随机后缀
                if (userRepository.existsByUsername(username)) {
                    Random random = new Random();
                    username = username + random.nextInt(1000); // 添加3位随机数
                }
            } else {
                username = registerDTO.getUsername().trim();

                // 检查手动输入的用户名是否已存在
                if (userRepository.existsByUsername(username)) {
                    throw new BusinessException("该用户名已存在");
                }
            }

            // 5. 创建用户对象
            User user = new User();
            user.setPhone(registerDTO.getPhone());
            user.setUsername(username);

            // 加密密码
            user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));

            // 设置邮箱（如果提供了的话）
            if (registerDTO.getEmail() != null && !registerDTO.getEmail().trim().isEmpty()) {
                user.setEmail(registerDTO.getEmail().trim());
            }

            // 设置默认角色和状态
            user.setRole(0);
            user.setStatus(1);
            user.prePersist();
            user.preUpdate();

            // 6. 保存用户
            userRepository.save(user);

            // 返回成功消息，如果是自动生成的用户名，则告知用户
            String successMessage = "用户注册成功";
            if (registerDTO.getUsername() == null || registerDTO.getUsername().trim().isEmpty()) {
                successMessage += "，您的用户名为：" + username;
            }

            return successMessage;

        } catch (DataIntegrityViolationException e) {
            // 处理数据库约束异常
            log.error("用户注册数据完整性异常: {}", e.getMessage());

            if (e.getMessage().contains("username") || e.getCause() instanceof ConstraintViolationException) {
                throw new BusinessException("用户名已存在或不符合要求");
            } else if (e.getMessage().contains("phone")) {
                throw new BusinessException("手机号已注册");
            } else if (e.getMessage().contains("email")) {
                throw new BusinessException("邮箱已注册");
            }


            throw new BusinessException("注册失败，请检查输入数据");
        } catch (BusinessException e) {
            // 直接重新抛出业务异常
            throw e;
        } catch (Exception e) {
            // 处理其他异常
            log.error("用户注册系统异常: {}", e.getMessage(), e);
            throw new BusinessException("注册失败，请稍后重试");
        }
    }

    @Override
    public User login(UserLoginDTO loginDTO) {
        // 1. 验证手机号格式
        if (!Pattern.matches(PHONE_REGEX, loginDTO.getPhone())) {
            throw new BusinessException("手机号格式不正确");
        }

        // 2. 根据手机号查询用户
        User user = userRepository.findByPhone(loginDTO.getPhone())
                .orElseThrow(() -> new BusinessException("手机号码不正确"));

        // 3. 检查账号状态
        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }

        // 4. 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            System.out.println(loginDTO.getPassword());
            throw new BusinessException("密码不正确");
        }

        // 5. 更新最后登录时间
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // 6. 返回用户信息（实际应用中应去除密码等敏感信息）
        user.setPassword(null); // 清除密码，避免返回
        return user;
    }
}
