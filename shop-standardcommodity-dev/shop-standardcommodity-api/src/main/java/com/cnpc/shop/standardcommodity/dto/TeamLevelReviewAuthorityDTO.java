package com.cnpc.shop.standardcommodity.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeamLevelReviewAuthorityDTO {
    /**
     * 按钮:approved 通过，returned 驳回，rejected 拒绝
     */
    @ApiModelProperty(value="按钮:approved 通过，returned 驳回，rejected 拒绝")
    private String button;

    /**
     * 按钮别名
     */
    @ApiModelProperty(value="按钮别名")
    private String label;
}
