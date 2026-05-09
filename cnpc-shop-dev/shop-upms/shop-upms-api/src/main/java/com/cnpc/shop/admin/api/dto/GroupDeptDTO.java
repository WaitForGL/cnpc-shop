package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: GroupDeptDTO
 * @Author: wangyangyang
 * @Data: 2023/7/24 15:26
 * @Version 1.0
 */
@Data
public class GroupDeptDTO {

    /**
     * 部门
     */
    @ApiModelProperty(value="部门id")
    private String deptId;


    /**
     * 部门名称
     */
    @ApiModelProperty(value="部门名称")
    private String deptName;

}
