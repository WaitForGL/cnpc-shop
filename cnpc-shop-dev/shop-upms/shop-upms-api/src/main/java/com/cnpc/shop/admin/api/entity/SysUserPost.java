package com.cnpc.shop.admin.api.entity;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户岗位关联表
 *
 * @author zhaosida
 * @date 2021年10月15日10:27:53
 **/
@Data
@ApiModel(value = "用户岗位关联表")
@EqualsAndHashCode(callSuper = true)
public class SysUserPost extends Model<SysUserPost> {

	private static final long serialVersionUID = 1L;

	/**
	 * 用户ID
	 */
	@ApiModelProperty(value = "用户ID")
	private Long userId;

	/**
	 * 岗位ID
	 */
	@ApiModelProperty(value = "岗位ID")
	private Long postId;
}
