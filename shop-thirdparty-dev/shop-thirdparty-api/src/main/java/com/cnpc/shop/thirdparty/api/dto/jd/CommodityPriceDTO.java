package com.cnpc.shop.thirdparty.api.dto.jd;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 商品分类信息
 *
 * @author zjw
 * @date 2024-11-05 08:35:38
 */
@Data
@Accessors(chain = true)
public class CommodityPriceDTO {
    /**
     * skuId
     */
    private String skuId;
    /**
     * 京东价。仅供参考。当此参数返回null或者返回值小于0时，表示暂无报价，建议客户前台不上架该SKU
     */
    private BigDecimal jdPrice;
    /**
     * 京东销售价（含税价下单模式时返回含税单价；未税价下单模式时返回未税单价）。当此参数返回"null"或者返回值小于0时，表示暂无报价，建议客户前台不上架该SKU
     */
    private BigDecimal price;
    /**
     * 价格描述
     */
    private String priceDesc;
    /**
     * 是否有促销限购，当前商品是否含有促销活动，当返回true时，需要配合【商品促销信息接口】查询对应的商品促销限购数量
     */
    private Boolean hasPromotion;
}
