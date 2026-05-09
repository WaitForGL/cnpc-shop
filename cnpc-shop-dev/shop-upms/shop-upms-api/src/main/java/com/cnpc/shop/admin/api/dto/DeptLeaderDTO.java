package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author shichaochao
 * ClassName:DeptLeaderDTO.java
 * date:2022-12-07 15:23
 * Description: 部门领导DTO
 */
@Setter
@Getter
@ToString
@ApiModel(value = "部门领导")
public class DeptLeaderDTO {

    /**
     * 用户ID
     */
    @NotNull(message = "用户id不能为空")
    @ApiModelProperty(value = "用户id")
    private Integer userId;

    /**
     * 关联部门ID
     */
    @NotBlank(message = "部门id集不能为空")
    @ApiModelProperty(value = "关联部门id,\",\"分割")
    private String deptIds;
}
