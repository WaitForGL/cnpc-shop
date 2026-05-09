package com.cnpc.shop.admin.api.vo;

import com.cnpc.shop.admin.api.entity.SysUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @title: SysMemberVO
 * @Author: wangyangyang
 * @Data: 2023/7/25 15:05
 * @Version 1.0
 */
@Setter
@Getter
@ToString
public class SysMemberVO {

    /**
     * 主键
     */
    @ApiModelProperty(value="主键")
    private String id;

    /**
     * 用户组内部门
     */
    @ApiModelProperty(value="用户组内部门")
    private List<DeptInfoVO> groupDept;

    /**
     * 用户组内用户
     */
    @ApiModelProperty(value="用户组内用户")
    private List<SysUser> groupUser;

}
