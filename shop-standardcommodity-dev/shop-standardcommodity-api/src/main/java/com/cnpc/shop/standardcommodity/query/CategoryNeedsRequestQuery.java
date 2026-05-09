package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by gongzhenhuan
 * @description  需求提报远程接口查询对象
 * @date Created in 2025/1/7 16:38
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class CategoryNeedsRequestQuery {
    /**
     * 商品分类编码(652;829;854)
     */
    @ApiModelProperty(value="商品分类编码(652;829;854)")
    private String thirdPartyCategory;

    /**
     * mdm（8位码）分类编码
     */
    @ApiModelProperty(value="mdm（8位码）分类编码")
    private String mdmCatCode;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value="mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * 数据来源
     */
    @ApiModelProperty(value="数据来源")
    private String source;
}
