package com.cnpc.shop.workorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 工单流转记录表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Data
@TableName("tb_work_order_flow_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "工单流转记录表")
public class WorkOrderFlowLog extends Model<WorkOrderFlowLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键")
    private Long id;


    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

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
    @ApiModelProperty(value = "乐观锁")
    @Version
    private Integer revision;

    /**
     * 操作人
     */
    @ApiModelProperty(value="操作人")
    private String operator;

    /**
     * 操作内容
     */
    @ApiModelProperty(value="操作内容")
    private String operation;

    /**
     * 关联工单id
     */
    @ApiModelProperty(value="关联工单id")
    private Long workOrderId;

    /**
     * 整体工单状态 -1:已关单 1:待审核 2:已驳回 3:待处理 4:正在处理 5:已撤销 6:待客户确认 7:已完成 8.诉求执行中 9.诉求期到，投诉已生效
     * 问题工单状态：3:待处理 4:正在处理 6:待客户确认 7:已完成
     * 投诉工单状态：1:待审核 2:已驳回 3:待处理 4:正在处理 8.诉求执行中 9.诉求期到，投诉已生效 7:已完成（客户关单） -1:已关单(投诉专员确认不是投诉)
     */
    @ApiModelProperty(value="整体工单状态 -1:已关单 1:待审核 2:已驳回 3:待处理 4:正在处理 5:已撤销 6:待客户确认 7:已完成 8.诉求执行中 9.诉求期到，投诉已生效")
    private String workOrderStatus;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核时间")
    private LocalDateTime auditTime;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核人")
    private String auditUserName;

    /**
     * 审核人中文
     */
    @ApiModelProperty(value="审核人中文")
    private String auditUserFullName;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核备注")
    private String auditRemark;

    /**
     * 审核类型：1.通过，0.驳回
     */
    @ApiModelProperty(value="审核类型：1.通过，0.驳回")
    private String auditType;
}