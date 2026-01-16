package com.it.aiassistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 文档表
 * </p>
 *
 * @author aiassistant
 * @since 2025-12-31
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("documents")
public class Document {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String userId;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    @TableField("vector_chunk_ids")
    private String vectorChunkIds;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

}