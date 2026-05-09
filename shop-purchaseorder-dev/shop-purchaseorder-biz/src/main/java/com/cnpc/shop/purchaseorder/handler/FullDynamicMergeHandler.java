package com.cnpc.shop.purchaseorder.handler;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author wq
 * @date 2025-12-12
 */
public class FullDynamicMergeHandler implements CellWriteHandler {

    private String lastPlateName = ""; // 上一行板块名称
    private int mergeStartRow = 1; // 合并起始行
    private static final int TRIGGER_COLUMN_INDEX = 1;
    private final List<CellRangeAddress> mergedRegionsCache = new ArrayList<>();

    private boolean isRegionsOverlap(CellRangeAddress r1, CellRangeAddress r2) {
        // 行范围无交集 → 不重叠
        if (r1.getLastRow() < r2.getFirstRow() || r1.getFirstRow() > r2.getLastRow()) {
            return false;
        }
        // 列范围无交集 → 不重叠
        if (r1.getLastColumn() < r2.getFirstColumn() || r1.getFirstColumn() > r2.getLastColumn()) {
            return false;
        }
        // 行和列都有交集 → 重叠
        return true;
    }
    /**
     * 判断新区域是否包含现有区域
     */
    private boolean isNewRegionContainsExisting(CellRangeAddress newRegion, CellRangeAddress existingRegion) {
        return newRegion.getFirstRow() <= existingRegion.getFirstRow()
                && newRegion.getLastRow() >= existingRegion.getLastRow()
                && newRegion.getFirstColumn() <= existingRegion.getFirstColumn()
                && newRegion.getLastColumn() >= existingRegion.getLastColumn();
    }

    /**
     * 移除与新区域重叠的现有区域
     */
    private void removeOverlappingRegions(Sheet sheet, CellRangeAddress newRegion) {
        for (int i = sheet.getNumMergedRegions() - 1; i >= 0; i--) {
            CellRangeAddress existingRegion = sheet.getMergedRegion(i);
            if (isRegionsOverlap(newRegion, existingRegion) || isNewRegionContainsExisting(newRegion, existingRegion)) {
                sheet.removeMergedRegion(i);
                mergedRegionsCache.remove(existingRegion);
            }
        }
    }

    private void mergeAndCenter(WriteSheetHolder sheetHolder, int firstRow, int lastRow, int firstCol, int lastCol) {
        Sheet sheet = sheetHolder.getSheet();
        Workbook workbook = sheet.getWorkbook();

        if (lastRow - firstRow + 1 < 2) {
            return;
        }

        CellRangeAddress newRegion = new CellRangeAddress(firstRow, lastRow, firstCol, lastCol);

        if (mergedRegionsCache.contains(newRegion)) {
            return;
        }

        removeOverlappingRegions(sheet, newRegion);

        sheet.addMergedRegion(newRegion);
        mergedRegionsCache.add(newRegion);

        CellStyle centerStyle = workbook.createCellStyle();
        centerStyle.setAlignment(HorizontalAlignment.CENTER);
        centerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(centerStyle, workbook);

        for (int row = firstRow; row <= lastRow; row++) {
            Row dataRow = sheet.getRow(row);
            if (dataRow == null) dataRow = sheet.createRow(row);
            Cell mergeCell = dataRow.getCell(firstCol);
            if (mergeCell == null) mergeCell = dataRow.createCell(firstCol);
            mergeCell.setCellStyle(centerStyle);
        }
    }

    @Override
    public void afterCellDispose(WriteSheetHolder sheetHolder, WriteTableHolder writeTableHolder, List<WriteCellData<?>> cellDataList, Cell cell, Head head, Integer relativeRowIndex, Boolean isHead) {
        int currentRow = cell.getRowIndex(); // 当前行号（0开始）
        int currentCol = cell.getColumnIndex(); // 当前列号（0开始）

        if (currentCol != TRIGGER_COLUMN_INDEX || isHead || currentRow < 1) {
            return;
        }

        // 获取当前行的板块名称
        String currentPlate = Optional.ofNullable(cell.getStringCellValue()).orElse("").trim();

        if (!currentPlate.equals(lastPlateName)) {
            mergeAndCenter(sheetHolder, mergeStartRow, currentRow - 1, 1, 1);
            mergeStartRow = currentRow;
            lastPlateName = currentPlate;
        }

        if (isLastDataRow(sheetHolder, currentRow)) {
            mergeAndCenter(sheetHolder, mergeStartRow, currentRow, 1, 1);
            mergedRegionsCache.clear();
        }
    }
    /**
     * 判断是否为最后一行数据
     */
    private boolean isLastDataRow(WriteSheetHolder sheetHolder, int currentRow) {
        return currentRow == sheetHolder.getSheet().getLastRowNum();
    }

    /**
     * 为单元格添加边框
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
