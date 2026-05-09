package com.cnpc.shop.standardcommodity.entity.es;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.IndexId;
import org.dromara.easyes.annotation.IndexName;
import org.dromara.easyes.annotation.Settings;
import org.dromara.easyes.annotation.rely.FieldType;
import org.dromara.easyes.annotation.rely.IdType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 中石油标准商品供应商竞价
 *
 * @author yangmingquan
 * @date 2024-12-03 14:30:10
 */
@Data
@ApiModel(value = "中石油标准商品供应商竞价")
@IndexName(value = "cnpc_product_supplier_bidding")
@Settings(shardsNum = 6, replicasNum = 1)
public class CnpcProductSupplierBidding {

    /**
     * id
     */
    @IndexId(type = IdType.NONE)
    @ApiModelProperty(value = "id")
    private String id;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @IndexField(fieldType = FieldType.DATE)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @IndexField(fieldType = FieldType.DATE)
    private LocalDateTime updatedTime;

    /**
     * 商品id
     */
    @ApiModelProperty(value="商品id")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String productId;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value="商品属性：商品名称")
    private String prodInfoName;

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
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value="mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value="mdg（A码）分类名称")
    private String mdgCatName;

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
     * 基准价格
     */
    @ApiModelProperty(value="基准价格")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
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
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal biddingPrice;

    /**
     * 竞价状态
     */
    @ApiModelProperty(value="竞价状态")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String biddingState;

    /**
     * 审批状态
     */
    @ApiModelProperty(value="审批状态")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String approvalState;

    /**
     * 批次名称
     */
    @ApiModelProperty(value="批次名称")
    private String batchName;

    /**
     * 是否为最近一次竞价数据 0不是 1是
     */
    @ApiModelProperty(value="是否为最近一次竞价数据 0不是 1是")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String latest;
}
