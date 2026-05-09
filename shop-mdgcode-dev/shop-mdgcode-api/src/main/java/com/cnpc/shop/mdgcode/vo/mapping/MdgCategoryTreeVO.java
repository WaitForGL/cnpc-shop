package com.cnpc.shop.mdgcode.vo.mapping;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by gongzhenhuan
 * @description  a码分类树vo
 * @date Created in 2024-12-24 08:32:23
 */
@Getter
@Setter
@ToString
public class MdgCategoryTreeVO {

    /**
     * 联系人主键
     */
    @ApiModelProperty(value="联系人主键")
    private Long id;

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
     * 分类名称
     */
    @ApiModelProperty(value = "分类编号-分类名称")
    private String catNameAndCode;

    /**
     * 全路径名称
     */
    @ApiModelProperty(value = "全路径名称")
    private String catNameFullPath;

    /**
     * 子级数据
     */
    @ApiModelProperty(value = "子级数据")
    private List<MdgCategoryTreeVO> children;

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
