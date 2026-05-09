package com.cnpc.shop.workorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: TransferRecordDTO
 * @Author: wangyangyang
 * @Data: 2025/4/22 10:28
 * @Version 1.0
 */
@Data
public class TransferRecordDTO {

    /**
     * 关联工单id
     */
    @ApiModelProperty(value="关联工单id")
    private Long workOrderId;

    /**
     * 转单人
     */
    @ApiModelProperty(value="转单人")
    private String transferRer;

    /**
     * 被转单人
     */
    @ApiModelProperty(value="被转单人")
    private String transferee;

    /**
     * 关联工单类型id
     */
    @ApiModelProperty(value="关联工单类型id")
    private Long workOrderTypeId;

    /**
     * 关联工单名称
     */
    @ApiModelProperty(value="关联工单名称")
    private String workOrderTypeName;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;


}
