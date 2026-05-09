package com.cnpc.shop.mdgcode.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author gongzhenhuan
 * @date 2025-1-7 9:53
 */
@Getter
@Setter
@ToString
public class UnitOfMeasurementQuery {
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
