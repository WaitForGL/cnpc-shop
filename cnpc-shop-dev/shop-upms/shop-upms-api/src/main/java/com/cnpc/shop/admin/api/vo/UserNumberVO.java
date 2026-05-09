package com.cnpc.shop.admin.api.vo;

import com.cnpc.shop.admin.api.entity.SysUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @title: UserNumberVO
 * @Author: wangyangyang
 * @Data: 2023/8/16 9:09
 * @Version 1.0
 */
@Getter
@Setter
@ToString
public class UserNumberVO {

    /**
     * 人数
     */
    @ApiModelProperty(value = "人数")
    public Integer userNum;

    /**
     * 人员信息
     */
    @ApiModelProperty(value = "人员信息")
    public List<SysUser> sysUserList;

}
