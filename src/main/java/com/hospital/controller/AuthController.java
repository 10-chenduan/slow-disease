package com.hospital.controller;

import com.hospital.common.response.Result;
import com.hospital.common.security.LoginRateLimiter;
import com.hospital.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证：医护/患者登录与注册（无需 JWT）。
 */

@Slf4j
@RestController
@RequestMapping("/auth")
@Tag(name = "认证管理", description = "登录与注册接口")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private LoginRateLimiter rateLimiter;

    /** 管理员/医生登录。 */
    @Operation(summary = "管理员登录")
    @PostMapping("/admin/login")
    public Result<Map<String, Object>> adminLogin(@RequestBody Map<String, String> loginForm,
                                                   HttpServletRequest request) {
        try {
            String username = loginForm.get("username");
            String password = loginForm.get("password");

            if (username == null || password == null) {
                return Result.error("用户名和密码不能为空");
            }

            String rateKey = username + ":" + request.getRemoteAddr();
            if (rateLimiter.isBlocked(rateKey)) {
                return Result.error("登录尝试过于频繁，请稍后再试");
            }

            Map<String, Object> result = authService.adminLogin(username, password);
            return Result.success(result);
        } catch (Exception e) {
            log.error("管理员登录失败", e);
            String username = loginForm.get("username");
            if (username != null) {
                rateLimiter.recordAttempt(username + ":" + request.getRemoteAddr());
            }
            return Result.error(e.getMessage());
        }
    }

    /** 患者登录。 */
    @Operation(summary = "患者登录")
    @PostMapping("/patient/login")
    public Result<Map<String, Object>> patientLogin(@RequestBody Map<String, String> loginForm,
                                                     HttpServletRequest request) {
        try {
            String username = loginForm.get("username") != null ? loginForm.get("username") : loginForm.get("patientNo");
            String password = loginForm.get("password");

            if (username == null || password == null) {
                return Result.error("用户名和密码不能为空");
            }

            String rateKey = username + ":" + request.getRemoteAddr();
            if (rateLimiter.isBlocked(rateKey)) {
                return Result.error("登录尝试过于频繁，请稍后再试");
            }

            Map<String, Object> result = authService.patientLogin(username, password);
            return Result.success(result);
        } catch (Exception e) {
            log.error("患者登录失败", e);
            String username = loginForm.get("username") != null ? loginForm.get("username") : loginForm.get("patientNo");
            if (username != null) {
                rateLimiter.recordAttempt(username + ":" + request.getRemoteAddr());
            }
            return Result.error(e.getMessage());
        }
    }

    /** 患者注册。 */
    @Operation(summary = "患者注册")
    @PostMapping("/patient/register")
    public Result<Map<String, Object>> patientRegister(@RequestBody Map<String, Object> registerForm) {
        try {
            Map<String, Object> result = authService.patientRegister(registerForm);
            return Result.success(result);
        } catch (Exception e) {
            log.error("患者注册失败", e);
            return Result.error(e.getMessage());
        }
    }

    /** 医生注册。 */
    @Operation(summary = "医生注册")
    @PostMapping("/doctor/register")
    public Result<Map<String, Object>> doctorRegister(@RequestBody Map<String, Object> registerForm) {
        try {
            Map<String, Object> result = authService.doctorRegister(registerForm);
            return Result.success(result);
        } catch (Exception e) {
            log.error("医生注册失败", e);
            return Result.error(e.getMessage());
        }
    }
}
