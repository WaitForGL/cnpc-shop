package com.cnpc.shop.standardcommodity.handler;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import com.cnpc.shop.standardcommodity.enums.ShelfStateEnum;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;

import java.util.List;

/**
 * @author LXT
 */
public class MdmProductErrorImportHandler implements SheetWriteHandler {

    public static final String SHELF_OFF_REASON ="shelfOffReason";
    public static final String SHELF_STATE ="shelfState";

    private List<ListProperty> listProperties;

    public MdmProductErrorImportHandler(List<ListProperty> listProperties) {
        this.listProperties = listProperties;
    }

    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        Sheet sheet = writeSheetHolder.getSheet();
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint shelfStateConstraint = helper.createExplicitListConstraint(new String[]{
                ShelfStateEnum.REMOVE_FROM_SHELF.getDesc(),
                ShelfStateEnum.PUT_ON_SHELF.getDesc(),
                ShelfStateEnum.NOT_ON_SHELF_TEMPORARILY.getDesc(),
        });

        for (ListProperty listProperty : listProperties) {
            // 1.下架原因
            if (SHELF_OFF_REASON.equals(listProperty.getType())){
                DataValidationConstraint shelfOffReasonConstraint = helper.createExplicitListConstraint(listProperty.getDataValidationDescList().toArray(new String[0]));
                //在指定列绑定下拉列表
                CellRangeAddressList shelfOffReasonRange = new CellRangeAddressList(1, listProperty.getDataRow(), listProperty.getDataCol(), listProperty.getDataCol());
                DataValidation genderValidation = helper.createValidation(shelfOffReasonConstraint, shelfOffReasonRange);
                genderValidation.setShowErrorBox(true);
                genderValidation.setShowPromptBox(true);
                genderValidation.createErrorBox("输入错误", "请从下拉列表中选择下架原因");
                genderValidation.createPromptBox("请选择下架原因", "请从下拉列表中选择下架原因");
                sheet.addValidationData(genderValidation);
            }
            // 2. 上下架状态
            else if (SHELF_STATE.equals(listProperty.getType())){
                //在指定列绑定下拉列表
                CellRangeAddressList shelfStateRange = new CellRangeAddressList(1, listProperty.getDataRow(), listProperty.getDataCol(), listProperty.getDataCol());
                DataValidation shelfStateValidation = helper.createValidation(shelfStateConstraint, shelfStateRange);
                shelfStateValidation.setShowErrorBox(true);
                shelfStateValidation.setShowPromptBox(true);
                shelfStateValidation.createErrorBox("输入错误", "请从下拉列表中选择上下架状态");
                shelfStateValidation.createPromptBox("请选择上下架状态", "请从下拉列表中选择上下架状态");
                sheet.addValidationData(shelfStateValidation);
            }
        }
    }
}