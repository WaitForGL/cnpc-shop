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
 * 对账审批记录表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Data
@TableName("tb_se_reconciliation_audit_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账审批记录表")
public class SeReconciliationAuditLog extends Model<SeReconciliationAuditLog> {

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
     * 对账订单表id
     */
    @ApiModelProperty(value="对账订单表id")
    private Long reconciliationOrderId;

    /**
     * 审核状态：0.初审驳回,1.初审通过,2.复审驳回,3.复审通过
     */
    @ApiModelProperty(value="审核状态：0.初审驳回,1.初审通过,2.复审驳回,3.复审通过")
    private String auditStatus;

    /**
     * 审核人
     */
    @ApiModelProperty(value="审核人")
    private String auditUsername;

    /**
     * 审核人全名
     */
    @ApiModelProperty(value="审核人全名")
    private String auditFullname;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核时间")
    private LocalDateTime auditTime;

    /**
     * 审核意见
     */
    @ApiModelProperty(value="审核意见")
    private String auditRemark;

    /**
     * 审核数量(人工取消订单的数量)
     */
    @ApiModelProperty(value="审核数量(人工取消订单的数量)")
    private BigDecimal auditNumber;

}
