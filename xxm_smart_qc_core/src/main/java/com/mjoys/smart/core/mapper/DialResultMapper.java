package com.mjoys.smart.core.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DialResultMapper {
    @Select("select call_record_path from t_dial_result where id = #{resId}")
    String selectCallRecordPathById(Integer resId);
}
