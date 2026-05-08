package com.hospital.interceptor;

import com.alibaba.fastjson.JSON;
import com.hospital.common.response.Result;
import com.hospital.domain.entity.SysUser;
import com.hospital.mapper.SysUserMapper;
import com.hospital.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * JWT 拦截器（基于 Spring MVC Interceptor，而非 Spring Security）。
 *
 * <p>作用范围由 {@link com.hospital.config.WebConfig} 配置：仅拦截 {@code /admin/**} 与 {@code /patient/**}。
 * 认证接口（{@code /auth/**}）与 Swagger/静态资源等被排除。</p>
 *
 * <p>Token 获取策略：</p>
 * <ul>
 *   <li>优先从请求头 {@code Authorization: Bearer <token>} 获取</li>
 *   <li>兜底从请求参数 {@code token} 获取（用于下载/图片等不便携带 header 的场景）</li>
 * </ul>
 *
 * <p>验证通过后，会把解析出的用户信息写入 {@link HttpServletRequest} 属性：</p>
 * <ul>
 *   <li>{@code userId}</li>
 *   <li>{@code username}</li>
 *   <li>{@code role}</li>
 *   <li>{@code userType}</li>
 *   <li>{@code scopedDoctorBizId}：医生为 doctor 表主键；旧令牌无 claim 时由 {@code sys_user.doctor_id} 回退；管理员/患者一般为 null</li>
 * </ul>
 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {
    
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        // 预检请求直接放行
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        
        // 获取请求路径
        String path = request.getRequestURI();
        
        // 注意：由于在WebConfig中已经配置了拦截路径和排除路径，
        // 这里拦截器只会处理 /admin/** 和 /patient/** 的请求
        // 其他路径（如 /auth/**, /login, 静态资源等）已经被排除，不会进入这里
        
        // 从请求头获取 token 串
        String headerToken = request.getHeader("Authorization");
        String token;
        if (headerToken != null && headerToken.startsWith("Bearer ")) {
            token = headerToken.substring(7);
        } else {
            // 尝试从请求参数获取token（用于某些特殊情况，如文件下载等）
            token = request.getParameter("token");
        }

        // 验证token是否存在
        if (token == null || token.isEmpty()) {
            log.warn("API请求缺少JWT令牌: {} {}", request.getMethod(), path);
            writeUnauthorizedResponse(response, "未登录或登录已过期，请重新登录");
            return false;
        }
        
        // 验证token有效性
        if (!jwtUtil.validateToken(token)) {
            log.warn("JWT令牌无效或已过期: {} {}", request.getMethod(), path);
            writeUnauthorizedResponse(response, "令牌无效或已过期，请重新登录");
            return false;
        }
        
        // 将用户信息存储到request属性中，供后续Controller使用
        try {
            request.setAttribute("userId", jwtUtil.getUserIdFromToken(token));
            request.setAttribute("username", jwtUtil.getUsernameFromToken(token));
            request.setAttribute("role", jwtUtil.getRoleFromToken(token));
            request.setAttribute("userType", jwtUtil.getUserTypeFromToken(token));
            // 医生在岗业务主键（doctor 表 id）；管理员一般为 null。兼容旧令牌未写入 doctorId claim 时从 sys_user 回退。
            Long doctorBizId = jwtUtil.getDoctorBizIdFromToken(token);
            Integer ut = jwtUtil.getUserTypeFromToken(token);
            Long jwtUserId = jwtUtil.getUserIdFromToken(token);
            if (Integer.valueOf(2).equals(ut) && doctorBizId == null && jwtUserId != null) {
                SysUser su = sysUserMapper.selectById(jwtUserId);
                if (su != null && su.getDoctorId() != null) {
                    doctorBizId = su.getDoctorId();
                }
            }
            request.setAttribute("scopedDoctorBizId", doctorBizId);
        } catch (Exception e) {
            log.error("解析JWT令牌信息失败: {}", path, e);
            writeUnauthorizedResponse(response, "令牌解析失败，请重新登录");
            return false;
        }
        
        return true;
    }
    
    /**
     * 写入 401 未授权响应（业务码 401，HTTP 状态码同为 401）。
     *
     * <p>说明：拦截器阶段返回无法走到 Controller，也就不会经过统一返回包装；
     * 因此这里直接序列化 {@link Result}，以保证前端仍能按 {@code res.code} 统一处理。</p>
     */
    private void writeUnauthorizedResponse(HttpServletResponse response, String message) {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        try {
            response.getWriter().write(JSON.toJSONString(Result.error(Result.CODE_UNAUTHORIZED, message)));
        } catch (IOException e) {
            log.error("写入响应失败", e);
        }
    }
}

