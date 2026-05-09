package com.cnpc.shop.mdgcode.dto.importparam;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author gongzhenhuan
 */
@Data
public class MdgDiscountRateImport {

    /**
     * 折扣率
     */
    @ExcelProperty(value="折扣率")
    private BigDecimal discountRate;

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
     * 供应商名称
     */
    @ExcelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 供应商编码
     */
    @ExcelProperty(value="供应商编码")
    private String supplierCode;
}
