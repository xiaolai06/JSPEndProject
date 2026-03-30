package com.example.jspendproject.security;

import com.example.jspendproject.utils.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT 认证过滤器
 *
 * 作用：每次请求进来时，从请求头中提取 JWT Token，验证后把用户信息
 *       写入 Spring Security 的上下文（SecurityContext）。
 *
 * 执行时机：在 Spring Security 的 UsernamePasswordAuthenticationFilter 之前执行。
 *
 * 请求头格式：Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
 *
 * 过滤逻辑：
 *   1. 读取请求头 Authorization
 *   2. 没有 Token 或格式不对 → 直接放行（Security 拦截器链后续处理）
 *   3. Token 有效 → 解析用户信息，写入 SecurityContext，放行
 *   4. Token 无效 / 过期 → 直接放行（Security 拦截器链后续会返回 401）
 *
 * 在业务代码中获取当前登录用户 ID：
 *   Long userId = (Long) SecurityContextHolder.getContext()
 *                   .getAuthentication().getPrincipal();
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // 没有 Authorization 头，或格式不是 Bearer，直接放行
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7); // 去掉 "Bearer " 前缀

        // Token 有效时，把用户信息写入 SecurityContext
        if (jwtTokenProvider.isTokenValid(token)) {
            Long userId = jwtTokenProvider.getUserId(token);
            Integer role = jwtTokenProvider.getRole(token);
            String username = jwtTokenProvider.getUsername(token);

            log.debug("[JWT] 认证通过: userId={}, role={}, username={}", userId, role, username);

            // 构建认证对象，principal 存放 userId，方便业务层获取
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userId,
                            null,
                            Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
                    );

            // 写入 SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } else {
            log.debug("[JWT] Token 无效，请求路径: {}", request.getRequestURI());
        }

        filterChain.doFilter(request, response);
    }
}
