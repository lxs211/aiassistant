package com.it.aiassistant.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 任务查询DTO
 */
@Data

public class TaskQueryDTO {

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer status;

    private String category;

    private Integer priority;
}