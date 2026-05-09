package com.cnpc.shop.admin.api.vo;

import com.cnpc.shop.admin.api.entity.SysPost;
import com.cnpc.shop.admin.api.entity.SysRole;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author shop
 * @date 2017/10/29
 */
@Data
@ApiModel(value = "前端用户展示对象")
public class UserVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键ID
	 */
	@ApiModelProperty(value = "主键")
	private Integer userId;

	/**
	 * 用户名
	 */
	@ApiModelProperty(value = "用户名")
	private String username;

	/**
	 * 用户员工编号
	 */
	@ApiModelProperty(value = "用户员工编号")
	private String usernumber;

	/**
	 * 用户姓名
	 */
	@ApiModelProperty(value = "用户姓名")
	private String fullname;

	/**
	 * 用户电子签名
	 */
	@ApiModelProperty(value = "用户电子签名")
	private String signAvatar;

	/**
	 * 密码
	 */
	@ApiModelProperty(value = "密码")
	private String password;

	/**
	 * 随机盐
	 */
	@ApiModelProperty(value = "随机盐")
	private String salt;

	/**
	 * 微信openid
	 */
	@ApiModelProperty(value = "微信open id")
	private String wxOpenid;

	/**
	 * QQ openid
	 */
	@ApiModelProperty(value = "qq open id")
	private String qqOpenid;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;

	/**
	 * 修改时间
	 */
	@ApiModelProperty(value = "修改时间")
	private LocalDateTime updateTime;

	/**
	 * 0-正常，1-删除
	 */
	@ApiModelProperty(value = "删除标记,1:已删除,0:正常")
	private String delFlag;

	/**
	 * 锁定标记
	 */
	@ApiModelProperty(value = "锁定标记,0:正常,9:已锁定")
	private String lockFlag;

	/**
	 * 手机号
	 */
//	@Sensitive(type = SensitiveTypeEnum.MOBILE_PHONE)
	@ApiModelProperty(value = "手机号")
	private String phone;

	/**
	 * 头像
	 */
	@ApiModelProperty(value = "头像")
	private String avatar;

	/**
	 * 部门ID
	 */
	@ApiModelProperty(value = "所属部门")
	private Integer deptId;

	/**
	 * 租户ID
	 */
	@ApiModelProperty(value = "所属租户")
	private Integer tenantId;

	/**
	 * 部门名称
	 */
	@ApiModelProperty(value = "所属部门名称")
	private String deptName;

	/**
	 * 0：用户1：负责人
	 */
	@ApiModelProperty(value = "0：用户1：负责人")
	private String isLeader;

	/**
	 * 岗位编码
	 */
	@ApiModelProperty(value = "岗位编码")
	private String postCode;

	/**
	 * 岗位名称
	 */
	@ApiModelProperty(value = "岗位名称")
	private String postName;

	/**
	 * 邮箱
	 */
	@ApiModelProperty(value = "邮箱")
	private String email;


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
	 * 负责部门[数组]
	 */
	@ApiModelProperty(value = "负责部门[数组]")
	private String deptLeader;

	/**
	 * 角色列表
	 */
	@ApiModelProperty(value = "拥有的角色列表")
	private List<SysRole> roleList;

	/**
	 * 岗位列表
	 */
	@ApiModelProperty(value = "拥有的岗位列表")
	private List<SysPost> postList;

	/**
	 * 员工入职日期
	 */
	@ApiModelProperty(value = "员工入职日期")
	private LocalDate joinedDate;

	/**
	 * 婚姻状态 0未婚 1已婚 2 离婚
	 */
	@ApiModelProperty(value = "婚姻状态 0未婚 1已婚 2 离婚")
	private String maritalStatus;

	/**
	 * 代办数量
	 */
	@ApiModelProperty(value = "代办数量")
	private Integer doingNum;
	/**
	 * 已办数量
	 */
	@ApiModelProperty(value = "已办数量")
	private Integer doneNum;
}
