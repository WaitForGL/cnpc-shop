package com.cnpc.shop.mdgcode.vo.alphacode;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * A码库
 *
 * @author yangmingquan
 * @date 2025-06-23 11:15:09
 */
@Getter
@Setter
@ToString
public class AlphaCodeImport {

    /**
     * A码
     */
    @ExcelProperty(value = "物料")
    private String alphaCode;

    /**
     * A码描述
     */
    @ExcelProperty(value = "描述")
    private String alphaDescription;

    /**
     * A码物料分类
     */
    @ExcelProperty(value = "物料类型")
    private String alphaMaterialType;

    /**
     * A码计量单位
     */
    @ExcelProperty(value = "基本计量单位")
    private String alphaUnit;

    /**
     * A码物料组
     */
    @ExcelProperty(value = "物料组")
    private String alphaMaterialGroup;

    /**
     * 跨工厂物料状态
     */
    @ExcelProperty(value = "跨工厂的物料状态")
    private String crossFactoryStatus;

}
