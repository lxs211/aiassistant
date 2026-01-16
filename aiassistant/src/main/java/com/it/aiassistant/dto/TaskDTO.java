package com.it.aiassistant.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 任务数据传输对象
 */
@Data
public class TaskDTO {

    private Long id;

    @NotBlank(message = "任务标题不能为空")
    private String title;


    private String description;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;


    private Integer status;

    private Integer priority;


    private String category;


    private LocalDateTime createTime;


    private LocalDateTime updateTime;
}