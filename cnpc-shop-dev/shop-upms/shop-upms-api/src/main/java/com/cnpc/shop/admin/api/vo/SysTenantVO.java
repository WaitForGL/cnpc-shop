package com.cnpc.shop.admin.api.vo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 租户
 *
 * @author shop
 * @date 2019-05-15 15:55:41
 */
@Data
@ApiModel(value = "租户信息")
@EqualsAndHashCode(callSuper = true)
public class SysTenantVO extends Model<SysTenantVO> {

	private static final long serialVersionUID = 1L;

	/**
	 * 租户id
	 */
	@TableId
	@ApiModelProperty(value = "租户id")
	private Integer id;

	/**
	 * 租户名称
	 */
	@ApiModelProperty(value = "租户名称")
	private String name;

	/**
	 * 租户编号
	 */
	@ApiModelProperty(value = "租户编号")
	private String code;

	/**
	 * 0正常 9-冻结
	 */
	@ApiModelProperty(value = "租户冻结标记,9:冻结,0:正常")
	private String status;

	/**
	 * 单位级别（0=租户级别；1=部门级别）
	 */
	@ApiModelProperty(value = "单位级别（0=租户级别；1=部门级别）")
	private String deptLevel;
}
