package com.example.jspendproject.common;

import com.example.jspendproject.common.enums.ResultCode;
import lombok.Data;

/**
 * 统一响应体
 *
 * 所有接口必须返回此类型，前端根据 code 判断业务结果。
 *
 * 状态码规范（详见 ResultCode 枚举）：
 *   200  操作成功
 *   400  请求参数错误
 *   401  未登录或登录已过期
 *   403  无权限访问
 *   404  资源不存在
 *   500  服务器内部错误
 *   1xxx 业务自定义错误码
 *
 * 使用示例：
 *   return Result.success(data);                          // 成功，带数据
 *   return Result.success();                              // 成功，无数据
 *   return Result.error(ResultCode.BAD_REQUEST);          // 枚举错误
 *   return Result.error(ResultCode.BAD_REQUEST, "自定义消息"); // 枚举错误+自定义消息
 */
@Data
public class Result<T> {

    /** 状态码 */
    private Integer code;

    /** 提示信息 */
    private String message;

    /** 业务数据（失败时为 null） */
    private T data;

    // ==================== 成功响应 ====================

    /**
     * 成功，带返回数据
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMessage(ResultCode.SUCCESS.getMessage());
        result.setData(data);
        return result;
    }

    /**
     * 成功，无返回数据（如新增、删除操作）
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    // ==================== 失败响应 ====================

    /**
     * 失败，使用枚举定义的 code 和 message
     */
    public static <T> Result<T> error(ResultCode resultCode) {
        Result<T> result = new Result<>();
        result.setCode(resultCode.getCode());
        result.setMessage(resultCode.getMessage());
        return result;
    }

    /**
     * 失败，使用枚举 code + 自定义 message（覆盖枚举默认描述）
     */
    public static <T> Result<T> error(ResultCode resultCode, String message) {
        Result<T> result = new Result<>();
        result.setCode(resultCode.getCode());
        result.setMessage(message);
        return result;
    }

    /**
     * 失败，直接传入 code 和 message（供 GlobalExceptionHandler 内部使用）
     * 业务代码请优先使用枚举版本
     */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    /**
     * 失败，仅传 message，code 固定为 400（兼容旧写法，不建议新代码使用）
     */
    public static <T> Result<T> error(String message) {
        return error(ResultCode.BAD_REQUEST, message);
    }
}
