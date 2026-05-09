package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  es价格查询条件
 * @date Created in 2024/12/15 13:12
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class ProductPriceEsQuery {

    /**
     * A码商品sku(物料编码)
     */
    @ApiModelProperty(value="A码商品sku(物料编码)")
    private String mdgSku;

    /**
     * 8位码商品sku(物料编码)
     */
    @ApiModelProperty(value="8位码商品sku(物料编码)")
    private String mdmSku;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value="mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value="mdg（A码）分类名称")
    private String mdgCatName;

    /**
     * mdm（8位码）分类编码
     */
    @ApiModelProperty(value="mdm（8位码）分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @ApiModelProperty(value="mdm（8位码）分类名称")
    private String mdmCatName;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="是否下一页: 当前页 0 下一页 1")
    private String nxtPage;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="下一页索引")
    private List<Object> nextSearchAfter;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="当前页数量")
    private int size;

    /**
     * 导出id列表
     */
    @ApiModelProperty(value = "导出id列表")
    private List<String> ids;

}
