package com.mjoys.smart.core.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mjoys.smart.feign.entity.ConditionGroup;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class SaveSmartQCRequest {
    private Integer id;
    private String ruleName;
    private String ruleDesc;
    @JsonProperty("tSpdbCustomerRuleConditionGroupList")
    private List<ConditionGroup> tSpdbCustomerRuleConditionGroupList;
}