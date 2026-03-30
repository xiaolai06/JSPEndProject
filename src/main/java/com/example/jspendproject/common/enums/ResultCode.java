package com.example.jspendproject.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一响应状态码枚举
 *
 * 规范所有接口的返回状态码与提示信息，避免硬编码数字散落在代码各处。
 *
 * 使用方式：
 *   Result.success(data)                          → 200
 *   Result.error(ResultCode.BAD_REQUEST)          → 400
 *   throw new BusinessException(ResultCode.UNAUTHORIZED) → 401
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // ==================== 2xx 成功 ====================
    SUCCESS(200, "操作成功"),

    // ==================== 4xx 客户端错误 ====================
    /** 请求参数有误（字段缺失、格式错误、业务校验失败等） */
    BAD_REQUEST(400, "请求参数错误"),

    /** 未登录 或 Token 无效/过期 */
    UNAUTHORIZED(401, "未登录或登录已过期，请重新登录"),

    /** 已登录但无权限访问该资源 */
    FORBIDDEN(403, "无权限访问"),

    /** 请求的资源不存在 */
    NOT_FOUND(404, "资源不存在"),

    /** 请求方法不支持（如用 GET 调用了只支持 POST 的接口） */
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    /** 请求过于频繁（后续限流用） */
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),

    // ==================== 5xx 服务端错误 ====================
    /** 服务器内部错误（未预料的异常） */
    INTERNAL_ERROR(500, "服务器内部错误，请联系管理员"),

    // ==================== 业务自定义错误码（1xxx） ====================
    /** 用户名已存在 */
    USERNAME_EXISTS(1001, "用户名已被占用"),

    /** 用户名或密码错误 */
    LOGIN_FAILED(1002, "用户名或密码错误"),

    /** 账号已被禁用 */
    ACCOUNT_DISABLED(1003, "账号已被禁用，请联系管理员"),

    /** 账号不存在 */
    USER_NOT_FOUND(1004, "用户不存在"),

    /** Token 无效 */
    TOKEN_INVALID(1005, "Token 无效或已过期，请重新登录"),

    /** 两次输入密码不一致 */
    PASSWORD_NOT_MATCH(1006, "两次输入的密码不一致");

    /** HTTP 状态码 / 业务状态码 */
    private final Integer code;

    /** 默认提示信息 */
    private final String message;
}
