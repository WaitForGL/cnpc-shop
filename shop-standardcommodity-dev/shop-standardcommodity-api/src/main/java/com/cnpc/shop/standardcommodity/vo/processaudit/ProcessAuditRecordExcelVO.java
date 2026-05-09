package com.cnpc.shop.standardcommodity.vo.processaudit;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @author Created by lxt
 * @description  审核记录
 * @date Created in 2024/12/26 15:31
 * @modified by ***
 */
@Setter
@Getter
@ToString
@ColumnWidth(30)
public class ProcessAuditRecordExcelVO {

    /**
     * 提报单号
     */
    @ExcelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * 填报人部门
     */
    @ExcelProperty(value = "填报人部门")
    private String createUserDeptName;

    /**
     * 审核人全名
     */
    @ExcelProperty(value="审核人全名")
    private String auditorFullName;

    /**
     * 审核时间
     */
    @ExcelProperty(value="审核时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    /**
     * 审核状态名称
     */
    @ExcelProperty(value="审核状态名称")
    private String auditStatusName;

    /**
     * 审核备注
     */
    @ExcelProperty(value="审核备注")
    private String auditRemark;
}
