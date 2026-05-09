package com.cnpc.shop.thirdparty.api.dto.jd;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 查询单个商品池下的商品列表
 *
 * @author zjw
 * @date 2024-11-05 08:35:38
 */
@Data
@Accessors(chain = true)
public class CommodityPoolSkuPageDTO {
    /**
     * 剩余页数,如果=0，表示该池子已查完
     */
    private Integer remainPage;
    /**
     * skuId集合
     */
    private List<Long> skus;
    /**
     * 在下一次查询时使用（偏移量）
     */
    private Long offset;
}
