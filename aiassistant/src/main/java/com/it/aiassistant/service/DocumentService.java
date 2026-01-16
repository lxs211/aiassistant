package com.it.aiassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.it.aiassistant.dto.MergeRequest;
import com.it.aiassistant.dto.Result;
import com.it.aiassistant.entity.Document;
import com.it.aiassistant.entity.User;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentService extends IService<Document> {

    /**
     * 上传文件分片
     */
    Result uploadChunk(MultipartFile file, String fileId, Integer chunkIndex, Integer totalChunks, String fileName,String userId);

    /**
     * 合并文件分片
     */
    Result mergeChunks(MergeRequest request,String userId);

    /**
     * 检查分片上传状态
     */
    Result checkChunkStatus(String fileId, Integer totalChunks);

    boolean deleteDocument(String id);
}
