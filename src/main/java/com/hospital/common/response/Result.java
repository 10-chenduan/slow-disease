package com.hospital.common.response;

import lombok.Data;
import java.io.Serializable;

/**
 * 统一响应结果封装类。
 *
 * <p>前端（`frontend/src/utils/request.js`）以 {@code code === 200} 作为“业务成功”的判断标准，
 * 因此这里的 {@code code} 是“业务码”，不是 HTTP 状态码。</p>
 *
 * <p>约定：</p>
 * <ul>
 *   <li>200：成功</li>
 *   <li>400：参数/请求不合法</li>
 *   <li>401：未登录或登录态失效（通常由拦截器提前返回）</li>
 *   <li>403：已登录但无该资源访问权限（如越权访问其他患者/其他医生数据）</li>
 *   <li>500：系统内部错误</li>
 * </ul>
 */
@Data
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public static final int CODE_SUCCESS = 200;
    public static final int CODE_BAD_REQUEST = 400;
    public static final int CODE_UNAUTHORIZED = 401;
    /** 已登录但无资源访问权限（如对非本人患者数据）。 */
    public static final int CODE_FORBIDDEN = 403;
    public static final int CODE_ERROR = 500;
    
    /**
     * 业务码（不是 HTTP 状态码）。
     */
    private Integer code;
    /**
     * 面向用户/调用方的提示信息。
     */
    private String message;
    /**
     * 响应载荷。
     */
    private T data;
    
    public Result() {
    }
    
    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
    
    /**
     * 成功响应（无数据）
     */
    public static <T> Result<T> success() {
        return new Result<>(CODE_SUCCESS, "操作成功", null);
    }
    
    /**
     * 成功响应（带数据）
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(CODE_SUCCESS, "操作成功", data);
    }
    
    /**
     * 成功响应（自定义消息）
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(CODE_SUCCESS, message, data);
    }
    
    /**
     * 失败响应
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(CODE_ERROR, message, null);
    }
    
    /**
     * 失败响应（自定义状态码）
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    /** 无权访问特定资源（已登录）。 */
    public static <T> Result<T> forbidden(String message) {
        return error(CODE_FORBIDDEN, message);
    }

    /** 将失败结果转换为指定泛型的 Result（载荷置空，用于控制器早返回）。 */
    public static <T> Result<T> propagate(Result<?> failure) {
        if (failure == null) {
            return error(CODE_ERROR, "未知错误");
        }
        return new Result<>(failure.getCode(), failure.getMessage(), null);
    }
}

