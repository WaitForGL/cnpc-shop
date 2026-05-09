package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @title: SaveSysMemberDTO
 * @Author: wangyangyang
 * @Data: 2023/7/25 15:31
 * @Version 1.0
 */
@Data
public class SaveSysMemberDTO {

    /**
     * 用户组id
     */
    @NotNull(message = "用户组id不能为空")
    @ApiModelProperty(value="用户组id")
    private String id;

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

}
