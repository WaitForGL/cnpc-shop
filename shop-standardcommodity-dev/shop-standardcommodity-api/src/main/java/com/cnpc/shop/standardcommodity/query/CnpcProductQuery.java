package com.cnpc.shop.standardcommodity.query;

import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.IndexId;
import org.dromara.easyes.annotation.rely.FieldType;
import org.dromara.easyes.annotation.rely.IdType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @program: shop
 * @description: 中石油标准库
 * @author: xueyh
 * @create: 2024-12-16 11:01
 **/
@Getter
@Setter
@ToString
public class CnpcProductQuery{

    @ApiModelProperty(value = "id")
    @IndexId(type = IdType.NONE)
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
     * A码商品sku(物料编码)
     */
    @ApiModelProperty(value="A码商品sku(物料编码)")
    private String mdgSku;

    /**
     * 8位码商品sku(物料编码)
     */
    @ApiModelProperty(value="8位码商品sku(物料编码)")
    private String mdmSku;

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
    @ApiModelProperty(value = "mdg（A码）产品特性 json")
    @IndexField(fieldType = FieldType.NESTED, nestedClass = AttributiveValueMember.class)
    private List<AttributiveValueMember> mdgCategoryAttributiveJson;

    /**
     * mdm（8位码）分类编码
     */
    @ApiModelProperty(value="mdm（8位码）分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @ApiModelProperty(value="mdm（8位码）分类名称")
    private String mdmCatName;

    /**
     * mdm（8位码）基本计量单位
     */
    @ApiModelProperty(value="mdm（8位码）基本计量单位")
    private String mdmUnitCode;

    /**
     * mdm（8位码）基本计量单位描述
     */
    @ApiModelProperty(value="mdm（8位码）基本计量单位描述")
    private String mdmUnit;

    /**
     * mdm（8位码）产品特性 json
     */
    @IndexField(fieldType = FieldType.NESTED, nestedClass = AttributiveValueMember.class)
    @ApiModelProperty(value = "mdm（8位码）产品特性 json")
    private List<AttributiveValueMember> mdmCategoryAttributiveJson;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value="商品属性：商品名称")
    private String prodInfoName;

    /**
     * 商品属性：其他要求
     */
    @ApiModelProperty(value="商品属性：其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 商品属性：短描述
     */
    @ApiModelProperty(value="商品属性：短描述")
    private String prodInfoDescription;

    /**
     * 基准价格
     */
    @ApiModelProperty(value="基准价格")
    private BigDecimal standardPrice;

    /**
     * 最新的定价/调价日期
     */
    @ApiModelProperty(value = "最新的定价/调价日期")
    private LocalDate latestPriceDate;

    /**
     * 调价预警日期
     */
    @ApiModelProperty(value = "调价预警日期")
    private LocalDate priceWarningDate;

    /**
     * 商品状态：1.正常
     */
    @ApiModelProperty(value = "商品状态：1.正常")
    private String state;

    /**
     * 商品颜色
     */
    @ApiModelProperty(value = "商品颜色")
    private String prodInfoColor;

    /**
     * 商品重量
     */
    @ApiModelProperty(value = "商品重量")
    private String prodInfoWeight;

    /**
     * 标包
     */
    @ApiModelProperty(value = "标包")
    private String prodInfoStandardPackage;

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
     * 材质
     */
    @ApiModelProperty(value = "材质")
    private String prodInfoMaterial;

    /**
     * 功率
     */
    @ApiModelProperty(value = "功率")
    private String prodInfoPower;

    /**
     * 电压
     */
    @ApiModelProperty(value = "电压")
    private String prodInfoVoltage;

    /**
     * 标准库导出ID
     */
    @ApiModelProperty(value="标准库导出ID")
    @JsonProperty("ids")
    private String ids;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="是否下一页: 当前页 0 下一页 1")
    private String nxtPage;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="下一页索引ID")
    private List<Object> nextSearchAfter;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="下一页索引评分")
    private List<Object> nextSearchAfterScore;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="当前页数量")
    private int size;

    /**
     * 评分
     */
    @ApiModelProperty(value="评分")
    private Double score;

    /**
     *规格型号
     */
    @ApiModelProperty(value="规格型号")
    private String specification;
}
