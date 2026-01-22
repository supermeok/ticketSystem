package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.User;
import com.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/info")
    public Result<User> getUserInfo() {
        try {
            // 从SecurityContext获取当前登录用户ID
            Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            User user = userService.getUserInfo(userId);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/info")
    public Result<User> updateUserInfo(@RequestBody User user) {
        try {
            // 从SecurityContext获取当前登录用户ID
            Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            user.setUserId(userId); // 确保只能修改自己的信息
            User updated = userService.updateUserInfo(user);
            updated.setPassword(null);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
