package com.mjoys.smart.core.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CrmCallLogMapper {
    @Select("select call_record_path from t_crm_call_log where id = #{resId}")
    String selectCallRecordPathById(Integer resId);
}
