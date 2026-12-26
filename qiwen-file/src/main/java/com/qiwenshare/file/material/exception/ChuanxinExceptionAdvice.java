package com.qiwenshare.file.material.exception;

import com.qiwenshare.common.result.RestResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 只处理传薪模块的异常，不影响奇文原有接口。
 * 优先级最高，避免被奇文自带的全局异常处理器抢先处理成 999999。
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = {
        "com.qiwenshare.file.material",
        "com.qiwenshare.file.discussion",
        "com.qiwenshare.file.profile"
})
public class ChuanxinExceptionAdvice {

    @ExceptionHandler(BusinessException.class)
    public RestResult<Object> handleBusiness(BusinessException e) {
        RestResult<Object> result = RestResult.fail().message(e.getMessage());
        result.setCode(e.getCode());
        return result;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public RestResult<Object> handleMaxUpload(MaxUploadSizeExceededException e) {
        RestResult<Object> result = RestResult.fail().message("文件超过上传大小限制");
        result.setCode(400);
        return result;
    }
}
