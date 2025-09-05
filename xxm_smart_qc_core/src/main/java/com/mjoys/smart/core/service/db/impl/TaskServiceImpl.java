package com.mjoys.smart.core.service.db.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.db.TaskService;
import com.mjoys.smart.core.mapper.TaskMapper;
import org.springframework.stereotype.Service;


@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, TaskEntity>
    implements TaskService {

}




