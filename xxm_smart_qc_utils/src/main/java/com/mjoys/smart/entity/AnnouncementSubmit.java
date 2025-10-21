package com.mjoys.smart.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class AnnouncementSubmit {
    private String content;
    @JSONField(name = "time_create")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time_create;
    private String title;
    /**
     * 	1 告警 2 升级 3 内部
     */
    private int type;
    /**
     * 	用户角色id
     */
    @JSONField(name = "user_role_ids")
    private String user_role_ids;

}