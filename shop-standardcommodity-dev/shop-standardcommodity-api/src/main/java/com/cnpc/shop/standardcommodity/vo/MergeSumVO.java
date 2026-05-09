package com.cnpc.shop.standardcommodity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description  批次内合并数量
 * @date Created in 2024/12/4 8:43
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class MergeSumVO {

    /**
     * 批次号
     */
    @ApiModelProperty(value="批次号")
    private String evaluationBatchCode;

    /**
     * 合并数量
     */
    @ApiModelProperty(value="合并数量")
    private Integer mergeNum;
}
