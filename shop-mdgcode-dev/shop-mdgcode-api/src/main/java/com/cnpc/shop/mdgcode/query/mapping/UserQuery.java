package com.cnpc.shop.mdgcode.query.mapping;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by gongzhenhuan
 * @description  电商运营专员查询query
 * @date Created in 2024-12-24 08:32:23
 */
@Getter
@Setter
@ToString
public class UserQuery {

    /**
     * MDM分类编码
     */
    @ApiModelProperty(value="MDM分类编码")
    private String mdmCatCode;
}
