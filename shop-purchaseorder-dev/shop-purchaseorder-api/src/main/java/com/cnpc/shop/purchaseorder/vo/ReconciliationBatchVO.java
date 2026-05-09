package com.cnpc.shop.purchaseorder.vo;

import com.cnpc.shop.purchaseorder.entity.SeReconciliationOrder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/8/5 10:17
 * @description: 对账批次vo
 */
@Data
public class ReconciliationBatchVO {

    /**
     * 主键Id
     */
    @ApiModelProperty(value = "主键Id")
    private String id;

    /**
     * 对账批次号
     */
    @ApiModelProperty(value="对账批次号")
    private String reconciliationBatchCode;

    /**
     * 对账批名称
     */
    @ApiModelProperty(value="对账批名称")
    private String reconciliationBatchName;

    /**
     * 批次状态(0.处理中、1.审核中、2.已完成)
     */
    @ApiModelProperty(value="批次状态(0.处理中、1.审核中、2.已完成)")
    private String reconciliationStatus;

    /**
     * 对账批次备注
     */
    @ApiModelProperty(value="对账批次备注")
    private String reconciliationRemark;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 供应商code
     */
    @ApiModelProperty(value="供应商code")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 订单行项目列表
     */
    @ApiModelProperty(value="订单行项目列表")
    private List<SeReconciliationOrder> orders;
}
