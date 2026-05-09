package com.cnpc.shop.admin.api.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ClassName: UsersQuery
 * @author: wuhaokang
 * @date: 2021/7/8
 * @Description:
 */
@Data
public class UserRoleQuery {

	/**
	 * 角色标识
	 */
	@ApiModelProperty(value = "角色标识")
	private String roleCode;

	/**
	 * 租户ID
	 */
	@ApiModelProperty(value = "租户ID")
	private String tenantId;

	/**
	 * 角色ID
	 */
	@ApiModelProperty(value = "角色ID")
	private String roleId;

	/**
	 * 部门类型
	 */
	@ApiModelProperty(value = "部门类型")
	private String deptType;


}
