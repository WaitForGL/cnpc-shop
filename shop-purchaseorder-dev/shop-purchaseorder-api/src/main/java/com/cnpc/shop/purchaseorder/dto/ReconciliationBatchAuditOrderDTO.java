package com.cnpc.shop.purchaseorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 对账批量设置订单状态入参
 *
 * @author gongzhenhuan
 */
@Data
public class ReconciliationBatchAuditOrderDTO {

    /**
     * 对账批次号
     */
    @NotBlank(message = "对账批次号不能为空")
    @ApiModelProperty("对账批次号")
    private String reconciliationBatchCode;

    /**
     * 订单id列表
     */
    @NotEmpty(message = "请选择订单行项目")
    @ApiModelProperty("订单id列表")
    private List<Long> reconciliationOrderIdList;

    /**
     * 审核状态：0.不通过，1.通过
     */
    @ApiModelProperty(value="审核状态：0.不通过，1.通过")
    @NotBlank(message = "审核状态不能为空！")
    private String reconciliationAuditStatus;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

}
