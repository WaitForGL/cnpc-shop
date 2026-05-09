package com.cnpc.shop.admin.api.vo;

import com.cnpc.shop.admin.api.entity.SysUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wuzhenyong
 * ClassName:DeptStructureTreeVO.java
 * date:2022-09-09 15:31
 * Description: 移动端部门组织结构树
 */
@Data
public class DeptStructureTreeVO {
    @ApiModelProperty(value = "部门名称")
    private String name;

    @ApiModelProperty("人员数量合")
    private int memberNum;
    @ApiModelProperty(value = "当前节点id")
    protected int id;

    @ApiModelProperty(value = "父节点id")
    protected int parentId;

    @ApiModelProperty("当前部门数量")
    private int deptNum;

    @ApiModelProperty("部门类型")
    private String deptType;

    @ApiModelProperty("公司人员列表")
    private List<SysUser> userList;

    @ApiModelProperty(value = "子节点列表")
    protected List<DeptStructureTreeVO> children = new ArrayList<DeptStructureTreeVO>();

    public void add(DeptStructureTreeVO node) {
        children.add(node);
    }

    /**
     * 是否显示被锁定
     */
    private Boolean isLock = true;
}
