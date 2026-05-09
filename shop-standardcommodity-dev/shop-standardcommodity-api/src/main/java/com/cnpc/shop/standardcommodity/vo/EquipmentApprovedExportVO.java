package com.cnpc.shop.standardcommodity.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author gongzhenhuan
 */
@Data
public class EquipmentApprovedExportVO {

    /**
     * 物资分类
     */
    @ExcelProperty(value = "物资分类")
    @Excel(name = "物资分类")
    private String prodInfoGoodsType;

    /**
     * mdg（A码）分类编码
     */
    @ExcelProperty(value = "MDG分类编码")
    @Excel(name = "MDG分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ExcelProperty(value = "MDG分类名称")
    @Excel(name = "MDG分类名称")
    private String mdgCatName;

    /**
     * 条形码
     */
    @ExcelProperty(value = "条形码")
    @Excel(name = "条形码")
    private String prodInfoBarCode;

    /**
     * 商品名称
     */
    @ExcelProperty(value = "商品名称")
    @Excel(name = "商品名称")
    private String prodInfoName;

    /**
     * 品牌
     */
    @ExcelProperty(value = "品牌")
    @Excel(name = "品牌")
    private String prodInfoBrand;

    /**
     * 型号
     */
    @ExcelProperty(value = "型号")
    @Excel(name = "型号")
    private String prodInfoModel;

    /**
     * 产品规格
     */
    @ExcelProperty(value = "产品规格")
    @Excel(name = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 计量单位
     */
    @ExcelProperty(value = "计量单位")
    @Excel(name = "计量单位")
    private String prodInfoUnit;

    /**
     * 包装规格
     */
    @ExcelProperty(value = "包装规格")
    @Excel(name = "包装规格")
    private String prodInfoPackingSize;

    /**
     * 颜色
     */
    @ExcelProperty(value = "颜色")
    @Excel(name = "颜色")
    private String prodInfoColor;

    /**
     * 重量
     */
    @ExcelProperty(value = "重量")
    @Excel(name = "重量")
    private String prodInfoWeight;

    /**
     * 材质
     */
    @ExcelProperty(value = "材质")
    @Excel(name = "材质")
    private String prodInfoMaterial;

    /**
     * 功率
     */
    @ExcelProperty(value = "功率")
    @Excel(name = "功率")
    private String prodInfoPower;

    /**
     * 电压
     */
    @ExcelProperty(value = "电压")
    @Excel(name = "电压")
    private String prodInfoVoltage;

    /**
     * 容量
     */
    @ExcelProperty(value = "容量")
    @Excel(name = "容量")
    private String prodInfoCapacity;

    /**
     * 其他要求
     */
    @ExcelProperty(value = "其他要求")
    @Excel(name = "其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 是否具备市场通用性【0否 1是】
     */
    @ExcelProperty(value = "是否具备市场通用性")
    @Excel(name = "是否具备市场通用性")
    private String whetherMarketGenerality;

    /**
     * 是否存在以品牌指定等方式违反招标六项禁令【0否 1是】
     */
    @ExcelProperty(value = "是否存在以品牌指定等方式违反招标六项禁令")
    @Excel(name = "是否存在以品牌指定等方式违反招标六项禁令")
    private String whetherViolateTenderBan;

    /**
     * 短描述(申码用)
     */
    @ExcelProperty(value = "短描述")
    @Excel(name = "短描述")
    private String prodInfoDescription;

    /**
     * 建议基准价
     */
    @ExcelProperty(value="建议基准价")
    @Excel(name = "建议基准价", format = "0.00")
    private BigDecimal basePrice;

    /**
     * 基准价格
     */
    @ExcelProperty(value="链接价格")
    @Excel(name = "链接价格", format = "0.00")
    private BigDecimal suggestBasePrice;

    /**
     * 定价链接
     */
    @ExcelProperty(value="定价链接")
    @Excel(name = "定价链接")
    private String pricingUrl;

    /**
     * 价格
     */
    @ExcelProperty(value="商品价格")
    @Excel(name = "商品价格")
    private String referenceGoodsPrice;

    /**
     * 参考商品链接
     */
    @ExcelProperty(value="商品链接")
    @Excel(name = "商品链接")
    private String referenceGoodsLink;

    /**
     * 备注
     */
    @ExcelProperty(value="备注")
    @Excel(name = "备注")
    private String operationRemark;

    /**
     * MDG信息
     */
    @ExcelProperty(value = "MDG信息")
    @Excel(name = "MDG信息")
    private String mdgInfo;

    /**
     * 提报单号
     */
    @ExcelProperty(value = "提报单号")
    @Excel(name = "提报单号")
    private String purchaseRecord;

    /**
     * 创建人全名
     */
    @ExcelProperty(value = "创建人全名")
    @Excel(name = "提报人")
    private String createUserFullName;

    /**
     * 创建人部门
     */
    @ExcelProperty(value = "创建人部门")
    @Excel(name = "提报单位")
    private String createUserDeptName;

    /**
     * 提交日期
     */
    @ExcelProperty(value = "提交日期")
    @Excel(name = "提报时间", exportFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reporterSubmitDate;

    /**
     * 提报人联系方式
     */
    @ExcelProperty(value = "提报人联系方式")
    @Excel(name = "联系方式")
    private String createUserPhone;

    /**
     * 审核人全名
     */
    @ExcelProperty(value = "审核人全名")
    @Excel(name = "审核人")
    private String undertakerFullName;

    /**
     * 审核日期
     */
    @ExcelProperty(value = "审核日期")
    @Excel(name = "审核日期", exportFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime undertakerTime;

    /**
     * 审核状态
     */
    @ExcelProperty(value = "审核状态")
    @Excel(name = "审核状态")
    private String submitState;

    /**
     * 运营人员审核备注
     */
    @ExcelProperty(value = "运营人员审核备注")
    @Excel(name = "审核意见")
    private String operationAuditRemark;

    /**
     * 评审批次名称
     */
    @ExcelProperty(value = "评审批次名称")
    @Excel(name = "评审批次名称")
    private String evaluationBatchName;

    /**
     * 评审批次号
     */
    @ExcelProperty(value = "评审批次号")
    @Excel(name = "评审批次号")
    private String evaluationBatchCode;

    /**
     * 评审批次内编号
     */
    @ExcelProperty(value = "评审批次内编号")
    @Excel(name = "评审批次内编号")
    private Integer evaluationInBatchNo;

    /**
     * 合并的单位
     */
    @ExcelProperty(value="合并的单位")
    @Excel(name = "合并的单位")
    private String mergedUnit;

    /**
     * 物装部通过(0否1是2已拒绝)
     */
    @Excel(name = "物装部是否通过")
    @ExcelProperty(value="物装部是否通过")
    private String equipmentApproved;


    /**
     * 审核意见
     */
    @Excel(name = "审核意见")
    @ExcelProperty(value="审核意见")
    private String auditRemark;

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

