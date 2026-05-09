package com.cnpc.shop.standardcommodity.vo.operationstatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 运营人员统计审核数量
 * @author LXT
 */
@Data
public class ProductOperationStatisticsListVO {
    /**
     * 用户提报需求的数量
     */
    @ApiModelProperty(value = "用户提报需求的数量")
    private Integer needsRequestNum;

    /**
     * 运营机构初审通过的数量
     */
    @ApiModelProperty(value = "运营机构初审通过的数量")
    private Integer onlineRetailersPassNum;

    /**
     * 运营机构初审驳回的数量
     */
    @ApiModelProperty(value="运营机构初审驳回的数量")
    private Integer onlineRetailersReturnNum;

    /**
     * 运营机构复核通过的数量
     */
    @ApiModelProperty(value="运营机构复核通过的数量")
    private Integer onlineRetailersReviewPassNum;

    /**
     * 运营机构复核驳回的数量
     */
    @ApiModelProperty(value="运营机构复核驳回的数量")
    private Integer onlineRetailersReviewReturnNum;

    /**
     * 组长单位审核通过的数量
     */
    @ApiModelProperty(value="组长单位审核通过的数量")
    private Integer groupLeaderPassNum;

    /**
     * 组长单位审核驳回的数量
     */
    @ApiModelProperty(value="组长单位审核驳回的数量")
    private Integer groupLeaderReturnNum;

    /**
     * 待运营机构初审的数量
     */
    @ApiModelProperty(value="待运营机构初审的数量")
    private Integer onlineRetailersPendingNum;

    /**
     * 待运营机构复核的数量
     */
    @ApiModelProperty(value="待运营机构复核的数量")
    private Integer onlineRetailersReviewPendingNum;

    /**
     * 累计通过电商采购管理员审核的数量
     */
    @ApiModelProperty(value="累计通过电商采购管理员审核的数量")
    private Integer approvedPurchaseCount;
}
