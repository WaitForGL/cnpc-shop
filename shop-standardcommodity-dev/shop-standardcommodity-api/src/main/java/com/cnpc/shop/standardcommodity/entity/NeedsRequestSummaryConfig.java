package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 商品信息聚合配置表
 *
 * @author yangmingquan
 * @date 2025-01-07 09:02:57
 */
@Data
@TableName("tb_needs_request_summary_config")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商品信息聚合配置表")
public class NeedsRequestSummaryConfig extends Model<NeedsRequestSummaryConfig> {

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
     * 字段
     */
    @ApiModelProperty(value="字段")
    private String field;

    /**
     * 字段名称
     */
    @ApiModelProperty(value="字段名称")
    private String fieldName;

    /**
     * 字段驼峰映射
     */
    @ApiModelProperty(value="字段驼峰映射")
    private String fieldHump;

    /**
     * 字段所属表
     */
    @ApiModelProperty(value="字段所属表")
    private String belongTable;

    /**
     * 状态（0关闭 1打开）
     */
    @ApiModelProperty(value="状态（0关闭 1打开）")
    private String status;

}
