package com.cnpc.shop.standardcommodity.vo.evaluationreview;

import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 采购申请表(含评审信息)
 *
 * @author yangmingquan
 * @date 2024-11-14 16:13:22
 */
@Data
public class EvaluationMemberExportVO {

    /**
     * 评审批次
     */
    @Excel(name = "评审批次")
    @ApiModelProperty(value="评审批次")
    private String evaluationBatchCode;

    /**
     * 用户名
     */
    @Excel(name = "用户名")
    @ApiModelProperty(value="用户名")
    private String userName;

    /**
     * 用户中文名
     */
    @Excel(name = "用户中文名")
    @ApiModelProperty(value="用户中文名")
    private String userFullName;

    /**
     * 部门名称
     */
    @Excel(name = "部门名称")
    @ApiModelProperty(value="部门名称")
    private String memberDeptName;

    /**
     * 手机号
     */
    @Excel(name = "手机号")
    @ApiModelProperty(value = "手机号")
    private String memberPhone;

    /**
     * 员工编号
     */
    @Excel(name = "员工编号")
    @ApiModelProperty(value = "员工编号")
    private String memberUserNumber;

    /**
     * 邮箱
     */
    @Excel(name = "邮箱")
    @ApiModelProperty(value = "邮箱")
    private String memberEmail;
}
