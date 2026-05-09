package com.cnpc.shop.standardcommodity.query;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-14 16:13:22
 */
@Getter
@Setter
@ToString
public class NeedsRequestQuery extends Model<NeedsRequestQuery> {


    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value = "delFlag")
    private Integer delFlag;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "租户id", hidden = true)
    private Integer tenantId;

    /**
     * 乐观锁
     */
    @ApiModelProperty(value = "乐观锁")
    @Version
    private Integer revision;

    /**
     * 第三方商品表id
     */
    @ApiModelProperty(value = "第三方商品表id")
    private String thirdPartyProductId;

    /**
     * 第三方数据来源
     */
    @ApiModelProperty(value = "第三方数据来源")
    private String thirdPartyProductSource;

    /**
     * mdg（A码）主表ID
     */
    @ApiModelProperty(value = "mdg（A码）主表ID")
    private Long mdgCategoryId;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value = "mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value = "mdg（A码）分类名称")
    private String mdgCatName;

    /**
     * mdg（A码）基本计量单位代码
     */
    @ApiModelProperty(value = "mdg（A码）基本计量单位代码")
    private String mdgUnitCode;

    /**
     * mdg（A码）基本计量单位描述
     */
    @ApiModelProperty(value = "mdg（A码）基本计量单位描述")
    private String mdgUnit;

    /**
     * mdg（A码）产品特性code json
     */
    @ApiModelProperty(value = "mdg（A码）产品特性code json")
    private String mdgCategoryAttributiveCode;

    /**
     * mdm（8位码）主表id
     */
    @ApiModelProperty(value = "mdm（8位码）主表id")
    private Long mdmId;

    /**
     * mdg（A码）产品特性名称 json
     */
    @ApiModelProperty(value = "mdg（A码）产品特性名称 json")
    private String mdgCategoryAttributiveName;

    /**
     * mdm（8位码）分类编码
     */
    @ApiModelProperty(value = "mdm（8位码）分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @ApiModelProperty(value = "mdm（8位码）分类名称")
    private String mdmCatName;

    /**
     * mdm（8位码）基本计量单位
     */
    @ApiModelProperty(value = "mdm（8位码）基本计量单位")
    private String mdmUnitCode;

    /**
     * mdm（8位码）基本计量单位描述
     */
    @ApiModelProperty(value = "mdm（8位码）基本计量单位描述")
    private String mdmUnit;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value = "商品属性：商品名称")
    private String prodInfoName;

    /**
     * 商品属性：商品包装清单
     */
    @ApiModelProperty(value = "商品属性：商品包装清单")
    private String prodInfoWareqd;

    /**
     * 商品属性：品牌
     */
    @ApiModelProperty(value = "商品属性：品牌")
    private String prodInfoBrand;

    /**
     * 商品属性：标包
     */
    @ApiModelProperty(value = "商品属性：标包")
    private String prodInfoStandardPackage;

    /**
     * 商品属性：包装规格
     */
    @ApiModelProperty(value = "商品属性：包装规格")
    private String prodInfoPackingSize;

    /**
     * 商品属性：颜色
     */
    @ApiModelProperty(value = "商品属性：颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量
     */
    @ApiModelProperty(value = "商品属性：重量")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ApiModelProperty(value = "商品属性：材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率
     */
    @ApiModelProperty(value = "商品属性：功率")
    private String prodInfoPower;

    /**
     * 商品属性：电压
     */
    @ApiModelProperty(value = "商品属性：电压")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量
     */
    @ApiModelProperty(value = "商品属性：容量")
    private String prodInfoCapacity;

    /**
     * 商品属性：其他要求
     */
    @ApiModelProperty(value = "商品属性：其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 商品属性：短描述
     */
    @ApiModelProperty(value = "商品属性：短描述")
    private String prodInfoDescription;

    /**
     * 提交日期
     */
    @ApiModelProperty(value = "提交日期")
    private LocalDateTime submitDate;

    /**
     * 提报类型 1有商品填报 2第三方商品池无商品填报
     */
    @ApiModelProperty(value = "提报类型 1有商品填报 2第三方商品池无商品填报")
    private String submissionType;

    /**
     * 无商品填报：参考商品链接
     */
    @ApiModelProperty(value = "无商品填报：参考商品链接")
    private String referenceGoodsLink;

    /**
     * 价格
     */
    @ApiModelProperty(value = "价格")
    private BigDecimal referenceGoodsPrice;

    /**
     * 无商品填报：商品来源
     */
    @ApiModelProperty(value = "无商品填报：商品来源")
    private String referenceGoodsPlatform;

    /**
     * 状态:
     */
    @ApiModelProperty(value = "状态:")
    private String status;

    /**
     * 商品属性：型号
     */
    @ApiModelProperty(value = "商品属性：型号")
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @ApiModelProperty(value = "商品属性：产品规格")
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @ApiModelProperty(value = "商品属性：计量单位")
    private String prodInfoUnit;

    /**
     * mdm（8位码）产品特性code json
     */
    @ApiModelProperty(value = "mdm（8位码）产品特性code json")
    private String mdmCategoryAttributiveCode;

    /**
     * mdm（8位码）产品特性名称 json
     */
    @ApiModelProperty(value = "mdm（8位码）产品特性名称 json")
    private String mdmCategoryAttributiveName;

}
