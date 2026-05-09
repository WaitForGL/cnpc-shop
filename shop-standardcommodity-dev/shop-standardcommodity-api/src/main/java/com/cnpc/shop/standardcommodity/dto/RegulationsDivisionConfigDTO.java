package com.cnpc.shop.standardcommodity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RegulationsDivisionConfigDTO {

    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 局级单位id(需要局级单位多级审核的部门)
     */
    @ApiModelProperty(value = "局级单位id(需要局级单位多级审核的部门)")
    private Integer regulationsDeptId;

    /**
     * 局级单位名称(需要局级单位多级审核的部门)
     */
    @ApiModelProperty(value = "局级单位名称(需要局级单位多级审核的部门)")
    private String regulationsDeptName;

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

    /**
     * 审核层级(从2级开始)
     */
    @ApiModelProperty(value = "审核层级(从2级开始)")
    private Integer level;
}
