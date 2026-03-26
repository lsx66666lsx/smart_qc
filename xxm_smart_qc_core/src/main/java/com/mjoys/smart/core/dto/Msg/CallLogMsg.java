package com.mjoys.smart.core.dto.Msg;

import cn.hutool.json.JSONObject;
import com.alibaba.fastjson2.annotation.JSONField;
import com.bes.enterprise.webtier.LifecycleState;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

//接收人工外呼数据
@Data
@Accessors(chain = true)
public class CallLogMsg {

    private Integer accountId;
    private String logId;

    private List<CallLog> data;

    @Data
    @Accessors(chain = true)
    public static class CallLog{
        private Integer id;
        private String crm_mobile;
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date call_time;
        private Integer call_status;
        private Integer call_duration;
        private String call_context;
        private String call_record_path;
        private Integer biz_id;
        private Integer cont_id;
        private Integer duration_of_ringing;
        private Integer call_type;
        private String seat_phone;
        private String pro_city;
        private String carried;
        private String outbound_number;
        private Long batchId;
        /**
         * 添加人工外呼回调新增字段
         */
        private Integer ai_dial_result_id;
        private String scene_num;
        private String scene_name;
        private String task_id;
        private String batch_name;
        private String task_detail_id;
        private Integer cust_source;
        private Integer data_source_type;
        private String bank_org;
        private String bank_org_name;
        private String original_seat_emp_num;
        private String original_seat_account;
        private String original_seat_name;
        private String follow_seat_emp_num;
        private String follow_seat_account;
        private String follow_seat_name;
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date pick_up_time;
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date hang_up_time;
        private JSONObject extra_info;
    }
}
