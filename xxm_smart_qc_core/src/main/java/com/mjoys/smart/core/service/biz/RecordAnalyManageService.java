package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mjoys.smart.core.entity.RecordAnalyEntity;
import com.mjoys.smart.core.mapper.RecordAnalyMapper;
import com.mjoys.smart.core.service.db.RecordAnalyService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
* @author EDY
* @description 针对表【t_qc_record_analy(录音分析表)】的数据库操作Service实现
* @createDate 2025-09-12 16:52:59
*/
@Service
public class RecordAnalyManageService {

    @Resource
    private RecordAnalyService recordAnalyService;

    public List<RecordAnalyEntity> getRecordByDetailId(List<Long> taskDetailList) {
        List<RecordAnalyEntity> recordAnalyList =recordAnalyService.getRecordByDetailId(taskDetailList);
        if (recordAnalyList == null|| recordAnalyList.size() == 0){
            return new ArrayList<>();
        }
        return recordAnalyList;
    }

    public String getRecordAnalyByDetailId(Long id) {
        List<RecordAnalyEntity> recordByDetailId = recordAnalyService.getRecordByDetailId(List.of(id));
        if (recordByDetailId.isEmpty()){
            return "";
        }
        RecordAnalyEntity recordAnalyEntity = recordByDetailId.get(0);
        return recordAnalyEntity.getContent();
    }
}




