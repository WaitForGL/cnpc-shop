package com.cnpc.shop.mdgcode.query.mapping;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by gongzhenhuan
 * @description  a码分类树查询query
 * @date Created in 2024-12-24 08:32:23
 */
@Getter
@Setter
@ToString
public class MdgCategoryTreeQuery {
    /**
     * 第三方分类(670;686;695)
     */
    @ApiModelProperty(value="第三方分类(670;686;695)")
    private String thirdPartyCategory;

    /**
     * MDM分类编码
     */
    @ApiModelProperty(value="MDM分类编码")
    private String mdmCode;

    /**
     * 数据来源
     */
    @ApiModelProperty(value="数据来源")
    private String source;

    /**
     * MDM分类编码列表
     */
    @ApiModelProperty(value="MDM分类编码列表")
    private List<String> mdmCatCodeList;

    /**
     * 模糊搜索条件
     */
    @ApiModelProperty(value="模糊搜索条件")
    private String searchKey;

    /**
     * 电商目录标识 0生产性物资 1非生产性物资
     */
    @ApiModelProperty(value="物料类型(电商目录标识)")
    private String ecommerceFlag = "1";

}
