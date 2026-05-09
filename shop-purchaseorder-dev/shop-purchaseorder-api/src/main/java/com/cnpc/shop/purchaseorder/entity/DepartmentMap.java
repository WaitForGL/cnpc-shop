package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 部门与编号关联表
 *
 * @author yangmingquan
 * @date 2025-05-23 14:00:11
 */
@Data
@TableName("tb_department_map")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "部门与编号关联表")
public class DepartmentMap extends Model<DepartmentMap> {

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
    private String id;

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
     * 部门id
     */
    @ApiModelProperty(value="部门id")
    private Integer departmentId;

    /**
     * 部门名称
     */
    @ApiModelProperty(value="部门名称")
    private String departmentName;

    /**
     * 地区公司简称
     */
    @ApiModelProperty(value="地区公司简称")
    private String deptAbbreviationName;

    /**
     * 关联编号
     */
    @ApiModelProperty(value="关联编号")
    private String relatedCode;

    /**
     * 关联名称
     */
    @ApiModelProperty(value="关联名称")
    private String relatedName;

    /**
     * 类型(1:物采2.0 2:云梦泽)
     */
    @ApiModelProperty(value="类型(1:物采2.0 2:云梦泽)")
    private String type;

}
