package com.cnpc.shop.admin.api.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author wuzhenyong
 * ClassName:PostQuery.java
 * date:2021-11-01 13:58
 * Description:
 */
@Data
public class PostQuery {
	@ApiModelProperty(value = "岗位ID")
	private List<String> postIdList;
	@ApiModelProperty(value = "部门ID")
	private List<Integer> deptIdList;
}
