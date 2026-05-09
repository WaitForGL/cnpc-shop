package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author shichaochao
 * ClassName:UserRolePostVO.java
 * date:2022-12-10 17:46
 * Description: 用户角色及职位信息视图
 */
@Setter
@Getter
@ToString
public class UserRolePostVO {

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键")
    private Integer userId;

    /**
     * 角色id集
     */
    @ApiModelProperty("角色id集")
    private String roleIds;

    /**
     * 职位id集
     */
    @ApiModelProperty("职位id集")
    private String postIds;
}
