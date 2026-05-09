package com.cnpc.shop.admin.api.dto;

import com.cnpc.shop.admin.api.entity.SysUser;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wuzhenyong
 * ClassName:UserInfoDTO.java
 * date:2021-07-07 16:23
 * Description: 小程序修改信息
 */
@Data
@ApiModel(value = "小程序更改信息")
@EqualsAndHashCode(callSuper = true)
public class UserInfoDTO extends SysUser {
	@ApiModelProperty(value = "旧密码")
	private String oldPassword;
	@ApiModelProperty(value = "新密码")
	private String newPassword;
	@ApiModelProperty(value = "确认密码")
	private String ackPassword;
	@ApiModelProperty(value = "新手机号码")
	private String newPhone;
	@ApiModelProperty(value = "验证码")
	private String code;
}
