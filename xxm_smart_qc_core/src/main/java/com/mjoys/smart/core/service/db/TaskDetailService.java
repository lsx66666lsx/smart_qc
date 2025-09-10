package com.mjoys.smart.core.service.db;

import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mjoys.smart.core.vo.TaskDetailVO;

import java.util.List;


public interface TaskDetailService extends IService<TaskDetailEntity> {

    List<TaskDetailVO> getTaskDetailList(TaskDetailDTO taskDetailDTO);

    String getRecordFile(Long id);

    String  getRecordFileByResId(Integer resId);

    String getRecordFileByResIdFromLog(Integer resId);
}
