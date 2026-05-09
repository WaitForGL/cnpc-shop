package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wuzhenyong
 * ClassName:DeptVO.java
 * date:2021-10-09 19:44
 * Description:
 */
@Data
public class DeptVO {
	@ApiModelProperty(value = "当前单位id")
	private String applyUnitsId;
	@ApiModelProperty(value = "当前单位名称")
	private String applyUnitsName;
	@ApiModelProperty(value = "当前部门id")
	private String applyDeptId;
	@ApiModelProperty(value = "当前部门名称")
	private String applyDeptName;
	@ApiModelProperty(value = "部门类型：1、总公司；2、总公司部门；3、分公司；4、分公司部门")
	private String deptType;
	@ApiModelProperty(value = "父级部门ID")
	private String parentId;
}
