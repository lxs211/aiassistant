package com.it.aiassistant.dto;

import lombok.Data;

@Data
public class MergeRequest {
    private String fileId;
    private String fileName;
    private Integer totalChunks;
}