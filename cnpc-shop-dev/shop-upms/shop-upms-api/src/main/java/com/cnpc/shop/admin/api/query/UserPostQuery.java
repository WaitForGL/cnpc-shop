package com.cnpc.shop.admin.api.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wuzhenyong
 * ClassName:UserPostQuery.java
 * date:2021-10-26 9:09
 * Description:
 */
@Data
public class UserPostQuery {
	@ApiModelProperty(value = "岗位编码")
	private String postCode;
}
