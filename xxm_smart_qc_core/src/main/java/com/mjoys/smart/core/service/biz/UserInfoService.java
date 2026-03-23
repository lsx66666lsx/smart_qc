package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.common.enums.ConditionEnum;
import com.mjoys.uac.common.pojo.PreUacUser;
import org.springframework.stereotype.Service;

@Service
public class UserInfoService {
    /**
     * 如果当前角色只有质检员，只能看到自己的数据信息
     * @param user
     * @return
     */
    public Integer getUserPermission(PreUacUser user) {
        if (user.getRoles().size()==1){
            if (user.getRoles().get(0).equals(String.valueOf(ConditionEnum.UserRoleEnum.QC_INSPECTOR.getId()))){
                return user.getId();
            }
        }
        return null;
    }
}
