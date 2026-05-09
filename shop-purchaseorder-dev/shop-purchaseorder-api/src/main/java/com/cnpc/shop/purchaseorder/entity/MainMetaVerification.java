package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单核销主表
 *
 * @author yangmingquan
 * @date 2025-06-20 10:04:06
 */
@Data
@TableName("tb_main_meta_verification")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单核销主表")
public class MainMetaVerification extends Model<MainMetaVerification> {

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
     * 核销状态：0未核销 1部分核销 2已核销
     */
    @ApiModelProperty(value="核销状态：0未核销 1部分核销 2已核销")
    private String writeOffStatus;

    /**
     * 订单编号列表
     */
    @ApiModelProperty(value="订单编号列表")
    private String orderNumbers;

    /**
     * 关联发票编号列表
     */
    @ApiModelProperty(value="关联发票编号列表")
    private String invoiceNos;

    /**
     * 可结账金额
     */
    @ApiModelProperty(value="可结账金额")
    private BigDecimal checkableAmount;

    /**
     * 已核销金额
     */
    @ApiModelProperty(value="已核销金额")
    private BigDecimal verifiableAmount;

    /**
     * 类型：0以订单为主，1以发票为主
     */
    @ApiModelProperty(value="类型：0以订单为主，1以发票为主")
    private String type;

    /**
     * 订单号或发票编号+来源
     */
    @ApiModelProperty(value="订单号或发票编号+来源")
    private String associatedIdentifier;

    /**
     * 核销来源表id+来源
     */
    @ApiModelProperty(value="核销来源表id+来源")
    private String sourceEcpVerificationId;

    /**
     * 核销银行流水
     */
    @TableField(exist = false)
    @ApiModelProperty(value="核销银行流水")
    private List<MetaVerificationFlow> metaVerificationFlows;

}
