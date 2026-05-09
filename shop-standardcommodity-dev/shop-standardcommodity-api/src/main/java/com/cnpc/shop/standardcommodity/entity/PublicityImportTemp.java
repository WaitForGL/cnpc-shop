package com.cnpc.shop.standardcommodity.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 开始公示数据导出
 *
 * @author：wq
 * @date：2025/2/22/周六 9:53
 */
@Data
@TableName("tb_publicity_import_temp")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "公示导入临时表")
public class PublicityImportTemp extends Model<PublicityImportTemp> {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Long id;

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
    @ApiModelProperty(value="商品属性：条形码")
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
     * 短描述(申码用)
     */
    @Excel(name = "短描述")
    private String prodInfoDescription;

    /**
     * 基准价格
     */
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
    @ApiModelProperty(value="提报单号")
    @Excel(name = "提报单号")
    @NotNull(message = "提报单号不能为空")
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
     * 报审批次号
     */
    @ApiModelProperty(value = "批次号")
    @Excel(name = "批次号")
    @NotNull(message = "批次号不能为空")
    private String evaluationBatchCode;

    @Excel(name = "批次名称")
    private String evaluationBatchName;

    @Excel(name = "公示状态", replace = {"不通过_53", "通过_54"})
    @NotNull(message = "公示状态不能为空")
    @Pattern(regexp = "^通过|不通过$", message = "公示状态只是'通过'或'不通过'")
    private String publicityState;

    @Excel(name = "公示意见")
    private String publicityOpinion;
}
