package com.cnpc.shop.standardcommodity.dto.adjustevaluationreview;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author zjw
 * @description 添加商品到批次DTO
 * @date Created in 2025/02/18 16:16
 */
@Data
public class AdjustAddProductToBatchDTO {
    /**
     * 评审批次编号
     */
    @NotBlank(message = "评审批次编号不能为空")
    @ApiModelProperty(value = "评审批次编号")
    private String evaluationBatchCode;
    /**
     * 评审批次编号
     */
    @NotBlank(message = "评审批次名称不能为空")
    @ApiModelProperty(value = "评审批次名称")
    private String evaluationBatchName;
    /**
     * 添加的评审业务ids
     */
    @NotEmpty(message = "请选择业务数据！")
    @ApiModelProperty("评审业务ids")
    private List<Long> needsRequestIds;
}
