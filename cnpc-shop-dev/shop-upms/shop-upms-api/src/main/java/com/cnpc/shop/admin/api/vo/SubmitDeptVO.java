package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author wq
 * @date 2025-12-19
 */
@Data
public class SubmitDeptVO {

    @ApiModelProperty("查询Id")
    private Integer originalDeptId;

    @ApiModelProperty("部门Id")
    private Integer deptId;

    @ApiModelProperty("顶层部门名称")
    private String name;

    @ApiModelProperty("类型")
    private String deptType;
}
