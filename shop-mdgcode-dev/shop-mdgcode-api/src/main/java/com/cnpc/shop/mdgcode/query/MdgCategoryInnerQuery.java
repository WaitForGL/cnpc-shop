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
public class MdgCategoryInnerQuery {

    /**
     * 主键
     */
    @ApiModelProperty(value="主键")
    private String id;

    /**
     * 分类编码
     */
    @ApiModelProperty(value="分类编码")
    private String catCode;

    /**
     * 父分类编码
     */
    @ApiModelProperty(value="父分类编码")
    private String parentCode;

    /**
     * 分类名称
     */
    @ApiModelProperty(value="分类名称")
    private String catName;

    /**
     * 分类层级数
     */
    @ApiModelProperty(value="分类层级数")
    private Integer catLevel;

    /**
     * 分类层级数集合
     */
    @ApiModelProperty(value="分类层级数集合")
    private List<Integer> catLevels;

    /**
     * 单位 1吨 2件 3千克
     */
    @ApiModelProperty(value="单位 1吨 2件 3千克")
    private String unit;

    /**
     * 基本计量单位代码
     */
    @ApiModelProperty(value="基本计量单位代码")
    private String unitCode;
}
