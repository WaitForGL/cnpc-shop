package com.cnpc.shop.standardcommodity.dto.needsrequest;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-14 16:13:22
 */
@Getter
@Setter
@Validated
public class NeedsRequestQueryDTO {

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    @Null(message = "创建人不允许有值")
    private String createdBy;

    /**
     * 部门id
     */
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 部门id集合
     */
    @ApiModelProperty(value = "部门id集合")
    @Null(message = "部门id不允许有值")
    private List<Integer> deptIds;

    /**
     * 审核状态
     */
    @ApiModelProperty(value = "审核状态")
    private String status;

    /**
     * 查询的审核状态
     */
    @ApiModelProperty(value = "查询的审核状态")
    @Null(message = "查询的审核状态不允许有值")
    private List<String> eqStatuses;

    /**
     * 分页类型
     */
    @ApiModelProperty(value = "分页类型")
    @NotNull(message = "状态不允许为空")
    private String pageType;

    /**
     * 审核层级
     */
    @ApiModelProperty(value = "审核层级")
    private List<Integer> regulationsLevels;

    /**
     * 是否需要局级单位多级审核【0否 1是】
     */
    @ApiModelProperty(value = "是否需要局级单位多级审核【0否 1是】")
    private String whetherRegulationsReview;

    /**
     * 局级单位多级审核username
     */
    @ApiModelProperty(value="局级单位多级审核username")
    private String regulationsReviewUserName;

    /**
     * 局级单位多级审核状态
     */
    @ApiModelProperty(value="局级单位多级审核状态")
    private String regulationsReviewState;

    /**
     * 品类组多级审核username
     */
    @ApiModelProperty(value="品类组多级审核username")
    private String undertakerPreReviewUserName;

    /**
     * 品类组多级审核层级
     */
    @ApiModelProperty(value="品类组多级审核层级")
    private List<Integer> undertakerPreReviewLevels;

    /**
     * 查询已通过,2026/3/20日添加，因复审与备案审核顺序变换，导致审核层级从1-2-3，变为1-3-2。为了兼容历史已通过数据能够查询到，添加此标识
     */
    @ApiModelProperty(value="查询已通过")
    private String queryAlreadyPassedFlag;

    /**
     * 品类组多级审核状态
     */
    @ApiModelProperty(value="品类组多级审核状态")
    private String undertakerPreReviewState;

    /**
     * 品类组多级审核状态集合
     */
    @ApiModelProperty(value="品类组多级审核状态集合")
    private List<String> undertakerPreReviewStates;

    /**
     * 运营人员前置是否需要多级审核【0否 1是】
     */
    @ApiModelProperty(value="运营人员前置是否需要多级审核【0否 1是】")
    private String whetherUndertakerPreReview;

    /**
     * 导出数据id集合
     */
    @ApiModelProperty(value = "导出数据id集合")
    private List<Long> ids;

    /**
     * 导出数据id集合
     */
    @ApiModelProperty(value = "导出数据id集合")
    private List<Long> requestIds;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * 第三方商品名称
     */
    @ApiModelProperty(value = "第三方数据来源")
    private String thirdPartyProductSource;

    /**
     * 无商品填报：商品来源
     */
    @ApiModelProperty(value="无商品填报：商品来源")
    private String referenceGoodsPlatform;

    /**
     * 第三方品牌名称
     */
    @ApiModelProperty(value = "第三方品牌名称")
    private String thirdPartyProductBrand;

    /**
     * mdg（A码）分类编码集合
     */
    @ApiModelProperty(value = "mdg（A码）分类编码集合")
    private String mdgCodes;

    /**
     * mdg大类编码集合
     */
    @ApiModelProperty(value = "mdg大类编码集合")
    private List<String> mdgTopCodes;

    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    private String prodInfoGoodsType;


    /**
     * 商品属性：物资分类字典值
     */
    @ApiModelProperty(value="商品属性：物资分类字典值")
    private String prodInfoGoodsTypeDict;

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


    /**
     * 是否查合并信息
     */
    @ApiModelProperty(value = "是否查合并信息：0否 1是")
    private String queryMerge;

    /**
     * 合并层级
     */
    @ApiModelProperty(value = "合并层级")
    private Integer mergeLevel;

    /**
     * 业务员提报时间
     */
    @ApiModelProperty(value = "业务员提报时间")
    private LocalDateTime reporterSubmitDateStart;

    /**
     * 业务员提报时间
     */
    @ApiModelProperty(value = "业务员提报时间")
    private LocalDateTime reporterSubmitDateEnd;

    /**
     * 填报人部门
     */
    @ApiModelProperty(value = "填报人部门")
    private String createUserDeptName;

    //审核记录表需要查询参数======================================开始
    /**
     * 审核人
     */
    @ApiModelProperty(value="审核人")
    private String recordAuditor;

    /**
     * 审核状态
     */
    @ApiModelProperty(value="审核状态")
    private String recordAuditStatus;

    /**
     * 审核状态
     */
    @ApiModelProperty(value="审核状态")
    private List<String> recordAuditStatuses;
    //审核记录表需要查询参数======================================结束

    //电商采购管理员前置审核需要查询参数======================================开始
    /**
     * 电商采购管理员前置多级待审核部门id
     */
    @ApiModelProperty(value = "电商采购管理员前置多级待审核部门id")
    private Integer enterprisePreReviewPendingDeptId;

    /**
     * 电商采购管理员前置是否需要多级审核【0否 1是】
     */
    @ApiModelProperty(value = "电商采购管理员前置是否需要多级审核【0否 1是】")
    private String whetherEnterprisePreReview;

    /**
     * 电商采购管理员前置多级审核username
     */
    @ApiModelProperty(value="电商采购管理员前置多级审核username")
    private String enterprisePreReviewUserName;

    /**
     * 电商采购管理员前置多级审核状态
     */
    @ApiModelProperty(value="电商采购管理员前置多级审核状态")
    private String enterprisePreReviewState;
    //电商采购管理员前置审核需要查询参数======================================结束

    /**
     * 审核记录开始时间
     */
    @ApiModelProperty(value = "审核记录开始时间")
    private LocalDateTime processStartTime;

    /**
     * 审核记录结束时间
     */
    @ApiModelProperty(value = "审核记录结束时间")
    private LocalDateTime processEndTime;

    /**
     * 审核状态
     */
    @ApiModelProperty(value = "审核状态")
    private String auditStatus;

}
