package com.hospital.common.exception;

import com.hospital.common.response.Result;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 *
 * <p>目标：把“可预期的请求问题”（参数缺失/格式错误/校验不通过）转换为明确的 400，
 * 把“系统内部问题”转换为 500，避免前端与日志调试时只有笼统的“系统异常”。</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * 参数非法/业务前置条件不满足。
     */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public Result<String> handleBadRequest(RuntimeException e) {
        log.warn("请求参数/状态不合法：{}", e.getMessage());
        return Result.error(Result.CODE_BAD_REQUEST, e.getMessage());
    }
    
    /**
     * Bean Validation 校验失败（@Valid）。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + " " + err.getDefaultMessage())
                .orElse("参数校验失败");
        log.warn("参数校验失败：{}", message);
        return Result.error(Result.CODE_BAD_REQUEST, message);
    }
    
    /**
     * 表单/查询参数绑定失败。
     */
    @ExceptionHandler(BindException.class)
    public Result<String> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + " " + err.getDefaultMessage())
                .orElse("参数绑定失败");
        log.warn("参数绑定失败：{}", message);
        return Result.error(Result.CODE_BAD_REQUEST, message);
    }
    
    /**
     * 请求体 JSON 解析失败（字段类型不匹配/格式错误等）。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<String> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        log.warn("请求体解析失败：{}", e.getMessage());
        return Result.error(Result.CODE_BAD_REQUEST, "请求体格式错误或字段类型不匹配");
    }
    
    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e) {
        log.error("运行时异常：", e);
        return Result.error(e.getMessage());
    }
    
    /**
     * 处理所有异常
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        log.error("系统异常：", e);
        return Result.error("系统异常，请联系管理员");
    }
}

