package com.cnpc.shop.admin.api.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author wuzhenyong
 * ClassName:UserDeptQuery.java
 * date:2022-04-02 15:16
 * Description:
 */
@Data
@ApiModel("根据部门获取用户查询封装")
public class UserDeptQuery {
    @ApiModelProperty("部门ID集合")
    private List<Integer> deptIdList;
    @ApiModelProperty("租户ID")
    private Integer tenantId;
}
