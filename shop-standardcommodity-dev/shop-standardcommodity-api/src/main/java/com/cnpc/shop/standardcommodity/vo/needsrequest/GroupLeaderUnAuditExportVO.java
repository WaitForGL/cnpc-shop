package com.cnpc.shop.standardcommodity.vo.needsrequest;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购申请表(含评审信息)
 *
 * @author yangmingquan
 * @date 2024-11-14 16:13:22
 */
@Data
@HeadFontStyle(fontHeightInPoints = 10)
@ColumnWidth(12)
public class GroupLeaderUnAuditExportVO {
    /**
     * 商品属性：物资分类
     */
    @ExcelProperty(value = "物资分类")
    private String prodInfoGoodsType;

    /**
     * mdg（A码）分类编码
     */
    @ExcelProperty(value = "MDG分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ExcelProperty(value = "MDG分类名称")
    private String mdgCatName;

    /**
     * 商品属性：条形码
     */
    @ExcelProperty(value = "条形码")
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @ExcelProperty(value = "商品名称")
    private String prodInfoName;

    /**
     * 商品属性：品牌
     */
    @ExcelProperty(value = "品牌")
    private String prodInfoBrand;

    /**
     * 商品属性：型号
     */
    @ExcelProperty(value = "型号")
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @ExcelProperty(value = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @ExcelProperty(value = "计量单位")
    private String prodInfoUnit;

    /**
     * 商品属性：包装规格
     */
    @ExcelProperty(value = "包装规格")
    private String prodInfoPackingSize;

    /**
     * 商品属性：颜色
     */
    @ExcelProperty(value = "颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量
     */
    @ExcelProperty(value = "重量")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ExcelProperty(value = "材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率
     */
    @ExcelProperty(value = "功率")
    private String prodInfoPower;

    /**
     * 商品属性：电压
     */
    @ExcelProperty(value = "电压")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量
     */
    @ExcelProperty(value = "容量")
    private String prodInfoCapacity;

    /**
     * 商品属性：其他要求
     */
    @ExcelProperty(value = "其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 是否具备市场通用性【0否 1是】
     */
    @ExcelProperty(value = "是否具备市场通用性")
    private String whetherMarketGenerality;

    /**
     * 是否存在以品牌指定等方式违反招标六项禁令【0否 1是】
     */
    @ExcelProperty(value = "是否存在以品牌指定等方式违反招标六项禁令")
    private String whetherViolateTenderBan;

    /**
     * 短描述(申码用)
     */
    @ExcelProperty(value = "短描述")
    private String prodInfoDescription;

    /**
     * 基准价格
     */
    @ExcelProperty(value = "商品基准价")
    @ColumnWidth(12)
    private BigDecimal basePrice;

    @ExcelProperty(value = "链接价格")
    private BigDecimal suggestBasePrice;

    /**
     * 定价链接
     */
    @ExcelProperty(value = "定价链接")
    private String pricingUrl;

    /**
     * 价格
     */
    @ExcelProperty(value = "商品价格")
    private String referenceGoodsPrice;

    /**
     * 参考商品链接
     */
    @ExcelProperty(value = "商品链接")
    @ColumnWidth(20)
    private String referenceGoodsLink;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    @ColumnWidth(20)
    private String operationRemark;

    /**
     * MDG信息
     */
    @ApiModelProperty(value = "MDG信息")
    @ExcelProperty(value = "MDG信息")
    @ColumnWidth(20)
    private String mdgInfo;

    /**
     * 提报单号
     */
    @ApiModelProperty(value = "提报单号")
    @ExcelProperty(value = "提报单号")
    private String purchaseRecord;

    /**
     * 创建人全名
     */
    @ExcelProperty(value = "提报人")
    private String createUserFullName;

    /**
     * 创建人部门
     */
    @ExcelProperty(value = "提报单位")
    @ColumnWidth(18)
    private String createUserDeptName;

    /**
     * 提交日期
     */
    @ExcelProperty(value = "提报时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(18)
    private LocalDateTime reporterSubmitDate;

    /**
     * 提报人联系方式
     */
    @ExcelProperty(value = "联系方式")
    private String createUserPhone;

    /**
     * 审核人全名
     */
    @ExcelProperty(value = "审核人")
    private String undertakerFullName;

    /**
     * 审核日期
     */
    @ExcelProperty(value = "审核日期")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(20)
    private LocalDateTime undertakerTime;

    /**
     * 审核状态
     */
    @ExcelProperty(value = "审核状态")
    @ColumnWidth(15)
    private String submitState;

    /**
     * 审核意见
     */
    @ExcelProperty(value = "审核意见")
    @ColumnWidth(15)
    private String operationAuditRemark;

    /**
     * 合并的单位
     */
    @ExcelProperty(value = "合并的单位")
    @ColumnWidth(20)
    private String mergedUnit;
    /**
     * 组长单位审核结果
     */
    @ExcelProperty(value = "组长单位审核结果")
    @ColumnWidth(18)
    private String teamLeaderAuditResult;

    /**
     * 组长单位审核意见
     */
    @ExcelProperty(value = "组长单位审核意见")
    @ColumnWidth(18)
    private String teamLeaderAuditRemark;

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
