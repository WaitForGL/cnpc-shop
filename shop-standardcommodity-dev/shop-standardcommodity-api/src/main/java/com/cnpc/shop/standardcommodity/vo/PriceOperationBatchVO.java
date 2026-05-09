package com.cnpc.shop.standardcommodity.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.standardcommodity.entity.PriceOperationBatchDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @author Created by liu2Yuan
 * @description 定价批次VO
 * @date Created in 2024/12/14 16:54
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class PriceOperationBatchVO {

    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private String id;

    /**
     * 1. 新增定价 2.调价
     */
    @ApiModelProperty(value="1. 新增定价 2.调价")
    private String type;

    /**
     * 定价批次code
     */
    @ApiModelProperty(value="定价批次code")
    private String priceBatchCode;

    /**
     * 定价批次code
     */
    @ApiModelProperty(value="定价批次code")
    private String priceBatchName;

    /**
     * 批次备注
     */
    @ApiModelProperty(value="批次备注")
    private String batchRemark;

    /**
     * 11管理小组价格审核已提审 12管理小组价格审核已通过
     */
    @ApiModelProperty(value="11管理小组价格审核已提审 12管理小组价格审核已通过")
    private String priceBatchStatus;

    /**
     * 填报时间
     */
    @ApiModelProperty(value = "填报时间")
    private LocalDateTime submitTime;

    /**
     * 审核人
     */
    @ApiModelProperty(value = "审核人")
    private String approver;

    /**
     * 审核时间
     */
    @ApiModelProperty(value = "审核时间")
    private LocalDateTime approveTime;

    /**
     * 审核意见
     */
    @ApiModelProperty(value = "审核意见")
    private String reviewComment;

    /**
     * 定价商品明细
     */
    @ApiModelProperty(value = "定价商品明细")
    private Page<PriceOperationBatchDetail> detailPage;
}
