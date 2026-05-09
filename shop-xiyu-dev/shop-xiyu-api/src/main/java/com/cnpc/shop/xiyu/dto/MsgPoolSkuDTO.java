package com.cnpc.shop.xiyu.dto;

import lombok.Data;

/**
 * 消息体：商品池变更 type=6
 */
@Data
public class MsgPoolSkuDTO {
    private String skuId;
    private String page_num;
    private String state; // 1添加 2删除
}