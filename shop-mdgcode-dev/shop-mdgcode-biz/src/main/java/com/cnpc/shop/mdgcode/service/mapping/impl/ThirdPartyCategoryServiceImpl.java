package com.cnpc.shop.mdgcode.service.mapping.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyCategory;
import com.cnpc.shop.mdgcode.mapper.mapping.ThirdPartyCategoryMapper;
import com.cnpc.shop.mdgcode.service.mapping.ThirdPartyCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 第三方商品分类管理表
 *
 * @author yangmingquan
 * @date 2024-12-24 08:32:23
 */
@Service
@RequiredArgsConstructor
public class ThirdPartyCategoryServiceImpl extends ServiceImpl<ThirdPartyCategoryMapper, ThirdPartyCategory> implements ThirdPartyCategoryService {
    private final RedisTemplate<String, String> redisTemplate;

    private final ThirdPartyCategoryMapper thirdPartyCategoryMapper;

    @Override
    public void updateRedis(String source) {
        List<ThirdPartyCategory> list = thirdPartyCategoryMapper.selectList(Wrappers.<ThirdPartyCategory>lambdaQuery()
                .eq(ThirdPartyCategory::getSource, source)
                .eq(ThirdPartyCategory::getIsLeaf, "1"));
        String sourceKey = source + CategoryConstant.REDIS_KEY;
        Map<String, String> resultMap = list.stream().collect(Collectors.toMap(ThirdPartyCategory::getThirdPartyCategory, ThirdPartyCategory::getThirdPartyCategoryName));
        redisTemplate.delete(sourceKey);
        redisTemplate.opsForHash().putAll(sourceKey, resultMap);
    }
}
