package com.mjoys.smart.core.service.db.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mjoys.smart.core.entity.RecordAnalyEntity;
import com.mjoys.smart.core.mapper.RecordAnalyMapper;
import com.mjoys.smart.core.service.db.RecordAnalyService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author EDY
* @description 针对表【t_qc_record_analy(录音分析表)】的数据库操作Service实现
* @createDate 2025-09-12 16:52:59
*/
@Service
public class RecordAnalyServiceImpl extends ServiceImpl<RecordAnalyMapper, RecordAnalyEntity>
    implements RecordAnalyService{

    @Override
    public List<RecordAnalyEntity> getRecordByDetailId(List<Long> taskDetailList) {
        QueryWrapper<RecordAnalyEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("task_detail_id", taskDetailList);
        List<RecordAnalyEntity> list = list(queryWrapper);
        return list;
    }
}




