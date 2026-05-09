package com.cnpc.shop.xiyu.dto;

import lombok.Data;

import java.util.List;

/**
 * 西域-5.2.5 商品所有图片信息 DTO
 */
@Data
public class SkuImageDTO {
    /**
     * 商品编号
     */
    private String sku;

    /**
     * 商品图片列表
     */
    private List<SkuPicDTO> skuPic;
}