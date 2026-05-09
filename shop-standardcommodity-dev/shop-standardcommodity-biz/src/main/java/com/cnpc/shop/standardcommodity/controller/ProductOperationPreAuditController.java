package com.cnpc.shop.standardcommodity.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.dto.operationpre.ImportOperationPreAuditResult;
import com.cnpc.shop.standardcommodity.dto.operationpre.OperationPreAuditDTO;
import com.cnpc.shop.standardcommodity.dto.operationpre.OperationPreAuditError;
import com.cnpc.shop.standardcommodity.query.OperationProductPreQuery;
import com.cnpc.shop.standardcommodity.service.OperationAuditPreService;
import com.cnpc.shop.standardcommodity.vo.ProductInMdmInfoVO;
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
 * @author Created by liu2Yuan
 * @description 运营机构审核前置
 * @date Created in 2024/12/28 11:25
 * @modified by ***
 */
@RestController
@AllArgsConstructor
@RequestMapping("/operationAuditPre")
@Api(value = "operationAuditPre", tags = "运营机构审核前置")
public class ProductOperationPreAuditController {

    private final OperationAuditPreService operationAuditPreService;

//    /**
//     * 电商运营专员未审核分页查询
//     *
//     * @param page
//     * @param query
//     * @return
//     */
//    @GetMapping("/page/unaudited")
//    @ApiOperation(value = "电商运营专员未审核分页查询", notes = "电商运营专员未审核分页查询")
//    public R<Page<OperationProductGroupVO>> getOperationProductGroupPage(Page<OperationProductGroupVO> page, OperationProductQuery query) {
//        return R.ok(operationAuditPreService.getOperationProductGroupPage(page, query));
//    }

    /**
     * 电商运营专员审核分页查询
     *
     * @param page
     * @param query
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "电商运营专员审核分页查询", notes = "电商运营专员审核分页查询")
    public R<IPage<NeedsRequestListVO>> getOperationRequestPage(Page<NeedsRequestListVO> page,@Validated OperationProductPreQuery query) {
        return R.ok(operationAuditPreService.getNeedsRequestPage(page, query));
    }

    @ApiOperation(value = "批量审核-通过", notes = "批量审核-通过")
    @PostMapping("/toApprove")
    public R<List<ProductInMdmInfoVO>> toApprove(@RequestBody @Validated OperationPreAuditDTO dto) {
        return operationAuditPreService.approveRequest(dto);
    }

    @ApiOperation(value = "批量审核-被驳回通过", notes = "批量审核-被驳回通过")
    @PostMapping("/toReturnApprove")
    public R<List<ProductInMdmInfoVO>> toReturnApprove(@RequestBody @Validated OperationPreAuditDTO dto) {
        return operationAuditPreService.toReturnApprove(dto);
    }
//
//    @ApiOperation(value = "批量审核-通过待处理", notes = "批量审核-通过待处理")
//    @PostMapping("/toApprovePending")
//    public R<List<ProductInMdmInfoVO>> toApprovePending(@RequestBody @Validated OperationPreAuditDTO dto) {
//        return operationAuditPreService.toApprovePending(dto);
//    }
    

    @ApiOperation(value = "批量审核-拒绝", notes = "批量审核-拒绝")
    @PostMapping("/toReject")
    public R<Boolean> toReject(@RequestBody @Validated OperationPreAuditDTO dto) {
        return R.ok(operationAuditPreService.rejectRequest(dto));
    }

    @ApiOperation(value = "批量审核-驳回", notes = "批量审核-驳回")
    @PostMapping("/sendBack")
    public R<Boolean> sendBack(@RequestBody @Validated OperationPreAuditDTO dto) {
        return R.ok(operationAuditPreService.sendBackRequest(dto));
    }


    @ApiOperation(value = "导出", notes = "导出")
    @PostMapping("/export")
    public void export(@RequestBody @Validated OperationProductPreQuery query, HttpServletRequest req, HttpServletResponse resp) {
        operationAuditPreService.export(query, req, resp);
    }

    /**
     * 品类导入初审
     *
     * @param file 品类导入初审
     * @return Boolean
     */
    @PostMapping("/importAudit")
    @ApiOperation(value = "品类导入初审", notes = "品类导入初审")
    @PreventDuplicateSubmit(prefix = "operationAuditPre/importAudit",timeout = 10)
    public R<ImportOperationPreAuditResult> importAudit(@RequestParam("file") MultipartFile file) throws Exception {
        return R.ok(operationAuditPreService.importAudit(file));
    }

    /**
     * 品类初审错误信息导出
     *
     * @param errors 品类初审错误信息导出
     * @return Boolean
     */
    @PostMapping("/importAuditError")
    @ApiOperation(value = "品类初审错误信息导出", notes = "品类初审错误信息导出")
    public void importAuditError(@RequestBody List<OperationPreAuditError>errors, HttpServletRequest req, HttpServletResponse resp) throws Exception {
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
