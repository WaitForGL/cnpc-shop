package com.cnpc.shop.standardcommodity.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * 定价调价批次
 *
 * @author yangmingquan
 * @date 2024-12-14 16:46:03
 */
@Getter
@Setter
@ToString
@ColumnWidth(35)
public class PriceOperationBatchExcelVO {


    /**
     * 业务类型
     */
    @ExcelProperty(value="业务类型")
    private String type;

    /**
     * 定价批次code
     */
    @ExcelProperty(value="定价批次code")
    private String priceBatchCode;

    /**
     * 定价批次code
     */
    @ExcelProperty(value="定价批次code")
    private String priceBatchName;

    /**
     * 批次备注
     */
    @ExcelProperty(value="批次备注")
    private String batchRemark;

    /**
     * 11管理小组价格审核已提审 12管理小组价格审核已通过 13管理小组价格审核不通过
     */
    @ExcelProperty(value="状态")
    private String priceBatchStatus;

    /**
     * 填报时间
     */
    @ExcelProperty(value = "填报时间")
    private LocalDateTime submitTime;

    /**
     * 审核人
     */
    @ExcelProperty(value = "审核人")
    private String approver;

    /**
     * 审核时间
     */
    @ExcelProperty(value = "审核时间")
    private LocalDateTime approveTime;

    /**
     * 审核意见
     */
    @ExcelProperty(value = "审核意见")
    private String reviewComment;

    /**
     * 创建人
     */
    @ExcelProperty(value = "创建人")
    private String createdBy;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ExcelProperty(value = "更新时间")
    private LocalDateTime updatedTime;
}
