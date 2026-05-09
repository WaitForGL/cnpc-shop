package com.cnpc.shop.purchaseorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 创建对账批次入参
 *
 * @author gongzhenhuan
 */
@Data
public class ReconciliationBatchParamDTO {

    /**
     * 对账批次id
     */
    @ApiModelProperty("对账批次id")
    private Long batchId;

    /**
     * 对账批次号
     */
    @NotBlank(message = "对账批次号不能为空")
    @ApiModelProperty("对账批次号")
    private String reconciliationBatchCode;

    /**
     * 对账批次名称
     */
    @NotBlank(message = "对账批次号不能为空")
    @ApiModelProperty("对账批次名称")
    private String reconciliationBatchName;

    /**
     * 对账批次备注
     */
    @ApiModelProperty("对账批次备注")
    private String reconciliationRemark;

    /**
     * 订单id列表
     */
    @ApiModelProperty("订单id列表")
    private List<String> reconciliationOrderIdList;

    /**
     * 供应商编码
     */
    @NotBlank(message = "请选择供应商")
    @ApiModelProperty("供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty("供应商名称")
    private String supplierName;
}
