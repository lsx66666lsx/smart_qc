package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.core.dto.request.UploadInfo;
import com.mjoys.smart.utils.FileUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/file")
@Slf4j
public class FileController {
    // 允许上传的文件扩展名
    private static final String[] ALLOWED_FILE_EXTENSIONS = {"zip", "mp3", "wav"};

    // 音频文件最大大小限制（100MB）
    private static final long MAX_FILE_SIZE = 100 * 1024 * 1024; // 100MB

    // 音频文件分片大小阈值（10MB）
    private static final long CHUNK_SIZE_THRESHOLD = 10 * 1024 * 1024; // 10MB

    // 音频文件分片大小（5MB）
    private static final long CHUNK_SIZE = 5 * 1024 * 1024; // 5MB

    // 存储分片上传信息的临时缓存
    private static final ConcurrentHashMap<String, UploadInfo> UPLOAD_INFO_MAP = new ConcurrentHashMap<>();

    @Resource
    private FileUtil fileUtil;

    /**
     * 统一文件上传接口（针对音频文件优化，后端校验文件大小）
     * @param file 文件（小文件直接上传时使用）
     * @param chunkFile 分片文件（分片上传时使用）
     * @param identifier 文件唯一标识符（分片上传时使用）
     * @param chunkNumber 分片序号（从0开始，分片上传时使用）
     * @param totalChunks 总分片数（分片上传时使用）
     * @param totalSize 文件总大小（分片上传时使用）
     * @param filename 原始文件名（分片上传时使用）
     * @return
     */
    @PostMapping("/upload")
    public MessageBeanT upload(@RequestParam(value = "file", required = false) MultipartFile file,
                               @RequestParam(value = "chunkFile", required = false) MultipartFile chunkFile,
                               @RequestParam(value = "identifier", required = false) String identifier,
                               @RequestParam(value = "chunkNumber", defaultValue = "-1") Integer chunkNumber,
                               @RequestParam(value = "totalChunks", defaultValue = "-1") Integer totalChunks,
                               @RequestParam(value = "totalSize", defaultValue = "-1") Long totalSize,
                               @RequestParam(value = "filename", required = false) String filename) {

        try {
            // 处理小文件直接上传
            if (file != null && !file.isEmpty()) {
                log.info("音频文件直接上传开始，文件大小: {} bytes", file.getSize());
                return handleDirectUpload(file);
            }

            // 处理分片上传
            if (chunkFile != null && !chunkFile.isEmpty() && identifier != null && chunkNumber >= 0) {
                log.info("音频文件分片上传开始: identifier={}, chunkNumber={}, totalChunks={}", identifier, chunkNumber, totalChunks);
                return handleChunkUpload(chunkFile, identifier, chunkNumber, totalChunks, totalSize, filename);
            }

            return MessageBeanT.fail("上传参数不正确");
        } catch (Exception e) {
            log.error("音频文件上传失败", e);
            return MessageBeanT.fail("音频文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 处理小文件直接上传（后端校验文件大小）
     * @param file 文件
     * @return
     */
    private MessageBeanT handleDirectUpload(MultipartFile file) {
        if (file.isEmpty()) {
            return MessageBeanT.fail("上传文件不能为空");
        }

        // 校验文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            return MessageBeanT.fail("文件大小超过限制，最大允许上传" + (MAX_FILE_SIZE / 1024 / 1024) + "MB的文件");
        }

        // 校验文件扩展名
        String originalFileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFileName);
        if (!isAllowedFileExtension(fileExtension)) {
            return MessageBeanT.fail("不允许上传的文件格式,请上传zip、mp3、wav格式的文件。");
        }

        try {
            // 获取项目根路径并拼接上传目录
            String rootPath = fileUtil.getProjectRootPath(this);
            String uploadDirPath = rootPath + File.separator + "file" + File.separator + "uploads";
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
     * @param filename 原始文件名
     * @return
     */
    private MessageBeanT handleChunkUpload(MultipartFile chunkFile,
                                           String identifier,
                                           Integer chunkNumber,
                                           Integer totalChunks,
                                           Long totalSize,
                                           String filename) {

        // 参数校验
        if (chunkNumber < 0 || chunkNumber >= totalChunks) {
            return MessageBeanT.fail("分片编号无效");
        }

        // 校验文件总大小
        if (totalSize > MAX_FILE_SIZE) {
            return MessageBeanT.fail("文件大小超过限制，最大允许上传" + (MAX_FILE_SIZE / 1024 / 1024) + "MB的文件");
        }

        // 校验文件扩展名
        String fileExtension = getFileExtension(filename);
        if (!isAllowedFileExtension(fileExtension)) {
            return MessageBeanT.fail("不允许上传的文件格式,请上传zip、mp3、wav格式的文件。");
        }

        try {
            // 获取项目根路径
            String rootPath = fileUtil.getProjectRootPath(this);

            // 如果是第一个分片，初始化上传信息
            if (chunkNumber == 0) {
                UploadInfo uploadInfo = new UploadInfo(totalChunks, filename, totalSize);
                UPLOAD_INFO_MAP.put(identifier, uploadInfo);
            }

            // 保存分片文件的路径地址
            String chunkDirPath = getChunkDirectoryPath(rootPath, identifier);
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
                String finalFilePath = mergeChunks(rootPath, identifier, filename, totalChunks);

                // 清理临时数据
                cleanupUpload(identifier, rootPath);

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

    /**
     * 合并所有分片
     * @param rootPath 项目根路径
     * @param identifier 文件标识符
     * @param filename 文件名
     * @param totalChunks 总分片数
     * @return 合并后的文件路径
     * @throws IOException
     */
    private String mergeChunks(String rootPath, String identifier, String filename, int totalChunks) throws IOException {
        // 创建目标目录
        String targetDirPath = rootPath + File.separator + "file" + File.separator + "uploads";
        Path targetDir = Paths.get(targetDirPath);
        if (!Files.exists(targetDir)) {
            Files.createDirectories(targetDir);
        }

        // 目标文件路径
        String targetFilePath = targetDirPath + File.separator + System.currentTimeMillis() + "_" + filename;

        // 合并分片
        try (FileOutputStream fos = new FileOutputStream(targetFilePath)) {
            for (int i = 0; i < totalChunks; i++) {
                String chunkFilePath = getChunkDirectoryPath(rootPath, identifier) + File.separator + i;
                Path chunkPath = Paths.get(chunkFilePath);

                if (!Files.exists(chunkPath)) {
                    throw new IOException("分片文件缺失: " + i);
                }

                Files.copy(chunkPath, fos);
            }
        }

        return targetFilePath;
    }

    /**
     * 清理上传相关的临时文件和信息
     * @param identifier 文件标识符
     * @param rootPath 项目根路径
     * @throws IOException
     */
    private void cleanupUpload(String identifier, String rootPath) throws IOException {
        // 删除分片目录
        String chunkDirPath = getChunkDirectoryPath(rootPath, identifier);
        Path chunkDir = Paths.get(chunkDirPath);
        if (Files.exists(chunkDir)) {
            Files.walk(chunkDir)
                    .sorted((a, b) -> b.compareTo(a)) // 逆序排列，先删除子文件再删除目录
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            log.warn("删除文件失败: {}", path, e);
                        }
                    });
        }

        // 清除上传信息
        UPLOAD_INFO_MAP.remove(identifier);
    }

    /**
     * 获取分片存储目录路径
     * @param rootPath 项目根路径
     * @param identifier 文件标识符
     * @return 分片存储目录路径
     */
    private String getChunkDirectoryPath(String rootPath, String identifier) {
        return rootPath + File.separator + "file" + File.separator + "chunks" + File.separator + identifier;
    }

    /**
     * 获取文件扩展名
     * @param fileName
     * @return
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 判断是否为允许上传的文件扩展名
     * @param fileExtension
     * @return
     */
    private boolean isAllowedFileExtension(String fileExtension) {
        for (String allowedFileExtension : ALLOWED_FILE_EXTENSIONS) {
            if (allowedFileExtension.equals(fileExtension)) {
                return true;
            }
        }
        return false;
    }

}
