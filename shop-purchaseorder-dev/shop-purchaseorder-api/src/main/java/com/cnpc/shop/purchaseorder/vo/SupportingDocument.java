package com.cnpc.shop.purchaseorder.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * @author liu2Yuan
 * @date 2025/6/17 14:20
 * @description: 超时订单统计
 */
@Getter
@Setter
public class SupportingDocument {

    @ApiModelProperty(value = "文件名")
    private String fileName;

    @ApiModelProperty(value = "文件路径")
    @NotBlank(message = "文件路径不能为空!")
    private String filePath;
}
