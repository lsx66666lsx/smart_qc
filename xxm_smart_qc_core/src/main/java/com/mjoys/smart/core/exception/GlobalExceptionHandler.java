package com.mjoys.smart.core.exception;

import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.exception.BusinessException;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.sql.SQLSyntaxErrorException;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. 处理自定义业务异常
    @ExceptionHandler(BusinessException.class)
    public MessageBeanT<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, msg={}", e.getCode(), e.getMessage(), e);
        return MessageBeanT.fail(e.getCode(), e.getMessage());
    }

    // 2. 处理参数校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public MessageBeanT<Map<String, String>> handleValidationException(MethodArgumentNotValidException e) {
        log.warn("参数校验异常: {}", e.getMessage(), e);
        Map<String, String> errors = e.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage, (v1, v2) -> v1));
        String field = e.getBindingResult().getFieldErrors().get(0).getField();
        return MessageBeanT.fail(400, errors.get(field));
    }

    // 3. 处理资源不存在异常
    @ExceptionHandler(NoHandlerFoundException.class)
    public MessageBeanT<String> handleNotFound(NoHandlerFoundException e) {
        log.warn("资源不存在: {}", e.getRequestURL(), e);
        return MessageBeanT.fail(404, "资源不存在"+ e.getRequestURL());
    }

    @ExceptionHandler(SQLSyntaxErrorException.class)
    public MessageBeanT handleSQLSyntaxError(SQLSyntaxErrorException ex) {
        log.error("SQL 语法错误：", ex);
        return MessageBeanT.fail(CodeEnum.EXCEPTION.getCode(),"SQL 语法错误");
    }

    // 处理空指针异常
    @ExceptionHandler(NullPointerException.class)
    public MessageBeanT handleNullPointerException(NullPointerException ex) {
        String error =
                "NULL_POINTER_EXCEPTION"+
                "发生空指针异常: " + ex.getMessage()+
                "请检查对象是否已正确初始化"+
                HttpStatus.INTERNAL_SERVER_ERROR.value();
        return new MessageBeanT<>(HttpStatus.INTERNAL_SERVER_ERROR.value(),error);
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public MessageBeanT<String> handleMissingServletRequestParameterException(MissingServletRequestParameterException ex) {
        log.warn("请求参数缺失或格式错误: {}", ex.getParameterName(), ex);
        return MessageBeanT.fail(HttpStatus.BAD_REQUEST.value(), "请求参数缺失或格式错误: " + ex.getParameterName());
    }

    // 处理文件上传大小超出限制
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public MessageBeanT<String> handleMaxSizeException(MaxUploadSizeExceededException exc) {
        return MessageBeanT.fail(HttpStatus.BAD_REQUEST.value(), "上传文件大小超出限制，请上传小于500MB的文件。");
    }
    // 处理数据完整性约束异常
    @ExceptionHandler(DataIntegrityViolationException.class)
    public MessageBeanT handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        log.error("数据完整性约束异常: {}", ex.getMessage(), ex);

        if (ex.getMessage().contains("rule_code")) {
            return MessageBeanT.fail(500, "数据插入失败：规则代码不能为空，请检查质检结果数据完整性");
        }

        return MessageBeanT.fail(500, "数据完整性约束异常: " + ex.getMessage());
    }

    @ExceptionHandler(FeignException.class)
    public MessageBeanT handleFeignException(FeignException ex) {
        log.error("Feign调用异常: {}", ex.getMessage());
        if (ex instanceof FeignException.NotFound) {
            return MessageBeanT.fail(HttpStatus.INTERNAL_SERVER_ERROR.value(), "服务调用失败：请求的服务未找到");
        }
        return MessageBeanT.fail(HttpStatus.INTERNAL_SERVER_ERROR.value(), "服务调用失败，请稍后重试");
    }
    // 兜底处理所有未捕获异常
    @ExceptionHandler(Exception.class)
    public MessageBeanT<String> handleUnknownException(Exception e) {
        log.error("系统异常: {}", e.getMessage(), e);
        return MessageBeanT.fail(500, "系统繁忙，请稍后重试");
    }
}