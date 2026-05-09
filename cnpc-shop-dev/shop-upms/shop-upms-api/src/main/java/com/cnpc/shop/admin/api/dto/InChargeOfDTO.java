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
 * ClassName:InChargeOf.java
 * date:2022-12-06 17:17
 * Description: 分管领导DTO
 */
@Setter
@Getter
@ToString
@ApiModel(value = "分管领导部门关系表")
public class InChargeOfDTO {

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
