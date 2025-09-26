package com.mjoys.smart.common.exception;

import com.mjoys.smart.common.enums.CodeEnum;

public class BusinessException extends RuntimeException {
    private int code;

    public BusinessException(String message) {
        super(message);
        this.code = CodeEnum.EXCEPTION.getCode();
    }
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
    // getter
    public int getCode() {
        return code;
    }
}