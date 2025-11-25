package com.mjoys.smart.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mjoys.smart.entity.asr.AsrProcessor;
import com.mjoys.smart.entity.asr.AsrResult;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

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

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        // 构建请求体：添加文件资源
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new FileSystemResource(filePath)); // 关键参数：文件资源

        // 创建请求实体
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // 发送POST请求到分析服务
        ResponseEntity<String> response = restTemplate.exchange(
                addr,
                HttpMethod.POST,
                requestEntity,
                String.class
        );

        AsrResult asrResult = objectMapper.readValue(response.getBody(), AsrResult.class);
        String result = AsrProcessor.processAudioFile(asrResult);

        if (!StringUtils.isBlank(result)) {
            return result;
        } else {
            throw new RuntimeException("分析服务返回错误状态: " + response.getStatusCode());
        }
    }
}
