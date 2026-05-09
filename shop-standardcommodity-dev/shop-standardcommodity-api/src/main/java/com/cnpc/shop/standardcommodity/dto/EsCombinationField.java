package com.cnpc.shop.standardcommodity.dto;

import lombok.Data;

@Data
public class EsCombinationField {
    /**
     * 字段名
     */
    private String fieldName;
    /**
     * 字段值
     */
    private String fieldValue;
    /**
     * 是否参与匹配,默认参与匹配
     */
    private Boolean whetherMatch = Boolean.TRUE;
    /**
     * 是否是Keyword关键字,默认是
     */
    private Boolean whetherKeyword = Boolean.TRUE;
}
