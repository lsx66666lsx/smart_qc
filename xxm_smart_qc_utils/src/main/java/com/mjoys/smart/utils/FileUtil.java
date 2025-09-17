package com.mjoys.smart.utils;

import org.springframework.boot.system.ApplicationHome;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

@Component
public class FileUtil {
    private static final int BUFFER_SIZE = 4096;

    private static final List<String> allowedExtensions = Arrays.asList("mp3", "wav");
    //将临时文件存放到目标目录中，对zip文件进行解压
    public List<String> temporaryFile(List<String> filePathList, String sourceFilePath){
        List<String> resultFilePaths = new ArrayList<>();

        // 创建目标目录
        File targetDir = new File(sourceFilePath);
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }

        for (String filePath : filePathList) {
            File sourceFile = new File(filePath);
            String originalFileName = getOriginalFileName(sourceFile.getName());

            if (filePath.endsWith(".zip")) {
                // 解压zip文件
                List<String> unzippedFiles = unzipFile(filePath, sourceFilePath);
                resultFilePaths.addAll(unzippedFiles);
            } else if (allowedExtensions.contains(getFileExtension(originalFileName))){
                // 直接复制非zip文件，使用原始文件名
                File targetFile = new File(sourceFilePath, originalFileName);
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
    private String getOriginalFileName(String fileName) {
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
    private List<String> unzipFile(String zipFilePath, String destDirectory) {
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
                String filePath = destDirectory + File.separator + entry.getName();

                if (entry.isDirectory()) {
                    new File(filePath).mkdirs();
                } else {
                    // 确保父目录存在
                    File parent = new File(filePath).getParentFile();
                    if (!parent.exists()) parent.mkdirs();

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
    private void extractFile(ZipInputStream zipIn, String filePath) throws IOException {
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
    private void copyFile(File sourceFile, File destFile) throws IOException {
        try (InputStream in = new FileInputStream(sourceFile);
             OutputStream out = new FileOutputStream(destFile)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
        }
    }

    public String getProjectRootPath(Object obj) {
        ApplicationHome applicationHome = new ApplicationHome(obj.getClass());
        return applicationHome.getSource().getParentFile().getParentFile().getParent();
    }

    /**
     * 获取文件扩展名
     * @param fileName 文件名
     * @return 文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
}
