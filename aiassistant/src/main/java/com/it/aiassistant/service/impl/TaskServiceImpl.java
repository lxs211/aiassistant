package com.it.aiassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.it.aiassistant.dto.Result;
import com.it.aiassistant.dto.TaskDTO;
import com.it.aiassistant.dto.TaskQueryDTO;
import com.it.aiassistant.dto.TaskResponse;
import com.it.aiassistant.entity.Task;

import com.it.aiassistant.mapper.TaskMapper;
import com.it.aiassistant.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    @Override
    public Result getTaskList(String userId, TaskQueryDTO queryDTO) {
//        log.info("getTaskList userId: {}, queryDTO: {}", userId, queryDTO);
        QueryWrapper queryWrapper = Wrappers.query();
        queryWrapper.eq("user_id", userId);
        if(queryDTO.getStartTime()!=null){
            queryWrapper.ge("start_time", queryDTO.getStartTime());
        }
        if(queryDTO.getEndTime()!=null){
            queryWrapper.le("end_time", queryDTO.getEndTime());
        }
        if(queryDTO.getStatus()!=null){
            queryWrapper.eq("status", queryDTO.getStatus());
        }
        if(queryDTO.getPriority()!=null){
            queryWrapper.eq("priority", queryDTO.getPriority());
        }
        if(queryDTO.getCategory()!=null){
            queryWrapper.eq("category", queryDTO.getCategory());
        }
        queryWrapper.orderByAsc("start_time");
        List<Task> list = list(queryWrapper);
        return Result.ok(list);
    }

    @Override
    public Result getTaskById(String userId, Long id) {
        if(id==null||userId== null){
            return Result.fail("参数错误");
        }
        QueryWrapper queryWrapper = Wrappers.query();
        queryWrapper.eq("id", id);
        queryWrapper.eq("user_id", userId);
        Task task = getById(queryWrapper);
        return Result.ok(task);
    }

    @Override
    public Result createTask(String userId, TaskDTO taskDTO) {
        if(taskDTO==null||userId== null){
            return Result.fail("参数错误");
        }
        Task task = Task.builder()
                .userId(userId)
                .title(taskDTO.getTitle())
                .description(taskDTO.getDescription())
                .startTime(taskDTO.getStartTime())
                .endTime(taskDTO.getEndTime())
                .status(taskDTO.getStatus())
                .priority(taskDTO.getPriority())
                .category(taskDTO.getCategory())
                .build();
        boolean success = save(task);
        return success ? Result.ok() : Result.fail("创建任务失败");
    }

    @Override
    public Result updateTask(String userId, Long id, TaskDTO taskDTO) {
        if (taskDTO==null||userId== null||id==null){
            return Result.fail("参数错误");
        }
        Task task = Task.builder()
                .id(id)
                .userId(userId)
                .title(taskDTO.getTitle())
                .description(taskDTO.getDescription())
                .startTime(taskDTO.getStartTime())
                .endTime(taskDTO.getEndTime())
                .status(taskDTO.getStatus())
                .priority(taskDTO.getPriority())
                .category(taskDTO.getCategory())
                .build();
                boolean success = updateById(task);
                return success ? Result.ok() : Result.fail("更新任务失败");
    }

    @Override
    public Result deleteTask(String userId, Long id) {
        if (id==null||userId== null){
            return Result.fail("参数错误");
        }
        QueryWrapper queryWrapper = Wrappers.query();
        queryWrapper.eq("id", id);
        queryWrapper.eq("user_id", userId);
        boolean success = remove(queryWrapper);
        return success ? Result.ok() : Result.fail("删除任务失败");
    }

    @Override
    public List<TaskResponse> getWeeklyTaskData(String currentUserId, LocalDateTime currentTime) {
        QueryWrapper queryWrapper = Wrappers.query();
        queryWrapper.eq("user_id", currentUserId);
        queryWrapper.ge("start_time", currentTime.with(DayOfWeek.MONDAY).with(LocalTime.MIN));
        queryWrapper.le("end_time", currentTime.with(DayOfWeek.SUNDAY).with(LocalTime.MAX));
        List<Task> list = list(queryWrapper);
        if(list==null){
            return null;
        }
        return list.stream().map(task -> TaskResponse.builder()
                .title(task.getTitle())
                .description(task.getDescription())
                .startTime(task.getStartTime())
                .endTime(task.getEndTime())
                .status(task.getStatus())
                .priority(task.getPriority())
                .category(task.getCategory())
                .build()).collect(Collectors.toList());
    }

    @Override
    public List<Task> getAllTask() {
        return list();
    }
}
