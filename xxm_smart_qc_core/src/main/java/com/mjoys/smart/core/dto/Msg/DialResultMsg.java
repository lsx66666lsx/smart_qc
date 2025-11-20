package com.mjoys.smart.core.dto.Msg;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.annotation.JSONField;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
//接收AI外呼数据
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class DialResultMsg {

    private Integer accountId;
    private String logId;

    private List<DialResult> data;

    @Data
    @EqualsAndHashCode(callSuper = false)
    @Accessors(chain = true)
    public static class DialResult {

        //场景id
        private Integer sceneId;

        //话术id
        private Integer robotId;

        //场景名称
        private String sceneName;

        //场景编号
        private String sceneNum;

        //任务id
        private String taskId;

        //任务明细id
        private String taskDetailId;

        //任务名称
        private String taskName;

        //批次id
        private String batchId;

        //批次名称
        private String batchName;

        //批次明细id
        private String batchDetailId;

        private String caller;

        private Integer dialId;

        //手机号
        private String phone;

        //机构号
        private String bankOrg;

        //机构名称
        private String bankOrgName;

        //直营坐席id
        private Integer followUserId;

        private String bankManager;

        private String tag;

        //拨打时间
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date dialTime;

        //接通时间
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date pickupTime;

        //挂断时间
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date hangupTime;

        //ai+坐席通话时长
        private Integer dialDuration;

        //坐席通话时长
        private Integer seatConversingDuration;

        private Integer ringDuration;

        //拨打状态编号(0,"未接通(未知原因)",1,"拨打成功",101,"无人接听",102,"空号",103,"停机",104,"无法接通",105,"占线/拒接",106,"留言",107,"关机")
        private Integer dialStatus;

        //拨打状态编号描述(0,"未接通(未知原因)",1,"拨打成功",101,"无人接听",102,"空号",103,"停机",104,"无法接通",105,"占线/拒接",106,"留言",107,"关机")
        private String dialStatusDesc;

        private String intentionClassifyDesc;

        private String intentionClassify;

        private Integer roundCount;

        @JSONField(serialize = false)
        private String extraInfoRaw;

        private String keyInteractInputs;

        private String callReordPath;

        private boolean isBlacklist;

        private JSONObject extraInfo;

        //通话类型 1 AI 2 AI转人工 3 人工主动介入
        private Integer callType;

        private List<ExecLog> execLogs;


        private Integer transferResult;


        public static final Optional<String> formatCallRecordPath(String phone, String callRecordPath, Date dialTime) {
            if (StringUtils.isNotBlank(phone) && StringUtils.isNotBlank(callRecordPath) && null != dialTime) {
                return Optional.of(String.format("/sound/%s/%s/%s.oga", new SimpleDateFormat("yyyyMMdd").format(dialTime), phone.substring(phone.length() - 2), callRecordPath));
            }
            return Optional.empty();
        }

        public void addExecLog(ExecLog execLog){
            if(null == execLogs){
                execLogs = Lists.newArrayList();
            }
            execLogs.add(execLog);
        }

        @Data
        @Accessors(chain = true)
        public static class ExecLog {

            private String content;
            private Long time;
            private boolean robot;
            private QaEntity qaEntity;
            private FlowNode flowNode;

            @Data
            @Accessors(chain = true)
            public static class QaEntity {
                private String qaName;
                private String intentionTag;
            }

            @Data
            @Accessors(chain = true)
            public static class FlowNode {
                private String nodeId;
                private boolean needHangup;
            }
        }
    }
}