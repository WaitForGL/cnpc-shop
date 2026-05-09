package com.cnpc.shop.admin.api.dto;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysUser;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author shop
 * @date 2017/11/5
 */
@Data
@ApiModel(value = "系统用户传输对象")
@EqualsAndHashCode(callSuper = true)
public class UserDTO extends SysUser {

	/**
	 * 角色ID
	 */
	@ApiModelProperty(value = "角色id集合")
	private List<Integer> role;

	/**
	 * 岗位ID
	 */
	@ApiModelProperty(value = "岗位id集合")
	private List<Long> post;

	/**
	 * 部门id
	 */
	@ApiModelProperty(value = "部门id")
	private Integer deptId;

	/**
	 * 新密码
	 */
	@ApiModelProperty(value = "新密码")
	private String newpassword1;

	/**
	 * 性别
	 */
	@ApiModelProperty(value = "性别: 0女 1男")
	private String gender;

	/**
	 * 座机
	 */
	@ApiModelProperty(value = "座机")
	private String telPhone;

	/**
	 * 身份证号码
	 */
	@ApiModelProperty(value = "身份证号码")
	private String idNumber;

	/**
	 * 房间号
	 */
	@ApiModelProperty("房间号")
	private String roomNumber;

	/**
	 * 真实名称
	 */
	@ApiModelProperty("真实名称")
	private String fullName;

}
