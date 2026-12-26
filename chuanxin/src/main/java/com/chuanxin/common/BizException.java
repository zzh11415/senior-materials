package com.chuanxin.common;

import lombok.Getter;

/**
 * 业务异常：携带 {@link ResultCode}，由 {@link GlobalExceptionHandler} 统一转 HTTP 响应
 */
@Getter
public class BizException extends RuntimeException {

    private final ResultCode code;

    public BizException(ResultCode code) {
        super(code.getMessage());
        this.code = code;
    }

    public BizException(ResultCode code, String message) {
        super(message);
        this.code = code;
    }

    public BizException(ResultCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public BizException(String message) {
        super(message);
        this.code = ResultCode.FAIL;
    }
}
