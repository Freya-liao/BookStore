package com.gdou;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtTest {
    private static final String SECRET = "bookstore-secret-key-2026-gdou-project-123456";

    @Test
    void testGenerateJwt() {
        //生成jwt令牌
        // 1. 生成密钥对象
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

        // 2. 生成 token —— signWith 只传 key，不要传算法参数
        String token = Jwts.builder()
                .claim("userId", 1L)
                .claim("role", "user")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60))
                .signWith(key)
                .compact();
        System.out.println("token = " + token);

        // 3. 解析验证
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        System.out.println("userId = " + claims.get("userId", Number.class).longValue());
        System.out.println("role = " + claims.get("role", String.class));
    }
}

