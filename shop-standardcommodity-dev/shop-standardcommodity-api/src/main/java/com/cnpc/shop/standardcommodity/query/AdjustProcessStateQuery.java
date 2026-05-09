package com.cnpc.shop.standardcommodity.query;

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
public class AdjustProcessStateQuery {


    /**
     * 查询的商品审核状态
     */
    @ApiModelProperty(value = "查询的商品审核状态")
    private List<String> eqStatuses;

    /**
     * 不查询的商品审核状态
     */
    @ApiModelProperty(value = "不查询的商品审核状态")
    private List<String> neStatuses;

    /**
     * 标准库Id列表
     */
    @ApiModelProperty(value = "标准库Id列表")
    private List<String> mdmEsIds;

    /**
     * 不查询的调价批次状态
     */
    @ApiModelProperty(value = "不查询的调价批次状态")
    private String neAdjustBatchState;

}
