package com.cnpc.shop.standardcommodity.query.operationbatchpublish;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author gongzhenhuan
 * @date 2025-02-19
 */
@Data
public class OperationBatchPublishQuery {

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

    /**
     * 状态 :状态 0未发布 1已发布
     */
    @ApiModelProperty(value="状态 :状态 0未发布 1已发布")
    private String publishState;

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
