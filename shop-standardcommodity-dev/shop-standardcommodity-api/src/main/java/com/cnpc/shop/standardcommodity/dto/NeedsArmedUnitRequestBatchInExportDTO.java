package com.cnpc.shop.standardcommodity.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@ToString
public class NeedsArmedUnitRequestBatchInExportDTO implements IExcelDataModel, IExcelModel {

    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 失败原因
     */
    private String errorMsg;



    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    @Excel(name = "物资分类",fixedIndex = 0)
    @NotBlank(message = "不能为空")
    private String prodInfoGoodsType;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value = "MDG分类编码")
    @Excel(name = "MDG分类编码")
    @NotBlank(message = "不能为空")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value = "MDG分类名称")
    @Excel(name = "MDG分类名称")
    @NotBlank(message = "不能为空")
    private String mdgCatName;

    /**
     * 商品属性：条形码
     */
    @ApiModelProperty(value="商品属性：条形码")
    @Excel(name = "条形码")
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value = "商品属性：商品名称")
    @Excel(name = "商品名称")
    @NotBlank(message = "不能为空")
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
     * 短描述(申码用)
     */
    @ExcelProperty(value = "短描述")
    @Excel(name = "短描述")
    private String prodInfoDescription;

    /**
     * 基准价格
     */
    @ApiModelProperty(value="基准价格")
    @Excel(name = "商品基准价")
    private BigDecimal basePrice;

    /**
     * 价格
     */
    @Excel(name = "商品价格")
    private String referenceGoodsPrice;

    /**
     * 参考商品链接
     */
    @Excel(name = "商品链接")
    private String link;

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
    @ApiModelProperty(value="提报单号")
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
     * 审核状态（组长单位初审已通过、组长单位初审驳回）
     */
    @ApiModelProperty(value="审核状态")
    @Excel(name = "审核状态")
    @NotBlank(message = "不能为空")
    private String submitState;

    /**
     * 审核意见
     */
    @ApiModelProperty(value="审核意见")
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
    @NotBlank(message = "不能为空")
    private String evaluationBatchCode;

    /**
     * 评审批次内编号
     */
    @ApiModelProperty(value = "评审批次内编号")
    @Excel(name = "评审批次内编号")
    private Integer evaluationInBatchNo;

    /**
     * 管理小组评审状态
     */
    @ApiModelProperty(value = "管理小组评审状态")
    @Excel(name = "管理小组评审状态")
    private String groupEvaluationState;

    /**
     * 评审状态
     */
    @ApiModelProperty(value = "评审状态")
    @Excel(name = "评审状态")
    @NotBlank(message = "不能为空")
    private String evaluationState;

    /**
     * 评审意见
     */
    @ApiModelProperty(value = "评审意见")
    @Excel(name = "评审意见")
    private String evaluationRemark;
}
