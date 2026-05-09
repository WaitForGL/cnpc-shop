package com.cnpc.shop.purchaseorder.controller;


import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.dto.FailExportMsgDTO;
import com.cnpc.shop.purchaseorder.dto.FailExportMsgOnDisputedDTO;
import com.cnpc.shop.purchaseorder.dto.FailExportMsgOnDisputedSetAuditStatusDTO;
import com.cnpc.shop.purchaseorder.query.ReconciliationOrderQuery;
import com.cnpc.shop.purchaseorder.query.SeReconciliationOrderQuery;
import com.cnpc.shop.purchaseorder.service.SeReconciliationOrderService;
import com.cnpc.shop.purchaseorder.vo.SeReconciliationOrderExportVO;
import com.cnpc.shop.purchaseorder.vo.SeReconciliationOrderImportVO;
import com.cnpc.shop.purchaseorder.vo.SereconciliationOrderResult;
import com.cnpc.shop.purchaseorder.vo.reconciliationorderexport.*;
import com.cnpc.shop.purchaseorder.vo.statistic.ImportOrderStatusNumberVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/seReconciliationOrder")
@Slf4j
@Api(value = "seReconciliationOrder", tags = "对账批次订单表管理")
public class SeReconciliationOrderExportController {

    private final SeReconciliationOrderService seReconciliationOrderService;


