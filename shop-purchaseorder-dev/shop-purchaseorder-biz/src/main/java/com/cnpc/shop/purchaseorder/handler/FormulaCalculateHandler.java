package com.cnpc.shop.purchaseorder.handler;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import org.apache.poi.ss.usermodel.*;

import java.util.List;

/**
 *
 * @author wq
 * @date 2025-12-12
 */
public class FormulaCalculateHandler implements CellWriteHandler {

    @Override
    public void afterCellDispose(WriteSheetHolder sheetHolder, WriteTableHolder writeTableHolder, List<WriteCellData<?>> cellDataList, Cell cell, Head head, Integer relativeRowIndex, Boolean isHead) {
        int currentCol = cell.getColumnIndex(); // 当前列号（0开始）
        int currentRow = cell.getRowIndex(); // 当前行号（0开始）

        if (currentCol != 6 || isHead || currentRow < 1) {
            return;
        }

        Workbook workbook = sheetHolder.getSheet().getWorkbook();
        String formula = "E" + (currentRow + 1) + "/10000";
        cell.setCellFormula(formula);

        CellStyle numberStyle = workbook.createCellStyle();
        numberStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));
        numberStyle.setAlignment(HorizontalAlignment.CENTER);
        numberStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(numberStyle, workbook);

        cell.setCellStyle(numberStyle);
    }

    /**
     * 添加边框
     */
    private void setBorder(CellStyle style, Workbook workbook) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.BLACK.getIndex());
        style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        style.setRightBorderColor(IndexedColors.BLACK.getIndex());
    }
}
