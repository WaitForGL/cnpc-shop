package com.cnpc.shop.workorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 转单记录表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Data
@TableName("tb_transfer_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "转单记录表")
public class TransferRecord extends Model<TransferRecord> {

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
     * 关联工单id
     */
    @ApiModelProperty(value="关联工单id")
    private Long workOrderId;

    /**
     * 转单人
     */
    @ApiModelProperty(value="转单人")
    private String transferRer;

    /**
     * 被转单人
     */
    @ApiModelProperty(value="被转单人")
    private String transferee;

    /**
     * 原工单类型
     */
    @ApiModelProperty(value="原工单类型")
    private String originalWorkOrderType;

    /**
     * 现工单类型
     */
    @ApiModelProperty(value="现工单类型")
    private String currentWorkOrderType;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

}
