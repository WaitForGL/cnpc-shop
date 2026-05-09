package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:35
 */
@Data
@TableName("tb_needs_request_merge")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "")
public class NeedsRequestMerge extends Model<NeedsRequestMerge> {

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
     * 合并级别 1采购管理员合并 2运营专员初次合并 3运营专员报审合并
     */
    @ApiModelProperty(value="合并级别 1采购管理员合并 2运营专员初次合并 3运营专员报审合并")
    private Integer mergeLevel;

    /**
     * 最终提报id
     */
    @ApiModelProperty(value="最终提报id")
    private Long mainNeedRequestId;

    /**
     * 被合并提报id
     */
    @ApiModelProperty(value="被合并提报id")
    private Long mergedNeedRequestId;

    /**
     * 创建人全名
     */
    @ApiModelProperty(value="创建人全名")
    private String createdByFullName;

}
