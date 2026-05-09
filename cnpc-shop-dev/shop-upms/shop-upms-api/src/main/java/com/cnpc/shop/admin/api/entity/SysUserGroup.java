package com.cnpc.shop.admin.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.cnpc.shop.admin.api.vo.DeptInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户组表
 *
 * @author yangmingquan
 * @date 2023-07-20 16:47:56
 */
@Data
@TableName("sys_user_group")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "用户组表")
public class SysUserGroup extends Model<SysUserGroup> {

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
     * 用户组名称
     */
    @ApiModelProperty(value="用户组名称")
    private String groupName;

    /**
     * 组公开范围1:所有成员不可见 2:所有成员可见3:组内成员可见4:指定成员可见
     */
    @ApiModelProperty(value="组公开范围1:所有成员不可见 2:所有成员可见3:组内成员可见4:指定成员可见")
    private String publicScope;

    /**
     * 可见部门
     */
    @ApiModelProperty(value="可见部门")
    private String visibleDept;

    /**
     * 可见成员
     */
    @ApiModelProperty(value="可见成员")
    private String visibleUser;

    /**
     * 组内成员
     */
    @ApiModelProperty(value="组内成员")
    private String groupUser;

    /**
     * 组内部门
     */
    @ApiModelProperty(value="组内部门")
    private String groupDept;

    /**
     * 可见部门
     */
    @TableField(exist = false)
    @ApiModelProperty(value="用户组内部门")
    private  List<DeptInfoVO> visualDept;

    /**
     * 可见用户
     */
    @TableField(exist = false)
    @ApiModelProperty(value="用户组内部门")
    private List<SysUser> visualUser;

}
