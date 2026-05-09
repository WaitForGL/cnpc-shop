package com.cnpc.shop.standardcommodity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 采购品类审核组用户
 *
 * @author yangmingquan
 * @date 2025-10-12 12:02:02
 */
@Data
@ApiModel(value = "采购品类审核组用户")
public class InnerReviewTeamUserVO {

    /**
     * id
     */
    @ApiModelProperty(value="id")
    private Long id;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @ApiModelProperty(value="delFlag")
    private Integer delFlag;

    /**
     * 部门id
     */
    @ApiModelProperty(value="部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @ApiModelProperty(value="租户id",hidden=true)
    private Integer tenantId;

    /**
     * 乐观锁
     */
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
     * 权限:审核通过按钮显示：1.是，0.否
     */
    @ApiModelProperty(value="权限:审核通过按钮显示：1.是，0.否")
    private String authApprovedButtonVisible;

    /**
     * 权限:审核通过按钮别名
     */
    @ApiModelProperty(value="权限:审核通过按钮别名")
    private String authApprovedButtonLabel;

    /**
     * 权限:审核驳回按钮显示：1.是，0.否
     */
    @ApiModelProperty(value="权限:审核驳回按钮显示：1.是，0.否")
    private String authReturnedButtonVisible;

    /**
     * 权限:审核驳回按钮别名
     */
    @ApiModelProperty(value="权限:审核驳回按钮别名")
    private String authReturnedButtonLabel;

    /**
     * 权限:审核拒绝按钮显示：1.是，0.否
     */
    @ApiModelProperty(value="权限:审核拒绝按钮显示：1.是，0.否")
    private String authRejectedButtonVisible;

    /**
     * 权限:审核拒绝按钮别名
     */
    @ApiModelProperty(value="权限:审核拒绝按钮别名")
    private String authRejectedButtonLabel;

    /**
     * 是否是最大层级
     */
    @ApiModelProperty(value="是否是最大层级")
    private String whetherMaxLevel;
}
