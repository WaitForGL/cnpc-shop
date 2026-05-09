package com.cnpc.shop.admin.api.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @author shichaochao
 * ClassName:SysInChargeOf.java
 * date:2022-12-06 17:17
 * Description:
 */
@Setter
@Getter
@ToString
@ApiModel(value = "分管领导部门关系表")
@EqualsAndHashCode(callSuper = true)
public class SysInChargeOf extends Model<SysInChargeOf> {
    /**
     * 序列号
     */
    private static final long serialVersionUID = -8432690441604298079L;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;


    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 逻辑删除（0：未删除 1：已删除）
     */
    @ApiModelProperty(value = "逻辑删除（0：未删除 1：已删除）")
    private String delFlag;

    /**
     * 租户Id
     */
    @ApiModelProperty(value = "租户Id")
    private Integer tenantId;

    /**
     * 用户ID
     */
    @ApiModelProperty(value = "用户id")
    private Integer userId;

    /**
     * 部门ID
     */
    @ApiModelProperty(value = "部门id ,分个")
    private String deptIds;
}
