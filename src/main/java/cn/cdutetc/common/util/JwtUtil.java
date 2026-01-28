package cn.cdutetc.common.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类：生成与解析 Token
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret:campus-night-snack-secret-key-2024-please-change-in-production}")
    private String secret;

    @Value("${jwt.expire-hours:72}")
    private long expireHours;

    private SecretKey key;

    @PostConstruct
    public void init() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, keyBytes.length);
            keyBytes = padded;
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成 Token，payload 含 userId、role
     */
    public String generateToken(Long userId, String role) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + expireHours * 60 * 60 * 1000);
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("userId", userId)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(expire)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
    
    /**
     * 生成 Token，payload 含 userId、role（兼容Integer类型）
     */
    public String generateToken(Long userId, Integer role) {
        return generateToken(userId, String.valueOf(role));
    }

    /**
     * 解析 Token，返回 Claims；无效或过期返回 null
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }

    public Long getUserId(Claims claims) {
        if (claims == null) return null;
        Object v = claims.get("userId");
        if (v instanceof Number) return ((Number) v).longValue();
        return null;
    }

    public Integer getRole(Claims claims) {
        if (claims == null) return null;
        Object v = claims.get("role");
        if (v instanceof Number) return ((Number) v).intValue();
        return null;
    }
}
