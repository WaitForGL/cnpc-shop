package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * 当前部门的下级部门DTO
 *
 * @author shop
 * @date 2020-06-19
 */
@Data
@ApiModel(value = "当前部门的下级部门DTO")
public class SubordinateDeptTreeDTO{
	/**
	 * 当前部门id
	 */
	private Integer currentDeptId;
	/**
	 * 排除的部门id列表
	 */
	private List<Integer> excludedDeptIds;
}
