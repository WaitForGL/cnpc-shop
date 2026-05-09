package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 评审批次成员表
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:35
 */
@Data
@TableName("tb_evaluation_batch_member")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "评审批次成员表")
public class EvaluationBatchMember extends Model<EvaluationBatchMember> {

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
     * 评审批次
     */
    @ApiModelProperty(value="评审批次")
    private String evaluationBatchCode;

    /**
     * 用户id
     */
    @ApiModelProperty(value="用户id")
    private Integer userId;

    /**
     * 用户名
     */
    @ApiModelProperty(value="用户名")
    private String userName;

    /**
     * 用户中文名
     */
    @ApiModelProperty(value="用户中文名")
    private String userFullName;

    /**
     * 部门id
     */
    @ApiModelProperty(value="部门id")
    private Integer memberDeptId;

    /**
     * 部门名称
     */
    @ApiModelProperty(value="部门名称")
    private String memberDeptName;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号")
    private String memberPhone;

    /**
     * 员工编号
     */
    @ApiModelProperty(value = "员工编号")
    private String memberUserNumber;

    /**
     * 邮箱
     */
    @ApiModelProperty(value = "邮箱")
    private String memberEmail;

    /**
     * 专家意见
     */
    @ApiModelProperty(value = "专家对评审批次意见")
    private String suggestion;

    /**
     * 评审状态：0.评审未完成，1.评审已完成
     */
    @ApiModelProperty(value = "评审状态：0.评审未完成，1.评审已完成")
    private String reviewStatus;

    /**
     * 评审批次完成时间
     */
    @ApiModelProperty(value = "评审批次完成时间")
    private LocalDateTime suggestionTime;

}