package com.it.aiassistant.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.it.aiassistant.dto.MergeRequest;
import com.it.aiassistant.dto.Result;
import com.it.aiassistant.entity.Document;
import com.it.aiassistant.entity.User;
import com.it.aiassistant.service.DocumentService;
import com.it.aiassistant.utils.AuthUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 文档相关接口
 */
@RestController
@RequestMapping("/api/document")
public class DocumentController {
    
    /**
     * 上传文档
     * @param file 文档文件
     * @return 上传结果
     */
    @Autowired
    private DocumentService documentService;

    @Autowired
    private AuthUtil authUtil;
    /**
     * 上传文件分片
     */
    @PostMapping("/upload")
    public Result uploadChunk(@RequestParam("file") MultipartFile file,
                              @RequestParam("fileId") String fileId,
                              @RequestParam("chunkIndex") Integer chunkIndex,
                              @RequestParam("totalChunks") Integer totalChunks,
                              @RequestParam("fileName") String fileName,
                              HttpServletRequest request) {
        String userId = authUtil.getCurrentUserId(request);
        return documentService.uploadChunk(file, fileId, chunkIndex, totalChunks, fileName,userId);
    }

    @GetMapping("/check-name")
    public Result checkFileName(@RequestParam String fileName,HttpServletRequest request) {
        String userId = authUtil.getCurrentUserId(request);
        QueryWrapper<Document> wrapper = new QueryWrapper<>();
        wrapper.eq("file_name", fileName).eq("user_id", userId);
        boolean exists = documentService.exists(wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("exists", exists);
        result.put("fileName", fileName);

        return Result.ok(result);
    }

    /**
     * 合并文件分片
     */
    @PostMapping("/merge")
    public Result mergeChunks(@RequestBody MergeRequest request,HttpServletRequest httpServletRequest) {
        String userId = authUtil.getCurrentUserId(httpServletRequest);
        return documentService.mergeChunks(request, userId);
    }



    /**
     * 获取文档列表
     */
    @GetMapping("/list")
    public Result getDocumentList(HttpServletRequest request) {
        String userId = authUtil.getCurrentUserId(request);
        // 添加userId过滤，只返回当前用户的文档
        List<Document> documents = documentService.list(new QueryWrapper<Document>()
                .eq("user_id", userId)); // 按当前用户ID过滤
        return Result.ok(documents);
    }

    /**
     * 删除文档
     */
    @DeleteMapping("/{id}")
    public Result deleteDocument(@PathVariable String id,HttpServletRequest request) {
        String userId = authUtil.getCurrentUserId(request);
        // 1. 验证文档所有权
        Document document = documentService.getById(id);
        if (document == null) {
            return Result.fail("文档不存在");
        }

        // 2. 检查文档是否属于当前用户
        if (!userId.equals(document.getUserId())) {
            return Result.fail("无权限删除该文档");
        }

        // 3. 执行删除操作
        boolean success = documentService.deleteDocument(id);
        return success ? Result.ok() : Result.fail("删除文档失败");
    }
}