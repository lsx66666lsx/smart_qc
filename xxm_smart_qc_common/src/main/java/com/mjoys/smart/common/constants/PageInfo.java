package com.mjoys.smart.common.constants;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class PageInfo{
    //页码
    private Integer page;
    //每页数量
    private Integer pageSize;

    private String orderBy= "";

    public Integer getPage() {
        if (page == null || page == 0) {
            return 1;
        }
        return page;
    }

    public Integer getPageSize() {
        if (pageSize == null || pageSize < 1 || pageSize > Integer.MAX_VALUE) {
            return 10;
        }
        return pageSize;
    }
}