package com.cnpc.shop.mdgcode.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author gongzhenhuan
 * @date 2025-1-7 9:53
 */
@Getter
@Setter
@ToString
public class StandardBrandExportQuery {

    /**
     * id列表
     */
    @ApiModelProperty(value="id列表")
    private List<Long> ids;

    /**
     * 品牌编码
     */
    @ApiModelProperty(value="品牌编码")
    private String brandCode;

    /**
     * 品牌名称
     */
    @ApiModelProperty(value="品牌名称")
    private String brandName;

    /**
     * 排序规则 1正序 2倒叙
     */
    @ApiModelProperty(value="排序规则 1正序 2倒叙")
    private String orderType;
}
