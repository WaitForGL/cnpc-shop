package com.cnpc.shop.admin.api.vo.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author liu2Yuan
 * @date 2025/12/2 9:52
 * @description: 新增用户导入vo
 */
@Getter
@Setter
@ToString
public class AddUserExcelImportVO {

    @ExcelProperty(value = "用户名")
    private String username;

    @ExcelProperty(value = "员工编号")
    private String usernumber;

    @ExcelProperty(value = "姓名")
    private String fullname;

    @ExcelProperty(value = "密码")
    private String password;

    @ExcelProperty(value = "部门编码")
    private Integer deptId;

    @ExcelProperty(value = "身份（普通用户、上级）")
    private String isLeader;

    @ExcelProperty(value = "手机号")
    private String phone;

    @ExcelProperty(value = "邮箱")
    private String email;

    @ExcelProperty(value = "角色（英文逗号拼接）")
    private String role;

    @ExcelProperty(value = "状态（有效、锁定）")
    private String lockFlag;
}
