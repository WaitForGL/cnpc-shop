package com.cnpc.shop.standardcommodity.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gongzhenhuan
 */
@Data
public class ReviewProductionVO {

    /**
     * 品类组id
     */
    @ExcelIgnore
    @ApiModelProperty(value = "品类组id")
    private Long categoryReviewTeamId;

    /**
     * 品类组名称
     */
    @ExcelProperty(value = {"品类组", "品类组"})
    @ApiModelProperty(value = "品类组名称")
    private String categoryReviewTeamName;

    /**
     * 全量初审
     */
    @ExcelProperty(value = {"全量", "初审"})
    @ApiModelProperty(value = "全量初审")
    private Integer allPreliminaryReview;

    /**
     * 全量品类组复核
     */
    @ExcelProperty(value = {"全量", "复核"})
    @ApiModelProperty(value = "全量品类组复核")
    private Integer allReEvaluation;

    /**
     * 全量备审
     */
    @ExcelProperty(value = {"全量", "备审"})
    @ApiModelProperty(value = "全量备审")
    private Integer allPendingReview;

    /**
     * 全量专员
     */
    @ExcelProperty(value = {"全量", "专员"})
    @ApiModelProperty(value = "全量专员")
    private Integer allSpecialist;

    /**
     * 全量复核
     */
    @ExcelProperty(value = {"全量", "复核"})
    @ApiModelProperty(value = "全量复核")
    private Integer allReCheck;

    /**
     * 全量组长单位
     */
    @ExcelProperty(value = {"全量", "组长单位"})
    @ApiModelProperty(value = "全量组长单位")
    private Integer allGroupLeadUnit;

    /**
     * 已审核初审
     */
    @ExcelProperty(value = {"已审核", "初审"})
    @ApiModelProperty(value = "已审核初审")
    private Integer reviewedPreliminaryReview;

    /**
     * 已审核品类组复核
     */
    @ExcelProperty(value = {"已审核", "复核"})
    @ApiModelProperty(value = "已审核品类组复核")
    private Integer reviewedReEvaluation;

    /**
     * 已审核备审
     */
    @ExcelProperty(value = {"已审核", "备审"})
    @ApiModelProperty(value = "已审核备审")
    private Integer reviewedPendingReview;

    /**
     * 已审核专员
     */
    @ExcelProperty(value = {"已审核", "专员"})
    @ApiModelProperty(value = "已审核专员")
    private Integer reviewedSpecialist;

    /**
     * 已审核复核
     */
    @ExcelProperty(value = {"已审核", "复核"})
    @ApiModelProperty(value = "已审核复核")
    private Integer reviewedReCheck;

    /**
     * 已审核组长单位
     */
    @ExcelProperty(value = {"已审核", "组长单位"})
    @ApiModelProperty(value = "已审核组长单位")
    private Integer reviewedGroupLeadUnit;

    /**
     * 未审核初审
     */
    @ExcelProperty(value = {"未审核", "初审"})
    @ApiModelProperty(value = "未审核初审")
    private Integer unreviewedPreliminaryReview;

    /**
     * 未审核品类组复核
     */
    @ExcelProperty(value = {"未审核", "复核"})
    @ApiModelProperty(value = "未审核品类组复核")
    private Integer unreviewedReEvaluation;

    /**
     * 未审核备审
     */
    @ExcelProperty(value = {"未审核", "备审"})
    @ApiModelProperty(value = "未审核备审")
    private Integer unreviewedPendingReview;

    /**
     * 未审核专员
     */
    @ExcelProperty(value = {"未审核", "专员"})
    @ApiModelProperty(value = "未审核专员")
    private Integer unreviewedSpecialist;

    /**
     * 未审核复核
     */
    @ExcelProperty(value = {"未审核", "复核"})
    @ApiModelProperty(value = "未审核复核")
    private Integer unreviewedReCheck;

    /**
     * 未审核组长单位
     */
    @ExcelProperty(value = {"未审核", "组长单位"})
    @ApiModelProperty(value = "未审核组长单位")
    private Integer unreviewedGroupLeadUnit;
}
