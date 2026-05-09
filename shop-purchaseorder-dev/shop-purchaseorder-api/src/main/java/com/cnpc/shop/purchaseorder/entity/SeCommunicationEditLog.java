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
 * 订单对账状态（争议订单、人工取消订单）修改记录
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Data
@TableName("tb_se_communication_edit_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单对账状态（争议订单、人工取消订单）修改记录")
public class SeCommunicationEditLog extends Model<SeCommunicationEditLog> {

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
     * 订单对账状态:1.应收订单 2.售后订单(退款) 3.争议订单 4.人工取消订单
     */
    @ApiModelProperty(value="订单对账状态:1.应收订单 2.售后订单(退款) 3.争议订单 4.人工取消订单")
    private String reconciliationStatus;

    /**
     * 订单对账操作用户
     */
    @ApiModelProperty(value="订单对账操作用户")
    private String reconciliationUserName;

    /**
     * 订单对账操作用户中文
     */
    @ApiModelProperty(value="订单对账操作用户中文")
    private String reconciliationFullName;

    /**
     * 订单对账操作时间
     */
    @ApiModelProperty(value="订单对账操作时间")
    private LocalDateTime reconciliationTime;

    /**
     * 沟通类型
     */
    @ApiModelProperty(value="沟通类型")
    private String reconciliationCommunicationType;

    /**
     * 附件
     */
    @ApiModelProperty(value="附件")
    private String reconciliationFilePath;

    /**
     * 附件
     */
    @ApiModelProperty(value="附件")
    private String reconciliationFilePathName;

    /**
     * 对账订单表id
     */
    @ApiModelProperty(value="对账订单表id")
    private Long reconciliationOrderId;

    /**
     * 对账批次号
     */
    @ApiModelProperty(value="对账批次号")
    private String reconciliationBatchCode;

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
     * 对账操作处理意见
     */
    @ApiModelProperty(value="对账操作处理意见")
    private String reconciliationRemark;

    /**
     * 初始数量
     */
    @ApiModelProperty(value="初始数量")
    private BigDecimal initialQuantity;

    /**
     * 变化数量
     */
    @ApiModelProperty(value="变化数量")
    private BigDecimal changeQuantity;

    /**
     * 变更后数量
     */
    @ApiModelProperty(value="变更后数量")
    private BigDecimal afterChangeQuantity;

    /**
     * 操作类型：1.导入，2.运营设置，3.审批，4.匹配
     */
    @ApiModelProperty(value="操作类型：1.导入，2.运营设置，3.审批，4.匹配")
    private String operationType;

    /**
     * 匹配的云梦泽售后单ids
     */
    @ApiModelProperty(value="匹配的云梦泽售后单ids")
    private String matchYmzAftermarketIds;
}
