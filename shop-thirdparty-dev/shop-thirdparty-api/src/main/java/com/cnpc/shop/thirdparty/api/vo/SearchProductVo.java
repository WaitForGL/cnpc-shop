package com.cnpc.shop.thirdparty.api.vo;

import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.thirdparty.api.entity.EsThirdPartyProduct;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 查询商品返回参数
 */
@Data
@Accessors(chain = true)
@ApiModel("搜索商品出参参数")
public class SearchProductVo {
    /**
     * 分类列表
     */
    @ApiModelProperty("分类列表")
    private List<StandardCategoryDTO> categoryNames;
    /**
     * 品牌名称列表
     */
    @ApiModelProperty("品牌名称列表")
    private List<String> brandNames;
    /**
     * 商品信息
     */
    @ApiModelProperty("商品信息")
    private List<EsThirdPartyProduct> product;
    /**
     * 商品总数
     */
    @ApiModelProperty("商品总数")
    private Long total;
}
