package com.it.aiassistant.service.impl;


import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.it.aiassistant.dto.MergeRequest;
import com.it.aiassistant.dto.Result;
import com.it.aiassistant.entity.Document;
import com.it.aiassistant.entity.UploadChunk;
import com.it.aiassistant.entity.User;
import com.it.aiassistant.mapper.DocumentMapper;
import com.it.aiassistant.mapper.UploadChunkMapper;
import com.it.aiassistant.service.DocumentService;
import com.it.aiassistant.utils.AuthUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;


import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> implements DocumentService {


    @Value("${file.upload.path}")
    private String uploadPath;

    // 允许的文件类型
    private static final Set<String> ALLOWED_FILE_TYPES = Set.of("pdf", "doc", "docx", "txt", "md");

    @Resource
    private UploadChunkMapper uploadChunkMapper;

    @Resource
    private VectorStore vectorStore;



    @Override
    public Result uploadChunk(MultipartFile file, String fileId, Integer chunkIndex, Integer totalChunks, String fileName, String userId) {
        if (file == null || file.isEmpty() || file.getSize() == 0) {
            log.error("分片上传失败：空文件，fileId={}, chunkIndex={}", fileId, chunkIndex);
            return Result.fail("分片文件为空，上传失败");
        }
        // 1. 优化：文件类型验证健壮性
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex == -1 || lastDotIndex == fileName.length() - 1) {
            return Result.fail("文件格式错误，缺少有效扩展名");
        }

        String fileType = fileName.substring(lastDotIndex + 1);
        if (!ALLOWED_FILE_TYPES.contains(fileType.toLowerCase())) {
            return Result.fail("文件格式错误，仅支持pdf、doc、docx、txt、md格式");
        }

        // 2. 原有逻辑：存储临时的文件
        Path tempDirPath = Paths.get(uploadPath, "temp", fileId);
        File tempFile = tempDirPath.toFile();
        if (!tempFile.exists()) {
            tempFile.mkdirs();
        }

        // 3. 原有逻辑：命名分片名称
        String chunkFileName = fileId + "_" + chunkIndex;
        Path chunkFilePath = Paths.get(tempFile.toString(),  chunkFileName);
        File chunkFile = chunkFilePath.toFile();

        try {
            // 4. 原有逻辑：保存分片文件
            file.transferTo(chunkFile);

            // 5. 原有逻辑：记录分片信息
            UploadChunk uploadChunk = new UploadChunk();
            uploadChunk.setFileId(fileId);
            uploadChunk.setUserId(userId);
            uploadChunk.setChunkIndex(chunkIndex);
            uploadChunk.setTotalChunks(totalChunks);
            uploadChunk.setChunkPath(chunkFilePath.toString());
            uploadChunk.setStatus(1);

            QueryWrapper<UploadChunk> uploadChunkQueryWrapper = new QueryWrapper<>();
            uploadChunkQueryWrapper.eq("file_id", fileId).eq("chunk_index", chunkIndex);
            UploadChunk existingChunk = uploadChunkMapper.selectOne(uploadChunkQueryWrapper);

            if (existingChunk != null) {
                uploadChunkMapper.update(uploadChunk, uploadChunkQueryWrapper);
                log.info("更新分片成功：fileId={}, chunkIndex={}", fileId, chunkIndex);
            } else {
                uploadChunkMapper.insert(uploadChunk);
                log.info("插入分片成功：fileId={}, chunkIndex={}", fileId, chunkIndex);
            }

            return Result.ok();

        } catch (IOException e) {
            // 6. 优化：清理失败的临时文件
            if (chunkFile.exists()) {
                boolean deleted = chunkFile.delete();
                log.info("清理失败分片文件：fileId={}, chunkIndex={}, result={}", fileId, chunkIndex, deleted);
            }

            // 7. 优化：详细日志记录
            log.error("分片上传失败：fileId={}, chunkIndex={}", fileId, chunkIndex, e);
            return Result.fail("分片上传失败：" + e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result mergeChunks(MergeRequest request, String userId) {
        String fileId = request.getFileId();
        String fileName = request.getFileName();
        Integer totalChunks = request.getTotalChunks();
        File finalFile = null;
        try {
            // 1. 验证所有分片是否上传完成
            QueryWrapper<UploadChunk> wrapper = new QueryWrapper<>();
            wrapper.eq("file_id", fileId);
            wrapper.eq("status", 1);
            wrapper.eq("user_id", userId);
            int uploadedChunks = Math.toIntExact(uploadChunkMapper.selectCount(wrapper));

            if (uploadedChunks != totalChunks) {
                return Result.fail("部分分片未上传完成");
            }

            // 2. 合并分片为完整文件
            String fileType = getFileType(fileName);
            String finalFileName = fileId + "." + fileType;
            Path finalPath = Paths.get(uploadPath, finalFileName);
            finalFile = finalPath.toFile();
            try (FileOutputStream fos = new FileOutputStream(finalFile);
                 BufferedOutputStream bos = new BufferedOutputStream(fos)) {

                // 按顺序合并所有分片
                for (int i = 0; i < totalChunks; i++) {
                    String chunkFileName = fileId + "_" + i;
                    Path chunkDirPath = Paths.get(uploadPath, "temp", fileId);
                    String chunkPath = Paths.get(chunkDirPath.toString(), chunkFileName).toString();
                    File chunkFile = new File(chunkPath);

                    if (chunkFile.exists()) {
                        try (FileInputStream fis = new FileInputStream(chunkFile);
                             BufferedInputStream bis = new BufferedInputStream(fis)) {

                            byte[] buffer = new byte[1024 * 1024]; // 1MB buffer
                            int len;
                            while ((len = bis.read(buffer)) != -1) {
                                bos.write(buffer, 0, len);
                            }
                        }
                    }
                }
            }

            // 3. 保存文件信息到数据库
            Document document = new Document();
            document.setFileName(fileName);
            document.setUserId(userId);
            document.setFilePath(finalPath.toString());
            document.setFileSize(finalFile.length());
            document.setFileType(fileType);
            document.setStatus(1); // 启用状态

            //将文档embeding存储到向量数据库中去,写入向量数据库（事务内操作，失败则回滚数据库+删除文件）
            Boolean success = embeddingToVectorStore(document,userId);
            if(!success){
                throw new RuntimeException("向量数据库写入失败"); // 抛出异常触发回滚
            }
            this.save(document);

            //  清理临时文件和分片状态记录
            cleanTempFiles(fileId);

            return Result.ok(document);
        } catch (Exception e) {
            // 异常兜底：强制回滚事务 + 删除已生成的最终文件
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            log.error("合并分片失败，触发回滚：fileId={}", fileId, e);

            // 删除已生成的最终文件（避免磁盘残留）
            if (finalFile != null && finalFile.exists()) {
                try {
                    Files.deleteIfExists(finalFile.toPath());
                } catch (IOException ex) {
                    log.error("回滚时删除最终文件失败：fileId={}, path={}", fileId, finalFile.getPath(), ex);
                    // alarmService.record("文件合并回滚失败", "删除最终文件失败：" + finalFile.getPath()); // 可选告警
                }
            }

            // 区分异常类型，返回精准提示
            String errorMsg = getErrorMsg(e);
            return Result.fail(errorMsg);
        }
    }

    /**
     * 区分异常类型，返回精准错误信息
     */
    private String getErrorMsg(Exception e) {
        if (e instanceof IOException) {
            if (e.getMessage().contains("No space left")) {
                return "磁盘空间不足，合并失败";
            } else if (e.getMessage().contains("分片文件不存在")) {
                return e.getMessage();
            } else {
                return "文件IO异常，合并失败";
            }
        } else if (e instanceof IllegalArgumentException) {
            return e.getMessage();
        } else {
            return "合并分片失败：" + e.getMessage();
        }
    }

    //
    public Boolean embeddingToVectorStore(Document document,String userId) {
        try {
            // 1. 严格参数验证
            if (document == null || document.getFilePath() == null || document.getFilePath().trim().isEmpty()) {
                log.error("文档参数无效：文件路径为空");
                return false;
            }

            // Tika解析文档（提取原始文本）
            FileSystemResource resource = new FileSystemResource(document.getFilePath());
            // 创建 TikaDocumentReader
            TikaDocumentReader tikaReader = new TikaDocumentReader(resource);
            List<org.springframework.ai.document.Document> rawDocuments = tikaReader.read();
            if (rawDocuments.isEmpty()) {
                log.error("文档解析后无内容，文件路径：{}", document.getFilePath());
                return false;
            }
            log.info("文档解析完成，原始文本块数量：{}", rawDocuments.size());

            // 智能语义分块（核心优化）spring-ai-alibaba-starter-dashscope里的版本冲突，我暂时用不了
//            RecursiveCharacterTextSplitter splitter = new RecursiveCharacterTextSplitter(1024, new String[]{"\n\n", "\n", "。", "！", "？", "，", "、", " ", ""});
            // 对原始文本进行智能分块
//            List<org.springframework.ai.document.Document> textChunks = splitter.apply(rawDocuments);
            TokenTextSplitter tokenSplitter = new TokenTextSplitter();
            List<org.springframework.ai.document.Document> textChunks = tokenSplitter.apply(rawDocuments);
            log.info("文档智能分块完成，最终文本块数量：{}", textChunks.size());


            // 提取所有Chunk ID
            List<String> chunkIdList = textChunks.stream()
                    .map(org.springframework.ai.document.Document::getId)
                    .filter(StringUtils::hasText)
                    .collect(Collectors.toList());
            // 将Chunk ID列表存入Document实体

            document.setVectorChunkIds(StrUtil.toString(chunkIdList));

            // 补充元数据（可选，提升检索效率）
            textChunks.forEach(chunk -> {
                chunk.getMetadata().put("filePath", document.getFilePath());       // 源文件路径
                chunk.getMetadata().put("fileName", document.getFilePath().substring(document.getFilePath().lastIndexOf("/") + 1)); // 文件名
                chunk.getMetadata().put("chunkId", chunk.getId());                 // 块ID
                chunk.getMetadata().put("createTime", System.currentTimeMillis()); // 入库时间
                chunk.getMetadata().put("user_id", userId);// 写入用户ID元数据（核心，实现向量数据用户隔离）
            });

            // 存入向量库（自动调用EmbeddingModel生成向量）
            vectorStore.add(textChunks);
            log.info("文档【{}】成功存入向量数据库，总块数：{}", document.getFilePath(), textChunks.size());
            return true;

        } catch (Exception e) {
            log.error("文档 embedding 存储失败，文件路径：{}，错误信息：{}",
                    document != null ? document.getFilePath() : "未知",
                    e.getMessage(), e);
            return false;
        }
    }


    @Override
    public Result checkChunkStatus(String fileId, Integer totalChunks) {
        QueryWrapper<UploadChunk> wrapper = new QueryWrapper<>();
        wrapper.eq("file_id", fileId);
        wrapper.eq("status", 1);

        List<UploadChunk> uploadedChunks = uploadChunkMapper.selectList(wrapper);
        List<Integer> uploadedChunkIndices = uploadedChunks.stream()
                .map(UploadChunk::getChunkIndex)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("fileId", fileId);
        result.put("totalChunks", totalChunks);
        result.put("uploadedChunks", uploadedChunkIndices);
        result.put("uploadedCount", uploadedChunkIndices.size());

        return Result.ok(result);
    }



    /**
     * 物理文件删除、异常精准处理、日志增强、边界校验
     */
    @Transactional(rollbackFor = Exception.class) // 事务覆盖所有操作：向量库+数据库+文件
    @Override
    public boolean deleteDocument(String id) {
        // 前置校验：ID不能为空（增强空值判断）
        if (id == null || id.trim().isEmpty()) {
            log.warn("删除文档失败：ID为空或仅含空白字符");
            return false;
        }

        // 定义物理文件变量，用于异常时兜底删除
        File physicalFile = null;

        try {
            // 1. 查询业务文档（强制校验非空）
            Document doc = this.getById(id);
            if (doc == null) {
                log.warn("删除文档失败：ID[{}]的文档不存在", id);
                return false;
            }

            // 2. 提取并校验文件路径，准备删除物理文件
            String filePath = doc.getFilePath();
            if (StringUtils.hasText(filePath)) {
                physicalFile = new File(filePath);
                // 提前校验文件是否存在，避免无效删除
                if (physicalFile.exists() && physicalFile.isFile()) {
                    log.info("准备删除物理文件：{}", filePath);
                } else {
                    log.warn("物理文件不存在或非文件类型：{}", filePath);
                    physicalFile = null; // 标记为无需删除
                }
            } else {
                log.warn("文档[{}]的文件路径为空，跳过物理文件删除", id);
            }

            // 3. 处理向量库Chunk删除（核心逻辑）
            List<String> chunkIdList = Convert.toList(String.class, doc.getVectorChunkIds());
            if (CollectionUtils.isEmpty(chunkIdList)) {
                log.warn("文档[{}]无向量Chunk ID，跳过向量库删除", id);
            } else {
                // 调用向量库删除接口，严格校验返回结果
                vectorStore.delete(chunkIdList);
                log.info("成功删除文档[{}]的{}个向量Chunk，Chunk ID列表：{}", id, chunkIdList.size(), chunkIdList);
            }

            // 4. 删除物理文件（非核心操作，失败不中断流程，仅日志告警）
            if (physicalFile != null) {
                boolean fileDeleteSuccess = physicalFile.delete();
                if (fileDeleteSuccess) {
                    log.info("成功删除物理文件：{}", filePath);
                } else {
                    log.warn("物理文件删除失败：{}，请手动清理", filePath);
                }
            }

            // 5. 删除业务数据库记录（严格校验删除结果）
            boolean dbDeleteSuccess = removeById(id);
            if (!dbDeleteSuccess) {
                log.error("业务数据库记录删除失败，ID:{}", id);
                throw new RuntimeException("业务记录删除失败"); // 触发事务回滚
            }
            log.info("成功删除业务数据库记录：{}", id);

            // 所有操作成功，返回友好提示
            log.info("文档删除成功（已处理：向量库Chunk" +
                    (CollectionUtils.isEmpty(chunkIdList) ? "无" : "共" + chunkIdList.size() + "个") +
                    "、物理文件" + (physicalFile == null ? "无" : "已删除") +
                    "、业务记录已删除）");
            return true ;

        } catch (RuntimeException e) {
            // 运行时异常：事务自动回滚，兜底处理物理文件（避免残留）
            log.error("删除文档失败（事务已回滚），ID:{}", id, e);
            // 异常时如果物理文件已创建但未删除，尝试强制删除
            if (physicalFile != null && physicalFile.exists()) {
                try {
                    Files.deleteIfExists(Paths.get(physicalFile.getPath()));
                    log.info("异常回滚时，强制删除物理文件成功：{}", physicalFile.getPath());
                } catch (Exception ex) {
                    log.error("异常回滚时，强制删除物理文件失败：{}", physicalFile.getPath(), ex);
                }
            }
            return false;
        } catch (Exception e) {
            // 通用异常：兜底处理，避免暴露敏感信息
            log.error("删除文档出现未知异常，ID:{}", id, e);
            return false;
        }
    }
    /**
     * 获取文件类型
     */
    private String getFileType(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex != -1) {
            return fileName.substring(lastDotIndex + 1);
        }
        return "";
    }

    /**
     * 清理临时文件和分片状态记录
     */
    private void cleanTempFiles(String fileId) {
        // 删除临时目录
        String tempDirPath = Path.of(uploadPath, "temp", fileId).toString();
        File tempDir = new File(tempDirPath);
        deleteDirectory(tempDir);

        // 删除分片状态记录
        QueryWrapper<UploadChunk> wrapper = new QueryWrapper<>();
        wrapper.eq("file_id", fileId);
        uploadChunkMapper.delete(wrapper);
    }

    /**
     * 递归删除目录
     */
    private void deleteDirectory(File directory) {
        if (directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
            directory.delete();
        }
    }
}
