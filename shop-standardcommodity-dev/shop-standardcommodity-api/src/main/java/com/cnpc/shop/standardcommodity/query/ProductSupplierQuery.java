package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

/**
 * @title: ProductSupplierQuery
 * @Author: wangyangyang
 * @Data: 2024/12/16 9:41
 * @Version 1.0
 */
@Getter
@Setter
@ToString
public class ProductSupplierQuery {

    /**
     * A码商品sku(物料编码)
     */
    @ApiModelProperty(value="A码商品sku(物料编码)")
    private String mdgSku;

    /**
     * 8位码商品sku(物料编码)
     */
    @ApiModelProperty(value="8位码商品sku(物料编码)")
    private String mdmSku;

    /**
     * 基准价格
     */
    @ApiModelProperty(value="基准价格")
    private BigDecimal standardPrice;

    /**
     * 供应商
     */
    @ApiModelProperty(value="供应商")
    private String supplier;

    /**
     * 竞价价格
     */
    @ApiModelProperty(value="竞价价格")
    private BigDecimal biddingPrice;

    /**
     * 竞价状态
     */
    @ApiModelProperty(value="竞价状态")
    private String biddingState;

    /**
     * 审批状态
     */
    @ApiModelProperty(value="审批状态")
    private String approvalState;

    /**
     * mdm（8位码）分类编码
     */
    @ApiModelProperty(value="mdm（8位码）分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @ApiModelProperty(value="mdm（8位码）分类名称")
    private String mdmCatName;

    /**
     * 批次名称
     */
    @ApiModelProperty(value="批次名称")
    private String batchName;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="是否下一页: 当前页 0 下一页 1")
    private String nxtPage;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="下一页索引")
    private List<Object> nextSearchAfter;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="当前页数量")
    private int size;

}
