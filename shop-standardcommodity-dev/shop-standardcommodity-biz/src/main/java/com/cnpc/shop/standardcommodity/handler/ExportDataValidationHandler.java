package com.cnpc.shop.standardcommodity.handler;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;

import java.util.List;

/**
 * @author LXT
 */
public class ExportDataValidationHandler implements SheetWriteHandler {
    private List<ListProperty> listProperties;

    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        Sheet sheet = writeSheetHolder.getSheet();
        DataValidationHelper helper = sheet.getDataValidationHelper();
        for (ListProperty listProperty : listProperties) {
            DataValidationConstraint shelfOffReasonConstraint = helper.createExplicitListConstraint(listProperty.getDataValidationDescList().toArray(new String[0]));
            //在指定列绑定下拉列表
            CellRangeAddressList shelfOffReasonRange = new CellRangeAddressList(1, listProperty.getDataRow(), listProperty.getDataCol(), listProperty.getDataCol());
            DataValidation genderValidation = helper.createValidation(shelfOffReasonConstraint, shelfOffReasonRange);
            genderValidation.setShowErrorBox(true);
            genderValidation.setShowPromptBox(true);
            genderValidation.createErrorBox("输入错误", "请从下拉列表中选择");
            genderValidation.createPromptBox("请选择" + listProperty.getTitle(), "请从下拉列表中选择");
            sheet.addValidationData(genderValidation);
        }
    }

    public void setListProperties(List<ListProperty> listProperties) {
        this.listProperties = listProperties;
    }
}