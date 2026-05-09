package com.cnpc.shop.admin.api.dto;

import com.cnpc.shop.admin.api.entity.SysUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @title: UserListByRolePageDTO
 * @Author: wangyangyang
 * @Data: 2025/4/21 18:23
 * @Version 1.0
 */
@Data
public class UserListByRolePageDTO {

    /**
     * 角色编码集合
     */
    @ApiModelProperty(value = "角色编码")
    private String roleCode;

    /**
     * 姓名
     */
    @ApiModelProperty(value = "姓名")
    private String fullName;

    /**
     * 当前页
     */
    @ApiModelProperty(value = "当前页")
    private Long current;

    /**
     * 页数
     */
    @ApiModelProperty(value = "页数")
    private Long size;

}
