package com.uniora.auth_service.config.security.jwt;

import com.uniora.auth_service.dto.AuthenticatedDetail;
import com.uniora.auth_service.entity.User;
import com.uniora.shared_library.enums.Message;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class JwtService {

    private final String secretKey;
    private final String secretRefreshKey;
    private final RedisTemplate<String, String> redisTemplate;

    private SecretKey accessKey;
    private SecretKey refreshKey;

    private static final String BLACKLIST_PREFIX = "jwt:blacklist:";

    @Value("${jwt.access-expiry}") private Long expiryTime;
    @Value("${jwt.refresh-expiry}") private Long refreshExpiryTime;
    @Value("${jwt.issuer:uniora}") private String issuer;

    public JwtService(@Value("${jwt.secret-key}") String secretKey,
                      @Value("${jwt.refresh-key}") String secretRefreshKey,
                      RedisTemplate<String, String> redisTemplate) {
        this.secretKey = secretKey;
        this.secretRefreshKey = secretRefreshKey;
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void init() {
        this.accessKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secretKey));
        this.refreshKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secretRefreshKey));
    }

    // ─── Token Generation ───
    public String generateToken(String userName, String role, User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("userType", user.getUserType().name());
        claims.put("fullName", user.getFullName());
        claims.put("email", user.getEmail());
        claims.put("type", "access");

        return Jwts.builder()
                .id(String.valueOf(user.getId()))
                .subject(userName)
                .claims(claims)
                .issuer(issuer)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiryTime))
                .signWith(accessKey)
                .compact();
    }

    public String generateRefreshToken(Long userId, String username) {
        return Jwts.builder()
                .subject(username)
                .claims(Map.of("userId", userId, "type", "refresh"))
                .issuer(issuer)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshExpiryTime))
                .signWith(refreshKey)
                .compact();
    }

    public Claims validateToken(String token) {
        try {
            return Jwts.parser().verifyWith(accessKey).build()
                    .parseSignedClaims(token).getPayload();
        } catch (ExpiredJwtException e) {
            throw new BadRequestException(Message.EXPIRED, "Token");
        } catch (JwtException e) {
            throw new BadRequestException(Message.INVALID, "Token");
        }
    }

    public Claims validateRefreshToken(String refreshToken) {
        try {
            return Jwts.parser().verifyWith(refreshKey).build()
                    .parseSignedClaims(refreshToken).getPayload();
        } catch (ExpiredJwtException e) {
            throw new UnauthorizedException(Message.EXPIRED, "Refresh Token");
        } catch (JwtException e) {
            throw new UnauthorizedException(Message.INVALID, "Refresh Token");
        }
    }

    public boolean isTokenExpired(String token) {
        try {
            return validateToken(token).getExpiration().before(new Date());
        } catch (Exception e) { return true; }
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(accessKey).build()
                    .parseSignedClaims(token).getPayload();
            return claims.getExpiration().after(new Date());
        } catch (Exception e) { return false; }
    }

    public void blacklistToken(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(accessKey).build()
                    .parseSignedClaims(token).getPayload();
            long ttl = claims.getExpiration().getTime() - System.currentTimeMillis();
            if (ttl > 0) {
                redisTemplate.opsForValue().set(BLACKLIST_PREFIX + token, "blacklisted", Duration.ofMillis(ttl));
            }
        } catch (JwtException e) {
            log.warn("Could not blacklist token: {}", e.getMessage());
        }
    }

    public boolean isTokenBlacklisted(String token) {
        return redisTemplate.hasKey(BLACKLIST_PREFIX + token);
    }

    public Long extractUserId(String token) {
        return Long.valueOf(validateToken(token).getId());
    }

    public Authentication getAuthentication(String token, HttpServletRequest request) {
        Claims claims = validateToken(token);
        AuthenticatedDetail detail = AuthenticatedDetail.builder()
                .id(Long.valueOf(claims.getId()))
                .userType(claims.get("userType", String.class))
                .fullName(claims.get("fullName", String.class))
                .role(claims.get("role", String.class))
                .accessToken(token)
                .username(claims.getSubject())
                .build();
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(detail, null, null);
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        return authToken;
    }
}
