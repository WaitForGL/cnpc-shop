package com.cnpc.shop.standardcommodity.dto.operationbatchpublish;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author gongzhenhuan
 * @date 2025-02-19
 */
@Data
public class PublishBatchQuery {

    /**
     * 批次序号
     */
    @ApiModelProperty(value="批次序号")
    private String batchCode;

    /**
     * 批次名称
     */
    @ApiModelProperty(value="批次名称")
    private String batchName;


    @ApiModelProperty("发布批次类型:1.需求发布批次 2.调价发布批次")
    private String batchType;

    /**
     * 创建时间开始
     */
    @ApiModelProperty(value="创建时间开始")
    private LocalDateTime createdTimeStart;

    /**
     * 创建时间结束
     */
    @ApiModelProperty(value="创建时间结束")
    private LocalDateTime createdTimeEnd;
}
