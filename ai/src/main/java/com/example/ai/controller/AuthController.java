package com.example.ai.controller;

import com.example.ai.common.Result;
import com.example.ai.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/token")
    public Result<String> generateToken(@RequestParam String phone) {
        return authService.generateToken(phone);
    }

    @GetMapping("/validate")
    public Result<Boolean> validateToken(@RequestParam String token) {
        return authService.validateToken(token);
    }

    @PostMapping("/refresh")
    public Result<String> refreshToken(@RequestParam String token) {
        return authService.refreshToken(token);
    }

}
