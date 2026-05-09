package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  管理小组审批批次查询条件
 * @date Created in 2024/12/16 16:21
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class PriceOperationBatchPageQuery {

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
     * 11管理小组价格审核已提审 12管理小组价格审核已通过 13管理小组价格审核不通过
     */
    @ApiModelProperty(value="11管理小组价格审核已提审 12管理小组价格审核已通过 13管理小组价格审核不通过")
    private String priceBatchStatus;

    /**
     * 填报时间-开始范围
     */
    @ApiModelProperty(value = "填报时间-开始范围")
    private LocalDateTime submitTimeStart;

    /**
     * 填报时间-结束范围
     */
    @ApiModelProperty(value = "填报时间-结束范围")
    private LocalDateTime submitTimeEnd;

    /**
     * 批次id列表
     */
    @ApiModelProperty(value = "批次id列表")
    private List<String> ids;
}
