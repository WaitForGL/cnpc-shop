package com.cnpc.shop.standardcommodity.dto.adjustevaluationreview;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author zjw
 * @description
 * @date Created in 2025/02/18 16:16
 */
@Data
public class AdjustManagemenGoodsDTO {
    /**
     * 评审批次编号
     */
    @ApiModelProperty(value = "评审批次编号")
    private Long id;

    /**
     * 调价评审批次内编号
     */
    @ApiModelProperty(value="调价评审批次内编号")
    private Integer evaluationInBatchNo;

    /**
     * 调价评审最终状态:0.下架，1.上架
     */
    @ApiModelProperty(value="调价评审最终状态:0.下架，1.上架")
    private String evaluationState;

    /**
     * 调价评审意见
     */
    @ApiModelProperty(value="调价评审意见")
    private String evaluationRemark;

    /**
     * 调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他
     */
    @ApiModelProperty(value="调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他")
    private String evaluationDelistingRemark;

    /**
     * 调价评审时间
     */
    @ApiModelProperty(value="调价评审时间")
    private LocalDateTime evaluationTime;
}
