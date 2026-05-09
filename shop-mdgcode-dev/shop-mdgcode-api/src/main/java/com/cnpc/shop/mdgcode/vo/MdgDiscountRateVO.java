package com.cnpc.shop.mdgcode.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author gongzhenhuan
 */
@Data
public class MdgDiscountRateVO {

    /**
     * 序号
     */
    @ExcelProperty(value="序号")
    @ApiModelProperty(value="序号")
    private Integer number;

    /**
     * 联系人主键
     */
    @ExcelIgnore
    @ApiModelProperty(value="主键")
    private String id;

    /**
     * 品类编码
     */
    @ExcelProperty(value="品类编码")
    @ApiModelProperty(value="品类编码")
    private String catCode;

    /**
     * 品类名称
     */
    @ExcelProperty(value="品类名称")
    @ApiModelProperty(value="品类名称")
    private String catName;

    /**
     * 供应商编码
     */
    @ExcelProperty(value="供应商编码")
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ExcelProperty(value="供应商名称")
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 折扣率
     */
    @ExcelProperty(value="折扣率")
    @ApiModelProperty(value="折扣率")
    private BigDecimal discountRate;
}
