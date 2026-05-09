package com.cnpc.shop.workorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @title: ResponsibleCategoryConfigDTO
 * @Author: wangyangyang
 * @Data: 2025/4/21 19:56
 * @Version 1.0
 */
@Data
public class ResponsibleCategoryConfigDTO {

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    private String username;

    /**
     * 客服名称
     */
    @ApiModelProperty(value = "客服名称")
    private String customerServiceName;

    /**
     * 工单类型id
     */
    @ApiModelProperty(value = "工单类型id")
    private List<String> useWorkOrderTypeIds;
}
