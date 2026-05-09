package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 调价-评审批次表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Data
@TableName("tb_adjust_evaluation_batch")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "调价-评审批次表")
public class AdjustEvaluationBatch extends Model<AdjustEvaluationBatch> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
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
     * 评审批次序号
     */
    @ApiModelProperty(value="评审批次序号")
    private String evaluationBatchCode;

    /**
     * 评审批次名称
     */
    @ApiModelProperty(value="评审批次名称")
    private String evaluationBatchName;

    /**
     * 状态 0.待评审 1评审中 2会审中 3完成
     */
    @ApiModelProperty(value="状态 0.待评审 1评审中 2会审中 3完成")
    private String state;

    @ApiModelProperty("评审时间")
    private LocalDateTime evaluationTime;

    /**
     * 调价批次号
     */
    @TableField(exist = false)
    @ApiModelProperty(value="调价批次号")
    private String adjustBatchCode;

    /**
     * 创建人
     */
    @TableField(exist = false)
    @ApiModelProperty(value="创建人姓名")
    private String createdByName;
}
