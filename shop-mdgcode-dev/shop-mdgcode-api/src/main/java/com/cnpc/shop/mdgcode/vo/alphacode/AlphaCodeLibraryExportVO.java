package com.cnpc.shop.mdgcode.vo.alphacode;

import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * A码库
 *
 * @author yangmingquan
 * @date 2025-06-23 11:15:09
 */
@Data
@ApiModel(value = "A码库")
public class AlphaCodeLibraryExportVO{

    /**
     * A码
     */
    @ApiModelProperty(value="A码")
    @Excel(name = "物料")
    private String alphaCode;

    /**
     * A码描述
     */
    @ApiModelProperty(value="A码描述")
    @Excel(name = "描述")
    private String alphaDescription;

    /**
     * A码物料分类
     */
    @ApiModelProperty(value="A码物料分类")
    @Excel(name = "物料类型")
    private String alphaMaterialType;

    /**
     * A码计量单位
     */
    @ApiModelProperty(value="A码计量单位")
    @Excel(name = "基本计量单位")
    private String alphaUnit;

    /**
     * A码物料组
     */
    @ApiModelProperty(value="A码物料组")
    @Excel(name = "物料组")
    private String alphaMaterialGroup;

    /**
     * 跨工厂物料状态
     */
    @ApiModelProperty(value="跨工厂物料状态")
    @Excel(name = "跨工厂物料状态")
    private String crossFactoryStatus;

}
