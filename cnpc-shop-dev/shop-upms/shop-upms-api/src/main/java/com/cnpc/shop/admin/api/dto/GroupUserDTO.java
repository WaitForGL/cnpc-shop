package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: GroupUserDTO
 * @Author: wangyangyang
 * @Data: 2023/7/24 15:24
 * @Version 1.0
 */
@Data
public class GroupUserDTO {

    /**
     * 用户名称
     */
    @ApiModelProperty(value="用户名称")
    private String userName;

    /**
     * 用户部门
     */
    @ApiModelProperty(value="用户部门")
    private String deptId;

    /**
     * 用户名称
     */
    @ApiModelProperty(value="用户真实名称")
    private String fullName;

}
