package com.cnpc.shop.mdgcode.service.mapping;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyCategory;

/**
 * 第三方商品分类管理表
 *
 * @author yangmingquan
 * @date 2024-12-24 08:32:23
 */
public interface ThirdPartyCategoryService extends IService<ThirdPartyCategory> {

    /**
     * 将对应来源的分类数据更新到redis
     * @param source 分类来源
     */
    void updateRedis(String source);
}
