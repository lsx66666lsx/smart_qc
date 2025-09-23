package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.core.dto.request.UploadInfo;
import com.mjoys.smart.utils.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Service
public class FileManageService {
    @Autowired
    FileUtil fileUtil;

    private static final java.util.Map<String, UploadInfo> UPLOAD_INFO_MAP = new java.util.HashMap<>();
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

        // 校验文件扩展名
        String originalFileName = file.getOriginalFilename();
        String fileExtension = fileUtil.getFileExtension1(originalFileName);
        if (!fileUtil.isAllowedFileExtension(fileExtension)) {
            return MessageBeanT.fail("不允许上传的文件格式,请上传zip、mp3、wav格式的文件。");
        }

        try {
            // 获取项目根路径并拼接上传目录
            String rootPath = fileUtil.getProjectRootPath(this);
            String uploadDirPath = rootPath + File.separator + "file" + File.separator + "temporary";
            Path uploadDir = Paths.get(uploadDirPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            String filePath = uploadDirPath + File.separator + System.currentTimeMillis() + "_" + originalFileName;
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

        // 校验文件扩展名
        String fileExtension = fileUtil.getFileExtension1(fileName);
        if (!fileUtil.isAllowedFileExtension(fileExtension)) {
            return MessageBeanT.fail("不允许上传的文件格式,请上传zip、mp3、wav格式的文件。");
        }

        try {
            // 获取项目根路径
            String rootPath = fileUtil.getProjectRootPath(this);

            // 如果是第一个分片，初始化上传信息
            if (chunkNumber == 0) {
                UploadInfo uploadInfo = new UploadInfo(totalChunks, fileName, totalSize);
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
                Files.copy(inputStream, Paths.get(chunkFilePath));
            }

            // 记录已上传的分片
            UploadInfo uploadInfo = UPLOAD_INFO_MAP.get(identifier);
            if (uploadInfo != null) {
                uploadInfo.markChunkAsUploaded(chunkNumber);
            }

            // 检查是否所有分片都已上传完成
            if (uploadInfo != null && uploadInfo.areAllChunksUploaded()) {
                // 合并所有分片
                String finalFilePath = fileUtil.mergeChunks(rootPath, identifier, fileName, totalChunks);

                // 清理临时数据
                fileUtil.cleanupUpload(chunkDirPath);
                // 清除上传信息
                UPLOAD_INFO_MAP.remove(identifier);

                log.info("音频文件分片上传成功,文件路径为:{}", finalFilePath);
                return new MessageBeanT(CodeEnum.SUCCESS.getCode(), "音频文件上传成功", finalFilePath);
            }

            log.info("音频文件分片上传成功: identifier={}, chunkNumber={}", identifier, chunkNumber);
            return new MessageBeanT(CodeEnum.SUCCESS.getCode(), "音频文件分片上传成功", chunkNumber);

        } catch (Exception e) {
            log.error("音频文件分片上传失败", e);
            return MessageBeanT.fail("音频文件分片上传失败: " + e.getMessage());
        }
    }
}
