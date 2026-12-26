package com.chuanxin.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一 API 响应体：所有 REST 接口必须返回此格式
 *
 * @param <T> 数据泛型
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> implements Serializable {

    private int code;
    private String message;
    private T data;
    private long timestamp;

    public static <T> Result<T> ok() {
        return result(ResultCode.SUCCESS, null);
    }

    public static <T> Result<T> ok(T data) {
        return result(ResultCode.SUCCESS, data);
    }

    public static <T> Result<T> ok(String message, T data) {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.message = message;
        r.data = data;
        r.timestamp = System.currentTimeMillis();
        return r;
    }

    public static <T> Result<T> fail(ResultCode resultCode) {
        return result(resultCode, null);
    }

    public static <T> Result<T> fail(String message) {
        Result<T> r = new Result<>();
        r.code = ResultCode.FAIL.getCode();
        r.message = message;
        r.timestamp = System.currentTimeMillis();
        return r;
    }

    public static <T> Result<T> fail(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        r.timestamp = System.currentTimeMillis();
        return r;
    }

    public boolean isSuccess() {
        return code == ResultCode.SUCCESS.getCode();
    }

    private static <T> Result<T> result(ResultCode resultCode, T data) {
        Result<T> r = new Result<>();
        r.code = resultCode.getCode();
        r.message = resultCode.getMessage();
        r.data = data;
        r.timestamp = System.currentTimeMillis();
        return r;
    }
}
