package com.mjoys.smart.core.service.db.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mjoys.smart.core.entity.RecordAnalyEntity;
import com.mjoys.smart.core.mapper.RecordAnalyMapper;
import com.mjoys.smart.core.service.db.RecordAnalyService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Resource
    private RecordAnalyMapper recordAnalyMapper;
    @Override
    public List<RecordAnalyEntity> getRecordByDetailId(List<Long> taskDetailList) {
        QueryWrapper<RecordAnalyEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("task_detail_id", taskDetailList);
        List<RecordAnalyEntity> list = list(queryWrapper);
        return list;
    }

    @Override
    public String getRecordFile(Long id) {
        RecordAnalyEntity recordAnalyEntity = recordAnalyMapper.selectOne(new LambdaQueryWrapper<RecordAnalyEntity>().eq(RecordAnalyEntity::getTaskDetailId, id));
        if(recordAnalyEntity == null){
            return null;
        }
        return recordAnalyEntity.getFilePath();
    }

    @Override
    public String getRecordFileByTaskId(Integer id) {
        RecordAnalyEntity recordAnalyEntity = recordAnalyMapper.selectOne(new LambdaQueryWrapper<RecordAnalyEntity>().eq(RecordAnalyEntity::getTaskId, id));
        if(recordAnalyEntity == null){
            return null;
        }
        return recordAnalyEntity.getFilePath();
    }

    @Override
    public RecordAnalyEntity getRecordAnaly(RecordAnalyEntity recordAnaly) {
        RecordAnalyEntity recordAnaly1 = recordAnalyMapper.getRecordAnaly(recordAnaly);
        return recordAnaly1;
    }


}




