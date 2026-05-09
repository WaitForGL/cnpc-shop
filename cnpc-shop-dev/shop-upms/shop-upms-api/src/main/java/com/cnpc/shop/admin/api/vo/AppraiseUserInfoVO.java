package com.cnpc.shop.admin.api.vo;

import com.baomidou.mybatisplus.annotation.*;
import com.cnpc.shop.admin.api.entity.SysPost;
import com.cnpc.shop.admin.api.entity.SysRole;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName: AppraiseUserInfoVO
 * @author: wuhaokang
 * @date: 2023/3/10
 * @Description:
 */
@Data
public class AppraiseUserInfoVO {


    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键id")
    private Integer userId;

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    private String username;

    /**
     * 员工编号
     */
    @ApiModelProperty(value = "员工编号")
    private String usernumber;

    /**
     * 密码
     */
    @ApiModelProperty(value = "密码")
    private String password;

    /**
     * 随机盐
     */
    @JsonIgnore
    @ApiModelProperty(value = "随机盐")
    private String salt;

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
    @TableLogic
    @ApiModelProperty(value = "删除标记,1:已删除,0:正常")
    private String delFlag;

    /**
     * 锁定标记
     */
    @ApiModelProperty(value = "锁定标记")
    private String lockFlag;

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
     * 部门ID
     */
    @ApiModelProperty(value = "用户所属部门id")
    private Integer deptId;

    /**
     * 负责人
     * 0：用户
     * 1：负责人
     */
    @ApiModelProperty(value = "负责人")
    private String isLeader;

    /**
     * 负责部门[数组]
     */
    @ApiModelProperty(value = "负责部门[数组]")
    private String deptLeader;

    /**
     * 租户ID
     */
    @ApiModelProperty(value = "用户所属租户id")
    private Integer tenantId;

    /**
     * 微信openid
     */
    @ApiModelProperty(value = "微信openid")
    private String wxOpenid;

    /**
     * 微信小程序openId
     */
    @ApiModelProperty(value = "微信小程序openid")
    private String miniOpenid;

    /**
     * QQ openid
     */
    @ApiModelProperty(value = "QQ openid")
    private String qqOpenid;

    /**
     * 码云唯一标识
     */
    @ApiModelProperty(value = "码云唯一标识")
    private String giteeLogin;

    /**
     * 开源中国唯一标识
     */
    @ApiModelProperty(value = "开源中国唯一标识")
    private String oscId;

    /**
     * 部门名称
     */
    @ApiModelProperty(value = "部门名称")
    @TableField(exist = false)
    private String deptName;

    /**
     * 角色名称
     */
    @ApiModelProperty(value = "角色名称")
    @TableField(exist = false)
    private String roleName;

    /**
     * 公司组织名称；部门的上一级
     */
    @ApiModelProperty(value = "公司组织名称")
    @TableField(exist = false)
    private String organizationName;

    /**
     * 角色ID
     */
    @ApiModelProperty(value = "角色ID")
    @TableField(exist = false)
    private String roleId;

    /**
     * 用户电子签名
     */
    @ApiModelProperty(value = "用户电子签名")
    private String signAvatar;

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
     * createBy
     */
    @ApiModelProperty(value="createBy")
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(exist = false)
    @ApiModelProperty(value="人事测评用户类型主键ID")
    private String id;

    @TableField(exist = false)
    @ApiModelProperty(value="人事测评用户类型（0：一般员工 1：中心领导 2中层领导）")
    private Integer userType;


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
}
