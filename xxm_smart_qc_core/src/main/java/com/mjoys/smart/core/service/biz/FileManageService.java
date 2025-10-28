package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.core.dto.request.UploadInfo;
import com.mjoys.smart.utils.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Slf4j
@Service
public class FileManageService {
    @Autowired
    FileUtil fileUtil;

    private static final java.util.concurrent.ConcurrentHashMap<String, UploadInfo> UPLOAD_INFO_MAP = new java.util.concurrent.ConcurrentHashMap<>();
    @Value("${record.file.temporaryPath}")
    private String temporaryPath;
    /**
     * 处理小文件直接上传（后端校验文件大小）
     * @param file 文件
     * @return
     */
    public MessageBeanT handleDirectUpload(MultipartFile file) {
        if (file.isEmpty()) {
            return MessageBeanT.fail("上传文件不能为空");
        }

        // 校验文件大小
        if (file.getSize() > BusinessConstants.FileUploadConstants.MAX_FILE_SIZE) {
            return MessageBeanT.fail("文件大小超过限制，最大允许上传" + (BusinessConstants.FileUploadConstants.MAX_FILE_SIZE / 1024 / 1024) + "MB的文件");
        }

        try {
            // 获取项目根路径并拼接上传目录
            String rootPath = fileUtil.getProjectRootPath(this);
            String uploadDirPath = rootPath + temporaryPath;
            Path uploadDir = Paths.get(uploadDirPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            String filePath = uploadDirPath + File.separator + System.currentTimeMillis() + "_" + file.getOriginalFilename();
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, Paths.get(filePath));
            }

            log.info("音频文件直接上传成功,文件路径为:{}", filePath);
            return new MessageBeanT(CodeEnum.SUCCESS.getCode(), "音频文件上传成功", filePath);
        } catch (IOException e) {
            log.error("音频文件直接上传失败", e);
            return MessageBeanT.fail("音频文件上传失败");
        }
    }
    /**
     * 处理分片上传（后端校验文件大小）
     * @param chunkFile 分片文件
     * @param identifier 文件标识符
     * @param chunkNumber 分片编号
     * @param totalChunks 总分片数
     * @param totalSize 文件总大小
     * @param fileName 原始文件名
     * @return
     */
    public MessageBeanT handleChunkUpload(MultipartFile chunkFile,
                                          String identifier,
                                          Integer chunkNumber,
                                          Integer totalChunks,
                                          Long totalSize,
                                          String fileName) {

        // 参数校验
        if (chunkNumber < 0 || chunkNumber >= totalChunks) {
            return MessageBeanT.fail("分片编号无效");
        }

        // 校验文件总大小
        if (totalSize > BusinessConstants.FileUploadConstants.MAX_FILE_SIZE) {
            return MessageBeanT.fail("文件大小超过限制，最大允许上传" + (BusinessConstants.FileUploadConstants.MAX_FILE_SIZE / 1024 / 1024) + "MB的文件");
        }

        // 使用 synchronized 块确保同一文件标识符的操作是线程安全的
        synchronized (identifier.intern()) {
            try {
                // 获取项目根路径
                String rootPath = fileUtil.getProjectRootPath(this);

                UploadInfo uploadInfo = UPLOAD_INFO_MAP.get(identifier);
                if (uploadInfo == null) {
                    // 如果 UploadInfo 不存在，则创建（替代原先仅 chunkNumber==0 时初始化的逻辑）
                    uploadInfo = new UploadInfo(totalChunks, fileName, totalSize);
                    UPLOAD_INFO_MAP.put(identifier, uploadInfo);
                }
                // 保存分片文件的路径地址
                String chunkDirPath = fileUtil.getChunkDirectoryPath(rootPath, identifier);
                Path chunkDir = Paths.get(chunkDirPath);
                if (!Files.exists(chunkDir)) {
                    Files.createDirectories(chunkDir);
                }

                String chunkFilePath = chunkDirPath + File.separator + chunkNumber;
                try (InputStream inputStream = chunkFile.getInputStream()) {
                    Files.copy(inputStream, Paths.get(chunkFilePath), StandardCopyOption.REPLACE_EXISTING);
                }

                // 记录已上传的分片
                uploadInfo.markChunkAsUploaded(chunkNumber);

                // 检查并处理合并逻辑
                MessageBeanT result = checkAndHandleMerge(identifier, rootPath, fileName, totalChunks, chunkDirPath, uploadInfo);
                if (result != null) {
                    return result;
                }

                log.info("音频文件分片上传成功: identifier={}, chunkNumber={}", identifier, chunkNumber);
                return new MessageBeanT(CodeEnum.SUCCESS.getCode(), "音频文件分片上传成功");

            } catch (Exception e) {
                log.error("音频文件分片上传失败", e);
                return MessageBeanT.fail("音频文件分片上传失败: " + e.getMessage());
            }
        }
    }

    /**
     * 检查并处理文件合并逻辑
     * @param identifier 文件标识符
     * @param rootPath 项目根路径
     * @param fileName 文件名
     * @param totalChunks 总分片数
     * @param chunkDirPath 分片目录路径
     * @param uploadInfo 上传信息
     * @return 如果已合并则返回结果，否则返回null
     */
    private MessageBeanT checkAndHandleMerge(String identifier, String rootPath, String fileName,
                                             int totalChunks, String chunkDirPath, UploadInfo uploadInfo) {
        if (uploadInfo != null && uploadInfo.areAllChunksUploaded() && !uploadInfo.isMerged()) {
            uploadInfo.setMerged(true);
            try {
                // 合并所有分片
                String finalFilePath = fileUtil.mergeChunks(rootPath, identifier, fileName, totalChunks);

                // 清理临时数据
                fileUtil.cleanupUpload(chunkDirPath);
                // 清除上传信息
                UPLOAD_INFO_MAP.remove(identifier);

                log.info("音频文件分片上传成功,文件路径为:{}", finalFilePath);
                return new MessageBeanT(CodeEnum.SUCCESS.getCode(), "音频文件上传成功", finalFilePath);
            } catch (Exception e) {
                log.error("文件合并失败", e);
                // 发生异常时重置合并状态，允许重试
                uploadInfo.setMerged(false);
                throw new RuntimeException("文件合并失败", e);
            }
        }
        return null;
    }
}
