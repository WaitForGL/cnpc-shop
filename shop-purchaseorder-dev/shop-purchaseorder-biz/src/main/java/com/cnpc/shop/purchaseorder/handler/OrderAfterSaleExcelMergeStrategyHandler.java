package com.cnpc.shop.purchaseorder.handler;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderAfterSaleExcelMergeStrategyHandler implements CellWriteHandler {
    // 记录序号对应的起始行和结束行
    private final Map<Double, Integer> orderRowMap = new HashMap<>();
    // 居中样式
    private CellStyle centerStyle;
    // 需要合并的列范围（0到15列，对应索引0到15）
    private static final int START_COLUMN = 0;
    private static final int END_COLUMN = 15;

    @Override
    public void afterCellDispose(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, List<WriteCellData<?>> list,
                                 Cell cell, Head head, Integer integer, Boolean aBoolean) {
        Sheet sheet = writeSheetHolder.getSheet();
        Workbook workbook = sheet.getWorkbook();

        // 初始化居中样式
        if (centerStyle == null) {
            centerStyle = createCenterStyle(workbook);
        }

        // 当前处理的行索引
        int currentRow = cell.getRowIndex();
        int currentCol = cell.getColumnIndex();

        // 跳过表头行
        if (currentRow == 0 || currentRow == 1) {
            return;
        }

        // 只处理第一列（序号列，index=0）来判断是否需要合并
        if (currentCol == 0) {
            double orderRow = cell.getNumericCellValue();

            // 设置当前单元格为居中样式
            cell.setCellStyle(centerStyle);

            // 如果map中已存在该序号，说明需要合并
            if (orderRowMap.containsKey(orderRow)) {
                Integer startRow = orderRowMap.get(orderRow);

                // 合并从第0列到第15列
                for (int col = START_COLUMN; col <= END_COLUMN; col++) {
                    // 创建列合并区域
                    CellRangeAddress cellRangeAddress = new CellRangeAddress(startRow, currentRow, col, col);
                    sheet.addMergedRegionUnsafe(cellRangeAddress);

                    // 处理当前列的单元格样式和值
                    handleMergedCell(sheet, startRow, currentRow, col);
                }

                // 只保留起始单元格的值，清空其他单元格的值
                if (currentRow != startRow) {
                    cell.setCellValue("");
                }

            } else {
                // 首次出现该序号，记录起始行
                orderRowMap.put(orderRow, currentRow);
            }
        }
    }

    /**
     * 处理合并单元格的样式和值，确保所有合并单元格应用居中样式
     */
    private void handleMergedCell(Sheet sheet, int startRow, int currentRow, int col) {
        // 获取起始行和当前行的单元格
        Cell startCell = sheet.getRow(startRow).getCell(col);
        Cell currentCell = sheet.getRow(currentRow).getCell(col);

        // 如果当前行不是起始行，清空当前单元格值
        if (currentRow != startRow && currentCell != null) {
            currentCell.setCellValue("");
        }

        // 确保起始单元格存在并应用居中样式
        if (startCell == null) {
            startCell = sheet.getRow(startRow).createCell(col);
        }
        startCell.setCellStyle(centerStyle);

        // 为当前行的单元格应用样式
        if (currentCell != null) {
            currentCell.setCellStyle(centerStyle);
        }
    }

    /**
     * 创建水平和垂直都居中的单元格样式
     */
    private CellStyle createCenterStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();

        // 创建字体并设置为Calibri
        Font font = workbook.createFont();
        font.setFontName("Calibri"); // 设置字体为Calibri
        font.setFontHeightInPoints((short) 11); // 设置字体大小（11pt是常用大小）
        style.setFont(font); // 将字体应用到样式
//        // 设置水平居中
//        style.setAlignment(HorizontalAlignmentEnum.CENTER.getPoiHorizontalAlignment());
        // 设置垂直居中
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }
}
