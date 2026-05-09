package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 流程审核记录表
 *
 * @author yangmingquan
 * @date 2024-12-10 10:59:36
 */
@Data
@TableName("tb_process_audit_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "流程审核记录表")
public class ProcessAuditRecord extends Model<ProcessAuditRecord> {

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
     * 业务表id
     */
    @ApiModelProperty(value="业务表id")
    private Long businessId;

    /**
     * 业务表名
     */
    @ApiModelProperty(value="业务表名")
    private String businessTable;

    /**
     * 流程名称
     */
    @ApiModelProperty(value="流程名称")
    private String processName;

    /**
     * 审核人
     */
    @ApiModelProperty(value="审核人")
    private String auditor;

    /**
     * 审核人全名
     */
    @ApiModelProperty(value="审核人全名")
    private String auditorFullName;

    /**
     * 审核人角色
     */
    @ApiModelProperty(value="审核人角色")
    private String auditUserRoleName;

    /**
     * 审核人id
     */
    @ApiModelProperty(value="审核人id")
    private Integer auditorUserId;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核时间")
    private LocalDateTime auditTime;

    /**
     * 审核状态
     */
    @ApiModelProperty(value="审核状态")
    private String auditStatus;

    /**
     * 审核状态名称
     */
    @ApiModelProperty(value="审核状态名称")
    private String auditStatusName;

    /**
     * 审核备注
     */
    @ApiModelProperty(value="审核备注")
    private String auditRemark;

    /**
     * 流程分段类型
     */
    @ApiModelProperty(value="流程分段类型")
    private Integer processType;

    /**
     * 审核组id
     */
    @ApiModelProperty(value="审核组id")
    private Long reviewTeamId;

    /**
     * 品类审核组
     */
    @ApiModelProperty(value="审核组名称")
    private String categoryReviewTeamName;

    /**
     * 审核单位名称
     */
    @ApiModelProperty(value="审核单位名称")
    @TableField(exist = false)
    private String auditCompanyName;

}
