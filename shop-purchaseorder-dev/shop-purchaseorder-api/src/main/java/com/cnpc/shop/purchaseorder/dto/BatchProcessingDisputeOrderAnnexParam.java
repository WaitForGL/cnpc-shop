package com.cnpc.shop.purchaseorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 批量上传争议订单证明材料
 *
 * @author gongzhenhuan
 */
@Data
public class BatchProcessingDisputeOrderAnnexParam {
    /**
     * 订单id列表
     */
    @ApiModelProperty("订单行项目ids")
    private List<Long> reconciliationOrderId;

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

}
