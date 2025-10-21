package com.mjoys.smart.entity;

import lombok.Data;

@Data
public class ManageResponseVO<T> {
    private int code;
    private int count;
    private T data;
    private Object extent;
    private String message;
    private Object operateObject;
}