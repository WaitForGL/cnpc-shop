package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author liu2Yuan
 * @date 2026/1/7 16:52
 * @description: 商品竞价信息
 */
@Data
@TableName("tb_commodity_bidding_map")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商品竞价信息-替换表")
public class CommodityBiddingMap extends Model<CommodityBiddingMap> {

    /**
     * id
     */
    @TableId(type = IdType.NONE)
    private String id;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE, update = "now()")
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    @ApiModelProperty(value = "物资编码")
    private String materialCode;

    @ApiModelProperty(value = "云梦泽CNPC编码")
    private String cnpcMaterialCode;

    @ApiModelProperty(value = "A码")
    private String alphaCode;

    @ApiModelProperty(value = "商品名称")
    private String materialDescription;

    @ApiModelProperty(value = "单位")
    private String measurementUnit;

    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

    @ApiModelProperty(value = "电商编码")
    private String supplierSku;

    @ApiModelProperty(value = "基准价")
    private BigDecimal basePrice;

    @ApiModelProperty(value = "协议价")
    private BigDecimal agreedPrice;

    @ApiModelProperty(value = "批次")
    private String biddingBatch;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "物料编码（调价新申请）")
    private String adjustNewMaterialCode;

    @ApiModelProperty(value = "竞价状态")
    private String bidingStatus;

    @ApiModelProperty(value = "物资编码-替换后")
    private String materialCodeReplace;

    @ApiModelProperty(value = "云梦泽CNPC编码-替换后")
    private String cnpcMaterialCodeReplace;

    @ApiModelProperty(value = "A码-替换后")
    private String alphaCodeReplace;

    @ApiModelProperty(value = "商品名称-替换后")
    private String materialDescriptionReplace;

    @ApiModelProperty(value = "单位-替换后")
    private String measurementUnitReplace;
}
