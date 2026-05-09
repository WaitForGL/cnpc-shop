package com.cnpc.shop.admin.api.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @Author Created By JingWen.Zhang
 * @Description 部门信息vo
 * @Date Created in 2023/3/1 11:20
 * @Modified By
 */
@Getter
@Setter
@ToString
public class DeptInfoVO {

    private String deptId;

    private String deptName;

    private String parentId;

    private String parentName;
}
