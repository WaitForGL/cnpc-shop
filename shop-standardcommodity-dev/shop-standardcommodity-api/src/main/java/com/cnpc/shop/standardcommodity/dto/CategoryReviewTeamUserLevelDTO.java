package com.cnpc.shop.standardcommodity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author gongzhenhuan
 * @date 2025-02-19
 */
@Data
public class CategoryReviewTeamUserLevelDTO {
    /**
     * 审核层级
     */
    @ApiModelProperty(value="审核层级")
    private Integer reviewLevel;

    /**
     * 审核用户
     */
    @ApiModelProperty(value="审核用户")
    private List<CategoryReviewTeamUserDTO> categoryReviewTeamUserDTOS;

    /**
     * 权限:审核意见必填：1.是，0.否
     */
    @ApiModelProperty(value="权限:审核意见必填：1.是，0.否")
    private String authRequiredOpinions;

    /**
     * 层级审核权限
     */
    @ApiModelProperty(value="层级审核权限")
    private List<TeamLevelReviewAuthorityDTO> reviewAuthorityList;
}
