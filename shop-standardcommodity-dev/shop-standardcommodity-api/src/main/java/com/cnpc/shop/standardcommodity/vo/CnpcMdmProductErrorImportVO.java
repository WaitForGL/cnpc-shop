package com.cnpc.shop.standardcommodity.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.rely.Analyzer;
import org.dromara.easyes.annotation.rely.FieldType;

import java.math.BigDecimal;

/**
 * @author Created by liu2Yuan
 * @description  mdm商品库excel导出VO
 * @date Created in 2024/12/26 15:31
 * @modified by ***
 */
@Setter
@Getter
@ToString
@ColumnWidth(25)
public class CnpcMdmProductErrorImportVO {

    /**
     * 行号
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "序号")
    private Integer rowNum;

    /**
     * 错误信息
     */
    @ExcelProperty(value = "错误信息")
    private String errorMsg;

    /**
     * 标包名
     */
    @ExcelProperty(value = "标包名")
    private String packageName;

    /**
     * 物资分类
     */
    @ExcelProperty(value = "物资分类")
    private String materialClass;

    /**
     * 分类编码
     */
    @ExcelProperty(value = "分类编码")
    private String mdmCatCode;

    /**
     * 分类名称
     */
    @ExcelProperty(value = "分类名称")
    private String mdmCatName;

    /**
     * 商品名称
     */
    @ExcelProperty(value = "商品名称")
    private String prodInfoName;

    /**
     * 所属品牌
     */
    @ExcelProperty(value = "所属品牌")
    private String prodInfoBrand;

    /**
     * 型号
     */
    @ExcelProperty(value = "型号")
    private String prodInfoModel;

    /**
     * 产品规格
     */
    @ExcelProperty(value = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 计量单位
     */
    @ExcelProperty(value = "计量单位")
    private String prodInfoUnit;

    /**
     * 包装规格
     */
    @ExcelProperty(value = "包装规格")
    private String prodInfoPackingSize;

    /**
     * 颜色
     */
    @ExcelProperty(value = "颜色")
    private String prodInfoColor;

    /**
     * 重量（g）
     */
    @ExcelProperty(value = "重量（g）")
    private String prodInfoWeight;

    /**
     * 材质
     */
    @ExcelProperty(value = "材质")
    private String prodInfoMaterial;

    /**
     * 功率（W）
     */
    @ExcelProperty(value = "功率（W）")
    private String prodInfoPower;

    /**
     * 电压（V）
     */
    @ExcelProperty(value = "电压（V）")
    private String prodInfoVoltage;

    /**
     * 容量（L）
     */
    @ExcelProperty(value = "容量（L）")
    private String prodInfoCapacity;

    /**
     * 其它要求
     */
    @ExcelProperty(value = "其它要求")
    private String prodInfoOtherRequirements;

    /**
     * 短描述(申码用)
     */
    @ExcelProperty(value = "短描述(申码用)")
    private String prodInfoDescription;

    /**
     * 基准价格
     */
    @ExcelProperty(value = "基准价（元）")
    private BigDecimal standardPrice;

    /**
     * 物料编码 唯一标识
     */
    @ExcelProperty(value = "物料编码")
    private String mdmCode;

    /**
     * 批次
     */
    @ExcelProperty(value = "批次")
    private String batchCode;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String prodRemark;

    /**
     * A码(A码物料编码)
     */
    @ExcelProperty(value="A码")
    private String mdgSku;

    /**
     * A码是否冻结：0.否，1.是
     */
    @ExcelProperty(value="A码是否冻结：0.否，1.是")
    private String alphaWhetherFreeze;

    /**
     * 商品编码（CNPC）
     */
    @ExcelProperty(value = "商品编码（CNPC）")
    private String cnpcProductCode;

    /**
     * 商品流水码(提报单号)
     */
    @ExcelProperty(value="提报单号")
    private String purchaseRecordCode;

    /**
     * 评审批次号
     */
    @ExcelProperty(value="评审批次号")
    private String evaluationBatchCode;
}
