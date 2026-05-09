package com.cnpc.shop.mdgcode.dto.importparam;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description  mdg属性特征值分类导入
 * @date Created in 2025/04/22 15:25
 * @modified by ***
 */
@Getter
@Setter
@ToString
@ColumnWidth(20)
public class AttributiveValueImport {

    /**
     * 特征编码
     */
    @ExcelProperty(value="特性编码")
    private String attrCode;

    /**
     * 特性名称
     */
    @ExcelProperty(value="特性名称")
    private String attrName;

    /**
     * 属性值
     */
    @ExcelProperty(value="特性值")
    private String attrValue;

    /**
     * 属性值描述zh
     */
    @ExcelProperty(value="值描述")
    private String attrValueDescriptionZh;

    /**
     * 停用标识 0停用 1启用
     */
    @ExcelProperty(value="停用标识")
    private String enable;

    /**
     * 属性值说明
     */
    @ExcelProperty(value="属性阈值说明")
    private String attrValueExplain;
}
