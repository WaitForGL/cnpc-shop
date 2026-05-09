package com.cnpc.shop.mdgcode.service.mapping;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.mdgcode.dto.mapping.ProductClassMapParams;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyCategory;

import java.util.List;

/**
 * 商品分类
 *
 * @author yangmingquan
 * @date 2024-11-14 09:56:41
 */
public interface ProductClassService {

    Page getMdgCodePage(Page<ThirdPartyCategory> page, ProductClassMapParams productClassMapParams);

    Page getMdmCodePage(Page<ThirdPartyCategory> page, ProductClassMapParams productClassMapParams);

    /**
     * 获取分类对应的京东品类编码List
     * @param categoryDTO
     * @return
     */
    List<String> queryThirdPartyCategoryMapping(StandardCategoryDTO categoryDTO);
}
