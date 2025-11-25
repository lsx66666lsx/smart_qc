package com.mjoys.smart.utils;

import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mjoys.smart.entity.AsrAnalyResult;
import com.mjoys.smart.entity.AsrProcessor;
import com.mjoys.smart.entity.CallRecord;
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

import java.util.ArrayList;
import java.util.List;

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

        //将列表进行合并后排序的逻辑（1）
        //获取用户和机器人的对话结果
//        JsonNode stampSents = responseJson.get("stamp_sents");
//        List<AsrAnalyResult> stampSentsResults = JSON.parseArray(stampSents.toString(), AsrAnalyResult.class);
//        JsonNode stampSentsChannelTwo = responseJson.get("stamp_sents_channel_two");
//        List<AsrAnalyResult> stampSentsChannelTwoResults = JSON.parseArray(stampSentsChannelTwo.toString(), AsrAnalyResult.class);
//        List<CallRecord> list = new ArrayList<>();
//        List<CallRecord> stampSentsResultsList = new ArrayList<>();
//        List<CallRecord> stampSentsChannelTwoResultsList = new ArrayList<>();
//        stampSentsResults.stream().forEach(asrAnalyResult -> {
//            stampSentsResultsList.add(new CallRecord().setCallContent(asrAnalyResult.getText_seg()).setRobot(false).setStart(asrAnalyResult.getStart()).setEnd(asrAnalyResult.getEnd()));
//        });
//        stampSentsChannelTwoResults.stream().forEach(asrAnalyResult -> {
//            stampSentsChannelTwoResultsList.add(new CallRecord().setCallContent(asrAnalyResult.getText_seg()).setRobot(true).setStart(asrAnalyResult.getStart()).setEnd(asrAnalyResult.getEnd()));
//        });
//        list.addAll(stampSentsResultsList);
//        list.addAll(stampSentsChannelTwoResultsList);
//        List<CallRecord> collect = list.stream().sorted((o1, o2) -> o1.getStart().compareTo(o2.getStart())).collect(Collectors.toList());
//        String result = JSON.toJSONString(collect);
        //先分别组装在进行合并的逻辑（2）
//        List<AsrAnalyResult> userAnalyResults = spliceStampTexts(stampSentsResults);
//        List<AsrAnalyResult> robotAnalyResults = spliceStampTexts(stampSentsChannelTwoResults);
//        String result = unionAnalyResult(userAnalyResults, robotAnalyResults);

        //第三种处理逻辑

        if (!StringUtils.isBlank(result)) {
            return result;
        } else {
            throw new RuntimeException("分析服务返回错误状态: " + response.getStatusCode());
        }
    }
    public String unionAnalyResult(List<AsrAnalyResult> userAnalyResults, List<AsrAnalyResult> robotAnalyResults) {
        List<CallRecord> callRecords = new ArrayList<>();
        int userIndex=0,robotIndex=0;
        for (int i=0;i<userAnalyResults.size()+robotAnalyResults.size();i++){
            AsrAnalyResult userAnalyResult;
            AsrAnalyResult robotAsrAnalyResult;
            if (robotIndex==robotAnalyResults.size()&&userIndex<userAnalyResults.size()){
                callRecords.add(new CallRecord().setCallContent(userAnalyResults.get(userIndex).getText_seg()).setRobot(false));
                userIndex++;
                continue;
            }else if (userIndex==userAnalyResults.size()&&robotIndex<robotAnalyResults.size()) {
                callRecords.add(new CallRecord().setCallContent(userAnalyResults.get(userIndex).getText_seg()).setRobot(true));
                robotIndex++;
                continue;
            }else if (userIndex==userAnalyResults.size()&&robotIndex==robotAnalyResults.size()){
                break;
            }
            userAnalyResult =userAnalyResults.get(userIndex);
            robotAsrAnalyResult = robotAnalyResults.get(robotIndex);
            if (robotIndex==0&&userIndex==0){
                callRecords.add(new CallRecord().setCallContent(robotAsrAnalyResult.getText_seg()).setRobot(true));
                callRecords.add(new CallRecord().setCallContent(userAnalyResult.getText_seg()).setRobot(false));
                robotIndex++;
                userIndex++;
                continue;
            }

            if (userAnalyResult.getStart()>=robotAsrAnalyResult.getStart()){
                callRecords.add(new CallRecord().setCallContent(robotAsrAnalyResult.getText_seg()).setRobot(true));
                robotIndex++;
            }else {
                callRecords.add(new CallRecord().setCallContent(userAnalyResult.getText_seg()).setRobot(false));
                userIndex++;
            }
        }
        return JSON.toJSONString(callRecords);
    }
    /**
     * 核心拼接方法：按规则处理单个StampSent列表
     * @param originalList 原始未拼接的列表
     * @return 拼接后的列表
     */
    private List<AsrAnalyResult> spliceStampTexts(List<AsrAnalyResult> originalList) {
        List<AsrAnalyResult> result = new ArrayList<>();
        if (originalList == null || originalList.isEmpty()) {
            return result;
        }

        // 步骤2：遍历排序后的列表，按规则拼接
        AsrAnalyResult currentSpliced = new AsrAnalyResult(); // 临时保存正在拼接的元素
        // 初始化第一个元素（深拷贝，避免修改原对象）
        AsrAnalyResult first = originalList.get(0);
        currentSpliced.setStart(first.getStart());
        currentSpliced.setEnd(first.getEnd());
        currentSpliced.setPunc(first.getPunc());
        currentSpliced.setText_seg(first.getText_seg());

        // 从第二个元素开始遍历
        for (int i = 1; i < originalList.size(); i++) {
            AsrAnalyResult next = originalList.get(i);

            int i1 = currentSpliced.getEnd().intValue();
            int i2= next.getStart().intValue();
            // 判定2：若当前拼接元素的end == 下一个元素的start，触发拼接
            if (next.getText_seg().contains("停 顿")||i1 == i2) {
                // 拼接文本（保留原空格格式，用空格连接）
                String newText = currentSpliced.getText_seg() + currentSpliced.getPunc() + next.getText_seg();
                currentSpliced.setText_seg(newText);
                // 更新end为下一个元素的end
                currentSpliced.setEnd(next.getEnd());
                // 标点取最后一个元素的（可选，此处保留原逻辑）
                currentSpliced.setPunc(next.getPunc());

                // 判定3：无法拼接（end≠start或start>end），加入结果后重置current
            } else {
                result.add(copyStampSent(currentSpliced));
                currentSpliced = copyStampSent(next);
            }
            // 判定：若下一个元素自身start>end，直接终止当前拼接，加入结果后更新current
            if (next.getStart() > next.getEnd()) {
                result.add(copyStampSent(currentSpliced));
                currentSpliced = copyStampSent(originalList.get(++i));      // 重置为当前异常元素
            }
        }

        // 步骤3：加入最后一个正在拼接的元素
        result.add(currentSpliced);
        return result;
    }
    private static AsrAnalyResult copyStampSent(AsrAnalyResult source) {
        AsrAnalyResult copy = new AsrAnalyResult();
        copy.setStart(source.getStart());
        copy.setEnd(source.getEnd());
        copy.setPunc(source.getPunc());
        copy.setText_seg(source.getText_seg());
        return copy;
    }
}
