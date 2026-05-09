package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @title: UserGroupDTO
 * @Author: wangyangyang
 * @Data: 2023/7/21 10:26
 * @Version 1.0
 */
@Data
public class UserGroupDTO {

    /**
     * 主键
     */
    @ApiModelProperty(value="主键")
    private String id;

    /**
     * 用户组名称
     */
    @NotNull(message = "用户组名称不能为空")
    @ApiModelProperty(value="用户组名称")
    private String groupName;

    /**
     * 组内部门
     */
    @ApiModelProperty(value="组内部门")
    private List<GroupDeptDTO> sysDeptList;

    /**
     * 组内成员
     */
    @ApiModelProperty(value="组内成员")
    private List<GroupUserDTO> sysUserList;

    /**
     * 公开范围
     */
    @NotNull(message = "公开范围不能为空")
    @ApiModelProperty(value="公开范围")
    private String publicScope;


    /**
     * 可见部门
     */
    @ApiModelProperty(value="可见部门")
    private List<GroupDeptDTO> groupDeptList;

    /**
     * 可见成员
     */
    @ApiModelProperty(value="可见成员")
    private List<GroupUserDTO> groupUserList;
}
