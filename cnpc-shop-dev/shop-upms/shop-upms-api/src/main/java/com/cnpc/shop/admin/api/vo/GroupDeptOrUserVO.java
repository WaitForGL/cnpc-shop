package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @title: GroupDeptOrUserVO
 * @Author: wangyangyang
 * @Data: 2023/7/26 18:09
 * @Version 1.0
 */
@Setter
@Getter
@ToString
public class GroupDeptOrUserVO {

    /**
     * 用户组部门数
     */
    @ApiModelProperty(value="用户组部门数")
    private Integer deptCount;

    /**
     * 用户组部门数
     */
    @ApiModelProperty(value="用户组人数")
    private Integer userCount;

}
