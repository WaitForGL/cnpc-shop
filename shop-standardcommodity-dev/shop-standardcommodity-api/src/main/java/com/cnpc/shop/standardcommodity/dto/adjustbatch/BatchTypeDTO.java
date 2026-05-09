package com.cnpc.shop.standardcommodity.dto.adjustbatch;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author LXT
 */
@Data
public class BatchTypeDTO {

    @NotBlank(message = "发布批次code不能为空")
    @ApiModelProperty("发布批次code")
    private String publishBatchCode;

    @NotBlank(message = "发布批次类型不能为空！")
    @ApiModelProperty("发布批次类型:1.需求发布批次 2.调价发布批次")
    private String batchType;
}