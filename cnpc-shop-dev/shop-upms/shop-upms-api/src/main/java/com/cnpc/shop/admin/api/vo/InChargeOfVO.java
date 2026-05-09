package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author shichaochao
 * ClassName:InChargeOfVO.java
 * date:2022-12-06 18:06
 * Description: 分管领导信息视图
 */
@Setter
@Getter
@ToString
public class InChargeOfVO {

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
