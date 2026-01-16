package com.it.aiassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.it.aiassistant.dto.Result;
import com.it.aiassistant.dto.TaskDTO;
import com.it.aiassistant.dto.TaskQueryDTO;
import com.it.aiassistant.dto.TaskResponse;
import com.it.aiassistant.entity.Task;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务服务接口
 */
public interface TaskService extends IService<Task> {
    /**
     * 获取任务列表（使用userId）
     * @param userId 当前用户ID
     * @param queryDTO 查询条件
     * @return 任务列表
     */
    Result getTaskList(String userId, TaskQueryDTO queryDTO);

    /**
     * 获取单个任务详情（使用username）
     * @param userId 当前用户ID
     * @param id 任务ID
     * @return 任务详情
     */
    Result getTaskById(String userId, Long id);

    /**
     * 创建任务（使用username）
     *  @param userId 当前用户ID
     * @param taskDTO 任务数据
     * @return 创建结果
     */
    Result createTask(String userId, TaskDTO taskDTO);

    /**
     * 更新任务（使用username）
     *  @param userId 当前用户ID
     * @param id 任务ID
     * @param taskDTO 任务数据
     * @return 更新结果
     */
    Result updateTask(String userId, Long id, TaskDTO taskDTO);

    /**
     * 删除任务（使用username）
     * @param userId 当前用户ID
     * @param id 任务ID
     * @return 删除结果
     */
    Result deleteTask(String userId, Long id);


    List<TaskResponse> getWeeklyTaskData(String currentUserId, LocalDateTime currentTime);

    List<Task> getAllTask();
}