package com.cnpc.shop.mdgcode.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  mdm分类dto
 * @date Created in 2024/11/14 9:36
 * @modified by ***
 */
@Data
public class MdmCategoryChildDTO {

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

    /**
     * icon图标
     */
    @ApiModelProperty(value="icon图标")
    private String icon;

    /**
     * 下级分类
     */
    @ApiModelProperty(value="下级分类")
    private List<MdmCategoryChildDTO> child;

}
