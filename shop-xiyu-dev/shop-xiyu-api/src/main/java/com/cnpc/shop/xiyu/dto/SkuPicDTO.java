package com.cnpc.shop.xiyu.dto;

import lombok.Data;

/**
 * 西域商品图片实体
 */
@Data
public class SkuPicDTO {
    /**
     * 图片地址（大图,中图,小图 逗号分隔）
     */
    private String path;

    /**
     * 是否主图 1=是 0=否
     */
    private Integer isPrimary;

    /**
     * 排序
     */
    private Integer orderSort;
}