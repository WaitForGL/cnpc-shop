package com.cnpc.shop.notify.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shichaochao
 * ClassName: MarkMessageReadDTO.java
 * date: 2023/5/11 17:08
 * Description: 标记消息已读DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarkMessageReadDTO {

    /**
     * 发送系统：1、电商管理系统
     */
    @ApiModelProperty(value = "发送系统：1、电商管理系统")
    private String sendSys;

    /**
     * 申请单号
     */
    @ApiModelProperty(value = "申请单号")
    private String orderCode;

}
