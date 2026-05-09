package com.cnpc.shop.purchaseorder.dto.reconciliationbatch;

import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025-4-18 15:45:47
 */
@Setter
@Getter
@ToString
@ColumnWidth(30)
public class ReconciliationOrderImportResult {

    /**
     * 成功记录数
     */
    private Integer successSize;

    /**
     * 失败记录数
     */
    private Integer failSize;

    /**
     * 重复记录数
     */
    private Integer repetitionSize;

    /**
     * 失败信息
     */
    private String errorMsg;

    /**
     * 成功集合
     */
    private List<ReconciliationOrderImport> successList;

    /**
     * 失败集合
     */
    private List<ReconciliationOrderImport> errorList;
}
