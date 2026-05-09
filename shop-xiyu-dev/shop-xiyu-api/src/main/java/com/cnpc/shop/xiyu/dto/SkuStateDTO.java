package com.cnpc.shop.xiyu.dto;

import lombok.Data;

/**
 * 西域-5.2.4 商品上下架状态 DTO
 */
@Data
public class SkuStateDTO {
    /**
     * 商品编号
     */
    private String sku;

    /**
     * 商品状态
     * 1：上架
     * 0：下架
     */
    private String state;
}