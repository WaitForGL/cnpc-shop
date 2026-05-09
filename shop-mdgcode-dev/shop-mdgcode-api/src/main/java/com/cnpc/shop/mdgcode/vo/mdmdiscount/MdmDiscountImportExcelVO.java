package com.cnpc.shop.mdgcode.vo.mdmdiscount;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * @author Created by liu2Yuan
 * @description  折扣率导入VO
 * @date Created in 2024/12/24 11:13
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class MdmDiscountImportExcelVO implements IExcelDataModel, IExcelModel {

    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 物资分类
     */
    @Excel(name="物资分类")
    @ApiModelProperty(value = "物资分类")
    private String goodsCategoryName;

    /**
     * 大类
     */
    @Excel(name="大类")
    @ApiModelProperty(value = "大类")
    private String largeCategoryName;

    /**
     * 中类
     */
    @Excel(name="中类")
    @ApiModelProperty(value = "中类")
    private String middleCategoryName;

    /**
     * 小类
     */
    @Excel(name="小类")
    @ApiModelProperty(value = "小类")
    private String subclassCategoryName;

    /**
     * 品类编码
     */
    @NotBlank(message = "品类编码不能为空")
    @Excel(name="品类编码")
    @ApiModelProperty(value = "品类编码")
    private String catCode;

    /**
     * 品名
     */
    @NotBlank(message = "品名不能为空")
    @Excel(name="品名")
    @ApiModelProperty(value = "品名")
    private String catName;

    /**
     * 折扣率 百分率
     */
    @NotBlank(message = "折扣率不能为空")
    @Excel(name="折扣率（百分率保留两位小数）")
    @ApiModelProperty(value = "折扣率（百分率保留两位小数）")
    private BigDecimal discountRate;

    /**
     * 第三方数据来源
     */
    @NotBlank(message = "供应商不能为空")
    @Excel(name="供应商")
    @ApiModelProperty(value = "供应商")
    private String thirdPartySource;

    /**
     * 批次编号
     */
//    @NotBlank(message = "批次编号不能为空")
    @Excel(name="批次编号")
    @ApiModelProperty(value = "批次编号")
    private String batchCode;

    /**
     * 包名
     */
//    @NotBlank(message = "包名不能为空")
    @Excel(name="包名")
    @ApiModelProperty(value = "包名")
    private String packageName;
}
