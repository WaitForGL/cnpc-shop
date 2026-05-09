package com.cnpc.shop.standardcommodity.dto.operationbatchpublish;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author gongzhenhuan
 * @date 2025-02-19
 */
@Data
public class PublishProductDTO {

    /**
     * 发布批次Id
     */
    @ApiModelProperty(value="发布批次Id")
    @NotNull(message = "发布批次Id不能为空！")
    private Long batchId;
}
