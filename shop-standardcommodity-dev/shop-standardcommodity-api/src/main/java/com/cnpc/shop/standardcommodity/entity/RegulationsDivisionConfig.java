package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 局级单位多级审核配置表
 *
 * @author yangmingquan
 * @date 2025-06-04 09:53:36
 */
@Data
@TableName("tb_regulations_division_config")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "局级单位多级审核配置表")
public class RegulationsDivisionConfig extends Model<RegulationsDivisionConfig> {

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
     * 创建人
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "创建人中文名")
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
     * 局级单位id(需要局级单位多级审核的部门)
     */
    @ApiModelProperty(value="局级单位id(需要局级单位多级审核的部门)")
    private Integer regulationsDeptId;

    /**
     * 局级单位名称(需要局级单位多级审核的部门)
     */
    @ApiModelProperty(value="局级单位名称(需要局级单位多级审核的部门)")
    private String regulationsDeptName;

    /**
     * 审核用户名以,分隔
     */
    @ApiModelProperty(value="审核用户名以,分隔")
    private String auditUserNames;

    /**
     * 审核用户名以,分隔
     */
    @ApiModelProperty(value="审核用户中文名以,分隔")
    private String auditUserFullNames;

    /**
     * 审核层级(从2级开始)
     */
    @ApiModelProperty(value="审核层级(从2级开始)")
    private Integer level;

}
