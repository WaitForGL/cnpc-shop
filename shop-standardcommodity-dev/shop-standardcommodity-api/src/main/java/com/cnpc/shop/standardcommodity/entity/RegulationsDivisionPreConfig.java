package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 局级单位前置多级审核配置表-二级、三级单位
 *
 * @author yangmingquan
 * @date 2025-06-04 09:53:36
 */
@Data
@TableName("tb_regulations_division_pre_config")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "局级单位前置多级审核配置表-二级、三级单位")
public class RegulationsDivisionPreConfig extends Model<RegulationsDivisionPreConfig> {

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
     * 创建人中文名
     */
    @ApiModelProperty(value = "创建人中文名")
    private String createdByName;

    /**
     * 审核部门id
     */
    @ApiModelProperty(value="审核部门id")
    private Integer auditDeptId;

    /**
     * 审核部门名称
     */
    @ApiModelProperty(value="审核部门名称")
    private String auditDeptName;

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
}
