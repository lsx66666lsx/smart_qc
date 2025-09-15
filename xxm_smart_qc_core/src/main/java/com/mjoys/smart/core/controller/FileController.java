package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.utils.FileUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/file")
@Slf4j
public class FileController {
    //允许上传的文件扩展名
    private static final String[] ALLOWED_FILE_EXTENSIONS = {"zip", "mp3", "wav"};

    @Resource
    private FileUtil fileUtil;
    /**
     * 上传文件
     * @param file
     * @return
     */
    @PostMapping("/uploadFile")
    public MessageBeanT upload(@RequestParam("file") MultipartFile file){
        log.info("上传文件开始");
        if(file.isEmpty()){
            return MessageBeanT.fail("上传文件不能为空");
        }
        String originalFileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFileName);
        if(!isAllowedFileExtension(fileExtension)){
            return MessageBeanT.fail("不允许上传的文件格式,请上传zip、mp3、wav格式的文件。");
        }
        try{
            //获取项目根路径并拼接临时目录
            String rootPath = fileUtil.getProjectRootPath(this);
            String tempDirPath = rootPath + File.separator + "file" + File.separator + "temporary";
            Path tempDir = Paths.get(tempDirPath);
            if(!Files.exists(tempDir)){
                Files.createDirectories(tempDir);
            }
            String filePath = tempDirPath + File.separator + System.currentTimeMillis()+ "_" + originalFileName;
            try(InputStream inputStream = file.getInputStream()){
                Files.copy(inputStream, Paths.get(filePath));
            }
            log.info("上传文件成功,文件路径为:{}",filePath);
            return new MessageBeanT(CodeEnum.SUCCESS.getCode(),"上传文件成功",filePath);
        }
        catch (IOException e){
            return MessageBeanT.fail("上传文件失败");
        }
    }

    /**
     * 获取文件扩展名
     * @param fileName
     * @return
     */
    private String getFileExtension(String fileName){
        if(fileName == null || !fileName.contains(".")){
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 判断是否为允许上传的文件扩展名
     * @param fileExtension
     * @return
     */
    private boolean isAllowedFileExtension(String fileExtension){
        for(String allowedFileExtension : ALLOWED_FILE_EXTENSIONS){
            if (allowedFileExtension.equals(fileExtension)){
                return true;
            }
        }
        return false;
    }
}
