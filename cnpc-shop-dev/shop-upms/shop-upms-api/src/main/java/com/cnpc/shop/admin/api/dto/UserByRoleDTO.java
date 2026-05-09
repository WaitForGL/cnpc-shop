package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @title: UserByRoleDTO
 * @Author: wangyangyang
 * @Data: 2023/8/2 16:03
 * @Version 1.0
 */
@Getter
@Setter
@ToString
public class UserByRoleDTO {

    /**
     * 部门id
     */
    @ApiModelProperty(value = "部门id")
    private String deptId;

    /**
     * 用户姓名
     */
    @ApiModelProperty(value = "用户姓名")
    private String fullName;

    /**
     * 角色编码集合
     */
    @ApiModelProperty(value = "角色编码")
    @NotNull(message = "角色编码集合不能为空")
    private List<String> roleCode;

}
