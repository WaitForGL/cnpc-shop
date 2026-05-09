package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @title: SysDeptCenter
 * @Author: wangyangyang
 * @Data: 2023/8/7 11:21
 * @Version 1.0
 */
@Getter
@Setter
@ToString
public class SysDeptTopVO {


    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 部门名称
     */
    @ApiModelProperty(value = "部门名称")
    private String name;


    /**
     * 父级部门id
     */
    @ApiModelProperty(value = "父级部门id")
    private Integer parentId;

    /**
     * 类型：1、总部；2、总部机关；3、机构分类；4、二级单位；5、地区公司；6、机关处室；7、部门小组
     */
    @ApiModelProperty(value = "类型：1、总部；2、总部机关；3、机构分类；4、二级单位；5、地区公司；6、机关处室；7、部门小组")
    private String deptType;

    /**
     * 孙子部门Id
     */
    @ApiModelProperty(value = "孙子部门Id")
    private Integer originDeptId;

}
