package com.cnpc.shop.purchaseorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 * 创建对账包入参
 *
 * @author gongzhenhuan
 */
@Data
public class ReconciliationPackageParamDTO {

    /**
     * 请选择供应商
     */
    @NotEmpty(message = "请选择供应商！")
    @ApiModelProperty("供应商编码")
    private List<String> supplierCodes;

    /**
     * 订单确认日期开始
     */
    @NotNull(message = "请选择订单确认日期！")
    @ApiModelProperty("订单确认日期开始")
    private LocalDate orderConfirmationDateStart;

    /**
     * 订单确认日期截止
     */
    @NotNull(message = "请选择订单确认日期！")
    @ApiModelProperty("订单确认日期截止")
    private LocalDate orderConfirmationDateEnd;

    /**
     * 对账批次名称
     */
    @NotBlank(message = "对账批次名称不能为空！")
    @ApiModelProperty("对账批次名称")
    private String reconciliationBatchName;
}
