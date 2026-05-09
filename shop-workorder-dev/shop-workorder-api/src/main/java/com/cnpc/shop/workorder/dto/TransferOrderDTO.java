package com.cnpc.shop.workorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: TransferOrderDTO
 * @Author: wangyangyang
 * @Data: 2025/4/22 11:04
 * @Version 1.0
 */
@Data
public class TransferOrderDTO {

    /**
     * 关联工单id
     */
    @ApiModelProperty(value="关联工单id")
    private Long workOrderId;

    /**
     * 转单人
     */
    @ApiModelProperty(value="转单人")
    private Integer transferRerId;

    /**
     * 被转单人
     */
    @ApiModelProperty(value="被转单人")
    private Integer transfereeId;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

}
