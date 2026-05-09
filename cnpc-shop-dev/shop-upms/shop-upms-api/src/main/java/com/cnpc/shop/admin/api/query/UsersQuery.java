package com.cnpc.shop.admin.api.query;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;

/**
 * @ClassName: UsersQuery
 * @author: wuhaokang
 * @date: 2021/7/8
 * @Description:
 */
@Data
public class UsersQuery {

	/**
	 * 姓名
	 */
	@ApiModelProperty(value = "姓名")
	private String fullname;

	/**
	 * 姓名
	 */
	@ApiModelProperty(value = "主键")
	private Integer userId;

	/**
	 * 姓名
	 */
	@ApiModelProperty(value = "用户工号")
	private String username;

	/**
	 * 角色编号
	 */
	@ApiModelProperty(value = "角色编号")
	private String roleId;

	/**
	 * 部门编号
	 */
	@ApiModelProperty(value = "部门编号")
	private String deptId;

	/**
	 * 员工入职日期
	 */
	@ApiModelProperty(value = "员工入职日期区间开始")
	private LocalDate joinedDateStart;

	/**
	 * 员工入职日期
	 */
	@ApiModelProperty(value = "员工入职日期区间结束")
	private LocalDate joinedDateEnd;

	/**
	 * 租户ID
	 */
	@ApiModelProperty(value = "用户所属租户id")
	private Integer tenantId;

	/**
	 * 代派Ids
	 */
	@ApiModelProperty(value = "代派Ids")
	@JsonProperty("Ids")
	private String Ids;
}
