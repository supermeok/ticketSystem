package com.demo.filter;

import com.demo.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. 从请求头获取 Authorization
        String authorizationHeader = request.getHeader("Authorization");

        String token = null;
        Long userId = null;

        // 2. 检查是否是 Bearer Token
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            token = authorizationHeader.substring(7); // 去掉 "Bearer " 前缀
            try {
                userId = jwtUtil.getUserIdFromToken(token);
            } catch (Exception e) {
                System.out.println("无法从Token中提取用户信息: " + e.getMessage());
            }
        }

        // 3. 验证Token并设置认证信息
        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // 验证Token（包括Redis验证）
            if (jwtUtil.validateToken(token)) {
                // Token有效，创建认证对象并添加默认权限
                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                        userId,
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
                    );

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 设置到SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);

                System.out.println("JWT验证成功，用户ID: " + userId + ", 权限: ROLE_USER");
            } else {
                System.out.println("JWT验证失败：Token无效或已过期");
            }
        }

        // 4. 继续过滤链
        filterChain.doFilter(request, response);
    }
}
