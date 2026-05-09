package com.cnpc.shop.purchaseorder.handler;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.List;

public class OrderAfterSaleTitleRowHandler implements SheetWriteHandler {
    // 标题数据：索引0为第一列标题，索引1为第15列标题
    private final List<String> titles;

    public OrderAfterSaleTitleRowHandler(List<String> titles) {
        this.titles = titles;
    }

    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        Sheet sheet = writeSheetHolder.getSheet();
        Workbook workbook = writeWorkbookHolder.getWorkbook();

        // 在第一行插入标题行
        Row titleRow = sheet.createRow(0);
        // 设置行高
        titleRow.setHeight((short) 400);

        // 创建标题样式
        CellStyle titleStyle = createTitleStyle(workbook);

        Cell helloCell = titleRow.createCell(0);
        helloCell.setCellValue(titles.get(0));
        helloCell.setCellStyle(titleStyle);

        Cell chinaCell = titleRow.createCell(16);
        chinaCell.setCellValue(titles.get(1));
        chinaCell.setCellStyle(titleStyle);

        CellRangeAddress title1CellRangeAddress = new CellRangeAddress(0, 0, 0, 15);
        sheet.addMergedRegionUnsafe(title1CellRangeAddress);
        CellRangeAddress title2CellRangeAddress = new CellRangeAddress(0, 0, 16, 23);
        sheet.addMergedRegionUnsafe(title2CellRangeAddress);
    }

    /**
     * 创建标题样式
     */
    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontName("宋体");
        font.setFontHeightInPoints((short) 14);
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        // 添加边框
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
}
