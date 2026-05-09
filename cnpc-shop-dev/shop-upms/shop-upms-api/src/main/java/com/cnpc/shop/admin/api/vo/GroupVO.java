package com.cnpc.shop.admin.api.vo;

import com.cnpc.shop.admin.api.entity.SysUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @title: GroupVO
 * @Author: wangyangyang
 * @Data: 2023/7/24 16:21
 * @Version 1.0
 */
@Setter
@Getter
@ToString
public class GroupVO {

    /**
     * 主键
     */
    @ApiModelProperty(value="主键")
    private String id;

    /**
     * 用户组名称
     */
    @ApiModelProperty(value="用户组名称")
    private String groupName;

    /**
     * 公开范围
     */
    @ApiModelProperty(value="组公开范围1:所有成员不可见 2:所有成员可见3:组内成员可见4:指定成员可见")
    private String publicScope;

    /**
     * 可见部门
     */
    @ApiModelProperty(value="可见部门")
    private  List<DeptInfoVO> visualDept;

    /**
     * 可见用户
     */
    @ApiModelProperty(value="可见用户")
    private List<SysUser> visualUser;
}
