package com.cnpc.shop.mdgcode.dto.importparam;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description  电商目录标识维护
 * @date Created in 2024/11/18 15:25
 * @modified by ***
 */
@Getter
@Setter
@ToString
@ColumnWidth(20)
public class CategoryEcSignExportVO {

    /**
     * 大类
     */
    @ExcelProperty(value="大类")
    private String topCatCode;

    /**
     * 大类名称
     */
    @ExcelProperty(value="大类名称")
    private String topCatName;

    /**
     * 中类
     */
    @ExcelProperty(value="中类")
    private String middleCatCode;

    /**
     * 中类名称
     */
    @ExcelProperty(value="中类名称")
    private String middleCatName;

    /**
     * 小类
     */
    @ExcelProperty(value="小类")
    private String subclassCatCode;

    /**
     * 小类名称
     */
    @ExcelProperty(value="小类名称")
    private String subclassCatName;

    /**
     * 品类编码
     */
    @ExcelProperty(value="品类编码")
    private String catCode;

    /**
     * 品类名称
     */
    @ExcelProperty(value="品类名称")
    private String catName;

    /**
     * 电商目录标识 0否 1是
     */
    @ExcelProperty(value="电商目录")
    private String ecommerceFlag;

    /**
     * 物资分类
     */
    @ExcelProperty(value = "物资分类")
    private String materialClassification;
}
