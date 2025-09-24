package com.mjoys.smart.core.service.db;

import com.mjoys.smart.core.entity.RecordAnalyEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author EDY
* @description 针对表【t_qc_record_analy(录音分析表)】的数据库操作Service
* @createDate 2025-09-12 16:52:59
*/
public interface RecordAnalyService extends IService<RecordAnalyEntity> {

    List<RecordAnalyEntity> getRecordByDetailId(List<Long> taskDetailList);

    String getRecordFile(Long id);

    String getRecordFileByTaskId(Integer id);

    RecordAnalyEntity getRecordAnaly(RecordAnalyEntity recordAnaly);
}
