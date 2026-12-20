package com.gdou.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static net.sf.jsqlparser.util.validation.metadata.NamedObject.role;

/**
 * JWT 工具类：登录成功签发令牌，拦截器解析令牌
 */
@Component
public class JwtUtil {
    /**
     * 密钥：至少 32 个字符，生成和解析必须是同一个
     */
    private static final String SECRET = "bookstore-gdou-jwt-secret-key-2026-abcdefghijklmnop";
    /**
     * 有效期：24 小时（毫秒）
     */
    private static final long EXPIRATION = 1000L * 60 * 60 * 24;//token 有效期：1000ms×60×60×24 = 24 小时

    private static final SecretKey KEY =
            Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    /**
     * 生成 token
     */
    public String createToken(Integer userId, String username, String role) {
        return Jwts.builder()
                .subject(String.valueOf(userId))          // 新写法，不是 setSubject
                .claim("userId", userId)
                .claim("role", role)
                .issuedAt(new Date())                      // 新写法，不是 setIssuedAt
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(KEY)
                .compact();
    }

    /**
     * 解析 token（签名不对/过期会抛异常）
     */
    public Claims parseClaims(String token) {
        return Jwts.parser()                               // 新写法，不是 parserBuilder
                .verifyWith(KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 取出 userId —— 拦截器里就调这个
     */
    public Integer getUserId(String token) {
        return parseClaims(token).get("userId", Number.class).intValue();
    }

    public String getUsername(String token) {
        return parseClaims(token).get("username", String.class);
    }
}
