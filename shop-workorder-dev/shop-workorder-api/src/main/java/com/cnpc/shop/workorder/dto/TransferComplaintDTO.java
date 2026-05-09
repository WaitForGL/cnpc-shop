package com.cnpc.shop.workorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: TransferComplaintDTO
 * @Author: wangyangyang
 * @Data: 2025/4/22 11:22
 * @Version 1.0
 */
@Data
public class TransferComplaintDTO {

    /**
     * 关联工单id
     */
    @ApiModelProperty(value="关联工单id")
    private Long workOrderId;

}
