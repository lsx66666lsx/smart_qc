package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.core.entity.RecordAnalyEntity;
import com.mjoys.smart.core.entity.TaskDetailEntity;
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
    public List<RecordAnalyEntity> generateRecordAnalyList(List<TaskDetailEntity> taskDetailEntityList,List<String> sourceFilePathList) {
        List<RecordAnalyEntity> recordAnalyEntityList = new ArrayList<>();
        for (int i = 0; i < taskDetailEntityList.size(); i++){
            TaskDetailEntity taskDetailEntity = taskDetailEntityList.get(i);
            String filePath = sourceFilePathList.get(i);
            RecordAnalyEntity recordAnalyEntity = new RecordAnalyEntity();
            recordAnalyEntity.setTaskId(taskDetailEntity.getTaskId())
                    .setTaskDetailId(taskDetailEntity.getId())
                    .setFilePath(filePath);
            recordAnalyEntityList.add(recordAnalyEntity);
        }
        return recordAnalyService.saveBatch(recordAnalyEntityList) ? recordAnalyEntityList : null;
    }
}




