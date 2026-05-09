package com.cnpc.shop.thirdparty.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.thirdparty.api.dto.SearchParamDTO;
import com.cnpc.shop.thirdparty.api.entity.EsThirdPartyProduct;
import com.cnpc.shop.thirdparty.api.vo.SearchProductVo;

import java.util.List;

/**
 *
 *
 * @author yangmingquan
 * @date 2024-11-14 15:45:47
 */
public interface EsThirdPartyGoodsService {

    IPage<EsThirdPartyProduct> selectGoods(Page<EsThirdPartyProduct> page, EsThirdPartyProduct thirdPartyGoods);

    SearchProductVo search(SearchParamDTO searchParam);

    /**
     * 搜索词联想
     * @param keyword 搜索词
     * @return
     */
    List<String> searchSuggestion(String keyword);

    EsThirdPartyProduct getById(String id);

    /**
     * 相似商品搜索（根据商品名称搜索返回前三个）
     * @param productName 商品名称
     * @param excludedWareId 排除的商品sku
     * @return
     */
    List<EsThirdPartyProduct> similarProductSearch(String productName, String excludedWareId);
}
