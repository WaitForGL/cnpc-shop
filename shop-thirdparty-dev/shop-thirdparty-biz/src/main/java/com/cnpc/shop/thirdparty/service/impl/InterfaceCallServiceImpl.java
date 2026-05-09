package com.cnpc.shop.thirdparty.service.impl;

import com.cnpc.shop.thirdparty.service.InterfaceCallService;
import com.cnpc.shop.thirdparty.util.JdInterfaceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 *
 *
 * @author yangmingquan
 * @date 2024-11-14 15:45:47
 */
@Service
@RequiredArgsConstructor
public class InterfaceCallServiceImpl implements InterfaceCallService {

    private final StringRedisTemplate redisTemplate;

    @Override
    public String getJdToken() {
        String token = redisTemplate.opsForValue().get("jd_token");
        if (null == token) {
            token = JdInterfaceUtils.accessToken();
            redisTemplate.opsForValue().set("jd_token", token, 15, TimeUnit.HOURS);
        }
        return token;
    }
}
