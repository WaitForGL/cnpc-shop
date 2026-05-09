package com.cnpc.shop.purchaseorder.handler;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import com.cnpc.shop.purchaseorder.enums.OrderReconciliationStatusEnum;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;

// 自定义 SheetWriteHandler 实现数据有效性验证
public class ReconciliationStatusHandler implements SheetWriteHandler {

    private Integer dataRow;
    private Integer dataCol;

    public ReconciliationStatusHandler(Integer dataRow, Integer dataCol) {
        this.dataRow = dataRow;
        this.dataCol = dataCol;
    }


//    @Override
//    public void beforeSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
//        // 创建一个隐藏工作表，用于存储部门数据
//        Workbook workbook = writeWorkbookHolder.getWorkbook();
//        Sheet hiddenSheet = workbook.createSheet("departments");
//
//        // 填充部门数据
//        String[] departments = {"技术部", "市场部", "销售部", "人力资源部", "财务部"};
//        for (int i = 0; i < departments.length; i++) {
//            Row row = hiddenSheet.createRow(i);
//            Cell cell = row.createCell(0);
//            cell.setCellValue(departments[i]);
//        }
//
//        // 隐藏该工作表
//        workbook.setSheetHidden(workbook.getSheetIndex(hiddenSheet), true);
//    }

    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        Sheet sheet = writeSheetHolder.getSheet();
        DataValidationHelper helper = sheet.getDataValidationHelper();

        // 1. 为性别列（第2列）添加下拉选项（男/女）
        DataValidationConstraint genderConstraint = helper.createExplicitListConstraint(new String[]{
                OrderReconciliationStatusEnum.RECEIVABLE.getDesc(),
                OrderReconciliationStatusEnum.AFTER_SALES.getDesc(),
                OrderReconciliationStatusEnum.CONTROVERSY.getDesc(),
                OrderReconciliationStatusEnum.ARTIFICIAL_CANCEL.getDesc()});
        //在指定列绑定下拉列表
        CellRangeAddressList genderRange = new CellRangeAddressList(1, dataRow, dataCol, dataCol);
        DataValidation genderValidation = helper.createValidation(genderConstraint, genderRange);
        genderValidation.setShowErrorBox(true);
        genderValidation.setShowPromptBox(true);
        genderValidation.createErrorBox("输入错误", "请从下拉列表中选择订单对账状态");
        genderValidation.createPromptBox("请选择订单对账状态", "请从下拉列表中选择订单对账状态");
        sheet.addValidationData(genderValidation);

//        // 2. 为年龄列（第3列）添加数字范围验证（18-60岁）
//        DataValidationConstraint ageConstraint = helper.createNumericConstraint(
//                DataValidationConstraint.ValidationType.INTEGER,
//                DataValidationConstraint.OperatorType.BETWEEN,
//                "18", "60");
//        CellRangeAddressList ageRange = new CellRangeAddressList(1, 100, 2, 2); // 第2行到第101行，第3列
//        DataValidation ageValidation = helper.createValidation(ageConstraint, ageRange);
//        ageValidation.setShowErrorBox(true);
//        ageValidation.setShowPromptBox(true);
//        ageValidation.createErrorBox("输入错误", "年龄必须在18-60之间");
//        ageValidation.createPromptBox("年龄限制", "请输入18-60之间的整数");
//        sheet.addValidationData(ageValidation);
//
//        // 3. 为部门列（第4列）添加下拉选项，引用隐藏工作表中的数据
//        // 使用 INDIRECT 函数引用隐藏工作表中的数据范围
//        String formula = "departments!$A$1:$A$5";
//        DataValidationConstraint deptConstraint = helper.createFormulaListConstraint(formula);
//        CellRangeAddressList deptRange = new CellRangeAddressList(1, 100, 3, 3); // 第2行到第101行，第4列
//        DataValidation deptValidation = helper.createValidation(deptConstraint, deptRange);
//        deptValidation.setShowErrorBox(true);
//        deptValidation.setShowPromptBox(true);
//        deptValidation.createErrorBox("输入错误", "请从下拉列表中选择部门");
//        deptValidation.createPromptBox("部门选择", "请选择公司部门");
//        sheet.addValidationData(deptValidation);
    }
}