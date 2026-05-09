package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 类注释
 *
 * @author：wq
 * @date：2025/2/20/周四 9:56
 */
@Data
public class OperationBatchDetailQuery {

    @ApiModelProperty("批次编号")
    private String batchCode;

    @ApiModelProperty("数据状态:44-组长单位已提报总部;51-总部评审未通过（不公示）;52-公示中;53-公示未通过;54-公示通过")
    private String submitState;

    @ApiModelProperty("评审状态: 1-通过，2-存疑")
    private String evaluationState;

    /**
     * 第三方品牌名称
     */
    @ApiModelProperty(value = "第三方品牌名称")
    private String thirdPartyProductBrand;

    /**
     * 无商品填报：商品来源
     */
    @ApiModelProperty(value="商品来源")
    private String referenceGoodsPlatform;

    /**
     * mdg（A码）分类编码集合
     */
    @ApiModelProperty(value = "mdg（A码）分类编码集合")
    private String mdgCodes;

    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    private String prodInfoGoodsType;

    /**
     * 商品属性：分类编码
     */
    @ApiModelProperty(value = "商品属性：分类编码")
    private String prodInfoGoodsTypeCode;

    /**
     * 商品属性：分类名称
     */
    @ApiModelProperty(value = "商品属性：分类名称")
    private String prodInfoGoodsTypeName;

    /**
     * 商品属性：条形码
     */
    @ApiModelProperty(value = "商品属性：条形码")
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value = "商品属性：商品名称")
    private String prodInfoName;

    /**
     * 商品属性：品牌
     */
    @ApiModelProperty(value = "商品属性：品牌")
    private String prodInfoBrand;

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

    @ApiModelProperty(value="填报人部门")
    private String createUserDeptName;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * 业务员提报时间
     */
    @ApiModelProperty(value = "业务员提报时间开始")
    private LocalDateTime reporterSubmitDateStart;

    /**
     * 业务员提报时间
     */
    @ApiModelProperty(value = "业务员提报时间结束")
    private LocalDateTime reporterSubmitDateEnd;

    @ApiModelProperty(value = "部门Id")
    private Long deptId;

    @ApiModelProperty(value = "评审批次编号")
    private String evaluationBatchCode;

    @ApiModelProperty(value = "选中Id集合")
    private List<Long> ids;

}
