package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.core.service.biz.FileManageService;
import com.mjoys.smart.utils.FileUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/file")
@Slf4j
public class FileController {
    @Resource
    private FileManageService fileManageService;
    @Autowired
    private FileUtil fileUtil;

    /**
     * 统一文件上传接口（针对音频文件优化，后端校验文件大小）
     * @param file 文件（小文件直接上传时使用）
     * @param identifier 文件唯一标识符（分片上传时使用）
     * @param chunkNumber 分片序号（从0开始，分片上传时使用）
     * @param totalChunks 总分片数（分片上传时使用）
     * @param totalSize 文件总大小（分片上传时使用）
     * @param fileName 原始文件名（分片上传时使用）
     * @return
     */
    @PostMapping("/upload")
    public MessageBeanT upload(@RequestParam(value = "file") MultipartFile file,
                               @RequestParam(value = "identifier", required = false) String identifier,
                               @RequestParam(value = "chunkNumber", defaultValue = "-1") Integer chunkNumber,
                               @RequestParam(value = "totalChunks", defaultValue = "-1") Integer totalChunks,
                               @RequestParam(value = "totalSize", defaultValue = "-1") Long totalSize,
                               @RequestParam(value = "fileName", required = false) String fileName) {

        try {
            if (file == null || file.isEmpty()) {
                return MessageBeanT.fail("上传文件不能为空");
            }

            // 校验文件扩展名
            String fileExtension = fileName != null ? fileUtil.getFileExtension1(fileName) :fileUtil.getFileExtension1(file.getOriginalFilename());
            if (!fileUtil.isAllowedFileExtension(fileExtension)) {
                return MessageBeanT.fail("不允许上传的文件格式,请上传zip、mp3、wav格式的文件。");
            }

            // 处理小文件直接上传（当没有分片参数或分片参数为默认值时）
            if (identifier == null || chunkNumber == -1 || totalChunks == -1) {
                log.info("音频文件直接上传开始，文件大小: {} bytes", file.getSize());
                return fileManageService.handleDirectUpload(file);
            }

            // 处理分片上传
            if (identifier != null && chunkNumber >= 0 && totalChunks > 0) {
                // 完善分片上传参数校验
                if (identifier.trim().isEmpty()) {
                    return MessageBeanT.fail("分片上传时文件标识符不能为空");
                }

                if (chunkNumber >= totalChunks) {
                    return MessageBeanT.fail("分片编号不能大于等于总分片数");
                }

                if (fileName == null || fileName.trim().isEmpty()) {
                    return MessageBeanT.fail("文件名不能为空");
                }

                // 校验分片大小
                if (file.getSize() > BusinessConstants.FileUploadConstants.CHUNK_SIZE_THRESHOLD) {
                    return MessageBeanT.fail("单个分片大小超过限制");
                }

                // 如果totalSize大于0，需要校验
                if (totalSize > 0 && totalSize > BusinessConstants.FileUploadConstants.MAX_FILE_SIZE) {
                    return MessageBeanT.fail("文件大小超过限制，最大允许上传" + (BusinessConstants.FileUploadConstants.MAX_FILE_SIZE / 1024 / 1024) + "MB的文件");
                }

                log.info("音频文件分片上传开始: identifier={}, chunkNumber={}, totalChunks={}", identifier, chunkNumber, totalChunks);
                return fileManageService.handleChunkUpload(file, identifier, chunkNumber, totalChunks, totalSize, fileName);
            }

            return MessageBeanT.fail("上传参数不正确");
        } catch (Exception e) {
            log.error("音频文件上传失败", e);
            return MessageBeanT.fail("音频文件上传失败: " + e.getMessage());
        }
    }

}
