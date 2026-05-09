package com.cnpc.shop.notify.vo;


import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* @ClassName ExportReadCountDetailVO.java
* @author zhangshuai
* @date 2022/9/27
* @Description 阅读统计明细VO
*/
@Setter
@Getter
@ToString
public class ExportReadCountDetailVO {

    /**
     * 公告标题
     */
    @Excel(name = "公告标题")
    private String noticeTitle;

    /**
     * 姓名
     */
    @Excel(name = "姓名")
    private String userName;

    /**
     * 物料名称
     */
    @Excel(name = "员工ID")
    private String userId;

    /**
     * 物料名称
     */
    @Excel(name = "所属部门")
    private String deptName;

    /**
     * 物料名称
     */
    @Excel(name = "是否已读")
    private String haveRead;

    /**
     * 物料名称
     */
    @Excel(name = "阅读时间")
    private String readTime;
}
