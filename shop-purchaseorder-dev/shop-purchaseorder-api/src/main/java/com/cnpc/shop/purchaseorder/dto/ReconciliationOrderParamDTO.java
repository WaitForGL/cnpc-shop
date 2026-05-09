package com.cnpc.shop.purchaseorder.dto;

import com.cnpc.shop.purchaseorder.query.overdueorder.NewOverdueOrderPageQuery;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 对账批次商品
 *
 * @author gongzhenhuan
 */
@Data
public class ReconciliationOrderParamDTO {

    /**
     * 对账批次id
     */
    @ApiModelProperty("对账批次id")
    private Long batchId;

    /**
     * 对账批次商品行项目列表
     */
    @ApiModelProperty("对账批次商品行项目列表")
    private List<Long> reconciliationOrderIds;

    /**
     * es商品行项目id列表
     */
    @ApiModelProperty("es商品行项目id列表")
    private List<String> orderEsIds;

    /**
     * es商品行项目id列表
     */
    @ApiModelProperty("es商品行项目id列表")
    private NewOverdueOrderPageQuery overdueOrderQuery;

}
