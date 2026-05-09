package com.cnpc.shop.xiyu.dto;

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
     * 总页数
     */
    private Integer pageCount;
    /**
     * skuId集合
     */
    private List<String> skuIds;
}
