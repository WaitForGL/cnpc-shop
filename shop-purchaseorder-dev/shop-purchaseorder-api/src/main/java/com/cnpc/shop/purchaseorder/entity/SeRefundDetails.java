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
 * 退款单明细
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@Data
@TableName("tb_se_refund_details")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "退款单明细")
public class SeRefundDetails extends Model<SeRefundDetails> {

    private static final long serialVersionUID = 1L;

    
    /**
     * 删除标识
     */
    @TableLogic
    @ApiModelProperty(value="删除标识")
    private Integer delFlag;

    /**
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value="乐观锁")
    private Integer revision;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE, update = "now()")
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * 主键Id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键Id")
    private Long id;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="租户id",hidden=true)
    private Integer tenantId;

    /**
     * 退款单id
     */
    @ApiModelProperty(value="退款单id")
    private Long refundId;

    /**
     * 退款单编码
     */
    @ApiModelProperty(value="退款单编码")
    private String refundCode;

    /**
     * 退款单名称
     */
    @ApiModelProperty(value="退款单名称")
    private String refundName;

    /**
     * 结算单id
     */
    @ApiModelProperty(value="结算单id")
    private String settlementId;

    /**
     * 订单Id
     */
    @ApiModelProperty(value="订单Id")
    private Long purchaseOrderId;

    /**
     * 采购订单编号
     */
    @ApiModelProperty(value="采购订单编号")
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @ApiModelProperty(value="行项目号")
    private String lineItemNo;

    /**
     * 物料描述
     */
    @ApiModelProperty(value="物料描述")
    private String materialDescription;

    /**
     * 退货数量
     */
    @ApiModelProperty(value="退货数量")
    private BigDecimal refundNum;

    /**
     * 退款金额
     */
    @ApiModelProperty(value="退款金额")
    private BigDecimal refundAmount;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 更新人姓名
     */
    @ApiModelProperty(value="更新人姓名")
    private String updatedByFullName;

    /**
     * 供应商编码
     */
    @TableField(exist = false)
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 结算单编码
     */
    @TableField(exist = false)
    @ApiModelProperty(value="结算单编码")
    private String settlementCode;

    /**
     * 结算单名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value="结算单名称")
    private String settlementName;

    /**
     * 含税单价
     */
    @TableField(exist = false)
    @ApiModelProperty(value="含税单价")
    private BigDecimal taxIncludedUnitPrice;
}
