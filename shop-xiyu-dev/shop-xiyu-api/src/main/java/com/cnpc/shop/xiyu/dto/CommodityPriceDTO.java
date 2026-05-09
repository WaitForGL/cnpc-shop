package com.cnpc.shop.xiyu.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 西域-5.2.7 商品价格信息 DTO
 */
@Data
public class CommodityPriceDTO {
    /**
     * 商品编号
     */
    private String skuId;

    /**
     * 协议含税价格（保留2位小数）
     */
    private BigDecimal price;

    /**
     * 西域含税价格（保留2位小数）
     */
    private BigDecimal ecPrice;

    /**
     * 协议未税价格（保留2位小数）
     */
    private BigDecimal untaxedPrice;

    /**
     * 税率（百分制，如 13 代表13%）
     */
    private Integer tax;

    /**
     * 税率（小数，如 0.13 代表13%）
     */
    private String taxRate;

    /**
     * 折扣率
     */
    private String discountRate;
}