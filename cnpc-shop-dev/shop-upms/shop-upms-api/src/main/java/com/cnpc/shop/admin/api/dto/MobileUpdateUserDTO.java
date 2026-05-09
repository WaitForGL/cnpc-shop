package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wuzhenyong
 * ClassName:MobileUpdateUserDTO.java
 * date:2022-09-14 09:07
 * Description:
 */
@Data
@ApiModel("移动端修改用户信息")
public class MobileUpdateUserDTO {

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名", hidden = true)
    private String username;

    /**
     * 姓名
     */
    @ApiModelProperty(value = "姓名")
    private String fullname;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号")
    private String phone;

    /**
     * 头像
     */
    @ApiModelProperty(value = "头像地址")
    private String avatar;

    /**
     * 邮箱
     */
    @ApiModelProperty(value = "邮箱")
    private String email;
}
