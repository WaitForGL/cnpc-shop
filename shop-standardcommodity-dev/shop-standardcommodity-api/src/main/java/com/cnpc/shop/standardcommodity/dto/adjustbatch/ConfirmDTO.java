package com.cnpc.shop.standardcommodity.dto.adjustbatch;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author LXT
 */
@Data
public class ConfirmDTO {

    @NotNull(message = "发布批次Id不能为空")
    @ApiModelProperty("发布批次Id")
    private Long batchId;
}