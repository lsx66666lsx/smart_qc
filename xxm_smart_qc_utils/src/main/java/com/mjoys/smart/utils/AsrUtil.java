package com.mjoys.smart.utils;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mjoys.smart.entity.asr.AsrProcessor;
import com.mjoys.smart.entity.asr.AsrResult;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okhttp3.MediaType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class AsrUtil {
    // 分析服务的URL
    @Value("${asr.addr}")
    private String addr;

    @Autowired
    private ObjectMapper objectMapper;

    private final OkHttpClient HTTP_CLIENT = new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();

    /**
     * 调用分析服务的核心方法
     */
    public String callAnalysisService(String filePath){
        //1、调用ASR的http接口
        AsrResult asrResult = callAsrApi(filePath, addr);
        //2、对调用ASR的http接口的响应结果进行解析处理
        String result = AsrProcessor.processAudioFile(asrResult);

        if (!StringUtils.isBlank(result)) {
            return result;
        } else {
            throw new RuntimeException("对ASR的http接口响应结果进行解析后，解析结果为空" );
        }
    }

    // ======================= 核心 HTTP 调用 =======================

    /**
     * 调用 ASR 接口进行语音识别
     */
    public AsrResult callAsrApi(String audioFilePath, String serverUrl) {
//        log.info("正在调用ASR接口处理文件: {}" , audioFilePath);

        File file = new File(audioFilePath);
        if (!file.exists()) {
            log.error("音频文件不存在: " + audioFilePath);
            throw new RuntimeException("音频文件不存在: " + audioFilePath);
        }

        MediaType mediaType = MediaType.parse("audio/mpeg"); // 可根据真实情况调整
        RequestBody fileBody = RequestBody.create(file, mediaType);

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", file.getName(), fileBody)
                .build();

        Request request = new Request.Builder()
                .url(serverUrl)
                .post(requestBody)
                .header("Connection", "close")
                .build();

        long startTime = System.currentTimeMillis();
        try (Response response = HTTP_CLIENT.newCall(request).execute()) {
            long endTime = System.currentTimeMillis();
            log.info("ASR 请求完成, fileName={}, status={}, responseTime={}",
                    file.getName(), response.code(), (endTime - startTime) / 1000.0);

            if (response.isSuccessful() && response.body() != null) {
                String bodyStr = response.body().string();
                AsrResult result = objectMapper.readValue(bodyStr, AsrResult.class);
                log.info("ASR识别成功!");
                return result;
            } else {
                String msg = response.body() != null ? response.body().string() : "";
                log.info("ASR接口错误: {} ,响应结果：{}", response.code() , msg);
                throw new RuntimeException("ASR识别录音响应成功，接口请求地址："+serverUrl+",但响应状态错误："+ response.code()+"或相应数据为空：{}"+msg);
            }
        } catch (SocketTimeoutException e) {
            log.error("ASR request timeout, fileName={}, server={}",
                    file.getName(), serverUrl, e);
            throw new RuntimeException("ASR识别录音超时,文件名称："+file.getName()+",接口请求地址"+serverUrl,e);
        } catch (JsonProcessingException e) {

            log.error("ASR response parse error, fileName={}, server={}, ",
                    file.getName(), serverUrl,  e);
            throw new RuntimeException("ASR response JSON parse error, fileName=" + file.getName(), e);
        } catch (IOException e) {
            log.error("ASR request io error, fileName={}, server={}",
                    file.getName(), serverUrl, e);
            throw new RuntimeException("ASR识别录音io异常,文件名称："+file.getName()+",接口请求地址"+serverUrl,e);
        } catch (Exception e) {
            log.error("ASR request unexpected error, fileName={}, server={}",
                    file.getName(),serverUrl, e);
            throw new RuntimeException("ASR识别录音异常,文件名称："+file.getName()+",接口请求地址"+serverUrl,e);
        }

    }
}
