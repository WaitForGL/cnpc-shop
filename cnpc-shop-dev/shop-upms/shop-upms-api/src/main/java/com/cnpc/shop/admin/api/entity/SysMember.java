package com.cnpc.shop.admin.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 用户组成员表
 *
 * @author yangmingquan
 * @date 2023-07-20 16:47:56
 */
@Data
@TableName("sys_member")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "用户组成员表")
public class SysMember extends Model<SysMember> {

    private static final long serialVersionUID = 1L;

    /**
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value="delFlag")
    private Integer delFlag;

    /**
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value="乐观锁")
    private Integer revision;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键")
    private String id;

    /**
     * 部门id
     */
    @ApiModelProperty(value="部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @ApiModelProperty(value="租户id",hidden=true)
    private Integer tenantId;

    /**
     * 用户
     */
    @ApiModelProperty(value="用户")
    private String userName;

    /**
     * 用户姓名
     */
    @ApiModelProperty(value="用户姓名")
    private String fullName;

    /**
     * 关联用户组id
     */
    @ApiModelProperty(value="关联用户组id")
    private String sysUserGroupId;

    /**
     * 部门
     */
    @ApiModelProperty(value="部门")
    private String userDeptId;

    /**
     * 部门
     */
    @TableField(exist = false)
    @ApiModelProperty(value="部门")
    private String userDeptName;

    /**
     * 1:用户 2:部门
     */
    @ApiModelProperty(value="1:用户 2:部门")
    private String type;

}
