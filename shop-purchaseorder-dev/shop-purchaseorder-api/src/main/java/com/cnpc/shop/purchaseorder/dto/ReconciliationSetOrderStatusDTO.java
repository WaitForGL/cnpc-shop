package com.cnpc.shop.purchaseorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 对账批量设置订单状态入参
 *
 * @author gongzhenhuan
 */
@Data
public class ReconciliationSetOrderStatusDTO {

    /**
     * 对账批次号
     */
    @NotBlank(message = "对账批次号不能为空")
    @ApiModelProperty("对账批次号")
    private String reconciliationBatchCode;

    /**
     * 订单id列表
     */
    @NotNull(message = "请选择订单行项目")
    @ApiModelProperty("订单行项目id")
    private Long reconciliationOrderId;

    /**
     * 订单对账状态:1.应收订单 2.售后订单(退款) 3.争议订单 4.人工取消订单 10.待处理 11.待提交
     */
    @NotBlank(message = "请选择状态")
    @ApiModelProperty("订单对账状态:1.应收订单 2.售后订单(退款) 3.争议订单 4.人工取消订单 10.待处理 11.待提交")
    private String reconciliationStatus;

    /**
     * 商品数量
     */
    @NotNull(message = "数量不能为空！")
    @ApiModelProperty("商品数量")
    private BigDecimal quantity;

    /**
     * 沟通类型：1.供应商沟通中、2.采购商沟通中(只有对账状态是争议的时候才需要填，是哪一方存在争议)
     */
    @ApiModelProperty(value="沟通类型：1.供应商沟通中、2.采购商沟通中(只有对账状态是争议的时候才需要填，是哪一方存在争议)")
    private String reconciliationCommunicationType;

    /**
     * 附件
     */
    @ApiModelProperty("附件")
    private String reconciliationFilePath;

    /**
     * 附件
     */
    @ApiModelProperty("附件名称")
    private String reconciliationFilePathName;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

    /**
     * 删除审批状态 0 待审批  1审批通过 2 审批驳回
     */
    @ApiModelProperty(value="删除审批状态 0 待审批  1审批通过 2 审批驳回")
    private String deleteAuthorizerStatus;

}
