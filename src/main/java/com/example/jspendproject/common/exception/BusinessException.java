package com.example.jspendproject.common.exception;

import com.example.jspendproject.common.enums.ResultCode;
import lombok.Getter;

/**
 * 自定义业务异常
 *
 * 在 Service 层遇到业务错误时直接抛出，Controller 层无需 try-catch。
 * GlobalExceptionHandler 会自动捕获并格式化为 Result 返回给前端。
 *
 * 推荐用法（使用枚举，语义清晰）：
 *   throw new BusinessException(ResultCode.USERNAME_EXISTS);
 *   throw new BusinessException(ResultCode.LOGIN_FAILED);
 *   throw new BusinessException(ResultCode.UNAUTHORIZED);
 *
 * 自定义消息（覆盖枚举默认描述）：
 *   throw new BusinessException(ResultCode.BAD_REQUEST, "邀请码不存在");
 *
 * 快捷静态方法：
 *   throw BusinessException.badRequest("用户名已被占用");
 *   throw BusinessException.unauthorized();
 *   throw BusinessException.forbidden();
 *   throw BusinessException.notFound("班级不存在");
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 响应状态码 */
    private final Integer code;

    // ==================== 构造方法 ====================

    /**
     * 使用枚举构造，直接沿用枚举的 code 和 message
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    /**
     * 使用枚举 code + 自定义 message（覆盖枚举默认描述）
     */
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    /**
     * 直接指定 code 和 message（特殊场景使用，优先使用枚举版本）
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    // ==================== 快捷静态方法 ====================

    /** 400 请求参数错误，自定义消息 */
    public static BusinessException badRequest(String message) {
        return new BusinessException(ResultCode.BAD_REQUEST, message);
    }

    /** 401 未登录（使用枚举默认消息） */
    public static BusinessException unauthorized() {
        return new BusinessException(ResultCode.UNAUTHORIZED);
    }

    /** 401 未登录，自定义消息 */
    public static BusinessException unauthorized(String message) {
        return new BusinessException(ResultCode.UNAUTHORIZED, message);
    }

    /** 403 无权限（使用枚举默认消息） */
    public static BusinessException forbidden() {
        return new BusinessException(ResultCode.FORBIDDEN);
    }

    /** 403 无权限，自定义消息 */
    public static BusinessException forbidden(String message) {
        return new BusinessException(ResultCode.FORBIDDEN, message);
    }

    /** 404 资源不存在，自定义消息 */
    public static BusinessException notFound(String message) {
        return new BusinessException(ResultCode.NOT_FOUND, message);
    }
}
