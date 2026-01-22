package com.demo.controller;

import com.demo.common.Result;
import com.demo.dto.LoginRequest;
import com.demo.dto.LoginResponse;
import com.demo.entity.User;
import com.demo.service.UserService;
import com.demo.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<LoginResponse> login( @RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.login(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        try {
            User newUser = userService.register(user);
            newUser.setPassword(null); // 不返回密码
            return Result.success(newUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        try {
            // 从SecurityContext获取当前用户ID
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof Long) {
                Long userId = (Long) principal;
                // 删除Redis中的Token
                jwtUtil.deleteToken(userId);
                // 清除SecurityContext
                SecurityContextHolder.clearContext();
                return Result.success();
            }
            return Result.error("未登录");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
