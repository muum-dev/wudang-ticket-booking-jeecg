package org.jeecg.modules.wds.exception;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 仅拦截 wds 模块 Controller 抛出的异常，返回 JeecgBoot 统一的 Result 结构。
 */
@Slf4j
@RestControllerAdvice(basePackages = "org.jeecg.modules.wds.controller")
public class WdsGlobalExceptionHandler {

    @ExceptionHandler(WdsBusinessException.class)
    public Result<?> handleBusiness(WdsBusinessException e) {
        log.warn("[武当山票务] 业务校验未通过: {}", e.getMessage());
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        return Result.error(message.isEmpty() ? "请求参数不合法" : message);
    }

    @ExceptionHandler(BindException.class)
    public Result<?> handleBind(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        return Result.error(message.isEmpty() ? "请求参数不合法" : message);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Result<?> handleDuplicateKey(DuplicateKeyException e) {
        log.warn("[武当山票务] 唯一约束冲突: {}", e.getMessage());
        return Result.error("数据已存在或违反唯一约束，请检查后重试");
    }

    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("[武当山票务] 系统异常", e);
        return Result.error("系统繁忙，请稍后重试");
    }
}
