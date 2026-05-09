package com.cnpc.shop.mdgcode.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  分类树形VO
 * @date Created in 2024/11/13 16:37
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class CategoryTreeVO {

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private String id;

    /**
     * 上级分类Code
     */
    @ApiModelProperty(value = "上级分类Code")
    private String parentCode;

    /**
     * 上级分类名称
     */
    @ApiModelProperty(value = "上级分类名称")
    private String parentCatName;

    /**
     * 分类编号
     */
    @ApiModelProperty(value = "分类编号")
    private String catCode;

    /**
     * 分类名称
     */
    @ApiModelProperty(value = "分类名称")
    private String catName;

    /**
     * 分类名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "分类编号-分类名称")
    private String catNameAndCode;

    /**
     * 分类层级数
     */
    @ApiModelProperty(value="分类层级数")
    private Integer catLevel;

    /**
     * 状态(1:有效，0:无效)
     */
    @ApiModelProperty(value="状态(1:有效，0:无效)")
    private String state;

    /**
     * 品类属性拼接规则(一般之应用与最下级品类)
     */
    @ApiModelProperty(value="品类属性拼接规则(一般之应用与最下级品类)")
    private String categoryAttributeRules;

    /**
     * 单位 1吨 2件 3千克
     */
    @ApiModelProperty(value="单位 1吨 2件 3千克")
    private String unit;

    /**
     * 子级数据
     */
    @ApiModelProperty(value = "子级数据")
    private List<CategoryTreeVO> children;

    /**
     * icon
     */
    @ApiModelProperty(value = "图标")
    private String icon;

    /**
     * 物资分类
     */
    @ApiModelProperty(value = "物资分类")
    private String materialClassification;

    /**
     * 电商目录标识 0生产性物资 1非生产性物资
     */
    @ApiModelProperty(value="物料类型(电商目录标识)")
    private String ecommerceFlag;
}
