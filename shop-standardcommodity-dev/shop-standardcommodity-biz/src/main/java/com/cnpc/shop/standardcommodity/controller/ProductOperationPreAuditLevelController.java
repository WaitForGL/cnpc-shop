package com.cnpc.shop.standardcommodity.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestQueryDTO;
import com.cnpc.shop.standardcommodity.dto.operationpre.ImportOperationPreAuditResult;
import com.cnpc.shop.standardcommodity.dto.operationpre.OperationPreAuditDTO;
import com.cnpc.shop.standardcommodity.dto.operationpre.OperationPreAuditError;
import com.cnpc.shop.standardcommodity.service.OperationAuditPreLevelService;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;


/**
 * 采购品类审核(多级)
 *
 * @author yangmingquan
 * @date 2024-12-09 18:35:52
 */
@RestController
@AllArgsConstructor
@RequestMapping("/operationAuditPreLevel")
@Api(value = "operationAuditPreLevel", tags = "采购品类审核(多级)")
public class ProductOperationPreAuditLevelController {

    private final OperationAuditPreLevelService operationAuditPreLevelService;

    /**
     * 已通过、已提交分页查询
     *
     * @param page            分页对象
     * @param needsRequestPre 
     * @return
     */
    @ApiOperation(value = "已通过、已提交分页查询", notes = "已通过、已提交分页查询")
    @GetMapping("/page")
    public R<IPage<NeedsRequestListVO>>getPage(Page<NeedsRequestListVO>page, @Validated NeedsRequestQueryDTO needsRequestPre) {
        return R.ok(operationAuditPreLevelService.getPage(page, needsRequestPre));
    }

    /**
     * 多级审核通过
     *
     * @param dto 提报id
     * @return R
     */
    @ApiOperation(value = "多级审核通过", notes = "多级审核通过")
    @SysLog("多级审核通过")
    @PostMapping("/pass")
    public R<Boolean> passNeedRequest(@RequestBody @Validated OperationPreAuditDTO dto) {
        return R.ok(operationAuditPreLevelService.passNeedRequest(dto));
    }

    /**
     * 多级审核驳回
     *
     * @param dto 提报id
     * @return R
     */
    @ApiOperation(value = "多级审核驳回", notes = "多级审核驳回")
    @SysLog("多级审核驳回")
    @PostMapping("/reject")
    public R<Boolean> rejectNeedRequest(@RequestBody @Validated OperationPreAuditDTO dto) {
        return R.ok(operationAuditPreLevelService.rejectNeedRequest(dto));
    }


    @ApiOperation(value = "导出", notes = "导出")
    @PostMapping("/export")
    public void export(@RequestBody @Validated NeedsRequestQueryDTO query, HttpServletRequest req, HttpServletResponse resp) {
        operationAuditPreLevelService.export(query, req, resp);
    }

    /**
     * 品类导入多级审核
     *
     * @param file 品类导入多级审核
     * @return Boolean
     */
    @PostMapping("/importAudit")
    @ApiOperation(value = "品类导入多级审核", notes = "品类导入多级审核")
    @PreventDuplicateSubmit(prefix = "operationAuditPreLevel/importAudit",timeout = 10)
    public R<ImportOperationPreAuditResult> importAudit(@RequestParam("file") MultipartFile file) throws Exception {
        return R.ok(operationAuditPreLevelService.importAudit(file));
    }

    /**
     * 品类复审错误信息导出
     *
     * @param errors 品类复审错误信息导出
     * @return Boolean
     */
    @PostMapping("/importAuditError")
    @ApiOperation(value = "品类复审错误信息导出", notes = "品类复审错误信息导出")
    public void importAuditError(@RequestBody List<OperationPreAuditError> errors, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "错误信息表" + ".xlsx");
        //初始化
        if (ObjectUtil.isNull(errors)) {
            errors = new ArrayList<>();
        }
        //导出到excel
        ExportParams exportParams = new ExportParams();
        exportParams.setSheetName("数据");
        Workbook workbook = ExcelExportUtil.exportExcel(exportParams, OperationPreAuditError.class, errors);
        //写入信息
        workbook.write(outputStream);
    }
}
