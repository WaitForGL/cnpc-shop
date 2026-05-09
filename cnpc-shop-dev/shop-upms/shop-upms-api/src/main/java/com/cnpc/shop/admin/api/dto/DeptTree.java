package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门树对象
 *
 * @author shop
 * @date 2020-06-19
 */
@Data
@ApiModel(value = "部门树")
@EqualsAndHashCode(callSuper = true)
public class DeptTree extends TreeNode {

	@ApiModelProperty(value = "部门名称")
	private String name;

	/**
	 * 地区公司简称
	 */
	@ApiModelProperty(value = "地区公司简称")
	private String deptAbbreviationName;

	/**
	 * 是否显示被锁定
	 */
	private Boolean isLock = true;

	/**
	 * 部门类型：1、部门；2、分公司
	 */
	@ApiModelProperty(value = "部门类型：1、部门；2、分公司")
	private String deptType;

}
