package com.cnpc.shop.standardcommodity.dto.adjustevaluationreview;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author zjw
 * @description 创建评审DTO
 * @date Created in 2025/02/18 16:16
 */
@Data
public class AdjustManagementGroupBatchPageQueryDTO {
    /**
     * 评审批次编号
     */
    @ApiModelProperty(value = "评审批次编号")
    private String evaluationBatchCode;

    /**
     * 评审批次名称
     */
    @ApiModelProperty(value = "评审批次名称")
    private String evaluationBatchName;


    /**
     * 管理小组列表：未评审.0 已评审.1
     */
    @ApiModelProperty("管理小组列表：未评审.0 已评审.1")
    private String listState;
}
