package com.cnpc.shop.mdgcode.vo.alphacode;

import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author LXT
 */
@Data
public class ImportAlphaCodeLibraryAdd {

    private Integer rowNum;
    private String errorMsg;

    /**
     * A码
     */
    @ApiModelProperty(value="A码")
    @Excel(name = "物料")
    @NotBlank(message = "物料不能为空!")
    private String alphaCode;

    /**
     * A码描述
     */
    @ApiModelProperty(value="A码描述")
    @Excel(name = "描述")
    @NotBlank(message = "描述不能为空!")
    private String alphaDescription;

    /**
     * A码物料分类
     */
    @ApiModelProperty(value="A码物料分类")
    @Excel(name = "物料类型")
    @NotBlank(message = "物料类型不能为空!")
    private String alphaMaterialType;

    /**
     * A码计量单位
     */
    @ApiModelProperty(value="A码计量单位")
    @Excel(name = "基本计量单位")
    @NotBlank(message = "基本计量单位不能为空!")
    private String alphaUnit;

    /**
     * A码物料组
     */
    @ApiModelProperty(value="A码物料组")
    @Excel(name = "物料组")
    @NotBlank(message = "物料组不能为空!")
    private String alphaMaterialGroup;

    /**
     * 跨工厂物料状态
     */
    @ApiModelProperty(value="跨工厂物料状态")
    @Excel(name = "跨工厂物料状态")
    private String crossFactoryStatus;
}
