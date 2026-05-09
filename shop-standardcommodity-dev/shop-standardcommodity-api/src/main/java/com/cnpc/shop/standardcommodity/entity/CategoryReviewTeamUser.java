package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 采购品类审核组用户
 *
 * @author yangmingquan
 * @date 2025-10-12 12:02:02
 */
@Data
@TableName("tb_category_review_team_user")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "采购品类审核组用户")
public class CategoryReviewTeamUser extends Model<CategoryReviewTeamUser> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="id")
    private Long id;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value="delFlag")
    private Integer delFlag;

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
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value="乐观锁")
    private Integer revision;

    /**
     * 审核组id
     */
    @ApiModelProperty(value="审核组id")
    private Long reviewTeamId;

    /**
     * 用户id
     */
    @ApiModelProperty(value="用户id")
    private Integer userId;

    /**
     * 员工编号
     */
    @ApiModelProperty(value="员工编号")
    private String userNumber;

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
     * 用户部门id
     */
    @ApiModelProperty(value="用户部门id")
    private Integer userDeptId;

    /**
     * 部门名称
     */
    @ApiModelProperty(value="部门名称")
    private String deptName;

    /**
     * 审核层级:默认1级
     */
    @ApiModelProperty(value="审核层级:默认1级")
    private Integer reviewLevel;

    /**
     * 权限:审核意见必填：1.是，0.否
     */
    @ApiModelProperty(value="权限:审核意见必填：1.是，0.否")
    private String authRequiredOpinions;

    /**
     * 1层.通过待处理
     */
    @ApiModelProperty(value="1层.通过待处理")
    private String firstButtonPendingLabel;

    /**
     * 1层.通过
     */
    @ApiModelProperty(value="1层.通过")
    private String firstButtonApproveLabel;

    /**
     * 1层.拒绝
     */
    @ApiModelProperty(value="1层.拒绝")
    private String firstButtonRejectedLabel;

    /**
     * 1层.驳回
     */
    @ApiModelProperty(value="1层.驳回")
    private String firstButtonReturnLabel;

    /**
     * 2层.通过
     */
    @ApiModelProperty(value="2层.通过")
    private String secondButtonApproveLabel;

    /**
     * 2层.驳回
     */
    @ApiModelProperty(value="2层.驳回")
    private String secondButtonReturnLabel;

    /**
     * 3层.同意
     */
    @ApiModelProperty(value="3层.同意")
    private String thirdButtonAgreeLabel;

    /**
     * 3层.不同意
     */
    @ApiModelProperty(value="3层.不同意")
    private String thirdButtonDisagreeLabel;

    /**
     * 审核组名称
     */
    @ApiModelProperty(value="审核组名称")
    @TableField(exist = false)
    private String teamName;
}
