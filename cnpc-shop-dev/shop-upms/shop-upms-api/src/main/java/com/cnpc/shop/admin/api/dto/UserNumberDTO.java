package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;

/**
 * @title: UserNumberDTO
 * @Author: wangyangyang
 * @Data: 2023/8/9 19:07
 * @Version 1.0
 */
@Getter
@Setter
@ToString
public class UserNumberDTO {

    /**
     * 类型1:用户组 2:部门
     */
    @NotNull(message = "类型不能为空")
    @ApiModelProperty(value = "类型1:用户组 2:部门")
    private String type;

    /**
     * ids(1类型为1时ids为用户组ids 类型二时ids为部门ids)
     */
    @ApiModelProperty(value = "ids")
    private String ids;

}
