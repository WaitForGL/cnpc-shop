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
 * 结算单关联订单行项目
 *
 * @author yangmingquan
 * @date 2025-08-11 16:53:42
 */
@Data
@TableName("tb_se_settlement_order_map")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "结算单关联订单行项目")
public class SeSettlementOrderMap extends Model<SeSettlementOrderMap> {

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
     * 结算单id
     */
    @ApiModelProperty(value="结算单id")
    private Long settlementId;

    /**
     * 订单主键
     */
    @ApiModelProperty(value="订单主键")
    private Long purchaseOrderId;

    /**
     * 批次Id
     */
    @ApiModelProperty(value="批次Id")
    private Long reconciliationBatchId;

    /**
     * 结算数量
     */
    @ApiModelProperty(value="结算数量")
    private BigDecimal settleNum;

    /**
     * 结算金额
     */
    @ApiModelProperty(value="结算金额")
    private BigDecimal settleMoney;

}
