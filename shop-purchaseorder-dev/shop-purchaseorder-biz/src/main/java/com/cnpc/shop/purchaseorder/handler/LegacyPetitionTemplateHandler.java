package com.cnpc.shop.purchaseorder.handler;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;

/**
 * 旧版本兼容处理器（仅依赖 SheetWriteHandler）
 *
 * @author LXT
 */
public class LegacyPetitionTemplateHandler implements SheetWriteHandler {

    private String title;
    // 固定内容配置（同前文）
    private static final String[] HEADERS = {
            "CNPC码", "物料描述", "交易额(万)", "累计交易额(万)",
    };

    // 方正小标宋简体
    private static final String FANGZHENG_XBS_FONT_NAME = "方正小标宋简体";
    // 方正黑体简体
    private static final String FANGZHENG_HT_FONT_NAME = "微软雅黑";

    // 数据起始行索引（第三行，索引2）
    public static final int DATA_START_ROW = 2;
    // 样式缓存
    private CellStyle titleStyle;
    private CellStyle headerStyle;

    public LegacyPetitionTemplateHandler(String title) {
        this.title = title;
    }


    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        Workbook workbook = writeWorkbookHolder.getWorkbook();
        Sheet sheet = writeSheetHolder.getSheet();

        // 2. 初始化所有样式
        initStyles(workbook);

        // 3. 第1行：标题（合并A1:O1）
        Row titleRow = sheet.createRow(0);
        titleRow.setHeight((short) (24 * 20));
        Cell titleCell = titleRow.createCell(0);
        int totalColumn = 3;
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, totalColumn));
        for (int i = 0; i <= totalColumn; i++) {
            Cell cell = titleRow.getCell(i);
            if (cell == null) {
                cell = titleRow.createCell(i);
            }
            if (i == 0) {
                titleCell.setCellValue(title);
            }
            cell.setCellStyle(titleStyle);
        }
        // 5. 第3行：表头
        Row headerRow = sheet.createRow(1);
        headerRow.setHeight((short) (20 * 20));
        for (int i = 0; i < HEADERS.length; i++) {
            Cell headerCell = headerRow.createCell(i);
            headerCell.setCellValue(HEADERS[i]);
            headerCell.setCellStyle(headerStyle);
        }

        // 6. 设置列宽
        int[] columnWidths = {12, 60, 15, 20};
        for (int i = 0; i < columnWidths.length; i++) {
            sheet.setColumnWidth(i, columnWidths[i] * 256);
        }
    }

    /**
     * 初始化样式（兼容旧版本POI）
     */
    private void initStyles(Workbook workbook) {
        // 标题样式
        titleStyle = createStyle(workbook, FANGZHENG_XBS_FONT_NAME, 18, false,
                IndexedColors.BLACK.getIndex(),
                IndexedColors.WHITE.getIndex(), true);
        // 表头样式
        headerStyle = createStyle(workbook, FANGZHENG_HT_FONT_NAME, 12, true,
                IndexedColors.BLACK.getIndex(),
                IndexedColors.WHITE.getIndex(), true);
    }


    /**
     * 样式创建工具方法（减少重复代码）
     */
    public static CellStyle createStyle(Workbook workbook, String fontName, int fontSize,
                                        boolean bold, short fontColor, short fillColor, boolean isBorder) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontName(fontName);
        font.setFontHeightInPoints((short) fontSize);
        font.setBold(bold);
        font.setColor(fontColor);
        style.setFont(font);

        style.setFillForegroundColor(fillColor);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        // 添加边框
        if (isBorder) {
            style.setBorderTop(BorderStyle.THIN);
            style.setBorderBottom(BorderStyle.THIN);
            style.setBorderLeft(BorderStyle.THIN);
            style.setBorderRight(BorderStyle.THIN);
        }
        return style;
    }
}