package com.cnpc.shop.mdgcode.vo.mapping;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Created by gongzhenhuan
 * @description  第三方分类树vo
 * @date Created in 2024-12-24 08:32:23
 */
@Getter
@Setter
@ToString
public class ThirdPartyCategoryTreeVO {

    /**
     * 父分类编码
     */
    @ApiModelProperty(value="父分类编码")
    private String parentCode;

    /**
     * 第三方分类id(695)
     */
    @ApiModelProperty(value="第三方分类id(695)")
    private String thirdPartyCatId;

    /**
     * 第三方分类名称
     */
    @ApiModelProperty(value="第三方分类名称")
    private String thirdPartyCatName;

    /**
     * 第三方分类(670;686;695)
     */
    @ApiModelProperty(value="第三方分类(670;686;695)")
    private String thirdPartyCategory;

    /**
     * 第三方分类名称
     */
    @ApiModelProperty(value="第三方分类名称")
    private String thirdPartyCategoryName;

    /**
     * 数据来源
     */
    @ApiModelProperty(value="数据来源")
    private String source;

    /**
     * 分类层级数
     */
    @ApiModelProperty(value="分类层级数")
    private Integer catLevel;

    /**
     * 分类名称
     */
    @ApiModelProperty(value = "分类编号-分类名称")
    private String catNameAndCode;

    /**
     * 子级数据
     */
    @ApiModelProperty(value = "子级数据")
    private List<ThirdPartyCategoryTreeVO> children = new ArrayList<>();

}
