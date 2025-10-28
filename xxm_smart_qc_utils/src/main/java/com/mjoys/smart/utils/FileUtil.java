package com.mjoys.smart.utils;

import com.mjoys.smart.common.constants.BusinessConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.system.ApplicationHome;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Component
@Slf4j
public class FileUtil {
    private static final int BUFFER_SIZE = 4096;

    private static final List<String> allowedExtensions = Arrays.asList("mp3", "wav");

    @Value("${record.file.temporaryPath}")
    private static String temporaryPath;

    //将临时文件存放到目标目录中，对zip文件进行解压
    public static List<String> temporaryFile(List<String> filePathList, String sourceFilePath){
        List<String> resultFilePaths = new ArrayList<>();

        // 创建目标目录
        File targetDir = new File(sourceFilePath);
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }

        for (String filePath : filePathList) {
            File sourceFile = new File(filePath);
            //获取原始文件名称
            String originalFileName = getOriginalFileName(sourceFile.getName());
            //文件扩展名
            String fileType = getFileExtension(originalFileName);
            UUID uuid = UUID.randomUUID();
            String _uuid = uuid.toString();
            String targetFileName = _uuid + "." + fileType;
            if (filePath.endsWith(".zip")) {
                // 解压zip文件
                List<String> unzippedFiles = unzipFile(filePath, sourceFilePath);
                resultFilePaths.addAll(unzippedFiles);
            } else if (allowedExtensions.contains(fileType)){
                // 直接复制非zip文件，使用原始文件名
                File targetFile = new File(sourceFilePath, targetFileName);
                try {
                    copyFile(sourceFile, targetFile);
                    resultFilePaths.add(targetFile.getAbsolutePath());

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            // 删除临时文件
            sourceFile.delete();
        }

        return resultFilePaths;
    }

    /**
     * 获取原始文件名（去掉时间戳前缀）
     * @param fileName 带时间戳的文件名
     * @return 原始文件名
     */
    private static String getOriginalFileName(String fileName) {
        int underscoreIndex = fileName.indexOf("_");
        if (underscoreIndex != -1) {
            return fileName.substring(underscoreIndex + 1);
        }
        return fileName;
    }

    /**
     * 解压zip文件到指定目录
     * @param zipFilePath zip文件路径
     * @param destDirectory 目标目录
     * @return 解压后的文件路径列表
     */
    private static List<String> unzipFile(String zipFilePath, String destDirectory) {
        List<String> unzippedFiles = new ArrayList<>();
        File zipFile = new File(zipFilePath);

        if (!zipFile.exists() || !zipFile.isFile()) {
            System.err.println("ZIP文件不存在或不是有效的文件: " + zipFilePath);
            return unzippedFiles;
        }

        // 尝试使用GBK编码解压（适配中文环境）
        try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(zipFile, Charset.forName("GBK"))) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                UUID uuid = UUID.randomUUID();
                String _uuid = uuid.toString();
                // 获取原始文件名
                String originalFileName = getOriginalFileName(entry.getName());
                //获取文件扩展名
                String fileExtension = getFileExtension(originalFileName);
                String targetFileName = _uuid + "." +fileExtension ;
                String filePath = destDirectory + File.separator + targetFileName;

                if (entry.isDirectory()) {
                    new File(filePath).mkdirs();
                } else {
                    // 确保父目录存在
                    File parent = new File(filePath).getParentFile();
                    if (!parent.exists()) {
                        parent.mkdirs();
                    }
                    // 判断文件扩展名
                    if (!isAllowedFileExtension(fileExtension)) {
                        continue;
                    }
                    // 解压文件
                    try (InputStream is = zip.getInputStream(entry);
                         BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath))) {
                        byte[] buffer = new byte[BUFFER_SIZE];
                        int len;
                        while ((len = is.read(buffer)) > 0) {
                            bos.write(buffer, 0, len);
                        }
                    }
                    unzippedFiles.add(filePath); // 记录解压的文件路径
                }
            }
        } catch (IOException e) {
            System.err.println("解压文件时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
        return unzippedFiles;
    }

    /**
     * 提取文件
     * @param zipIn
     * @param filePath
     * @throws IOException
     */
    private static void extractFile(ZipInputStream zipIn, String filePath) throws IOException {
        // 创建父目录（如果需要）
        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath))) {
            byte[] bytesIn = new byte[BUFFER_SIZE];
            int read;
            while ((read = zipIn.read(bytesIn)) != -1) {
                bos.write(bytesIn, 0, read);
            }
        }
    }

    /**
     * 复制文件
     * @param sourceFile 源文件
     * @param destFile 目标文件
     * @throws IOException
     */
    private static void copyFile(File sourceFile, File destFile) throws IOException {
        try (InputStream in = new FileInputStream(sourceFile);
             OutputStream out = new FileOutputStream(destFile)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
        }
    }

    public static String getProjectRootPath(Object obj) {
        ApplicationHome applicationHome = new ApplicationHome(obj.getClass());
        return applicationHome.getSource().getParentFile().getParent();
    }

    /**
     * 获取文件扩展名
     * @param fileName 文件名
     * @return 文件扩展名
     */
    private static String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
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
    public static String mergeChunks(String rootPath, String identifier, String fileName, int totalChunks) throws IOException {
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
     * @param chunkDirPath 项目根路径
     * @throws IOException
     */
    public static void cleanupUpload(String chunkDirPath) throws IOException {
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
    }

    /**
     * 获取分片存储目录路径
     * @param rootPath 项目根路径
     * @param identifier 文件标识符
     * @return 分片存储目录路径
     */
    public static String getChunkDirectoryPath(String rootPath, String identifier) {
        return rootPath + temporaryPath + File.separator + "chunks" + identifier;
    }

    /**
     * 获取文件扩展名
     * @param fileName
     * @return
     */
    public static String getFileExtension1(String fileName) {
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
    public static boolean isAllowedFileExtension(String fileExtension) {
        for (String allowedFileExtension : BusinessConstants.FileUploadConstants.ALLOWED_FILE_EXTENSIONS) {
            if (allowedFileExtension.equals(fileExtension)) {
                return true;
            }
        }
        return false;
    }
    public static String getAudioContentType(String filePath) {
        if (filePath.toLowerCase().endsWith(".wav")) {
            return "audio/wav";
        }
        return "audio/mpeg";
    }

}
