package com.cnpc.shop.xiyu.service.impl;

import com.cnpc.shop.xiyu.service.InterfaceCallService;
import com.cnpc.shop.xiyu.utils.XyInterfaceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 获取西域token
 *
 * @author yangmingquan
 * @date 2024-11-14 15:45:47
 */
@Service
@RequiredArgsConstructor
public class InterfaceCallServiceImpl implements InterfaceCallService {

    private final StringRedisTemplate redisTemplate;

    @Override
    public String getXyToken() {
        String token = redisTemplate.opsForValue().get("xy_token");
        if (null == token) {
            token = XyInterfaceUtils.accessToken();
            redisTemplate.opsForValue().set("xy_token", token, 15, TimeUnit.HOURS);
        }
        return token;
    }
}