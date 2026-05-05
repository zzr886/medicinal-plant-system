package com.medicinal.plant.config;

import com.medicinal.plant.common.AuthContext;
import com.medicinal.plant.common.JwtUtil;
import com.medicinal.plant.entity.User;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;
//白名单
    private static final List<String> EXCLUDE_PATHS = Arrays.asList(
            "/api/user/login",
            "/api/user/register",
            "/uploads/**", //静态文件
            "/api/ai/chat",
            "/api/question/list",
            "/api/question/*",
            "/api/answer/list/*"
    );

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
//拦截请求验证token
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String path = request.getRequestURI();

            boolean isExcluded = EXCLUDE_PATHS.stream()
                    .anyMatch(pattern -> pathMatcher.match(pattern, path));

            if (!isExcluded) {
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    if (jwtUtil.validateToken(token)) {
                        User user = new User();
                        user.setId(jwtUtil.getUserId(token));
                        user.setUsername(jwtUtil.getUsername(token));
                        user.setRole(jwtUtil.getRole(token));
                        AuthContext.setUser(user);
                    }
                }
            }

            filterChain.doFilter(request, response);
        } finally {
            AuthContext.clear();
        }
    }
}
