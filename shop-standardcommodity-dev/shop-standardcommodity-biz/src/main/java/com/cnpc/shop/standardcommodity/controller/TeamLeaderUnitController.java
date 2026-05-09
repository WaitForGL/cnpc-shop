package com.cnpc.shop.standardcommodity.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.util.ObjectUtil;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.dto.InitialReviewRejectedDTO;
import com.cnpc.shop.standardcommodity.dto.teamleader.ImportTeamLeaderAuditError;
import com.cnpc.shop.standardcommodity.dto.teamleader.ImportTeamLeaderAuditResult;
import com.cnpc.shop.standardcommodity.dto.teamleader.TeamLeaderUnitAuditDTO;
import com.cnpc.shop.standardcommodity.service.PricingFormulaTemplateService;
import com.cnpc.shop.standardcommodity.service.TeamLeaderUnitService;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestExportVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * @title: TeamLeaderUnitController
 * @Author: wangyangyang
 * @Data: 2025/2/20 9:17
 * @Version 1.0
 */
@RestController
@AllArgsConstructor
@RequestMapping("/TeamLeaderUnit")
@Api(value = "TeamLeaderUnit", tags = "组长单位")
public class TeamLeaderUnitController {

    private final TeamLeaderUnitService teamLeaderUnitService;

    private final PricingFormulaTemplateService pricingFormulaTemplateService;

    /**
     * 组长单位初审通过
     *
     * @param teamLeaderUnitAuditDTO 初审通过参数
     * @return Boolean
     */
    @PostMapping("/initialReviewPassed")
    @ApiOperation(value = "组长单位初审通过", notes = "组长单位初审通过")
    public R<Boolean> initialReviewPassed(@RequestBody @Validated TeamLeaderUnitAuditDTO teamLeaderUnitAuditDTO) {
        return R.ok(teamLeaderUnitService.initialReviewPassed(teamLeaderUnitAuditDTO));
    }

    /**
     * 组长单位初审驳回（品类组初审）
     *
     * @param initialReviewRejectedDTO 驳回参数
     * @return Boolean
     */
    @PostMapping("/initialReviewRejected")
    @ApiOperation(value = "组长单位初审驳回（品类组初审）", notes = "组长单位初审驳回（品类组初审）")
    public R<Boolean> initialReviewRejected(@RequestBody @Validated InitialReviewRejectedDTO initialReviewRejectedDTO) {
        return R.ok(teamLeaderUnitService.initialReviewRejected(initialReviewRejectedDTO));
    }


    /**
     * 组长单位初审导入审核
     *
     * @param file 组长单位初审导入审核参数
     * @return Boolean
     */
    @PostMapping("/importTeamLeaderAudit")
    @ApiOperation(value = "组长单位初审导入审核", notes = "组长单位初审导入审核")
    @PreventDuplicateSubmit(prefix = "TeamLeaderUnit/importTeamLeaderAudit",timeout = 10)
    public R<ImportTeamLeaderAuditResult> importTeamLeaderAudit(@RequestParam("file") MultipartFile file) throws Exception {
        return R.ok(teamLeaderUnitService.importTeamLeaderAudit(file));
    }

    /**
     * 组长单位初审错误信息导出
     *
     * @param errors 组长单位初审导入审核参数
     * @return Boolean
     */
    @PostMapping("/importTeamLeaderAuditError")
    @ApiOperation(value = "组长单位初审错误信息导出", notes = "组长单位初审错误信息导出")
    public void importTeamLeaderAuditError(@RequestBody List<ImportTeamLeaderAuditError>errors,HttpServletRequest req, HttpServletResponse resp) throws Exception {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "错误信息表" + ".xlsx");
        //初始化
        if (ObjectUtil.isNull(errors)) {
            errors = new ArrayList<>();
        }
        //导出到excel
        ExportParams exportParams = new ExportParams();
        exportParams.setSheetName("数据");
        Workbook workbook = ExcelExportUtil.exportExcel(exportParams, ImportTeamLeaderAuditError.class, errors);
        //写入信息
        workbook.write(outputStream);
    }

    /**
     * 导出报审批次商品数据
     *
     * @param initialReviewRejectedDTO 导出报审批次商品数据
     */
    @ApiOperation(value = "导出报审批次商品数据", notes = "导出报审批次商品数据")
    @PostMapping("/exportApplyBatchGoods")
    public void exportMsg(@RequestBody InitialReviewRejectedDTO initialReviewRejectedDTO, HttpServletRequest request, HttpServletResponse response) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(request, response, "商品数据" + ".xlsx");
        //获取导出列表
        List<NeedsRequestExportVO> voList = teamLeaderUnitService.exportApplyBatchGoods(initialReviewRejectedDTO);
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("商品数据", "数据"),
                NeedsRequestExportVO.class, voList);
        //写入信息
        workbook.write(outputStream);
    }
}
