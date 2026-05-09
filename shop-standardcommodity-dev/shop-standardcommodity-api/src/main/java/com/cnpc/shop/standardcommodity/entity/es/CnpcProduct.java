package com.cnpc.shop.standardcommodity.entity.es;

import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.IndexId;
import org.dromara.easyes.annotation.IndexName;
import org.dromara.easyes.annotation.Settings;
import org.dromara.easyes.annotation.rely.FieldType;
import org.dromara.easyes.annotation.rely.IdType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 中石油标准商品库
 *
 * @author yangmingquan
 * @date 2024-12-03 14:30:10
 */
@Data
@ApiModel(value = "中石油标准商品库")
@IndexName(value = "cnpc_product")
@Settings(shardsNum = 6, replicasNum = 1)
public class CnpcProduct {

    /**
     * id
     */
    @IndexId(type = IdType.NONE)
    @ApiModelProperty(value = "id")
    private String id;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @IndexField(fieldType = FieldType.DATE)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @IndexField(fieldType = FieldType.DATE)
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
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal standardPrice;

    /**
     * 最新的定价/调价日期
     */
    @ApiModelProperty(value = "最新的定价/调价日期")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd")
    private LocalDate latestPriceDate;

    /**
     * 调价预警日期
     */
    @ApiModelProperty(value = "调价预警日期")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd")
    private LocalDate priceWarningDate;

    /**
     * 商品状态：1.正常
     */
    @ApiModelProperty(value = "商品状态：1.正常")
    private String state;

    /**
     * 评分
     */
    @ApiModelProperty(value = "评分")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal score;

    /**
     * 审批人
     */
    @IndexField(exist = false)
    @ApiModelProperty(value = "审批人")
    private String approver;

    /**
     * 审批人
     */
    @IndexField(exist = false)
    @ApiModelProperty(value = "审批人姓名")
    private String approverFullName;


    /**
     * 审批意见
     */
    @IndexField(exist = false)
    @ApiModelProperty(value = "审批意见")
    private String approveRemark;
}
