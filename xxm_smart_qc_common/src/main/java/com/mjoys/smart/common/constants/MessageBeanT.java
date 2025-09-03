package com.mjoys.smart.common.constants;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mjoys.smart.common.enums.CodeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageBeanT<T>{
    private Integer code;
    private String message;
    private T data;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long count;
    //扩展字段
    private Object extent;

    public MessageBeanT(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    // 含 code、message、data 的构造器
    public MessageBeanT(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public MessageBeanT(Integer code, String message, T data,Long count) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.count = count;
    }
    public MessageBeanT(Integer code, String message, T data,Object extent) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.extent = extent;
    }


    public static <T> MessageBeanT<T> success() {
        return new MessageBeanT(CodeEnum.SUCCESS.getCode(), CodeEnum.SUCCESS.getDesc(), null);
    }
    public static <T> MessageBeanT<T> success(T data) {
        return new MessageBeanT(CodeEnum.SUCCESS.getCode(), CodeEnum.SUCCESS.getDesc(), data);
    }

    public static <T> MessageBeanT<T> successWithCount(T data, Long count) {
        return new MessageBeanT<>(CodeEnum.SUCCESS.getCode(),
                CodeEnum.SUCCESS.getDesc(), data, count);
    }


    public static <T> MessageBeanT<T> fail() {
        return new MessageBeanT(CodeEnum.EXCEPTION.getCode(), CodeEnum.EXCEPTION.getDesc(), null);
    }
    public static <T> MessageBeanT<T> fail(T data) {
        return new MessageBeanT(CodeEnum.EXCEPTION.getCode(), CodeEnum.EXCEPTION.getDesc(), data);
    }
    public static <T> MessageBeanT<T> fail(String message) {
        return new MessageBeanT(CodeEnum.EXCEPTION.getCode(), message, null);
    }


    public static <T> MessageBeanT<T> noData() {
        return new MessageBeanT(CodeEnum.NODATA.getCode(),CodeEnum.NODATA.getDesc(),null, null);
    }

    public static <T> MessageBeanT<T> fail(Integer code, String message) {
        return new MessageBeanT(code, message, null, null);
    }
    public static <T> MessageBeanT<T> fail(int code, String message, T data) {
        return new MessageBeanT(code,message,data, null);
    }
}
