package com.cnpc.shop.standardcommodity.vo.needsrequest;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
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
public class EvaluationInfoExportVO {


    /**
     * MDM标准库ID
     */
    @ApiModelProperty(value = "MDM标准库ID")
//    @Excel(name = "MDM标准库ID")
    private String mdmEsId;


    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    @Excel(name = "物资分类")
    private String prodInfoGoodsType;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value = "MDG分类编码")
    @Excel(name = "MDG分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value = "MDG分类名称")
    @Excel(name = "MDG分类名称")
    private String mdgCatName;

    /**
     * 商品属性：条形码
     */
    @ApiModelProperty(value = "商品属性：条形码")
    @Excel(name = "条形码")
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value = "商品属性：商品名称")
    @Excel(name = "商品名称")
    private String prodInfoName;

    /**
     * 商品属性：品牌
     */
    @ApiModelProperty(value = "商品属性：品牌")
    @Excel(name = "品牌")
    private String prodInfoBrand;

    /**
     * 商品属性：型号
     */
    @ApiModelProperty(value = "商品属性：型号")
    @Excel(name = "型号")
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @ApiModelProperty(value = "商品属性：产品规格")
    @Excel(name = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @ApiModelProperty(value = "商品属性：计量单位")
    @Excel(name = "计量单位")
    private String prodInfoUnit;

    /**
     * 商品属性：包装规格
     */
    @ApiModelProperty(value = "商品属性：包装规格")
    @Excel(name = "包装规格")
    private String prodInfoPackingSize;

    /**
     * 商品属性：颜色
     */
    @ApiModelProperty(value = "商品属性：颜色")
    @Excel(name = "颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量
     */
    @ApiModelProperty(value = "商品属性：重量")
    @Excel(name = "重量")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ApiModelProperty(value = "商品属性：材质")
    @Excel(name = "材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率
     */
    @ApiModelProperty(value = "商品属性：功率")
    @Excel(name = "功率")
    private String prodInfoPower;

    /**
     * 商品属性：电压
     */
    @ApiModelProperty(value = "商品属性：电压")
    @Excel(name = "电压")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量
     */
    @ApiModelProperty(value = "商品属性：容量")
    @Excel(name = "容量")
    private String prodInfoCapacity;

    /**
     * 商品属性：其他要求
     */
    @ApiModelProperty(value = "商品属性：其他要求")
    @Excel(name = "其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 是否具备市场通用性【0否 1是】
     */
    @Excel(name = "是否具备市场通用性")
    @ApiModelProperty(value="是否具备市场通用性【0否 1是】")
    private String whetherMarketGenerality;

    /**
     * 是否存在以品牌指定等方式违反招标六项禁令【0否 1是】
     */
    @Excel(name = "是否存在以品牌指定等方式违反招标六项禁令")
    @ApiModelProperty(value="是否存在以品牌指定等方式违反招标六项禁令【0否 1是】")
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
    @ApiModelProperty(value="建议基准价")
    @Excel(name = "建议基准价", format = "0.00")
    private BigDecimal basePrice;

    /**
     * 基准价格
     */
    @ApiModelProperty(value="基准价格")
    @Excel(name = "链接价格", format = "0.00")
    private BigDecimal suggestBasePrice;

    /**
     * 定价链接
     */
    @Excel(name = "定价链接")
    private String pricingUrl;

    /**
     * 价格
     */
    @Excel(name = "商品价格")
    private String referenceGoodsPrice;

    /**
     * 参考商品链接
     */
    @Excel(name = "商品链接")
    private String referenceGoodsLink;

    /**
     * 备注
     */
    @Excel(name = "备注")
    private String operationRemark;

    /**
     * MDG信息
     */
    @ApiModelProperty(value = "MDG信息")
    @Excel(name = "MDG信息")
    private String mdgInfo;

    /**
     * 提报单号
     */
    @ApiModelProperty(value = "提报单号")
    @Excel(name = "提报单号")
    private String purchaseRecord;

    /**
     * 创建人全名
     */
    @ApiModelProperty(value = "创建人全名")
    @Excel(name = "提报人")
    private String createUserFullName;

    /**
     * 创建人部门
     */
    @ApiModelProperty(value = "创建人部门")
    @Excel(name = "提报单位")
    private String createUserDeptName;

    /**
     * 提交日期
     */
    @ApiModelProperty(value = "提交日期")
    @Excel(name = "提报时间", exportFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reporterSubmitDate;

    /**
     * 提报人联系方式
     */
    @ApiModelProperty(value = "提报人联系方式")
    @Excel(name = "联系方式")
    private String createUserPhone;

    /**
     * 审核人全名
     */
    @ApiModelProperty(value = "审核人全名")
    @Excel(name = "审核人")
    private String undertakerFullName;

    /**
     * 审核日期
     */
    @ApiModelProperty(value = "审核日期")
    @Excel(name = "审核日期", exportFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime undertakerTime;

    /**
     * 审核状态
     */
    @ApiModelProperty(value = "审核状态")
    @Excel(name = "审核状态")
    private String submitState;

    /**
     * 运营人员审核备注
     */
    @ApiModelProperty(value = "运营人员审核备注")
    @Excel(name = "审核意见")
    private String operationAuditRemark;

    /**
     * 评审批次名称
     */
    @ApiModelProperty(value = "评审批次名称")
    @Excel(name = "评审批次名称")
    private String evaluationBatchName;

    /**
     * 评审批次号
     */
    @ApiModelProperty(value = "评审批次号")
    @Excel(name = "评审批次号")
    private String evaluationBatchCode;

    /**
     * 评审批次内编号
     */
    @ApiModelProperty(value = "评审批次内编号")
    @Excel(name = "评审批次内编号")
    private Integer evaluationInBatchNo;

    /**
     * 评审状态
     */
    @ApiModelProperty(value = "评审状态")
    @Excel(name = "评审状态")
    private String evaluationState;

    /**
     * 评审意见
     */
    @ApiModelProperty(value = "评审意见")
    @Excel(name = "评审意见")
    private String evaluationRemark;

    /**
     * 合并的单位
     */
    @ApiModelProperty(value="合并的单位")
    @Excel(name = "合并的单位")
    private String mergedUnit;

    public void setEvaluationState(String evaluationState) {
        if (null == evaluationState) {
            this.evaluationState = "未开始";
            return;
        }
        // 评审状态:0.处理中，1.通过，2.存疑，3.驳回后再次提交待处理
        switch (evaluationState) {
            case "0":
                this.evaluationState = "处理中";
                break;
            case "1":
                this.evaluationState = "通过";
                break;
            case "2":
                this.evaluationState = "不通过";
                break;
            case "3":
                this.evaluationState = "待处理";
                break;
            default:
                this.evaluationState = "未开始";
                break;
        }
    }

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
