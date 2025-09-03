package com.mjoys.smart.common.enums;

public enum CodeEnum {
    ACCESS_DENIED(10001, "拒绝访问"),//拒绝访问
    INVALID_TOKEN(10002, "无效的令牌"),//无效的令牌
    INVALID_REQUEST(10003, "无效的请求"),//无效的请求
    INVALID_CLIENT(10004, "无效的客户"),//无效的客户
    INVALID_GRANT(10005, "无效的授权"),//无效的授权
    INVALID_SCOPE(10006, "无效的域"),//无效的域
    UNAUTHORIZED_CLIENT(10007, "未经授权的客户"),//未经授权的客户
    UNSUPPORTED_GRANT_TYPE(10008, "不支持的授权类型"),//不支持的授权类型
    UNSUPPORTED_RESPONSE_TYPE(10009, "不支持的返回类型"),//不支持的返回类型
    REDIRECT_URI_MISMATCH(10010, "返回URI不匹配"),//返回URI不匹配
    INSUFFICIENT_SCOPE(10011, "不足的域"),//不足的域
    SUCCESS(20000, "成功"),//成功
    PART_SUCCESS(20001, "部分成功"),//部分成功
    NODATA(20003, "无数据"),//无数据
    METHOD_ARGUMENT_NOT_VALID(20004, "参数校验失败"),//参数校验失败
    METHOD_NOT_SUPPORTED(20005, "不存在的方法"),//不存在的方法
    HTTP_MEDIA_TYPE_NOT_SUPPORTED(20006, "不支持的Content-Type"),//不支持的Content-Type
    DELETE_NOT_SUPPORTED(20007, "无法删除"),//无法删除
    UPDATE_NOT_SUPPORTED(20008, "无法更新"),//无法更新
    WAIT_FOR_UPLOADING(20010, "上传中,稍后请在消息中心查看上传结果！"),//无法更新
    DUPLICATE_RECORD(20020, "存在重复的记录"),//存在重复的记录
    DUBBO_CALL_EXCEPTION(20030, "存在重复的记录"),//存在重复的记录
    DUPLICATE_NAME(20040, "名字存在重复的记录"),//名字存在重复的记录
    TIME_OUT(21000, "查询超时"),//查询超时
    REMOTE_SERVICE_OUT(21001, "远程服务异常"),//远程服务异常
    UNAUTHORIZED(40001, "未授权"),
    JSON_EXCEPTION(50001, "富信息异常"),//富信息异常
    EXCEPTION(50000, "系统异常"),//系统异常
    UNSUPPORTED_FILE_FORMAT(60001, "不支持的文件格式"),//不支持的文件格式
    FILE_UPLOAD_FAILED(60002, "文件上传失败"),//文件上传失败
    FILE_DOWNLOAD_FAILED(60003, "文件下载失败"),//文件下载失败
    FILE_NOT_EXIST(60004, "文件不存在"),//文件不存在
    NO_FILE_UPLOAD(60005, "上传时无文件"),//上传时无文件
    MAX_UPLOAD_SIZE_EXCEEDED(60006, "超过文件大小限制"),
    CHECK_FAILURE(60007, "校验失败"),//校验失败
    ORG_CHECK_FAILURE(60008, "机构号校验失败"),//机构号校验失败
    FILE_DELETE_FAILED(60009, "文件删除失败");//文件删除失败

    public int code;
    public String desc;

    CodeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    //使用code查找枚举的方法
    public static CodeEnum getByCode(int codeVal) {
        for (CodeEnum codeEnum : CodeEnum.values()) {
            if (codeEnum.code == codeVal) {
                return codeEnum;
            }
        }
        return null;
    }
}