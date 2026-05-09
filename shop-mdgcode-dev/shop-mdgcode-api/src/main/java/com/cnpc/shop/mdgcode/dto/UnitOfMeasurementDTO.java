package com.cnpc.shop.mdgcode.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 计量单位信息表
 * @author gongzhenhuan
 * @date 2024-12-26 15:13:45
 */
@Getter
@Setter
@ToString
public class UnitOfMeasurementDTO {
    /**
     * 主键
     */
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 计量单位
     */
    @ApiModelProperty(value="计量单位")
    private String unitOfMeasurement;

    /**
     * 计量单位描述
     */
    @ApiModelProperty(value="计量单位描述")
    private String unitOfMeasurementDescription;
}
