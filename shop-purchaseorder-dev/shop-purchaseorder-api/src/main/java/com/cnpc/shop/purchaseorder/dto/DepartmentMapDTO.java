package com.cnpc.shop.purchaseorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gongzhenhuan
 */
@Data
public class DepartmentMapDTO {
    /**
     * 主键Id
     */
    @ApiModelProperty(value="主键Id")
    private String id;

    /**
     * 部门id
     */
    @ApiModelProperty(value="部门id")
    private Integer departmentId;

    /**
     * 部门名称
     */
    @ApiModelProperty(value="部门名称")
    private String departmentName;

    /**
     * 地区公司简称
     */
    @ApiModelProperty(value="地区公司简称")
    private String deptAbbreviationName;

    /**
     * 关联编号
     */
    @ApiModelProperty(value="关联编号")
    private String relatedCode;

    /**
     * 关联名称
     */
    @ApiModelProperty(value="关联名称")
    private String relatedName;

    /**
     * 类型(1:物采2.0 2:云梦泽)
     */
    @ApiModelProperty(value="类型(1:物采2.0 2:云梦泽)")
    private String type;
}
