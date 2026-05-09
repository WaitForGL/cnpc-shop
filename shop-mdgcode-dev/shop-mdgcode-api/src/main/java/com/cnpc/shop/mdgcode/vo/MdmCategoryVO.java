package com.cnpc.shop.mdgcode.vo;

import com.cnpc.shop.mdgcode.entity.MdmAttributive;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  mdm分类VO
 * @date Created in 2024/11/14 9:36
 * @modified by ***
 */
@Setter
@Getter
@ToString
public class MdmCategoryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 联系人主键
     */
    @ApiModelProperty(value="联系人主键")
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
     * 品类属性拼接规则(一般之应用与最下级品类)-描述
     */
    @ApiModelProperty(value="品类属性拼接规则(一般之应用与最下级品类)-描述")
    private String categoryAttributeRuleNames;

    /**
     * 品类属性拼接规则(一般之应用与最下级品类)-列表
     */
    @ApiModelProperty(value="品类属性拼接规则(一般之应用与最下级品类)-列表")
    private List<Object> categoryAttributeRuleList;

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

    /**
     * 标包code
     */
    @ApiModelProperty(value = "标包")
    private String standardPackage;

    /**
     * 品类特性列表
     */
    @ApiModelProperty(value = "品类特性列表")
    private List<MdmAttributive> attributiveList;


    /**
     * 物资分类
     */
    @ApiModelProperty(value = "物资分类")
    private String materialClassification;

    /**
     * 物资分类编码
     */
    @ApiModelProperty(value = "物资分类编码")
    private String materialClassificationCode;

    /**
     * 计量单位表id
     */
    @ApiModelProperty(value = "计量单位表id")
    private Long unitId;

    /**
     * icon
     */
    @ApiModelProperty(value = "图标")
    private String icon;
}
