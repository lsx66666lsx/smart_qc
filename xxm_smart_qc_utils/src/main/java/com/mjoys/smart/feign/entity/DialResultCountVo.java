package com.mjoys.smart.feign.entity;

import lombok.Data;

@Data
public class DialResultCountVo {
    private Integer count;

    // getter and setter
    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
