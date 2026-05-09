package com.cnpc.shop.standardcommodity.dto.needsrequestall;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-14 16:13:22
 */
@Getter
@Setter
public class NeedsRequestAllQuery {

    /**
     * 提报单号
     */
    @ApiModelProperty(value = "提报单号")
    private String purchaseRecord;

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
     * mdg（A码）分类编码集合
     */
    @ApiModelProperty(value = "mdg（A码）分类编码集合")
    private List<String> mdgCodes;

    /**
     * 查询的审核状态
     */
    @ApiModelProperty(value = "查询的审核状态")
    private List<String> eqStatuses;

    /**
     * 查询的审批记录审核状态
     */
    @ApiModelProperty(value = "查询的审批记录审核状态")
    private List<String> eqRecordAuditStates;

    /**
     * 导出数据id集合
     */
    @ApiModelProperty(value = "导出数据id集合")
    private List<Long> requestIds;

    /**
     * mdg大类编码集合
     */
    @ApiModelProperty(value = "mdg大类编码集合")
    private List<String> mdgTopCatCodes;

    /**
     * 提报单位id集合
     */
    @ApiModelProperty(value = "提报单位id集合")
    private List<Integer> deptIdList;

    /**
     * 评审批次编号
     */
    @ApiModelProperty(value = "评审批次编号")
    private String evaluationBatchCode;

    /**
     * 评审批次编号列表
     */
    @ApiModelProperty(value = "评审批次编号列表")
    private List<String> evaluationBatchCodeList;

    /**
     * 评审批次名称
     */
    @ApiModelProperty(value = "评审批次名称")
    private String evaluationBatchName;

    /**
     * 物装部评审前审核状态列表
     */
    @ApiModelProperty(value = "物装部评审前审核状态列表")
    private List<String> equipmentApprovedList;

    /**
     * 物装部评审最终意见状态列表
     */
    @ApiModelProperty(value = "物装部评审最终意见状态列表")
    private List<String> evaluationStateList;

    /**
     * 局级单位多级审核状态
     */
    @ApiModelProperty(value = "局级单位多级审核状态")
    private String regulationsReviewState;

    //------------------品类组---------------- start
    /**
     * 品类组多级审核状态
     */
    @ApiModelProperty(value = "品类组多级审核状态")
    private String undertakerPreReviewState;

    /**
     * 品类组多级审核层级
     */
    @ApiModelProperty(value = "品类组多级审核层级")
    private Integer undertakerPreReviewLevel;
    //-------------------品类组--------------- end
    /**
     * 阶段类型：0.品类组主审阶段，1.品类组备审阶段，2.商品标准化阶段，3.组长单位审核阶段，4.工程和物装管理部审核阶段，5.管理小组评审阶段，6.商品公示阶段
     */
    @ApiModelProperty(value = "阶段类型：0.品类组主审阶段，1.品类组备审阶段，2.商品标准化阶段，3.组长单位审核阶段，4.工程和物装管理部审核阶段，5.管理小组评审阶段，6.商品公示阶段")
    private String phaseType;
}
