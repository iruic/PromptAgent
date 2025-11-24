package com.example.user.service;


import com.example.user.dto.UserLoginDTO;
import com.example.user.dto.UserRegisterDTO;
import com.example.user.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {

    /**a
     * 用户注册
     * @param registerDTO 注册信息
     * @return
     */
    String register(UserRegisterDTO registerDTO);

    /**
     * 用户登录
     * @param loginDTO 登录信息
     * @return 登录成功的用户信息
     */
    User login(UserLoginDTO loginDTO);
}
