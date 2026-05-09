package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 结算单订单关联表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Data
@TableName("tb_meta_statement_order")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "结算单订单关联表")
public class MetaStatementOrder extends Model<MetaStatementOrder> {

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
     * 结算单来源的表id+来源
     */
    @ApiModelProperty(value = "结算单来源的表id+来源")
    private String sourceEcpStatementId;

    /**
     * 订单来源表id+来源
     */
    @ApiModelProperty(value = "订单来源表id+来源")
    private String sourceEcpOrderId;

    /**
     * 结算单号
     */
    @ApiModelProperty(value = "结算单号")
    private String billNo;

    /**
     * 订单号
     */
    @ApiModelProperty(value = "订单号")
    private String orderId;

}
