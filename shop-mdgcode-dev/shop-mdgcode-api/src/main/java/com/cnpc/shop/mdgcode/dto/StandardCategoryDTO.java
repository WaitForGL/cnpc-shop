package com.cnpc.shop.mdgcode.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 标准分类Dto
 */
@Data
@Accessors(chain = true)
public class StandardCategoryDTO {
    /**
     * 分类类型(默认值mdm)：mdg/mdm
     */
    @ApiModelProperty(value="分类类型(默认值mdm)：mdg/mdm")
    private String catType = "mdm";
    /**
     * 分类编码
     */
    @ApiModelProperty(value="分类编码")
    private String catCode;
    /**
     * 分类名称
     */
    @ApiModelProperty(value="分类名称")
    private String catName;
}