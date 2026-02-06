package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.common.enums.ConditionEnum;
import com.mjoys.uac.common.pojo.PreUacUser;
import org.springframework.stereotype.Service;

@Service
public class UserInfoService {
    public Integer getUserPermission(PreUacUser user) {
        if (user.getRoles().size()==1){
            if (user.getRoles().get(0).equals(String.valueOf(ConditionEnum.UserRoleEnum.DIRECT_SEAT.getId()))){
                return user.getId();
            }
        }
        return null;
    }
}
