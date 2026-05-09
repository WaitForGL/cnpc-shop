package com.cnpc.shop.mdgcode.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gongzhenhuan
 */
@Data
public class MdgDiscountRateQuery {

    /**
     * 品类编码
     */
    @ApiModelProperty(value="品类编码")
    private String catCode;

    /**
     * 品类编码列表
     */
    @ApiModelProperty(value="品类编码列表")
    private String catCodes;
}
