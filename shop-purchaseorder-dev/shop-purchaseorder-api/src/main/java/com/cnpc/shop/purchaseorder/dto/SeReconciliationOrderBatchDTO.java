package com.cnpc.shop.purchaseorder.dto;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SeReconciliationOrderBatchDTO {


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
     * 对账批次号
     */
    @ApiModelProperty(value="对账批次号")
    private String reconciliationBatchCode;

    /**
     * 对账批名称
     */
    @ApiModelProperty(value="对账批名称")
    private String reconciliationBatchName;

    /**
     * 批次状态(-1.创建失败、0.创建中、1.创建完成)
     * 弃用批次状态(-1.创建失败、0.创建中、1.创建完成、2.审核中、3.已完成、4.已驳回)
     */
    @ApiModelProperty(value="批次状态(-1.创建失败、0.创建中、1.创建完成)")
    private String reconciliationStatus;

    /**
     * 对账批次备注
     */
    @ApiModelProperty(value="对账批次备注")
    private String reconciliationRemark;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 供应商code
     */
    @ApiModelProperty(value="供应商code")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 订单确认日期开始
     */
    @ApiModelProperty("订单确认日期开始")
    private LocalDate orderConfirmationDateStart;

    /**
     * 订单确认日期截止
     */
    @ApiModelProperty("订单确认日期截止")
    private LocalDate orderConfirmationDateEnd;

    /**
     * 概览
     */
    @TableField(exist = false)
    @ApiModelProperty(value="概览")
    private String overview;

    /**
     * 是否是审核标记
     */
    @TableField(exist = false)
    @ApiModelProperty(value="是否是审核标记")
    private String isAuditFlag;

    /**
     * 应收订单总金额
     */
    @TableField(exist = false)
    @ApiModelProperty(value="应收订单总金额")
    private BigDecimal receivableTotalOrderAmount;

    /**
     * 应收金额
     */
    @TableField(exist = false)
    @ApiModelProperty(value="应收金额")
    private BigDecimal receivableAmount;

    /**
     * 应收订单数量
     */
    @TableField(exist = false)
    @ApiModelProperty(value="应收订单数量")
    private int receivableNumber;

    /**
     * 删除审批用户名
     */
    @ApiModelProperty("删除审批用户名")
    private String deleteAuthorizer;

    /**
     * 删除审批用户名
     */
    @ApiModelProperty("删除审批用户名")
    private String deleteAuthorizerFullName;

    /**
     * 删除审批时间
     */
    @ApiModelProperty("删除审批时间")
    private LocalDateTime deleteAuthorizerTime;

    /**
     * 删除审批状态 0 待审批  1审批通过 2 审批驳回
     */
    @ApiModelProperty("删除审批状态 0 待审批  1审批通过 2 审批驳回")
    private String deleteAuthorizerStatus;

    /**
     * 删除驳回原因
     */
    @ApiModelProperty("删除驳回原因")
    private String deleteAuthorizerRejectReason;

    /**
     * 查询批次状态集合
     */
    @TableField(exist = false)
    @ApiModelProperty(value="查询批次状态集合")
    private List<String> eqReconciliationStatus;

}
