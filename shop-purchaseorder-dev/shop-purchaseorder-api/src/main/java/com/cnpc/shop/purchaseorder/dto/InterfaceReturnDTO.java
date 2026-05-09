package com.cnpc.shop.purchaseorder.dto;

import lombok.Data;

@Data
public class InterfaceReturnDTO {
    /**
     * 接口响应状态返回码
     */
    private Integer c;
    /**
     * 接口响应信息
     */
    private String m;
    /**
     * 业务状态码
     */
    private Integer sc;
    /**
     * 业务状态信息
     */
    private String sm;
    /**
     * 响应结果
     */
    private Object d;
}