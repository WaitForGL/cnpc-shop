package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 调价-调价批次表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Data
@TableName("tb_adjust_batch")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "调价-调价批次表")
public class AdjustBatch extends Model<AdjustBatch> {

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
     * 调价批次序号
     */
    @ApiModelProperty(value="调价批次序号")
    private String batchCode;

    /**
     * 调价批次名称
     */
    @ApiModelProperty(value="调价批次名称")
    private String batchName;

    /**
     * 状态 -1创建失败 0创建中 1调价中 4待发布 5待确认 6调价完成
     */
    @ApiModelProperty(value="状态 -1创建失败 0创建中 1调价中 4待发布 5待确认 6调价完成")
    private String state;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 发布批次
     */
    @ApiModelProperty(value="发布批次")
    private String publishBatchCode;

    /**
     * 发布批次名称
     */
    @ApiModelProperty(value="发布批次名称")
    private String publishBatchName;

    /**
     * 未补充数量
     */
    @TableField(exist = false)
    @ApiModelProperty(value="未补充数量")
    private Integer noEncodingFlagNum;
}