    /**
     * 对账批次订单导出
     *
     * @param seReconciliationOrderQuery
     * @param req
     * @param resq
     * @throws IOException
     */
    @ApiOperation(value = "待对账批次订单导出", notes = "待对账批次订单导出")
    @SysLog("待对账批次订单导出")
    @PostMapping("/exportSeReconciliationOrderExport")
    public void exportSeReconciliationOrderExport(@RequestBody SeReconciliationOrderQuery seReconciliationOrderQuery, HttpServletRequest req, HttpServletResponse resq) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resq, "待对账明细表" + ".xlsx");
        //构建内容
        List<SeReconciliationOrderExportVO> list = seReconciliationOrderService.exportSeReconciliationOrder(seReconciliationOrderQuery);
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("待对账明细表", "数据"),
                SeReconciliationOrderExportVO.class, list);
        // 获取第一个工作表
        Sheet sheet = workbook.getSheetAt(0);

        // 插入自定义表头
        sheet.shiftRows(0, sheet.getLastRowNum(), 1); // 所有行向下移动1行
        Row customHeaderRow = sheet.createRow(0);

        // 设置自定义表头内容
        String customHeaderContent = "填表说明：\n" +
                "（1）A至J列请勿编辑\n" +
                "（2）K列“反馈结果”只允许从“全部确认、部分取消、全部取消”选取其一\n" +
                "（3）H列数值=L列+M列";
        Cell customHeaderCell = customHeaderRow.createCell(0);
        customHeaderCell.setCellValue(customHeaderContent);

        // 合并单元格（跨所有数据列）
        int columnCount = sheet.getRow(1).getPhysicalNumberOfCells(); // 获取实际列数
        CellRangeAddress mergedRegion = new CellRangeAddress(0, 0, 0, columnCount - 1);
        sheet.addMergedRegion(mergedRegion);

        // 设置单元格样式（包含自动换行）
        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);
        headerStyle.setAlignment(HorizontalAlignment.LEFT); // 左对齐更适合多行文本
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setWrapText(true); // 关键：启用自动换行
        customHeaderCell.setCellStyle(headerStyle);

        // 调整行高以适应多行文本
        customHeaderRow.setHeightInPoints(50); // 根据内容调整行高

        // 3. 修复：创建隐藏工作表存储下拉数据源（核心修改开始）
        // 3.1 确保隐藏工作表名称唯一（避免重复创建报错）
        String hiddenSheetName = "hidden_validation_data";
        Sheet hiddenSheet = workbook.getSheet(hiddenSheetName);
        if (hiddenSheet == null) {
            hiddenSheet = workbook.createSheet(hiddenSheetName);
        }
        // 隐藏工作表
        workbook.setSheetHidden(workbook.getSheetIndex(hiddenSheet), true);

        // 3.2 写入下拉选项到隐藏工作表（A列）
        String[] options = {"全部确认", "部分取消", "全部取消"};
        for (int i = 0; i < options.length; i++) {
            Row row = hiddenSheet.getRow(i);
            if (row == null) {
                row = hiddenSheet.createRow(i); // 不存在则创建行
            }
            Cell cell = row.getCell(0);
            if (cell == null) {
                cell = row.createCell(0); // 不存在则创建单元格
            }
            cell.setCellValue(options[i]);
        }

        // 3.3 修复：创建名称引用（指定作用域为当前工作簿，关联主工作表）
        Name namedCell = workbook.createName();
        namedCell.setNameName("validation_list"); // 名称引用的名称
        // 公式：隐藏工作表!$A$1:$A$选项数量（绝对引用，避免拖动时偏移）
        String formula = hiddenSheetName + "!$A$1:$A$" + options.length;
        namedCell.setRefersToFormula(formula);
        // 关键：POI 4.1.1 必须指定作用域（0=整个工作簿，或主工作表索引）
        namedCell.setSheetIndex(workbook.getSheetIndex(sheet)); // 作用域限定为主工作表


        // 3.4 修复：计算下拉数据行范围（覆盖所有数据行）
        // 主工作表结构：第0行=自定义表头，第1行=默认字段表头，第2行及以后=数据行
        int dataStartRow = 2; // 数据行起始行（第2行）
        int lastRow = sheet.getLastRowNum(); // 主工作表最后一行索引（包含数据行）
        // 若没有数据行（allExportList为空），至少保留1行下拉行
        if (lastRow < dataStartRow) {
            lastRow = dataStartRow;
        }

        // 3.5 修复：创建数据验证（K列，对应索引10）
        DataValidationHelper validationHelper = sheet.getDataValidationHelper();
        // 下拉范围：行（dataStartRow~lastRow）
        CellRangeAddressList addressList = new CellRangeAddressList(dataStartRow, lastRow, 10, 10);
        // 使用名称引用作为下拉数据源
        DataValidationConstraint constraint = validationHelper.createFormulaListConstraint("validation_list");
        DataValidation validation = validationHelper.createValidation(constraint, addressList);

        // 3.6 修复：显示下拉箭头（关键！原代码为true，改为false）
        validation.setSuppressDropDownArrow(false); // false=显示下拉箭头
        validation.setShowErrorBox(true); // 输入错误时显示提示框
        validation.createErrorBox("输入错误", "请从下拉列表中选择：全部确认、部分取消、全部取消");

        // 添加新的验证规则
        sheet.addValidationData(validation);

        //写入信息
        workbook.write(outputStream);
        outputStream.flush();
        workbook.close();
    }

    /**
     * 对账批次订单导入
     *
     * @param upload 文件
     * @return SereconciliationOrderResult 导入情况
     */
    @ApiOperation(value = "待对账批次订单导入", notes = "待对账批次订单导入")
    @SysLog("待对账批次订单导入")
    @PostMapping("/importSeReconciliationOrderExport")
    public SereconciliationOrderResult importSeReconciliationOrderExport(@RequestParam("reconciliationBatchCode") String reconciliationBatchCode, @RequestParam("file") MultipartFile upload) {
//        try {
//            //导入参数
//            ImportParams importParams = new ImportParams();
//            //设置必需校验
//            importParams.setNeedVerify(true);
//            importParams.setHeadRows(3);
//            //从excel表格中提取数据
//            ExcelImportResult<SeReconciliationOrderImportVO> result = ExcelImportUtil.importExcelMore(upload.getInputStream(), SeReconciliationOrderImportVO.class, importParams);
//            //导入
//            return seReconciliationOrderService.importSeReconciliationOrderExport(reconciliationBatchCode, result);
//        } catch (Exception e) {
//            log.info(e.getMessage(), e);
//            return null;
//        }
        return seReconciliationOrderService.newImportSeReconciliationOrderExport(reconciliationBatchCode, upload);
    }

    /**
     * 对账批次订单导入
     *
     * @param upload 文件
     * @return SereconciliationOrderResult 导入情况
     */
    @ApiOperation(value = "待对账批次订单导入-提示", notes = "待对账批次订单导入-提示")
    @SysLog("待对账批次订单导入-提示")
    @PostMapping("/importSeReconciliationOrderPrompt")
    public SereconciliationOrderResult importSeReconciliationOrderPrompt(@RequestParam("reconciliationBatchCode") String reconciliationBatchCode, @RequestParam("file") MultipartFile upload) {
//        try {
//            //导入参数
//            ImportParams importParams = new ImportParams();
//            //设置必需校验
//            importParams.setNeedVerify(true);
//            importParams.setHeadRows(3);
//            //从excel表格中提取数据
//            ExcelImportResult<SeReconciliationOrderImportVO> result = ExcelImportUtil.importExcelMore(upload.getInputStream(), SeReconciliationOrderImportVO.class, importParams);
//            //导入
//            return seReconciliationOrderService.importSeReconciliationOrderPrompt(reconciliationBatchCode, result);
//        } catch (Exception e) {
//            log.info(e.getMessage(), e);
//            return null;
//        }
//        -----------------------------------------------------------
        return seReconciliationOrderService.newImportSeReconciliationOrderPrompt(reconciliationBatchCode, upload);
    }

    /**
     * 对账批次订单导入失败数据导出
     *
     * @param dto
     * @param req
     * @param resq
     * @throws IOException
     */
    @ApiOperation(value = "失败数据导出", notes = "失败数据导出")
    @PostMapping("/failExportMsg")
    public void failExportMsg(@RequestBody FailExportMsgDTO dto, HttpServletRequest req, HttpServletResponse resq) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resq, "待对账批次订单导入失败数据" + ".xlsx");
        //获取导出列表
        List<SeReconciliationOrderImportVO> voList = seReconciliationOrderService.failExportErrorList(dto);
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("待对账批次订单导入失败数据", "数据"),
                SeReconciliationOrderImportVO.class, voList);
        //写入信息
        workbook.write(outputStream);
    }


    @ApiOperation(value = "对账批次订单导出(争议订单，争议转应收使用)", notes = "对账批次订单导出(争议订单，争议转应收使用)")
    @SysLog("对账批次订单导出(争议订单，争议转应收使用)")
    @PostMapping("/exportDisputedOrder")
    public void exportDisputedOrder(@RequestBody ReconciliationOrderQuery query, HttpServletRequest req, HttpServletResponse resq) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resq, "争议订单" + ".xlsx");
        //构建内容
        List<ImportDisputedOrderExportVO> list = seReconciliationOrderService.exportDisputedOrder(query);
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("争议订单", "数据"),
                ImportDisputedOrderExportVO.class, list);
        //写入信息
        workbook.write(outputStream);
    }


    @ApiOperation(value = "对账批次订单导入(争议转应收)", notes = "对账批次订单导入(争议转应收)")
    @SysLog("对账批次订单导入(争议转应收)")
    @PostMapping("/importDisputedOrderExport")
    public DisputedOrderResult importDisputedOrderExport(@RequestParam("reconciliationBatchCode") String reconciliationBatchCode, @RequestParam("file") MultipartFile upload) {
        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //设置必需校验
            importParams.setNeedVerify(true);
            importParams.setHeadRows(2);
            //从excel表格中提取数据
            ExcelImportResult<DisputedOrderImportVO> result = ExcelImportUtil.importExcelMore(upload.getInputStream(), DisputedOrderImportVO.class, importParams);
            //导入
            return seReconciliationOrderService.importDisputedOrderExport(reconciliationBatchCode, result);
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return null;
        }
    }


    @ApiOperation(value = "失败数据导出(争议订单)", notes = "失败数据导出(争议订单)")
    @SysLog("失败数据导出(争议订单)")
    @PostMapping("/failDisputedExportMsg")
    public void failDisputedExportMsg(@RequestBody FailExportMsgOnDisputedDTO dto, HttpServletRequest req, HttpServletResponse resq) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resq, "争议订单导入失败数据" + ".xlsx");
        //获取导出列表
        List<DisputedOrderImportVO> voList = seReconciliationOrderService.failExportErrorListByDisputedOrder(dto);
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("争议订单导入失败数据", "数据"),
                DisputedOrderImportVO.class, voList);
        //写入信息
        workbook.write(outputStream);
    }

    @ApiOperation(value = "对账批次争议订单获取条数(争议订单状态改为待提交、待处理)", notes = "对账批次争议订单获取条数(争议订单状态改为待提交、待处理)")
    @SysLog("对账批次争议订单获取条数(争议订单状态改为待提交、待处理)")
    @PostMapping("/disputedOrderExportSetAuditStatusNumbers")
    public ImportOrderStatusNumberVO disputedOrderExportSetAuditStatusNumbers(@RequestParam("reconciliationBatchCode") String reconciliationBatchCode, @RequestParam("file") MultipartFile upload) {
//        try {
//            //导入参数
//            ImportParams importParams = new ImportParams();
//            //设置必需校验
//            importParams.setNeedVerify(true);
//            importParams.setHeadRows(2);
//            //从excel表格中提取数据
//            ExcelImportResult<DisputedOrderImportSetAuditStatusVO> result = ExcelImportUtil.importExcelMore(upload.getInputStream(), DisputedOrderImportSetAuditStatusVO.class, importParams);
//            //导入
//            return seReconciliationOrderService.disputedOrderExportSetAuditStatusNumbers(reconciliationBatchCode, result);
//        } catch (Exception e) {
//            log.info(e.getMessage(), e);
//            throw new ValidateCodeException("导入失败！");
//        }
        return seReconciliationOrderService.newDisputedOrderExportSetAuditStatusNumbers(reconciliationBatchCode, upload);
    }

    /**
     * 对账批次争议订单导入(争议订单状态改为待提交)：导入只修改状态：为 待处理、初审驳回、复审驳回的 修改为 待提交，其余都不处理
     * @param upload
     * @return
     */
    @ApiOperation(value = "对账批次争议订单导入(争议订单状态改为待提交、待处理)", notes = "对账批次争议订单导入(争议订单状态改为待提交、待处理)")
    @SysLog("对账批次争议订单导入(争议订单状态改为待提交、待处理)")
    @PostMapping("/importDisputedOrderExportSetAuditStatus")
    public DisputedOrderSetAuditStatusResult importDisputedOrderExportSetAuditStatus(@RequestParam("reconciliationBatchCode") String reconciliationBatchCode, @RequestParam("file") MultipartFile upload) {
//        try {
//            //导入参数
//            ImportParams importParams = new ImportParams();
//            //设置必需校验
//            importParams.setNeedVerify(true);
//            importParams.setHeadRows(2);
//            //从excel表格中提取数据
//            ExcelImportResult<DisputedOrderImportSetAuditStatusVO> result = ExcelImportUtil.importExcelMore(upload.getInputStream(), DisputedOrderImportSetAuditStatusVO.class, importParams);
//            //导入
////            return seReconciliationOrderService.importDisputedOrderExport(reconciliationBatchCode, result);
//            return seReconciliationOrderService.importDisputedOrderExportSetAuditStatus(reconciliationBatchCode, result);
//        } catch (Exception e) {
//            log.info(e.getMessage(), e);
//            return null;
//        }
        return seReconciliationOrderService.newImportDisputedOrderExportSetAuditStatus(reconciliationBatchCode, upload);
    }


    @ApiOperation(value = "失败数据导出(争议订单状态改为待提交、待处理)", notes = "失败数据导出(争议订单状态改为待提交、待处理)")
    @SysLog("失败数据导出(争议订单状态改为待提交、待处理)")
    @PostMapping("/failDisputedExportMsgSetAuditStatus")
    public void failDisputedExportMsgSetAuditStatus(@RequestBody FailExportMsgOnDisputedSetAuditStatusDTO dto, HttpServletRequest req, HttpServletResponse resq) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resq, "争议订单导入失败数据" + ".xlsx");
        //获取导出列表
        List<DisputedOrderImportSetAuditStatusVO> voList = seReconciliationOrderService.failExportErrorListByDisputedOrderSetAuditStatus(dto);
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("争议订单导入失败数据", "数据"),
                DisputedOrderImportSetAuditStatusVO.class, voList);
        //写入信息
        workbook.write(outputStream);
    }
}