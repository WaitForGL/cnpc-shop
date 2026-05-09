package com.cnpc.shop.admin.api.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author shichaochao
 * ClassName:DeptLeaderQuery.java
 * date:2022-12-07 15:45
 * Description: 部门领导分页查询过滤条件
 */
@Setter
@Getter
@ToString
public class DeptLeaderQuery {

    /**
     * 姓名
     */
    @ApiModelProperty("姓名")
    private String fullName;

    /**
     * 所属单位
     */
    @ApiModelProperty("所属单位")
    private Integer deptId;
}
