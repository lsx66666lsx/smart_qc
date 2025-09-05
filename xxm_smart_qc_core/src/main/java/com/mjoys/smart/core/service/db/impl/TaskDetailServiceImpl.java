package com.mjoys.smart.core.service.db.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.service.db.TaskDetailService;
import com.mjoys.smart.core.mapper.TaskDetailMapper;
import org.springframework.stereotype.Service;


@Service
public class TaskDetailServiceImpl extends ServiceImpl<TaskDetailMapper, TaskDetailEntity>
    implements TaskDetailService {

}




