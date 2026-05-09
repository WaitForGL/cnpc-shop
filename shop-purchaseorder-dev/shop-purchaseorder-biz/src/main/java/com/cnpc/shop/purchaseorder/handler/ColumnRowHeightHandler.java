package com.cnpc.shop.purchaseorder.handler;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

/**
 *
 * @author wq
 * @date 2025-12-12
 */
public class ColumnRowHeightHandler implements SheetWriteHandler, CellWriteHandler {

    // -------------------------- 1. 固定列宽配置（EasyExcel单位：字符数×256） --------------------------
    private static final int[] FIXED_COLUMN_WIDTHS = {
            8 * 256,    // 0-序号：8字符（足够显示“序号”+数字）
            18 * 256,   // 1-所属板块：12字符（适配“3地区公司”“4直辖公司”）
            16 * 256,   // 2-采购单位：15字符（适配“新疆维吾尔自治区分公司”）
            20 * 256,   // 3-X月交易额（元）：18字符（适配“2024年12月交易额（元）”）
            20 * 256,   // 4-累计交易额（元）：18字符（表头+数值无换行）
            15 * 256,    // 5-用户数：8字符（适配“用户数”+数字）
            20 * 256    // 6-累计交易额（万元）：18字符（表头+公式结果）
    };

    // -------------------------- 2. 固定行高配置（单位：磅，1磅≈0.35mm） --------------------------
    private static final short HEADER_ROW_HEIGHT = 22; // 表头行（第0行）：22磅（适配表头文字）
    private static final short DATA_ROW_HEIGHT = 18;   // 数据行（第1行及以后）：18磅（适中不拥挤）

    // ========================== Sheet创建后：设置列宽+表头行高 ==========================
    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        Sheet sheet = writeSheetHolder.getSheet();

        // 1. 设置所有列的固定宽度
        for (int colIndex = 0; colIndex < FIXED_COLUMN_WIDTHS.length; colIndex++) {
            sheet.setColumnWidth(colIndex, FIXED_COLUMN_WIDTHS[colIndex]);
        }

        // 2. 设置表头行高（第0行，EasyExcel默认表头在第0行）
        Row headerRow = sheet.getRow(0);
        if (headerRow != null) {
            headerRow.setHeightInPoints(HEADER_ROW_HEIGHT);
        }
    }

    // ========================== 数据行创建后：设置数据行高 ==========================
    @Override
    public void afterCellCreate(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, Cell cell, Head head, Integer columnIndex, Boolean isHead) {
        // 仅处理数据行（非表头、行号≥1），且每行仅设置1次（避免重复设置同一行的多个单元格）
        if (isHead || cell.getRowIndex() < 1 || columnIndex != 0) {
            // columnIndex==0：仅在每行第1个单元格（序号列）设置行高，减少性能消耗
            return;
        }
        // 设置当前数据行的固定行高
        Row dataRow = cell.getRow();
        if (dataRow != null) {
            dataRow.setHeightInPoints(DATA_ROW_HEIGHT);
        }
    }
}
