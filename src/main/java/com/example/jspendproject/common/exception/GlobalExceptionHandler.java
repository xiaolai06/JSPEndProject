package com.example.jspendproject.common.exception;

import com.example.jspendproject.common.Result;
import com.example.jspendproject.common.enums.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * 全局统一异常处理器
 *
 * 有了此类，Controller 层无需任何 try-catch。
 * 所有异常在此统一捕获，转换为标准 Result 格式返回给前端。
 *
 * 处理的异常类型（按优先级）：
 *   1. BusinessException                    业务异常（主动抛出）
 *   2. MethodArgumentNotValidException      @Valid 参数验证失败
 *   3. MissingServletRequestParameterException  @RequestParam 缺少必填参数
 *   4. MethodArgumentTypeMismatchException  参数类型不匹配（如传字符串给 Long）
 *   5. HttpMessageNotReadableException      请求体格式错误（JSON 解析失败）
 *   6. HttpRequestMethodNotSupportedException  请求方法不支持（GET/POST 用错）
 *   7. NoResourceFoundException             404 路径不存在
 *   8. Exception                            兜底，捕获所有未预料的系统异常
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 1. 业务异常（Service 层主动 throw 的 BusinessException）
     *    返回枚举或自定义的 code 和 message
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("[业务异常] code={}, message={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 2. 参数验证失败（Controller 上 @Valid 触发，DTO 字段注解不通过）
     *    收集所有字段的错误信息，用分号拼接后返回
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("[参数验证失败] {}", message);
        return Result.error(ResultCode.BAD_REQUEST, message);
    }

    /**
     * 3. 缺少必填的 @RequestParam 参数
     *    示例：接口要求传 ?page=1，但前端没有传
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleMissingParam(MissingServletRequestParameterException e) {
        String message = "缺少必填参数: " + e.getParameterName();
        log.warn("[缺少参数] {}", message);
        return Result.error(ResultCode.BAD_REQUEST, message);
    }

    /**
     * 4. 参数类型不匹配
     *    示例：接口要求传 Long 类型的 id，但前端传了 "abc"
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        String message = "参数类型错误: " + e.getName() + " 应为 " +
                (e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "正确类型");
        log.warn("[参数类型错误] {}", message);
        return Result.error(ResultCode.BAD_REQUEST, message);
    }

    /**
     * 5. 请求体 JSON 格式错误
     *    示例：请求体不是合法 JSON，或字段类型对不上
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleNotReadable(HttpMessageNotReadableException e) {
        log.warn("[请求体解析失败] {}", e.getMessage());
        return Result.error(ResultCode.BAD_REQUEST, "请求体格式错误，请检查 JSON 格式");
    }

    /**
     * 6. 请求方法不支持
     *    示例：接口只支持 POST，但前端发送了 GET
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<Void> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        String message = "不支持 " + e.getMethod() + " 请求方式";
        log.warn("[请求方法错误] {}", message);
        return Result.error(ResultCode.METHOD_NOT_ALLOWED, message);
    }

    /**
     * 7. 请求路径不存在（404）
     *    示例：访问了不存在的接口路径
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Result<Void> handleNoResourceFound(NoResourceFoundException e) {
        log.warn("[路径不存在] {}", e.getMessage());
        return Result.error(ResultCode.NOT_FOUND, "请求的接口路径不存在");
    }

    /**
     * 8. 兜底处理：捕获所有未预料的系统异常
     *    注意：不向前端暴露具体错误信息，避免信息泄露
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("[系统异常] ", e);
        return Result.error(ResultCode.INTERNAL_ERROR);
    }
}
