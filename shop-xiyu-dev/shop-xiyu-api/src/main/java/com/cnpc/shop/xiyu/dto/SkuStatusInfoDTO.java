package com.cnpc.shop.xiyu.dto;

import lombok.Data;

/**
 * 西域-5.2.11 商品上下架审核反馈项 DTO
 */
@Data
public class SkuStatusInfoDTO {
    /**
     * 商品唯一标识
     */
    private String skuId;

    /**
     * 操作类型
     * 0：下架
     * 1：上架
     */
    private String type;

    /**
     * 审核状态
     * 0：驳回
     * 1：成功
     * 2：待审核
     */
    private String status;

    /**
     * 驳回原因（status=0 时必填）
     * 0：其他
     * 1：商品已上架
     * 2：商品类目异常
     * 3：商品详情字段缺失
     * 4：商品图片异常
     * 5：商品价格异常
     * 6：商品名称异常
     * 7：商品品牌异常
     * 8：商品货期异常
     */
    private String rejectiontype;

    /**
     * 原因备注（rejectiontype=0 时必填）
     */
    private String remark;

    /**
     * 来源
     * 0：西域
     * 1：客户
     */
    private String source;
}