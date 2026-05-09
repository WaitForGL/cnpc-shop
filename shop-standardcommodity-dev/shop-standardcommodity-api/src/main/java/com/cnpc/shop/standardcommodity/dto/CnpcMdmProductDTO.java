package com.cnpc.shop.standardcommodity.dto;

import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.rely.Analyzer;
import org.dromara.easyes.annotation.rely.FieldType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description 中石油mdm商品库TO
 * @date Created in 2024/12/26 14:42
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class CnpcMdmProductDTO {

    /**
     * id
     */
    @ApiModelProperty(value = "主键")
    private String id;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updatedTime;

    /**
     * 标包名
     */
    @ApiModelProperty(value = "标包名")
    private String packageName;

    /**
     * 物资分类
     */
    @ApiModelProperty(value = "物资分类")
    private String materialClass;

    /**
     * 分类编码
     */
    @ApiModelProperty(value = "分类编码")
    private String mdmCatCode;

    /**
     * 分类名称
     */
    @ApiModelProperty(value = "分类名称")
    private String mdmCatName;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名称")
    private String prodInfoName;

    /**
     * 所属品牌
     */
    @ApiModelProperty(value = "所属品牌")
    private String prodInfoBrand;

    /**
     * 型号
     */
    @ApiModelProperty(value = "型号")
    private String prodInfoModel;

    /**
     * 产品规格
     */
    @ApiModelProperty(value = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 计量单位
     */
    @ApiModelProperty(value = "计量单位")
    private String prodInfoUnit;

    /**
     * 包装规格
     */
    @ApiModelProperty(value = "包装规格")
    private String prodInfoPackingSize;

    /**
     * 颜色
     */
    @ApiModelProperty(value = "颜色")
    private String prodInfoColor;

    /**
     * 重量（g）
     */
    @ApiModelProperty(value = "重量（g）")
    private String prodInfoWeight;

    /**
     * 材质
     */
    @ApiModelProperty(value = "材质")
    private String prodInfoMaterial;

    /**
     * 功率（W）
     */
    @ApiModelProperty(value = "功率（W）")
    private String prodInfoPower;

    /**
     * 电压（V）
     */
    @ApiModelProperty(value = "电压（V）")
    private String prodInfoVoltage;

    /**
     * 容量（L）
     */
    @ApiModelProperty(value = "容量（L）")
    private String prodInfoCapacity;

    /**
     * 其它要求
     */
    @ApiModelProperty(value = "其它要求")
    private String prodInfoOtherRequirements;

    /**
     * 短描述(申码用)
     */
    @ApiModelProperty(value = "短描述(申码用)")
    private String prodInfoDescription;

    /**
     * 基准价格
     */
    @ApiModelProperty(value = "基准价格")
    private BigDecimal standardPrice;

    /**
     * 物料编码 唯一标识
     */
    @ApiModelProperty(value = "物料编码")
    private String mdmCode;

    /**
     * 批次
     */
    @ApiModelProperty(value = "批次")
    private String batchCode;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String prodRemark;

    /**
     * 状态 1上架
     */
    @ApiModelProperty(value="状态")
    private String state;

    /**
     * A码(A码物料编码)
     */
    @ApiModelProperty(value="A码(物料编码)")
    private String mdgSku;

    /**
     * cnpc商品编码
     */
    @ApiModelProperty(value = "cnpc商品编码")
    private String cnpcProductCode;

    /**
     * 商品流水码(提报单号)
     */
    @ApiModelProperty(value="商品流水码(提报单号)")
    private String purchaseRecordCode;

    /**
     * 下架原因
     */
    @ApiModelProperty(value = "下架原因")
    private String removeRemark;

    /**
     * 上下架备注
     */
    @ApiModelProperty(value = "上下架备注")
    private String shelfStatusNotes;

    /**
     * mdg（A码）主表ID
     */
    @ApiModelProperty(value="mdg（A码）主表ID")
    private String mdgCategoryId;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value="mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value="mdg（A码）分类名称")
    private String mdgCatName;

    /**
     * mdg（A码）基本计量单位代码
     */
    @ApiModelProperty(value="mdg（A码）基本计量单位代码")
    private String mdgUnitCode;

    /**
     * mdg（A码）基本计量单位描述
     */
    @ApiModelProperty(value="mdg（A码）基本计量单位描述")
    private String mdgUnit;

    /**
     * mdg（A码）产品特性 json
     */
    @ApiModelProperty(value="mdg（A码）产品特性 json")
    private String mdgCategoryAttributiveJson;

    /**
     * 特征属性成员列表
     */
    @ApiModelProperty(value = "mdg-特征属性成员列表")
    private List<AttributiveValueMember> mdgAttributiveValueMemberList;

    @ApiModelProperty("提报单位名称")
    private String submitUnitName;

    @ApiModelProperty("提报单位编码")
    private String submitUnitCode;
}
