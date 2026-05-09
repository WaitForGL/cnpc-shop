package com.cnpc.shop.admin.api.vo;

import com.cnpc.shop.admin.api.entity.SysUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @title: SysUserPageVO
 * @Author: wangyangyang
 * @Data: 2025/4/22 10:06
 * @Version 1.0
 */
@Data
public class SysUserPageVO {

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

    /**
     * 总数
     */
    @ApiModelProperty(value = "总数")
    private Long total;


    /**
     * 用户集合
     */
    List<SysUser> sysUserList;


}
