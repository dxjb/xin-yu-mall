package com.wcw.xinyumall.common.utils;

import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.dto.LoginUserDTO;
import com.wcw.xinyumall.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private final JwtProperties jwtProperties;

    public JwtUtil(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    /**
     * 生成 token
     *
     * @param userId 用户ID
     * @return JWT token
     */
    public String generateToken(Long userId, Integer role) {
        SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
        long expiration = jwtProperties.getExpiration() == null ? 6L * 60 * 60 * 1000 : jwtProperties.getExpiration();
        return Jwts.builder()
                .setSubject(String.valueOf(userId))                       // 设置主题
                .claim("role", role == null ? 0 : role)
                .setIssuedAt(new Date())                                  // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key, SignatureAlgorithm.HS256)                 // HS256 算法签名
                .compact();
    }

    /**
     * 解析 token 获取用户ID
     *
     * @param token JWT token
     * @return 用户ID
     */
    public LoginUserDTO parseToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));

        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            Integer role = claims.get("role", Integer.class);
            return new LoginUserDTO(Long.valueOf(claims.getSubject()), role == null ? 0 : role);
        } catch (ExpiredJwtException e) {
            throw new BusinessException(ResultCodeEnum.USER_LOGIN_EXPIR);
        } catch (JwtException e) {
            throw new BusinessException(ResultCodeEnum.UNAUTHORIZED);
        }
    }
}
