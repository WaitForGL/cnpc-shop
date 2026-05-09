package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单核销流水表
 *
 * @author yangmingquan
 * @date 2025-06-20 10:04:06
 */
@Data
@TableName("tb_meta_verification_flow")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单核销流水表")
public class MetaVerificationFlow extends Model<MetaVerificationFlow> {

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
     * 流水回款总额
     */
    @ApiModelProperty(value="流水回款总额")
    private BigDecimal allAmount;

    /**
     * 当前流水核销金额
     */
    @ApiModelProperty(value="当前流水核销金额")
    private BigDecimal offAmount;

    /**
     * 回款银行
     */
    @ApiModelProperty(value="回款银行")
    private String bankName;

    /**
     * 回款流水
     */
    @ApiModelProperty(value="回款流水")
    private String bankSn;

    /**
     * 汇款单位
     */
    @ApiModelProperty(value="汇款单位")
    private String companyName;

    /**
     * 核销流水来源表id+来源
     */
    @ApiModelProperty(value="核销流水来源表id+来源")
    private String sourceEcpVerificationFlowId;

    /**
     * 订单号或发票编号+来源
     */
    @ApiModelProperty(value="订单号或发票编号+来源")
    private String sourceEcpVerificationNo;

}
