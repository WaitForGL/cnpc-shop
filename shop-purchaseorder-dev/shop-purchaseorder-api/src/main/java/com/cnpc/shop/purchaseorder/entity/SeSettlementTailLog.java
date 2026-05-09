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
 * 结算单尾差调整记录
 *
 * @author yangmingquan
 * @date 2025-09-02 15:22:23
 */
@Data
@TableName("tb_se_settlement_tail_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "结算单尾差调整记录")
public class SeSettlementTailLog extends Model<SeSettlementTailLog> {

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
     * 结算单编码
     */
    @ApiModelProperty(value="结算单编码")
    private String settlementCode;

    /**
     * 结算单名称
     */
    @ApiModelProperty(value="结算单名称")
    private String settlementName;

    /**
     * 尾差金额
     */
    @ApiModelProperty(value="尾差金额")
    private BigDecimal tailDifference;

    /**
     * 应收金额
     */
    @ApiModelProperty(value="应收金额")
    private BigDecimal amountReceivable;

    /**
     * 回款金额
     */
    @ApiModelProperty(value="回款金额")
    private BigDecimal retrieveMoneyTotal;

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

}
