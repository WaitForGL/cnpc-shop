package com.cnpc.shop.standardcommodity.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.dromara.easyes.annotation.IndexField;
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
@ColumnWidth(30)
public class CnpcMdmProductExcelVO {

    @ExcelProperty(value = "序号")
    private Integer sort;

    /**
     * 标包
     */
    @ExcelProperty(value = "标包")
    private String packageName;

    /**
     * 物资分类
     */
    @ExcelProperty(value = "物资分类")
    private String materialClass;

    @ExcelProperty(value="需求提报单位名称")
    private String submitUnitName;

    @ExcelProperty(value="需求提报单位编码")
    private String submitUnitCode;

    /**
     * 分类编码
     */
    @ExcelProperty(value = "MDM分类编码")
    private String mdmCatCode;

    /**
     * 分类名称
     */
    @ExcelProperty(value = "MDM分类名称")
    private String mdmCatName;

    /**
     * mdg（A码）分类编码
     */
    @ExcelProperty(value="MDG分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ExcelProperty(value="MDG分类名称")
    private String mdgCatName;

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
     * 是否具备市场通用性【0否 1是】
     */
    @ExcelProperty(value = "是否具备市场通用性")
    @ApiModelProperty(value="是否具备市场通用性【0否 1是】")
    private String whetherMarketGenerality;

    /**
     * 是否存在以品牌指定等方式违反招标六项禁令【0否 1是】
     */
    @ExcelProperty(value = "是否存在以品牌指定等方式违反招标六项禁令")
    @ApiModelProperty(value="是否存在以品牌指定等方式违反招标六项禁令【0否 1是】")
    private String whetherViolateTenderBan;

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
     * 商品编码（CNPC）
     */
    @ExcelProperty(value = "商品编码（CNPC）")
    private String cnpcProductCode;

//    /**
//     * 批次
//     */
//    @ExcelProperty(value = "批次")
//    private String batchCode;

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
     * 商品流水码(提报单号)
     */
    @ExcelProperty(value="提报单号")
    private String purchaseRecordCode;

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
    @ExcelProperty(value="上下架状态")
    private String state;

    /**
     * 下架原因
     */
    @ExcelProperty(value="下架原因")
    private String removeRemark;

    /**
     * 下架备注
     */
    @ExcelProperty(value="下架备注")
    private String shelfStatusNotes;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String prodRemark;

    public void setWhetherMarketGenerality(String whetherMarketGenerality) {
        if ("0".equals(whetherMarketGenerality)) {
            this.whetherMarketGenerality = "否";
        } else if ("1".equals(whetherMarketGenerality)) {
            this.whetherMarketGenerality = "是";
        } else {
            this.whetherMarketGenerality = whetherMarketGenerality;
        }
    }

    public void setWhetherViolateTenderBan(String whetherViolateTenderBan) {
        if ("0".equals(whetherViolateTenderBan)) {
            this.whetherViolateTenderBan = "否";
        } else if ("1".equals(whetherViolateTenderBan)) {
            this.whetherViolateTenderBan = "是";
        } else {
            this.whetherViolateTenderBan = whetherViolateTenderBan;
        }
    }
}
