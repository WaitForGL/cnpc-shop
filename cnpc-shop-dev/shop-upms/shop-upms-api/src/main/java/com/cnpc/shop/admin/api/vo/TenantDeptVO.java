package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther zhaoxing
 * @DATE 2021/7/19  11:19
 */
@Data
@ApiModel(value = "租户部门树")
public class TenantDeptVO {

	@ApiModelProperty(value = "更新时间")
	public List<DeptTreeVO> deptTreeVo;
	@ApiModelProperty(value = "根据单位级别选择展示租户或者部门（0=租户级别；1=部门级别）")
	public String deptLevel;
}
