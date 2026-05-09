package com.cnpc.shop.standardcommodity.dto.mdmproduct;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import javax.validation.constraints.NotBlank;

/**
 * @author Created by liu2Yuan
 * @description  mdm商品库excel导出VO
 * @date Created in 2024/12/26 15:31
 * @modified by ***
 */
@Setter
@Getter
@ToString
public class CnpcMdmProductImport implements IExcelDataModel, IExcelModel {

    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 标包名
     */
    @NotBlank(message = "标包不能为空")
    @Excel(name = "标包")
    @ExcelProperty(value = "标包")
    private String packageName;

    /**
     * 物资分类
     */
    @NotBlank(message = "物资分类不能为空")
    @Excel(name = "物资分类")
    @ExcelProperty(value = "物资分类")
    private String materialClass;

    @ApiModelProperty("需求提报单位名称")
    @Excel(name = "需求提报单位名称")
    @ExcelProperty(value="需求提报单位名称")
    private String submitUnitName;

    @ApiModelProperty("需求提报单位编码")
    @Excel(name = "需求提报单位编码")
    @ExcelProperty(value="需求提报单位编码")
    private String submitUnitCode;

    /**
     * 分类编码
     */
    @NotBlank(message = "MDM分类编码不能为空")
    @Excel(name = "MDM分类编码")
    @ExcelProperty(value = "MDM分类编码")
    private String mdmCatCode;

    /**
     * 分类名称
     */
    @NotBlank(message = "MDM分类名称不能为空")
    @Excel(name = "MDM分类名称")
    @ExcelProperty(value = "MDM分类名称")
    private String mdmCatName;

    /**
     * mdg（A码）分类编码
     */
    @ExcelProperty(value="MDG分类编码")
    @Excel(name = "MDG分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ExcelProperty(value="MDG分类名称")
    @Excel(name = "MDG分类名称")
    private String mdgCatName;

    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空")
    @Excel(name = "商品名称")
    @ExcelProperty(value = "商品名称")
    private String prodInfoName;

    /**
     * 所属品牌
     */
    @NotBlank(message = "所属品牌不能为空")
    @Excel(name = "所属品牌")
    @ExcelProperty(value = "所属品牌")
    private String prodInfoBrand;

    /**
     * 型号
     */
    @Excel(name = "型号")
    @ExcelProperty(value = "型号")
    private String prodInfoModel;

    /**
     * 产品规格
     */
    @Excel(name = "产品规格")
    @ExcelProperty(value = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 计量单位
     */
    @NotBlank(message = "计量单位不能为空")
    @Excel(name = "计量单位")
    @ExcelProperty(value = "计量单位")
    private String prodInfoUnit;

    /**
     * 包装规格
     */
    @Excel(name = "包装规格")
    @ExcelProperty(value = "包装规格")
    private String prodInfoPackingSize;

    /**
     * 颜色
     */
    @Excel(name = "颜色")
    @ExcelProperty(value = "颜色")
    private String prodInfoColor;

    /**
     * 重量（g）
     */
    @Excel(name = "重量（g）")
    @ExcelProperty(value = "重量（g）")
    private String prodInfoWeight;

    /**
     * 材质
     */
    @Excel(name = "材质")
    @ExcelProperty(value = "材质")
    private String prodInfoMaterial;

    /**
     * 功率（W）
     */
    @Excel(name = "功率（W）")
    @ExcelProperty(value = "功率（W）")
    private String prodInfoPower;

    /**
     * 电压（V）
     */
    @Excel(name = "电压（V）")
    @ExcelProperty(value = "电压（V）")
    private String prodInfoVoltage;

    /**
     * 容量（L）
     */
    @Excel(name = "容量（L）")
    @ExcelProperty(value = "容量（L）")
    private String prodInfoCapacity;

    /**
     * 其它要求
     */
    @Excel(name = "其它要求")
    @ExcelProperty(value = "其它要求")
    private String prodInfoOtherRequirements;

    /**
     * 短描述(申码用)
     */
    @Excel(name = "短描述(申码用)")
    @ExcelProperty(value = "短描述(申码用)")
    private String prodInfoDescription;

    /**
     * 基准价格
     */
    @NotBlank(message = "基准价不能为空")
    @Excel(name = "基准价（元）")
    @ExcelProperty(value = "基准价（元）")
    private String standardPrice;

    /**
     * 物料编码 唯一标识
     */
    @NotBlank(message = "物料编码不能为空")
    @Excel(name = "物料编码")
    @ExcelProperty(value = "物料编码")
    private String mdmCode;

    /**
     * 商品编码（CNPC）
     */
    @NotBlank(message = "商品编码（CNPC）")
    @Excel(name = "商品编码（CNPC）")
    @ExcelProperty(value = "商品编码（CNPC）")
    private String cnpcProductCode;

//    /**
//     * 批次
//     */
//    @NotBlank(message = "批次不能为空")
//    @Excel(name = "批次")
//    @ExcelProperty(value = "批次")
//    private String batchCode;

    /**
     * 备注
     */
    @Excel(name = "备注")
    @ExcelProperty(value = "备注")
    private String prodRemark;

    /**
     * 商品流水码(提报单号)
     */
//    @NotBlank(message = "提报单号")
    @Excel(name = "提报单号")
    @ExcelProperty(value = "提报单号")
    private String purchaseRecordCode;

    /**
     * A码物料编码 唯一标识
     */
    @NotBlank(message = "A码不能为空")
    @Excel(name = "A码")
    @ExcelProperty(value = "A码")
    private String mdgSku;

    /**
     * A码是否冻结：0.否，1.是
     */
    @Excel(name = "A码冻结标识")
    @ExcelProperty(value="A码冻结标识")
    private String alphaWhetherFreeze;

    /**
     * 发布批次号
     */
    @Excel(name = "发布批次号")
    @ExcelProperty(value="发布批次号")
    private String publishBatchCode;

    /**
     * 发布批次名称
     */
    @Excel(name = "发布批次名称")
    @ExcelProperty(value="发布批次名称")
    private String publishBatchName;

    /**
     * 上下架状态 1上架 0下架
     */
    @Excel(name = "上下架状态")
    @ExcelProperty(value="上下架状态")
    private String state;

    /**
     * 下架原因
     */
    @Excel(name = "下架原因")
    @ExcelProperty(value="下架原因")
    private String removeRemark;

    /**
     * 下架备注
     */
    @Excel(name = "下架备注")
    @ExcelProperty(value="下架备注")
    private String shelfStatusNotes;



}
