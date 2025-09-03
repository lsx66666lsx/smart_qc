package com.mjoys.smart.common.exception;

public class BusinessException extends RuntimeException {
    private int code;

    public BusinessException(String message) {
        super(message);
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