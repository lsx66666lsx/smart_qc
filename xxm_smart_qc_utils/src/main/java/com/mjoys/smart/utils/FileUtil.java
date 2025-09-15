package com.mjoys.smart.utils;

import org.springframework.boot.system.ApplicationHome;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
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
                    // 删除临时文件
                    sourceFile.delete();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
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


        try (ZipInputStream zipIn = new ZipInputStream(new FileInputStream(zipFilePath))) {
            ZipEntry entry = zipIn.getNextEntry();

            while (entry != null) {
                String filePath = destDirectory + File.separator + entry.getName();
                if (!entry.isDirectory()) {
                    // 如果是文件，提取
                    extractFile(zipIn, filePath);
                    String fileExtension = getFileExtension(filePath);
                    if (allowedExtensions.contains(fileExtension.toLowerCase())) {
                        unzippedFiles.add(filePath);
                    } else {
                        // 如果不是允许的文件类型，删除该文件
                        File invalidFile = new File(filePath);
                        if (invalidFile.exists()) {
                            invalidFile.delete();
                        }
                    }
                } else {
                    // 如果是目录，创建目录
                    File dir = new File(filePath);
                    dir.mkdirs();
                }
                zipIn.closeEntry();
                entry = zipIn.getNextEntry();
            }
        } catch (IOException e) {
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
