package com.wangjin.ai.handler;

import com.wangjin.common.result.Result;
import com.wangjin.common.result.ResultCode;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 将方法权限和租户范围拒绝与框架的通用服务器异常分开。 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class AdminAccessDeniedHandler {

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> forbidden() {
        return Result.failed(ResultCode.ACCESS_UNAUTHORIZED);
    }
}
