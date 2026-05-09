package com.cnpc.shop.admin.api.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wuzhenyong
 * ClassName:DeptQuery.java
 * date:2022-04-25 10:53
 * Description:部门查询条件封装
 */
@Data
@ApiModel(value = "部门查询条件封装")
public class DeptQuery {
    @ApiModelProperty(value = "部门ID")
    private String deptId;
    @ApiModelProperty(value = "部门名称")
    private String deptName;
}
