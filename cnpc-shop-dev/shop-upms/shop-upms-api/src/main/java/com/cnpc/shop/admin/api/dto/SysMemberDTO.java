package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @title: SysMemberDTO
 * @Author: wangyangyang
 * @Data: 2023/7/21 14:18
 * @Version 1.0
 */
@Data
public class SysMemberDTO {

    /**
     * 主键
     */
    @NotNull(message = "用户组id不能为空")
    @ApiModelProperty(value="用户组id")
    private String id;

    /**
     * 用户
     */
    @ApiModelProperty(value="用户")
    private String userName;

    /**
     * 部门
     */
    @ApiModelProperty(value="部门")
    private List<String> deptList;
}
