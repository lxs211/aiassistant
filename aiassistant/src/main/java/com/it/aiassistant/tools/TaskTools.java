package com.it.aiassistant.tools;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;

import com.it.aiassistant.dto.TaskDTO;
import com.it.aiassistant.dto.TaskResponse;
import com.it.aiassistant.service.TaskService;

import com.it.aiassistant.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class TaskTools {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;
    @Tool(name = "创建任务")
    public String createTask(String currentUsername, TaskDTO taskDTO) {
        log.info("创建任务：{},{}", currentUsername,taskDTO);
        String currentUserId = userService.findByUsername(currentUsername).getId();
        // 1. 校验核心参数（对应TaskDTO的注解校验要求）
        if (ObjectUtils.isEmpty(currentUserId)) {
            throw new RuntimeException("用户ID不能为空，无法创建任务");
        }
        if (taskDTO == null) {
            throw new RuntimeException("任务信息不能为空");
        }
        if (ObjectUtils.isEmpty(taskDTO.getTitle())) {
            throw new RuntimeException("任务标题不能为空");
        }
        if (taskDTO.getStartTime() == null) {
            throw new RuntimeException("开始时间不能为空");
        }
        if (taskDTO.getEndTime() == null) {
            throw new RuntimeException("结束时间不能为空");
        }
        if (taskDTO.getEndTime().isBefore(taskDTO.getStartTime())) {
            throw new RuntimeException("结束时间不能早于开始时间");
        }
        taskService.createTask(currentUserId, taskDTO);
        return "任务创建成功";
    }

    @Tool(name = "查看近一周任务")
    public List<TaskResponse> queryTask(String currentUsername, LocalDateTime currentTime) {
        // 1. 打印日志（保留你原有的日志记录逻辑）
        log.info("查看近一周任务：{},{}", currentUsername, currentTime);
        String currentUserId = userService.findByUsername(currentUsername).getId();
        try {
            List<TaskResponse> weeklyTaskData = taskService.getWeeklyTaskData(currentUserId, currentTime);
            if(weeklyTaskData == null){
                return null;
            }
            weeklyTaskData = weeklyTaskData.stream()
                    .peek(task -> {
                        if (task.getCategory() != null) {
                            task.setCategory(convertCategoryToChinese(task.getCategory()));
                        }
                    })
                    .collect(Collectors.toList());

            return weeklyTaskData;
        } catch (Exception e) {
            // 4. 异常捕获与处理：记录错误日志，返回友好提示
            log.error("查询{}近一周任务失败，当前时间：{}，异常信息：", currentUsername, currentTime, e);
            return null;
        }
    }

    private String convertCategoryToChinese(String englishCategory) {
        switch (englishCategory.toLowerCase()) {
            case "work":
                return "工作";
            case "personal":
                return "个人";
            case "family":
                return "家庭";
            case "important":
                return "重要";
            default:
                return englishCategory; // 如果没有匹配项则返回原值
        }
    }

}
