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
public class TenantDeptTreeVO {

	@ApiModelProperty(value = "更新时间")
	public List<DeptTreeVO> treeVo;
	@ApiModelProperty(value = "更新时间")
	public SysTenantVO tenantV0;
}
