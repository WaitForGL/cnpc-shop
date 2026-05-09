package com.cnpc.shop.mdgcode.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  品类远程查询query
 * @date Created in 2024/11/14 15:50
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class CategoryRemoteQuery {

    @ApiModelProperty(value = "品类编码列表")
    private List<String> catCodes;

    @ApiModelProperty(value = "品类编码")
    private String catCode;

    @ApiModelProperty(value = "品类名称")
    private String catName;

    private int size;

    private int current;
}
