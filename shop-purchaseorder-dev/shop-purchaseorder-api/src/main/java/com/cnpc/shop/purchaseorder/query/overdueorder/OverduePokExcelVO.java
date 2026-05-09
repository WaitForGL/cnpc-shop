package com.cnpc.shop.purchaseorder.query.overdueorder;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author liu2Yuan
 * @date 2025/8/26 15:50
 * @description: 超时订单看板导出VO
 */
@Setter
@Getter
@ToString
public class OverduePokExcelVO {

    @ExcelProperty(value = "日期")
    private String date;

    @ExcelProperty(value = "本期超时订单数量")
    private Integer overdueCount;

    @ExcelProperty(value = "上期超时订单数量")
    private Integer lastOverdueCount;

    @ExcelProperty(value = "本期新增")
    private Integer addCount;

    @ExcelProperty(value = "超时已发货")
    private Integer shippedCount;

    @ExcelProperty(value = "待跟进")
    private Integer followCount;
}
