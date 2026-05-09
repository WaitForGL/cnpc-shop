package com.cnpc.shop.standardcommodity.query.adjustbatch;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author gongzhenhuan
 * @date 2025-02-19
 */
@Data
public class AdjustBatchQuery {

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
     * 状态 :状态 0创建中 1调价中 2评审中 3会审中 4待发布 5待确认 6调价完成
     */
    @ApiModelProperty(value="状态 0创建中 1调价中 2评审中 3会审中 4待发布 5待确认 6调价完成")
    private String state;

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
