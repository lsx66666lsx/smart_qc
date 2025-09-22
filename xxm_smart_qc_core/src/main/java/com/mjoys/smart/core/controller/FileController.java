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

    // 音频文件最大大小限制（500MB）
    private static final long MAX_FILE_SIZE = 500 * 1024 * 1024; // 500MB

    // 音频文件分片大小阈值（10MB）
    private static final long CHUNK_SIZE_THRESHOLD = 10 * 1024 * 1024; // 10MB

    // 音频文件分片大小（10MB）
    private static final long CHUNK_SIZE = 10 * 1024 * 1024; // 10MB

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
     * @param fileName 原始文件名（分片上传时使用）
     * @return
     */
    @PostMapping("/upload")
    public MessageBeanT upload(@RequestParam(value = "file", required = false) MultipartFile file,
                               @RequestParam(value = "chunkFile", required = false) MultipartFile chunkFile,
                               @RequestParam(value = "identifier", required = false) String identifier,
                               @RequestParam(value = "chunkNumber", defaultValue = "-1") Integer chunkNumber,
                               @RequestParam(value = "totalChunks", defaultValue = "-1") Integer totalChunks,
                               @RequestParam(value = "totalSize", defaultValue = "-1") Long totalSize,
                               @RequestParam(value = "fileName", required = false) String fileName) {

        try {
            // 处理小文件直接上传
            if (file != null && !file.isEmpty()) {
                log.info("音频文件直接上传开始，文件大小: {} bytes", file.getSize());
                return handleDirectUpload(file);
            }

            // 处理分片上传
            if (chunkFile != null && !chunkFile.isEmpty()) {
                // 完善分片上传参数校验
                if (identifier == null || identifier.trim().isEmpty()) {
                    return MessageBeanT.fail("分片上传时文件标识符不能为空");
                }

                if (chunkNumber < 0) {
                    return MessageBeanT.fail("分片编号必须大于等于0");
                }

                if (totalChunks <= 0) {
                    return MessageBeanT.fail("总分片数必须大于0");
                }

                if (chunkNumber >= totalChunks) {
                    return MessageBeanT.fail("分片编号不能大于等于总分片数");
                }

                if (fileName == null || fileName.trim().isEmpty()) {
                    return MessageBeanT.fail("文件名不能为空");
                }

                // 校验分片大小
                if (chunkFile.getSize() > CHUNK_SIZE_THRESHOLD) {
                    return MessageBeanT.fail("单个分片大小超过限制");
                }

                // 如果totalSize大于0，需要校验
                if (totalSize > 0 && totalSize > MAX_FILE_SIZE) {
                    return MessageBeanT.fail("文件大小超过限制，最大允许上传" + (MAX_FILE_SIZE / 1024 / 1024) + "MB的文件");
                }

                log.info("音频文件分片上传开始: identifier={}, chunkNumber={}, totalChunks={}", identifier, chunkNumber, totalChunks);
                return handleChunkUpload(chunkFile, identifier, chunkNumber, totalChunks, totalSize, fileName);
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
    private MessageBeanT handleChunkUpload(MultipartFile chunkFile,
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
        if (totalSize > MAX_FILE_SIZE) {
            return MessageBeanT.fail("文件大小超过限制，最大允许上传" + (MAX_FILE_SIZE / 1024 / 1024) + "MB的文件");
        }

        // 校验文件扩展名
        String fileExtension = getFileExtension(fileName);
        if (!isAllowedFileExtension(fileExtension)) {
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
                String finalFilePath = mergeChunks(rootPath, identifier, fileName, totalChunks);

                // 清理临时数据
                cleanupUpload(identifier, chunkDirPath);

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
     * @param fileName 文件名
     * @param totalChunks 总分片数
     * @return 合并后的文件路径
     * @throws IOException
     */
    private String mergeChunks(String rootPath, String identifier, String fileName, int totalChunks) throws IOException {
        // 创建目标目录
        String targetDirPath = rootPath + File.separator + "file" + File.separator + "temporary";
        Path targetDir = Paths.get(targetDirPath);
        if (!Files.exists(targetDir)) {
            Files.createDirectories(targetDir);
        }

        // 目标文件路径
        String targetFilePath = targetDirPath + File.separator + System.currentTimeMillis() + "_" + fileName;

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
     * @param chunkDirPath 项目根路径
     * @throws IOException
     */
    private void cleanupUpload(String identifier, String chunkDirPath) throws IOException {
        // 删除分片目录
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
        return rootPath + File.separator + "file" + File.separator + "temporary" + File.separator + "chunks" + identifier;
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
