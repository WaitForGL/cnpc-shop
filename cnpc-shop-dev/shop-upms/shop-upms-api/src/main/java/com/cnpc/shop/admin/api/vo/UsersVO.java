package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author shop
 * @date 2017/10/29
 */
@Data
@ApiModel(value = "前端用户展示对象")
public class UsersVO implements Serializable {


	/**
	 * 主键ID
	 */
	@ApiModelProperty(value = "主键")
	private Integer userId;

	/**
	 * 用户名
	 */
	@ApiModelProperty(value = "用户名")
	private String username;

	/**
	 * 姓名
	 */
	@ApiModelProperty(value = "姓名")
	private String fullname;


	/**
	 * 姓名
	 */
	@ApiModelProperty(value = "角色编号")
	private Integer roleId;

	/**
	 * 角色名称
	 */
	@ApiModelProperty(value = "角色名称")
	private String userRoleName;

	/**
	 * 手机号码
	 */
	@ApiModelProperty(value = "手机号码")
	private String phone;


	/**
	 * 部门ID
	 */
	@ApiModelProperty(value = "所属部门")
	private Integer deptId;

	/**
	 * 部门名称
	 */
	@ApiModelProperty(value = "所属部门名称")
	private String deptName;

	/**
	 * 总数量
	 */
	@ApiModelProperty(value = "总数量")
	private Integer assetCount;





}
