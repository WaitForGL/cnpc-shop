package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 部门树对象
 *
 * @author shop
 * @date 2020-06-19
 */
@Data
@ApiModel(value = "部门树")
public class TransferDeptTreeDTO {

    @ApiModelProperty(value = "部门名称")
    private String name;

    /**
     * 部门类型：1、部门；2、分公司
     */
    @ApiModelProperty(value = "部门类型：1、部门；2、分公司")
    private String deptType;

    @ApiModelProperty(value = "当前节点id")
    protected int id;

    @ApiModelProperty(value = "父节点id")
    protected int parentId;

    @ApiModelProperty(value = "子节点列表")
    protected List<TransferDeptTreeDTO> children = new ArrayList<>();

    public void add(TransferDeptTreeDTO node) {
        children.add(node);
    }
}
