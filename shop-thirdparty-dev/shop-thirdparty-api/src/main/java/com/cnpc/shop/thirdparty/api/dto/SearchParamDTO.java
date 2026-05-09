package com.cnpc.shop.thirdparty.api.dto;

import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 搜索商品参数
 */
@Data
@Accessors(chain = true)
@ApiModel("搜索商品入参参数")
public class SearchParamDTO {
    /**
     * 所选的标准分类
     */
    @ApiModelProperty("所选的标准分类")
    private StandardCategoryDTO categoryDTO;
    /**
     * 品牌名称列表
     */
    @ApiModelProperty("品牌名称列表")
    private List<String> brandNames;
    /**
     * 关键字
     */
    @ApiModelProperty("关键字")
    private String keyword;
    /**
     * 每页大小：默认20
     */
    @ApiModelProperty("每页大小：默认20")
    private Integer pageSize;
    /**
     * 游标
     */
    @ApiModelProperty("游标")
    private List<Object> offset;
    /**
     * 是否京东自营
     */
    @ApiModelProperty("是否京东自营")
    private String isSelf;
}
