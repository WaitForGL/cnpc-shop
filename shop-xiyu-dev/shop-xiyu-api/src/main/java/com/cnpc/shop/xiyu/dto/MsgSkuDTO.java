package com.cnpc.shop.xiyu.dto;

import lombok.Data;

/**
 * 消息体：SKU变更（价格2/上下架4/商品信息16）
 */
@Data
public class MsgSkuDTO {
    private String skuId;
}