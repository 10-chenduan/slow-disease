package com.hospital.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类。
 *
 * <p>本项目的 JWT 主要承载“登录态 + 角色信息”，由前端放在
 * {@code Authorization: Bearer <token>} 头中发送，后端在 {@code JwtInterceptor}
 * 中统一校验并把解析结果写入 request 属性。</p>
 *
 * <p>注意：</p>
 * <ul>
 *   <li>{@code jwt.secret} 必须满足 HMAC-SHA 的最小长度要求（过短会导致签名/验签失败）</li>
 *   <li>Claims 里部分字段（如 {@code userId}）在不同序列化/反序列化场景下可能变成 Integer/Long，需要兼容处理</li>
 * </ul>
 */
@Slf4j
@Component
public class JwtUtil {
    
    @Value("${jwt.secret:hospital-slow-disease-management-system-secret-key-2024}")
    private String secret;
    
    @Value("${jwt.expiration:86400000}") // 默认24小时
    private Long expiration;
    
    /**
     * 生成签名密钥。
     *
     * <p>使用 HS256/HS384/HS512 时要求 secret 具备足够长度；生产环境建议通过环境变量注入并定期轮换。</p>
     */
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    
    /**
     * Claims 可选字段 {@code doctorId}：医护账号在医生表中的主键；
     * 患者登录令牌中不出现该字段。
     *
     * @param loginUserPk 管理员/医生为 sys_user.id；患者为患者主表 patient.id（与 JwtInterceptor 约定一致）。
     */
    public String generateToken(Long loginUserPk, String username, String role, Integer userType, Long doctorId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", loginUserPk);
        claims.put("username", username);
        claims.put("role", role);
        claims.put("userType", userType);
        if (doctorId != null) {
            claims.put("doctorId", doctorId);
        }

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * JWT 中与医生岗位绑定的 doctor 表主键（userType≠2 时通常为 null）。
     */
    public Long getDoctorBizIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims == null || claims.get("doctorId") == null) {
            return null;
        }
        Object v = claims.get("doctorId");
        if (v instanceof Integer) {
            return ((Integer) v).longValue();
        }
        if (v instanceof Long) {
            return (Long) v;
        }
        if (v instanceof String) {
            try {
                return Long.parseLong((String) v);
            } catch (NumberFormatException e) {
                log.warn("doctorId claim 无效：{}", v);
            }
        }
        return null;
    }
    
    /**
     * 从令牌中获取Claims
     */
    private Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            log.error("解析JWT令牌失败: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 从令牌中获取用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? claims.getSubject() : null;
    }
    
    /**
     * 从令牌中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null && claims.get("userId") != null) {
            Object userId = claims.get("userId");
            if (userId instanceof Integer) {
                return ((Integer) userId).longValue();
            } else if (userId instanceof Long) {
                return (Long) userId;
            } else if (userId instanceof String) {
                try {
                    return Long.parseLong((String) userId);
                } catch (NumberFormatException e) {
                    log.warn("userId 不是合法数字：{}", userId);
                }
            }
        }
        return null;
    }
    
    /**
     * 从令牌中获取角色
     */
    public String getRoleFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? (String) claims.get("role") : null;
    }
    
    /**
     * 从令牌中获取用户类型
     */
    public Integer getUserTypeFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null && claims.get("userType") != null) {
            Object userType = claims.get("userType");
            if (userType instanceof Integer) {
                return (Integer) userType;
            } else if (userType instanceof String) {
                try {
                    return Integer.parseInt((String) userType);
                } catch (NumberFormatException e) {
                    log.warn("userType 不是合法数字：{}", userType);
                }
            }
        }
        return null;
    }
    
    /**
     * 验证令牌是否有效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims == null) {
                return false;
            }
            Date expiration = claims.getExpiration();
            return expiration != null && expiration.after(new Date());
        } catch (Exception e) {
            log.error("验证JWT令牌失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 检查令牌是否过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims == null) {
                return true;
            }
            Date expiration = claims.getExpiration();
            return expiration != null && expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}

