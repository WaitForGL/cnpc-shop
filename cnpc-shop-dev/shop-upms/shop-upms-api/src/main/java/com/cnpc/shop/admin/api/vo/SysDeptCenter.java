package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @title: SysDeptCenter
 * @Author: wangyangyang
 * @Data: 2023/8/7 11:21
 * @Version 1.0
 */
@Getter
@Setter
@ToString
public class SysDeptCenter {


    /**
     * 部门id
     */
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 父级文件夹id
     */
    @ApiModelProperty(value = "父级文件夹id")
    private Integer parentId;

    /**
     * 部门名称
     */
    @ApiModelProperty(value = "部门名称")
    private String name;


    /**
     * 子部门集合
     */
    @ApiModelProperty(value = "部门名称")
    private List<SysDeptCenter> sysDeptCenters;

}
