package com.cnpc.shop.standardcommodity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RegulationsDivisionPreConfigDTO {

    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 审核部门id
     */
    @ApiModelProperty(value = "审核部门id")
    private Integer auditDeptId;

    /**
     * 审核部门名称
     */
    @ApiModelProperty(value = "审核部门名称")
    private String auditDeptName;

    /**
     * 审核用户名以,分隔
     */
    @ApiModelProperty(value = "审核用户名以,分隔")
    private String auditUserNames;

    /**
     * 审核用户名以,分隔
     */
    @ApiModelProperty(value = "审核用户名以,分隔")
    private String auditUserFullNames;
}
