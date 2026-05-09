package com.cnpc.shop.mdgcode.vo.mapping;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by gongzhenhuan
 * @description  8位码分类列表vo
 * @date Created in 2024-12-24 08:32:23
 */
@Getter
@Setter
@ToString
public class MdmCatVO {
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
