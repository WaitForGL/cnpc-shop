package com.cnpc.shop.admin.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 岗位表
 *
 * @author yangmingquan
 * @date 2021-09-26 16:26:26
 */
@Data
@TableName("sys_post")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "岗位表")
public class SysPost extends Model<SysPost> {

    private static final long serialVersionUID = 1L;

    /**
     * 乐观锁
     */
    @ApiModelProperty(value="乐观锁")
    private String revision;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建者")
    @TableField(fill = FieldFill.INSERT)
    private String createUser;


    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value="更新人")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 主键
     */
    @ApiModelProperty(value="主键")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 岗位编码
     */
    @ApiModelProperty(value="岗位编码")
    private String postCode;

    /**
     * 岗位名称
     */
    @ApiModelProperty(value="岗位名称")
    private String postName;

    /**
     * 职级
     */
    @ApiModelProperty("职级")
    private String level;

    /**
     * 岗位描述
     */
    @ApiModelProperty(value="岗位描述")
    private String postDetails;

    /**
     * 逻辑删除（0：未删除 1：已删除）
     */
    @ApiModelProperty(value="逻辑删除（0：未删除 1：已删除）")
    private String delFlag;

    /**
     * 租户Id
     */
    @ApiModelProperty(value="租户Id")
    private Integer tenantId;

    /**
     * 岗位标识
     */
    @ApiModelProperty(value="岗位标识（0：地区公司负责人 1：地区公司经办人 2：地区公司会计核算岗 3：地区公司领导 4：总公司负责人 5：总公司经办人 6.总公司会计核算岗 7：总公司领导 ）")
    private String postIdentification;
}
