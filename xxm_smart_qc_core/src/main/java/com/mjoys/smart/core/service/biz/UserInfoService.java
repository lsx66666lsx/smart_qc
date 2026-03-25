package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.common.enums.ConditionEnum;
import com.mjoys.uac.common.pojo.PreUacUser;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserInfoService {
    /**
     * 如果当前角色只有质检员，只能看到自己的数据信息
     * @param user
     * @return
     */
    public Integer getUserPermission(PreUacUser user) {
        if (user == null || user.getRoles() == null || user.getRoles().isEmpty()) {
            return null;
        }

        List<Integer> roleList = user.getRoles().stream()
                .map(String::trim)
                .filter(role -> !role.isEmpty())
                .map(Integer::valueOf)
                .collect(Collectors.toList());

        // 如果存在 1、2、8，直接返回 null
        if (roleList.contains(ConditionEnum.UserRoleEnum.SUPER_ADMIN.getId()) ||
                roleList.contains(ConditionEnum.UserRoleEnum.PLATFORM_ADMIN.getId()) ||
                roleList.contains(ConditionEnum.UserRoleEnum.OPERATIONS_MANAGER.getId())) {
            return null;
        }

        // 如果存在 10001，返回 userId
        if (roleList.contains(ConditionEnum.UserRoleEnum.QC_INSPECTOR.getId())) {
            return user.getId();
        }

        return null;
    }
}
