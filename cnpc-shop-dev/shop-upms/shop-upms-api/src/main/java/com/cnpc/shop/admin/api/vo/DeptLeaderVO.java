package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author shichaochao
 * ClassName:DeptLeaderVO.java
 * date:2022-12-07 15:24
 * Description: 部门领导信息视图
 */
@Setter
@Getter
@ToString
public class DeptLeaderVO {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    private Long userId;

    /**
     * 姓名
     */
    @ApiModelProperty("姓名")
    private String fullName;

    /**
     * 账号
     */
    @ApiModelProperty("账号")
    private String username;

    /**
     * 单位名称
     */
    @ApiModelProperty("所属单位")
    private String deptName;

    /**
     * 管理范围
     */
    @ApiModelProperty("管理范围id集")
    private String deptIds;
    /**
     * 部门范围
     */
    @ApiModelProperty("管理范围")
    private String deptScope;
}
