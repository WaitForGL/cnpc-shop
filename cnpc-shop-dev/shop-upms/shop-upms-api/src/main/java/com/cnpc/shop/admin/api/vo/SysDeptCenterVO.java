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
public class SysDeptCenterVO {


    /**
     * 部门id
     */
    @ApiModelProperty(value = "部门id")
    private Integer id;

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
     * 类型：1、总公司；2、总公司部门；3、分公司；4、分公司部门
     */
    @ApiModelProperty(value = "类型：1、总公司；2、总公司部门；3、分公司；4、分公司部门")
    private String deptType;

    /**
     * 子部门集合
     */
    @ApiModelProperty(value = "部门名称")
    private List<SysDeptCenterVO> children;

}
