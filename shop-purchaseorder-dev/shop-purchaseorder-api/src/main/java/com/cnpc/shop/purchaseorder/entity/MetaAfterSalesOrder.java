package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 订单的售后单
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
@Data
@TableName("tb_meta_after_sales_order")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单的售后单")
public class MetaAfterSalesOrder extends Model<MetaAfterSalesOrder> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value = "delFlag")
    private Integer delFlag;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "租户id", hidden = true)
    private Integer tenantId;

    /**
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value = "乐观锁")
    private Integer revision;

    /**
     * 售后来源表id+来源
     */
    @ApiModelProperty(value="售后来源表id+来源")
    private String sourceEcpSalesOrderId;

    /**
     * 订单号+来源
     */
    @ApiModelProperty(value="订单号+来源")
    private String sourceEcpOrderNo;

    /**
     * 订单编号
     */
    @ApiModelProperty(value="订单编号")
    private String orderNumber;

    /**
     * 售后单编号
     */
    @ApiModelProperty(value="售后单编号")
    private String salesOrderNumber;

    /**
     * 售后单类型：1.退货，2.换货
     */
    @ApiModelProperty(value="售后单类型：1.退货，2.换货")
    private String type;

    /**
     * 售后时间
     */
    @ApiModelProperty(value="售后时间")
    private LocalDateTime afterSalesTime;

    /**
     * 申请人
     */
    @ApiModelProperty(value="申请人")
    private String applicant;

    /**
     * 申请人手机号
     */
    @ApiModelProperty(value="申请人手机号")
    private String applicantMobile;

    /**
     * 申请人电话
     */
    @ApiModelProperty(value="申请人电话")
    private String applicantTel;

    /**
     * 申请原因
     */
    @ApiModelProperty(value="申请原因")
    private String applyReason;

    /**
     * 售后状态
     */
    @ApiModelProperty(value="售后状态")
    private String afterSalesStatus;

    /**
     * 售后单号+来源
     */
    @ApiModelProperty(value="售后单号+来源")
    private String sourceEcpSalesOrderNo;

    /**
     * 来源
     */
    @TableField(exist = false)
    @ApiModelProperty(value="来源")
    private String source;

}
