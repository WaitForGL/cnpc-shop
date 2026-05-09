package com.cnpc.shop.mdgcode.query.mapping;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by gongzhenhuan
 * @description  第三方分类树查询query
 * @date Created in 2024-12-24 08:32:23
 */
@Getter
@Setter
@ToString
public class ThirdPartyCategoryTreeQuery {
    /**
     * MDG分类编码
     */
    @ApiModelProperty(value="MDG分类编码")
    private String mdgCode;
}
