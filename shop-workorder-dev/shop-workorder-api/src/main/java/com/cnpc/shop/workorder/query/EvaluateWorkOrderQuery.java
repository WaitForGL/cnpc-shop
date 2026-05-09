package com.cnpc.shop.workorder.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @title: EngineerQuery
 * @Author: wangyangyang
 * @Data: 2025/4/21 19:24
 * @Version 1.0
 */
@Data
public class EvaluateWorkOrderQuery {
    /**
     * 工单id
     */
    @NotNull(message = "工单不能为空")
    @ApiModelProperty(value="工单id")
    private Long workOrderId;

    /**
     * 评价内容
     */
    @NotBlank(message = "请输入评价内容")
    @ApiModelProperty(value="评价内容")
    private String evaluationContent;

    /**
     * 评价星级 / 评分
     */
    @ApiModelProperty(value="评价星级 / 评分")
    private Integer ratingScore;
}