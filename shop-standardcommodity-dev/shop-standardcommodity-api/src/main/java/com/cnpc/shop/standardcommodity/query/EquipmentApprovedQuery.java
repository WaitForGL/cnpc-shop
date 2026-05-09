package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author gongzhenhuan
 */
@Data
public class EquipmentApprovedQuery {
    /**
     * 评审批次
     */
    @ApiModelProperty(value="评审批次")
    private String evaluationBatchCode;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * 提报单号列表
     */
    @ApiModelProperty(value="提报单号列表")
    private List<String> purchaseRecordsList;

    /**
     * 品类组id列表
     */
    @ApiModelProperty(value="品类组id列表")
    private List<Long> teamIds;

    /**
     * 提报单位名称
     */
    @ApiModelProperty(value = "提报单位名称")
    private String createUserDeptName;

    /**
     * MDG分类
     */
    @ApiModelProperty(value = "MDG分类")
    private List<String> mdgCodes;

    /**
     * MDG大类
     */
    @ApiModelProperty(value = "MDG大类")
    private List<String> mdgTopCatCodes;

    /**
     * 分页类型（0未审核 1已审核)
     */
    @ApiModelProperty(value = "分页类型（0未审核 1已审核)")
    private String pageType;

    /**
     * 审核状态（1通过 2驳回)
     */
    @ApiModelProperty(value = "审核状态（1通过 2驳回)")
    private String submitState;

}
