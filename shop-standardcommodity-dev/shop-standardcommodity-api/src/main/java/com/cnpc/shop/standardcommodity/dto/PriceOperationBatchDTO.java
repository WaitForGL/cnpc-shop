package com.cnpc.shop.standardcommodity.dto;

import com.cnpc.shop.standardcommodity.entity.PriceOperationBatchDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  定价批次DTO
 * @date Created in 2024/12/14 16:54
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class PriceOperationBatchDTO {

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
     * 审核意见
     */
    @ApiModelProperty(value = "审核意见")
    private String reviewComment;

    /**
     * 运营机构审核业务表-代办主键列表
     */
    @ApiModelProperty(value = "运营机构审核业务表-代办主键列表")
    private List<String> pendingIds;

    /**
     * 调价明细id列表
     */
    @ApiModelProperty(value = "调价明细id列表")
    private List<String> adjustDetailIds;

    /**
     * 定价商品明细
     */
    @ApiModelProperty(value = "定价商品明细")
    private List<PriceOperationBatchDetail> detailList;
}
