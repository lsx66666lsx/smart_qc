package com.mjoys.smart.utils;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mjoys.smart.entity.RuleCheckResult;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class DifyUtil {

    @Value("${dify.addr}")
    private String addr;

    @Value("${dify.dialog_agent_api_key}")
    private String dialogAgentApiKey;

    @Resource(name = "longResttemplate")
    private RestTemplate longResttemplate;

    @Autowired
    private ObjectMapper objectMapper;
    public static final String userInfo = "user";

    public List<RuleCheckResult> dialogAgent(String dialog) {
        Map<String, Object> inputs  = new HashMap<>();
        inputs.put("dialog", dialog);
        inputs.put("user_info", userInfo);
        List<RuleCheckResult> outputs = workflow(inputs, "mjoys", dialogAgentApiKey);
        return outputs;
    }
    /**
     * 工作流
     * @param inputs inputs
     * @param user user
     * @param apiKey apiKey
     * @return outputs
     */
    public List<RuleCheckResult> workflow(Map<String, Object> inputs, String user, String apiKey) {
        try {
            String url = addr + "/v1/workflows/run";

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("inputs", inputs);
            requestBody.put("response_mode", "blocking");
            requestBody.put("user", user);
            log.info("调用Dify工作流接口, url: {}, inputs: {}, user: {}, apiKey: {}", url, inputs, user, apiKey);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            // 创建HTTP请求实体
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            // 发送POST请求
            ResponseEntity<String> response = longResttemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            // 解析响应JSON
            JsonNode responseJson = objectMapper.readTree(response.getBody());
            JsonNode dataNode = responseJson.get("data");
            log.info("调用Dify工作流接口, response: {}", response.getBody());

            if (dataNode != null && dataNode.has("outputs")) {
                JsonNode jsonNode = dataNode.get("outputs").get("");
                String rawJsonStr = jsonNode.asText();
                // 2. 清理Markdown代码块标记
                String cleanedJson = rawJsonStr
                        .replaceAll("^```json\\s*", "")  // 移除开头的```json（忽略后续空白）
                        .replaceAll("\\s*```$", "")      // 移除结尾的```（忽略前面空白）
                        .trim();
                List<RuleCheckResult> ruleCheckResults = JSON.parseArray(cleanedJson, RuleCheckResult.class);
                return ruleCheckResults;
            } else {
                log.error("响应中未找到outputs字段, response: {}", response.getBody());
                throw new RuntimeException("响应中未找到outputs字段");
            }

        } catch (Exception e) {
            log.error("调用Dify工作流接口失败: {}", e.getMessage());
            throw new RuntimeException("调用Dify工作流接口失败: " + e.getMessage(), e);
        }
    }
}