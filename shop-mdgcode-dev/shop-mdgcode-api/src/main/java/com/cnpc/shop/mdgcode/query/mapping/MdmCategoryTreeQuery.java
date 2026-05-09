package com.cnpc.shop.mdgcode.query.mapping;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by gongzhenhuan
 * @description  8位码分类树查询query
 * @date Created in 2024-12-24 08:32:23
 */
@Getter
@Setter
@ToString
public class MdmCategoryTreeQuery {
    /**
     * MDG分类编码
     */
    @ApiModelProperty(value="MDG分类编码")
    private String mdgCode;

    /**
     * 需求审核员主键ID
     */
    @ApiModelProperty(value="电商运营专员主键ID")
    private Integer userId;

    /**
     * 第三方分类(670;686;695)
     */
    @ApiModelProperty(value="第三方分类(670;686;695)")
    private String thirdPartyCategory;

    /**
     * 数据来源
     */
    @ApiModelProperty(value="数据来源")
    private String source;

    /**
     * 模糊搜索条件
     */
    @ApiModelProperty(value="模糊搜索条件")
    private String searchKey;

}
