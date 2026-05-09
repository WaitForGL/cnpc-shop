package com.cnpc.shop.workorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 工单类别表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Data
@TableName("tb_work_order_type")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "工单类别表")
public class WorkOrderType extends Model<WorkOrderType> {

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
     * 工单类别名称
     */
    @ApiModelProperty(value="工单类别名称")
    private String typeName;

    /**
     * logo文件地址
     */
    @ApiModelProperty(value="logo文件地址")
    private String logoImageUrl;

    /**
     * logo文件名称
     */
    @ApiModelProperty(value="logo文件名称")
    private String logoImageName;

    /**
     * 描述
     */
    @ApiModelProperty(value="描述")
    private String remark;

    /**
     * 层级
     */
    @ApiModelProperty(value="层级")
    private String level;

    /**
     * 父级id
     */
    @ApiModelProperty(value="父级id")
    private Long parentId;

    /**
     * 状态1:启用 2:禁用
     */
    @ApiModelProperty(value="状态1:启用 2:禁用")
    private String status;

    /**
     * 是否可转投诉1：可转投诉 2：不可转投诉
     */
    @ApiModelProperty(value="是否可转投诉1：可转投诉 2：不可转投诉")
    private String isTransferableComplaint;

}
