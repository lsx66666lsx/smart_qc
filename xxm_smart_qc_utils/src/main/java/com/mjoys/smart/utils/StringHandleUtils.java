package com.mjoys.smart.utils;

import cn.hutool.core.io.IoUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

@Slf4j
public class StringHandleUtils {

    /**
     * 使用gzip压缩字符串
     *
     * @param str 要压缩的字符串
     * @return 压缩结果字符
     */
    public static String compress(String str) {
        if (str == null || str.length() == 0) {
            return str;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        GZIPOutputStream gzip = null;
        try {
            gzip = new GZIPOutputStream(out);
            gzip.write(str.getBytes());
        } catch (IOException e) {
            log.error("字符串压缩异常!", e);
            e.printStackTrace();
        } finally {
            IoUtil.close(gzip);
        }
        return Base64.getEncoder().encodeToString(out.toByteArray());
    }

    /**
     * 使用gzip解压缩
     *
     * @param compressedStr 压缩字符串
     * @return 解压缩字符串
     */
    public static String uncompress(String compressedStr) {
        if (compressedStr == null) {
            return null;
        }

        byte[] compressed = null;
        String decompressed = null;
        GZIPInputStream ginzip = null;
        ByteArrayInputStream in = null;
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            // 先解码
            compressed =  Base64.getDecoder().decode(compressedStr);
            in = new ByteArrayInputStream(compressed);
            ginzip = new GZIPInputStream(in);
            byte[] buffer = new byte[1024];
            int offset = -1;

            while ((offset = ginzip.read(buffer)) != -1) {
                out.write(buffer, 0, offset);
            }

            decompressed = out.toString();
        } catch (IOException e) {
            log.error("字符串解压缩异常!", e);
            e.printStackTrace();
        } finally {
            // 关流
            IoUtil.close(ginzip);
            IoUtil.close(in);
            IoUtil.close(out);
        }

        return decompressed;
    }
    /**
     * 提取目标字符串后面的路径部分
     * @param originalPath 原始路径
     * @param target 目标分隔字符串（如"/xxm-smart-qc"）
     * @return 目标字符串后面的路径，若未找到目标则返回null
     */
    public static String extractAfterTarget(String originalPath, String target) {
        if (originalPath == null || target == null) {
            return null;
        }

        // 查找目标字符串在原始路径中的位置
        int targetIndex = originalPath.indexOf(target);
        if (targetIndex == -1) {
            return null; // 未找到目标
        }

        // 计算目标字符串后面的起始索引（目标长度 + 目标起始位置）
        int startIndex = targetIndex + target.length();

        // 截取从起始索引到末尾的字符串（若起始索引超过路径长度，返回空串）
        if (startIndex >= originalPath.length()) {
            return "";
        }

        return originalPath.substring(startIndex);
    }
    /**
     * 按照换行符分割字符串并去除空行，并使用逗号连接
     * @param input 输入字符串
     * @return 分割后的字符串列表
     */
    public static String joinByComma(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }

        return java.util.Arrays.stream(input.split("\\r?\\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(","));
    }
    /**
     * 按照逗号分割字符串并去除空行，并使用换行符连接
     * @param input 输入字符串
     * @return 分割后的字符串列表
     */
    public static String joinByNewLine(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }

        return java.util.Arrays.stream(input.split("[,，]"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining("\n"));
    }
}