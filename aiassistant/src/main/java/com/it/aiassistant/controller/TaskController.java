package com.it.aiassistant.controller;

import com.it.aiassistant.dto.Result;
import com.it.aiassistant.dto.TaskDTO;
import com.it.aiassistant.dto.TaskQueryDTO;
import com.it.aiassistant.service.TaskService;
import com.it.aiassistant.utils.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 任务管理Controller
 */
@RestController
@RequestMapping("/api/task")
public class TaskController {

    @Autowired
    private  TaskService taskService;

    @Autowired
    private AuthUtil authUtil;

    /**
     * 获取任务列表
     * @param queryDTO 查询条件
     * @return 任务列表
     */
    @GetMapping("/list")
    public Result getTaskList(TaskQueryDTO queryDTO, HttpServletRequest  request) {
        String userId = authUtil.getCurrentUserId(request);
        return taskService.getTaskList(userId, queryDTO);
    }

    /**
     * 获取单个任务详情
     * @param id 任务ID
     * @return 任务详情
     */
    @GetMapping("/{id}")
    public Result getTaskById(@PathVariable Long id,HttpServletRequest  request) {
        String userId = authUtil.getCurrentUserId(request);
        return taskService.getTaskById(userId, id);
    }

    /**
     * 创建任务
     * @param taskDTO 任务数据
     * @return 创建结果
     */
    @PostMapping
    public Result createTask(@Validated @RequestBody TaskDTO taskDTO, HttpServletRequest  request) {
        String userId = authUtil.getCurrentUserId(request);
        return taskService.createTask(userId, taskDTO);
    }

    /**
     * 更新任务
     * @param id 任务ID
     * @param taskDTO 任务数据
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public Result updateTask(@PathVariable Long id, @Validated @RequestBody TaskDTO taskDTO,HttpServletRequest  request) {
        String userId = authUtil.getCurrentUserId(request);
        return taskService.updateTask(userId, id, taskDTO);
    }

    /**
     * 删除任务
     * @param id 任务ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result deleteTask(@PathVariable Long id, HttpServletRequest  request) {
        String userId = authUtil.getCurrentUserId(request);
        return taskService.deleteTask(userId, id);
    }
}