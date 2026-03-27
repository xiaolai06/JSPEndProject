package com.example.jspendproject.utils;

import com.example.jspendproject.common.exception.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT Token 工具类
 *
 * 职责：
 *   1. generateToken()  → 登录成功后生成 Token
 *   2. parseToken()     → 解析 Token，提取用户信息
 *   3. getUserId()      → 从 Token 中提取用户 ID
 *   4. getRole()        → 从 Token 中提取用户角色
 *   5. isTokenValid()   → 验证 Token 是否有效（未篡改、未过期）
 *
 * Token 中存储的信息（Payload）：
 *   - sub       : userId（用户ID，字符串形式）
 *   - role      : 用户角色（0管理员 1教师 2学生）
 *   - username  : 用户名
 *   - iat       : 签发时间
 *   - exp       : 过期时间
 *
 * 前端使用方式：
 *   请求头携带 Authorization: Bearer <token>
 */
@Slf4j
@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 JWT Token
     *
     * @param userId   用户ID
     * @param role     用户角色
     * @param username 用户名
     * @return JWT Token 字符串
     */
    public String generateToken(Long userId, Integer role, String username) {
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .claim("username", username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 解析 Token，返回 Claims（Payload 载荷）
     * 如果 Token 无效或已过期，抛出 BusinessException
     *
     * @param token JWT Token 字符串
     * @return Claims
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException e) {
            log.warn("[JWT] Token 解析失败: {}", e.getMessage());
            throw BusinessException.unauthorized("Token 无效或已过期，请重新登录");
        }
    }

    /**
     * 从 Token 中提取用户 ID
     */
    public Long getUserId(String token) {
        return Long.parseLong(parseToken(token).getSubject());
    }

    /**
     * 从 Token 中提取用户角色
     */
    public Integer getRole(String token) {
        return parseToken(token).get("role", Integer.class);
    }

    /**
     * 从 Token 中提取用户名
     */
    public String getUsername(String token) {
        return parseToken(token).get("username", String.class);
    }

    /**
     * 验证 Token 是否有效（格式正确、签名正确、未过期）
     *
     * @param token JWT Token 字符串
     * @return true=有效，false=无效
     */
    public boolean isTokenValid(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
