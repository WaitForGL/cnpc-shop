package com.cnpc.shop.mdgcode.vo.mapping;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by gongzhenhuan
 * @description  用户信息vo
 * @date Created in 2024-12-24 08:32:23
 */
@Getter
@Setter
@ToString
public class SysUserVO {
    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    private String username;

    /**
     * 姓名
     */
    @ApiModelProperty(value = "姓名")
    private String fullname;

    /**
     * 手机
     */
    @ApiModelProperty(value = "手机")
    private String phone;

    /**
     * 部门名称
     */
    @ApiModelProperty(value = "部门名称")
    private String deptName;

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键id")
    private Integer userId;
}
