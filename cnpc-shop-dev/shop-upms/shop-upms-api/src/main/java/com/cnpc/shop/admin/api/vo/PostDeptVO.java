package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 根据部门岗位查询人员
 *
 * @author zhaosida
 * @date 2021年10月28日17:39:42
 **/
@Data
@ApiModel(value = "根据部门岗位查询人员")
public class PostDeptVO {

	/**
	 * 部门ID
	 */
	@ApiModelProperty(value = "部门ID")
	public Integer deptId;

	/**
	 * 岗位代码
	 */
	@ApiModelProperty(value = "岗位代码")
	public String postCode;

}
