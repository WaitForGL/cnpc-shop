package com.cnpc.shop.admin.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 用户离职表
 * </p>
 *
 * @author shop
 * @since 2017-10-29
 */
@Data
@ApiModel(value = "用户离职表")
@TableName("sys_user_quited")
public class SysUserQuited {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键ID
	 */
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	@ApiModelProperty(value = "主键id")
	private Long id;

	/**
	 * 离职单号
	 */
	@ApiModelProperty(value = "离职单号")
	private String quitCode;

	/**
	 * 人员ID
	 */
	@ApiModelProperty(value = "人员ID")
	private Integer userId;

	/**
	 * 原资产数量
	 */
	@ApiModelProperty(value = "原资产数量")
	private String assetNum;

	/**
	 * 离职确认签名
	 */
	@ApiModelProperty(value = "离职确认签名")
	private String signUrl;

	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	/**
	 * 离职时间
	 */
	@ApiModelProperty(value = "离职时间")
	private LocalDateTime quitTime;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createdTime;

	/**
	 * 创建人
	 */
	@ApiModelProperty(value = "创建人")
	private String createdBy;

	/**
	 * 资产处理类型：1、退库；2、变更
	 */
	@ApiModelProperty(value = "资产处理类型：1、退库；2、变更")
	private String assetHandleType;

	/**
	 * 退库日期
	 */
	@ApiModelProperty(value = "退库日期")
	private LocalDateTime stackOutTime;

	/**
	 * 退库说明
	 */
	@ApiModelProperty(value = "退库说明")
	private String stackOutRemark;

	/**
	 * 使用部门ID
	 */
	@ApiModelProperty(value = "使用部门ID")
	private Integer usedDeptId;

	/**
	 * 使用人ID
	 */
	@ApiModelProperty(value = "使用人ID")
	private Integer usedUserId;

	/**
	 * 存放位置Code
	 */
	@ApiModelProperty(value = "存放位置Code")
	private String usedLocationCode;

	/**
	 * 租户ID
	 */
	@ApiModelProperty(value = "租户ID")
	private Integer tenantId;

	/**
	 * 离职资产单号
	 */
	@ApiModelProperty(value = "离职资产单号")
	private String bussineCode;

	/**
	 * 员工账号
	 */
	@ApiModelProperty(value = "员工姓名")
	@TableField(exist = false)
	private String userName;

	/**
	 * 角色
	 */
	@ApiModelProperty(value = "角色")
	@TableField(exist = false)
	private String userRoleName;

	/**
	 * 部门名称
	 */
	@ApiModelProperty(value = "部门名称")
	@TableField(exist = false)
	private String deptName;

	/**
	 * 员工姓名
	 */
	@ApiModelProperty(value = "员工姓名")
	@TableField(exist = false)
	private String fullName;

	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	@TableField(exist = false)
	private LocalDateTime startTime;

	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	@TableField(exist = false)
	private LocalDateTime endTime;

	/**
	 * 角色ID
	 */
	@ApiModelProperty(value = "角色ID")
	@TableField(exist = false)
	private String roleId;

	/**
	 * 部门ID
	 */
	@ApiModelProperty(value = "部门ID")
	@TableField(exist = false)
	private String deptId;




}
