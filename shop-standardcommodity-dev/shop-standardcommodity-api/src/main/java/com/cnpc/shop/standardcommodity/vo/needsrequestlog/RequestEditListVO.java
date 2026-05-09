package com.cnpc.shop.standardcommodity.vo.needsrequestlog;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;


/**
 * 变更记录实体类，用于存储各类变更相关的信息
 */
@Getter
@Setter
public class RequestEditListVO {
    /**
     * 变更字段名，标识具体是哪个字段发生了变更
     */
    @ApiModelProperty("变更字段名")
    private String name;

    /**
     * 变更字段名，标识具体是哪个字段发生了变更
     */
    @ApiModelProperty("变更字段")
    private String column;

    /**
     * 变更前字段值，记录对应字段在变更操作之前的具体值
     */
    @ApiModelProperty("变更前字段值")
    private String beforeValue;

    /**
     * 变更后字段值，记录对应字段在变更操作之后的具体值
     */
    @ApiModelProperty("变更后字段值")
    private String afterValue;
}
