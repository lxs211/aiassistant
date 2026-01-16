package com.it.aiassistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.Date;


@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("upload_chunks")
public class UploadChunk {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String userId;
    private String fileId;
    private Integer chunkIndex;
    private Integer totalChunks;
    private String chunkPath;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}