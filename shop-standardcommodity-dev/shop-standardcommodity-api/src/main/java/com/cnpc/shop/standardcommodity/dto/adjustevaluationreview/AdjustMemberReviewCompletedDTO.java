package com.cnpc.shop.standardcommodity.dto.adjustevaluationreview;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author zjw
 * @description 管理小组成员评审完成DTO
 * @date Created in 2025/02/18 16:16
 */
@Data
public class AdjustMemberReviewCompletedDTO {
    /**
     * 评审批次编号
     */
    @NotBlank(message = "评审批次编号不能为空")
    @ApiModelProperty(value = "评审批次编号")
    private String evaluationBatchCode;
    /**
     * 评审批次意见
     */
    @ApiModelProperty("评审批次意见")
    private String suggestion;

}
