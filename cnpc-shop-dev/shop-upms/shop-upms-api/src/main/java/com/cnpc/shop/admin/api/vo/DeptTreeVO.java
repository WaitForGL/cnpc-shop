package com.cnpc.shop.admin.api.vo;

import com.cnpc.shop.admin.api.dto.TreeNode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author ruanchanglong
 * @ClassName DeptTree.java
 * @date 2021/1/7
 * @Description 部门树对象
 */
@Data
@ApiModel(value = "部门树")
@EqualsAndHashCode(callSuper = true)
public class DeptTreeVO extends TreeNode {

    @ApiModelProperty(value = "部门名称")
    private String name;

    @ApiModelProperty("人员数量")
    private int memberNum;

    /**
     * 是否显示被锁定
     */
    private Boolean isLock = true;

}
