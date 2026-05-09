package com.cnpc.shop.admin.api.vo;

import com.cnpc.shop.admin.api.entity.SysPost;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @title: SysUserRoleVO
 * @Author: wangyangyang
 * @Data: 2023/8/3 10:56
 * @Version 1.0
 */
@Getter
@Setter
@ToString
public class SysUserRoleVO {

    /**
     *用户id
     */
    @ApiModelProperty(value = "用户id")
    private Integer userId;

    /**
     *用户姓名
     */
    @ApiModelProperty(value = "用户姓名")
    private String userName;

    /**
     *用户真实姓名
     */
    @ApiModelProperty(value = "用户真实姓名")
    private String fullName;

    /**
     * 角色集合
     */
    @ApiModelProperty(value = "角色集合")
    private List<SysPost> postList;
}
