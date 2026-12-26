package com.chuanxin.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理：BizException + ResponseStatusException + 参数错误 + 500 兜底
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务异常：携带 ResultCode，HTTP 状态由 code 映射 */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<Result<Void>> handleBiz(BizException e) {
        ResultCode rc = e.getCode();
        HttpStatus status = toStatus(rc);
        log.info("[BizException] {} - {}", rc, e.getMessage());
        return ResponseEntity.status(status).body(Result.fail(rc.getCode(), e.getMessage()));
    }

    /** ResponseStatusException（Spring 内置 404/403 等） */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Result<Void>> handleResponseStatus(ResponseStatusException e) {
        String reason = e.getReason() == null ? "" : e.getReason();
        log.info("[ResponseStatusException] {} - {}", e.getStatusCode(), reason);
        return ResponseEntity.status(e.getStatusCode()).body(Result.fail(e.getStatusCode().value(), reason));
    }

    /** 未知路径 */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result<Void>> handleNoResource(NoResourceFoundException e) {
        log.info("[NoResourceFound] {} {}", e.getHttpMethod(), e.getResourcePath());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Result.fail(ResultCode.NOT_FOUND.getCode(), "资源不存在"));
    }

    /** 非法参数 */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>> handleIllegalArgument(IllegalArgumentException e) {
        log.info("[IllegalArgumentException] {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail(ResultCode.BAD_REQUEST.getCode(), e.getMessage()));
    }

    /** 请求方法不匹配 */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.info("[MethodNotAllowed] {}", e.getMethod());
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(Result.fail(ResultCode.BAD_REQUEST.getCode(), "请求方法不允许: " + e.getMethod()));
    }

    /** Content-Type 不支持 */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Result<Void>> handleMediaType(HttpMediaTypeNotSupportedException e) {
        log.info("[MediaTypeNotSupported] contentType={}", e.getContentType());
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(Result.fail(ResultCode.BAD_REQUEST.getCode(), "不支持的请求内容类型"));
    }

    /** 请求体缺失 / JSON 非法 / 必填参数缺失 / 校验不通过 */
    @ExceptionHandler({HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentNotValidException.class})
    public ResponseEntity<Result<Void>> handleMalformedRequest(Exception e) {
        log.info("[MalformedRequest] {}", e.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail(ResultCode.BAD_REQUEST.getCode(), "请求参数不合法"));
    }

    /** 上传缺少文件参数 / multipart 解析失败 */
    @ExceptionHandler({MissingServletRequestPartException.class, MultipartException.class})
    public ResponseEntity<Result<Void>> handleMultipart(Exception e) {
        log.info("[Multipart] {}", e.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail(ResultCode.UPLOAD_INVALID.getCode(), "请选择要上传的文件"));
    }

    /** 兜底 500 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleGeneric(Exception e) {
        log.error("[Unhandled exception]", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.fail(ResultCode.SERVER_ERROR.getCode(), "服务器内部错误"));
    }

    private HttpStatus toStatus(ResultCode rc) {
        return switch (rc) {
            case NOT_FOUND, MATERIAL_NOT_FOUND, POST_NOT_FOUND, USER_NOT_FOUND, COURSE_NOT_FOUND, FILE_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT, COURSE_IN_USE, THANKS_REPEAT -> HttpStatus.CONFLICT;
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN, POST_DELETE_FORBIDDEN -> HttpStatus.FORBIDDEN;
            case RATE_LIMITED -> HttpStatus.TOO_MANY_REQUESTS;
            case BAD_REQUEST, PASSWORD_MISMATCH, USERNAME_TAKEN, EMAIL_TAKEN, CODE_INVALID, UPLOAD_INVALID, EMAIL_NOT_BOUND -> HttpStatus.BAD_REQUEST;
            case FAIL, SERVER_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.OK;
        };
    }
}
