package com.cnpc.shop.standardcommodity.controller;


import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.AdjustNeedsRequestExportDTO;
import com.cnpc.shop.standardcommodity.dto.AdjustNeedsRequestUpdateDTO;
import com.cnpc.shop.standardcommodity.query.adjust.AdjustOperationProductQuery;
import com.cnpc.shop.standardcommodity.service.AdjustNeedsRequestUpdateService;
import com.cnpc.shop.standardcommodity.service.AdjustOperationAuditExportService;
import com.cnpc.shop.standardcommodity.service.CnpcMdmProductService;
import com.cnpc.shop.standardcommodity.vo.ImportAdjustNeedsRequestResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@RestController
@AllArgsConstructor
@RequestMapping("/adjustOperationAuditExport" )
@Api(value = "adjustOperationAuditExport", tags = "导入导出业务审核扩展信息表管理")
public class AdjustOperationAuditExportController {


    private final AdjustOperationAuditExportService adjustOperationAuditExportService;

    private final CnpcMdmProductService cnpcMdmProductService;

    private final AdjustNeedsRequestUpdateService adjustNeedsRequestUpdateService;


    @ApiOperation(value = "导出", notes = "导出")
    @PostMapping("/export")
    public void export(@RequestBody AdjustOperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        adjustOperationAuditExportService.export(query, req, resp);
    }

    @ApiOperation(value = "批量更新调价-采购申请表", notes = "批量更新调价-采购申请表")
    @PostMapping("/batchAdjustNeedsRequest")
    public R<Boolean> batchAdjustNeedsRequest(@RequestBody AdjustNeedsRequestUpdateDTO adjustNeedsRequestUpdateDTO){
        return R.ok(adjustNeedsRequestUpdateService.batchAdjustNeedsRequest(adjustNeedsRequestUpdateDTO));
    }

    /**
     * 导入商品
     * @param file  货位信息
     * @return
     */
    @PostMapping("/exportAdjustNeedsRequest")
    @ApiOperation(value = "更新上下架状态导入商品", notes = "更新上下架状态导入商品")
    @SneakyThrows
    public R<ImportAdjustNeedsRequestResultVO> exportGoodsAllocation(@RequestParam("file") MultipartFile file){
//        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //设置必需校验
            importParams.setNeedVerify(true);
            // 设置表头行数为2行（前两行作为表头或需要跳过的行），数据从第三行开始读取
            importParams.setHeadRows(2);
            //从excel表格中提取数据
            ExcelImportResult<AdjustNeedsRequestExportDTO> result = ExcelImportUtil.importExcelMore(file.getInputStream(), AdjustNeedsRequestExportDTO.class, importParams);
            //导入
            return R.ok(adjustNeedsRequestUpdateService.excelImport(result));
//        } catch (Exception e) {
//            e.printStackTrace();
//            return null;
//        }
    }
}
