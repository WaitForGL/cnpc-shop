package com.cnpc.shop.standardcommodity.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CategoryReviewTeamUserDTO {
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
}
