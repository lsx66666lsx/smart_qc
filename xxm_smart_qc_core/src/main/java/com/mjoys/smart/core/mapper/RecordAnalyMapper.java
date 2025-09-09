package com.mjoys.smart.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mjoys.smart.core.entity.RecordAnalyEntity;
import org.apache.ibatis.annotations.Select;

public interface RecordAnalyMapper extends BaseMapper<RecordAnalyEntity> {

    @Select("select id, task_id, task_detail_id, content, file_path, create_time from t_qc_record_analy where task_detail_id = #{id}")
    RecordAnalyEntity getRecordAnalyByTaskDetailId(Long id);
}
