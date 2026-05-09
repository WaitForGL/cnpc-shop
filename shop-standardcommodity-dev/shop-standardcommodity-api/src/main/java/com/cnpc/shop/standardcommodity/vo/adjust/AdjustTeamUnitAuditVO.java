package com.cnpc.shop.standardcommodity.vo.adjust;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author liu2Yuan
 * @date 2025/9/10 9:32
 * @description: 组长单位调价审核统计VO
 */
@Getter
@Setter
@ToString
public class AdjustTeamUnitAuditVO {

    @ApiModelProperty(value = "待审核数量")
    private Integer pendingReviewCount;

    @ApiModelProperty(value = "已审核数量")
    private Integer reviewedCount;

    @ApiModelProperty(value = "未提交数量")
    private Integer unSubmittedCount;
}
