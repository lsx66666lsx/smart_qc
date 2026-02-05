package com.mjoys.smart.core.config.auth;

import com.alibaba.fastjson2.JSONObject;
import com.mjoys.uac.common.constants.CacheKeyConstants;
import com.mjoys.uac.common.pojo.PreUacUser;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;



/**
 * @author wuyr
 */
@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {
    @Resource
    private RedissonClient redissonClient;

    public PreUacUser getAuthInfo(String token) {
        if (StringUtils.isBlank(token)) {
            return null;
        }
        String redisKey = CacheKeyConstants.AUTH_TOKEN_KEY + token;
        RBucket<String> bucket = redissonClient.getBucket(redisKey, StringCodec.INSTANCE);
        String value = bucket.get();
        if (StringUtils.isBlank(value)) {
            return null;
        }
        return JSONObject.parseObject(value, PreUacUser.class);
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        if (null == request) {
            return null;
        }
        String token = request.getHeader("Authorization");
        if (StringUtils.isNotEmpty(token)) {
            return getAuthInfo(token);
        }
        return null;
    }
}
