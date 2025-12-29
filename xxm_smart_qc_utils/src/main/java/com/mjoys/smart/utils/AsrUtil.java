package com.mjoys.smart.utils;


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
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class AsrUtil {
    // 分析服务的URL
    @Value("${asr.addr}")
    private String addr;

    @Resource
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;
    /**
     * 调用分析服务的核心方法
     */
    public String callAnalysisService(String filePath) throws Exception {

//        // 设置请求头
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
//
//        // 构建请求体：添加文件资源
//        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
//        body.add("file", new FileSystemResource(filePath)); // 关键参数：文件资源
//
//        // 创建请求实体
//        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
//
//        // 发送POST请求到分析服务
//        ResponseEntity<String> response = restTemplate.exchange(
//                addr,
//                HttpMethod.POST,
//                requestEntity,
//                String.class
//        );
//        AsrResult asrResult = objectMapper.readValue(response.getBody(), AsrResult.class);
        AsrResult asrResult = callAsrApi(filePath, addr);
        String result = AsrProcessor.processAudioFile(asrResult);

        if (!StringUtils.isBlank(result)) {
            return result;
        } else {
            throw new RuntimeException("分析服务返回错误状态: " );
        }
    }
    private final OkHttpClient HTTP_CLIENT = new OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();

    // ======================= 核心 HTTP 调用 =======================

    /**
     * 调用 ASR 接口进行语音识别
     */
    public AsrResult callAsrApi(String audioFilePath, String serverUrl) {
        System.out.println("正在调用ASR接口处理文件: " + audioFilePath);

        File file = new File(audioFilePath);
        if (!file.exists()) {
            System.out.println("音频文件不存在: " + audioFilePath);
            return null;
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
            System.out.printf("ASR接口响应时间: %.2f秒%n", (endTime - startTime) / 1000.0);
            System.out.println("HTTP状态码: " + response.code());

            if (response.isSuccessful() && response.body() != null) {
                String bodyStr = response.body().string();
                AsrResult result = objectMapper.readValue(bodyStr, AsrResult.class);
                System.out.println("ASR识别成功!");
                return result;
            } else {
                String msg = response.body() != null ? response.body().string() : "";
                System.out.println("ASR接口错误: " + response.code() + " - " + msg);
                return null;
            }
        } catch (IOException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "";
            if (msg.contains("timeout")) {
                System.out.println("ASR接口请求超时");
            } else {
                System.out.println("无法连接到ASR服务器或发生IO错误: " + msg);
            }
            return null;
        } catch (Exception e) {
            System.out.println("调用ASR接口时发生错误: " + e.getMessage());
            return null;
        }
    }
}
