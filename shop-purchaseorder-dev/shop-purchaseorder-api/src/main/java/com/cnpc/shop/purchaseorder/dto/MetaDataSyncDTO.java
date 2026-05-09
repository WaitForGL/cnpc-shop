package com.cnpc.shop.purchaseorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @author gongzhenhuan
 */
@Data
public class MetaDataSyncDTO {
    /**
     * 表名
     */
    @ApiModelProperty(value = "表名")
    private String tableName;
    /**
     * 操作类型：insert,update,delete
     */
    @ApiModelProperty(value = "操作类型：insert,update,delete")
    private String type;
    /**
     * 字段
     */
    @ApiModelProperty(value = "字段")
    private Map<String, Object> fields;
}
