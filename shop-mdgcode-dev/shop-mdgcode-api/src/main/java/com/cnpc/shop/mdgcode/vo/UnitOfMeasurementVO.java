package com.cnpc.shop.mdgcode.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author gongzhenhuan
 * 2024-12-28 15:00
 */
@Getter
@Setter
@ToString
public class UnitOfMeasurementVO {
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
