package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 定价调价批次
 *
 * @author yangmingquan
 * @date 2024-12-14 16:46:03
 */
@Data
@TableName("tb_price_operation_batch")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "定价调价批次")
public class PriceOperationBatch extends Model<PriceOperationBatch> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 创建人名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "创建人名称")
    private String createdByName;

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
     * 1. 新增定价 2.调价
     */
    @ApiModelProperty(value="1. 新增定价 2.调价")
    private String type;

    /**
     * 定价批次code
     */
    @ApiModelProperty(value="定价批次code")
    private String priceBatchCode;

    /**
     * 定价批次code
     */
    @ApiModelProperty(value="定价批次code")
    private String priceBatchName;

    /**
     * 批次备注
     */
    @ApiModelProperty(value="批次备注")
    private String batchRemark;

    /**
     * 11管理小组价格审核已提审 12管理小组价格审核已通过 13管理小组价格审核不通过
     */
    @ApiModelProperty(value="11管理小组价格审核已提审 12管理小组价格审核已通过 13管理小组价格审核不通过")
    private String priceBatchStatus;

    /**
     * 填报时间
     */
    @ApiModelProperty(value = "填报时间")
    private LocalDateTime submitTime;

    /**
     * 审核人
     */
    @ApiModelProperty(value = "审核人")
    private String approver;

    /**
     * 审核时间
     */
    @ApiModelProperty(value = "审核时间")
    private LocalDateTime approveTime;

    /**
     * 审核意见
     */
    @ApiModelProperty(value = "审核意见")
    private String reviewComment;
}
