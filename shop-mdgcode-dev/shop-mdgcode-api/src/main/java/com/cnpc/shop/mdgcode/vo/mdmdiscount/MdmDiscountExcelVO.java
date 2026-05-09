package com.cnpc.shop.mdgcode.vo.mdmdiscount;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author Created by liu2Yuan
 * @description  折扣率VO
 * @date Created in 2024/12/24 11:13
 * @modified by ***
 */
@Getter
@Setter
@ToString
@ColumnWidth(35)
public class MdmDiscountExcelVO {

    /**
     * 物资分类
     */
    @ExcelProperty(value="物资分类")
    private String goodsCategoryName;

    /**
     * 大类
     */
    @ExcelProperty(value="大类")
    private String largeCategoryName;

    /**
     * 中类
     */
    @ExcelProperty(value="中类")
    private String middleCategoryName;

    /**
     * 小类
     */
    @ExcelProperty(value="小类")
    private String subclassCategoryName;

    /**
     * 品类编码
     */
    @ExcelProperty(value="品类编码")
    private String catCode;

    /**
     * 品名
     */
    @ExcelProperty(value="品名")
    private String catName;

    /**
     * 折扣率 百分率
     */
    @ExcelProperty(value="折扣率（百分率保留两位小数）")
    private BigDecimal discountRate;

    /**
     * 第三方数据来源
     */
    @ExcelProperty(value="供应商")
    private String thirdPartySource;

    /**
     * 批次编号
     */
    @ExcelProperty(value="批次编号")
    private String batchCode;

    /**
     * 包名
     */
    @ExcelProperty(value="包名")
    private String packageName;


}
