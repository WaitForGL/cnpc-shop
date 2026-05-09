package com.cnpc.shop.mdgcode.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/6/24 14:44
 * @description: 品类导出query
 */
@Getter
@Setter
@ToString
public class CategoryExportQuery {

    @ApiModelProperty(value = "品类编码列表")
    List<String> catCodes;
}
