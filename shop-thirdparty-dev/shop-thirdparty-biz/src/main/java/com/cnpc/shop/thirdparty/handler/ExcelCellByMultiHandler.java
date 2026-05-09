package com.cnpc.shop.thirdparty.handler;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import lombok.Data;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.ArrayList;
import java.util.List;

/**
 * @program: thirdparty
 * @description:
 * @author: wuhaokang
 * @create: 2024-10-16 17:19
 **/
@Data
public class ExcelCellByMultiHandler implements CellWriteHandler {

    /**
     * 用第几行开始合并 ，默认为1，因为第0行是标题，EasyExcel 的默认也是
     */
    private int mergeRowIndex = 1;


    /**
     * 参与合并的列，起始列位置，默认为0
     */
    private int mergeColumnStart = 1;


    /**
     * 参与合并的列，最后一列的位置，默认为4
     */
    private int mergeColumnEnd = 4;


    /*
     * 在对单元格的所有操作完成后调用
     */
    @Override
    public void afterCellDispose(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, List<WriteCellData<?>> list,
                                 Cell cell, Head head, Integer integer, Boolean aBoolean) {
        //当前行
        int curRowIndex = cell.getRowIndex();
        //当前列
        int curColIndex = cell.getColumnIndex();
        if (curRowIndex > mergeRowIndex && curColIndex >= mergeColumnStart) {
            //读取到mergeColumnEnd ，开始调用合并方法
            if (curColIndex == mergeColumnEnd) {
                mergeWithPrevRow(writeSheetHolder, cell, curRowIndex);
            }
        }
    }


    /**
     * @Description: 合并比较多列值是否相同
     * @Date: 2023/9/8  16:31
     * @Param writeSheetHolder: 通过此对象获取sheet等信息
     * @Param cell: 当前单元格
     * @Param curRowIndex: 当前行
     * @return: void
     **/
    private void mergeWithPrevRow(WriteSheetHolder writeSheetHolder, Cell cell, int curRowIndex) {
        StringBuilder curString1 = new StringBuilder();
        StringBuilder preString1 = new StringBuilder();
        // 取【费用明细单号】列当前行的值与上一行的值
        Cell curCell1 = cell.getSheet().getRow(curRowIndex).getCell(1);
        Cell preCell1 = cell.getSheet().getRow(curRowIndex - 1).getCell(1);
        //根据单元格类型获取单元格的值
        Object curData1 = curCell1.getCellType() == CellType.STRING ? curCell1.getStringCellValue() : curCell1.getNumericCellValue();
        Object preData1 = preCell1.getCellType() == CellType.STRING ? preCell1.getStringCellValue() : preCell1.getNumericCellValue();
        curString1.append(curData1);
        preString1.append(preData1);
        if (!curString1.toString().contentEquals(preString1)) {
            return;
        }
//        StringBuilder curString = new StringBuilder();
//        StringBuilder preString = new StringBuilder();
//        for (int i = mergeColumnStart; i <= mergeColumnEnd; i++) {
//            Cell curCell = cell.getSheet().getRow(curRowIndex).getCell(i);
//            Cell preCell = cell.getSheet().getRow(curRowIndex - 1).getCell(i);
//            //根据单元格类型获取单元格的值
//            Object curData = curCell.getCellType() == CellType.STRING ? curCell.getStringCellValue() : curCell.getNumericCellValue();
//            Object preData = preCell.getCellType() == CellType.STRING ? preCell.getStringCellValue() : preCell.getNumericCellValue();
//            curString.append(curData);
//            preString.append(preData);
//        }
//
//        // 比较当前行的单元格与上一行是否相同，相同合并当前单元格与上一行
//        if (curString.toString().equals(preString.toString())) {
            Sheet sheet = writeSheetHolder.getSheet();
            //获取合并信息
            List<CellRangeAddress> mergeRegions = sheet.getMergedRegions();
            boolean isMerged = false;
            List<Integer> removeMergeRegionIndex = new ArrayList<>();
            List<CellRangeAddress> addMergeRegionObject = new ArrayList<>();
            // 下标
            int index = mergeColumnStart;
            for (int i = 0; i < mergeRegions.size(); i++) {
                CellRangeAddress cellRangeAddr = mergeRegions.get(i);
                // 若上一个单元格已经被合并，则先移出原有的合并单元，再重新添加合并单元
                if (cellRangeAddr.isInRange(curRowIndex - 1, index)) {
                    //移除之后重新插入会导致放在末尾，顺序变化
                    removeMergeRegionIndex.add(i);
                    cellRangeAddr.setLastRow(curRowIndex);
                    addMergeRegionObject.add(cellRangeAddr);
                    isMerged = true;
                }
                index++;
                // 这个是第几列
                if (index > mergeColumnEnd) {
                    index = mergeColumnStart;
                }
            }
            // 处理删除合并单元格
            if (CollectionUtils.isNotEmpty(removeMergeRegionIndex)) {
                sheet.removeMergedRegions(removeMergeRegionIndex);
                for (CellRangeAddress cellAddresses : addMergeRegionObject) {
                    sheet.addMergedRegion(cellAddresses);
                }
            }

            if (!isMerged) {
                for (int i = mergeColumnStart; i <= mergeColumnEnd; i++) {
                    CellRangeAddress cellRangeAddress = new CellRangeAddress(curRowIndex - 1, curRowIndex, i, i);
                    sheet.addMergedRegion(cellRangeAddress);
                }
            }
//        }
    }

}
