package com.cnpc.shop.standardcommodity.controller;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.InitialReviewRejectedDTO;
import com.cnpc.shop.standardcommodity.dto.ReportDataDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.*;
import com.cnpc.shop.standardcommodity.dto.teamleader.TeamLeaderUnitAuditDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustBatch;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequest;
import com.cnpc.shop.standardcommodity.entity.OperationPublishBatch;
import com.cnpc.shop.standardcommodity.query.adjust.AdjustOperationProductQuery;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.vo.ImportReportDataVO;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustNeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustNeedsRequestVO;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustTeamUnitAuditVO;
import com.cnpc.shop.standardcommodity.vo.adjust.ImportAdjustResultVO;
import com.cnpc.shop.standardcommodity.vo.needsrequestlog.RequestEditInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;


/**
 * 采购申请表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/adjustneedsrequest")
@Api(value = "adjustneedsrequest", tags = "采购申请表管理-调价")
public class AdjustNeedsRequestController {

    private final AdjustNeedsRequestService adjustNeedsRequestService;
    private final AdjustBatchService adjustBatchService;
    private final AdjustNeedsRequestExcelService adjustNeedsRequestExcelService;
    private final OperationPublishBatchService operationPublishBatchService;

    @GetMapping("/getAdjustBatchList")
    @ApiOperation(value = "调价-批次列表", notes = "调价-批次列表")
    public R<List<AdjustBatch>> getAdjustBatchList(@RequestParam(required = false) String adjustBatchName) {
        return R.ok(adjustBatchService.list(Wrappers.<AdjustBatch>lambdaQuery()
                .select(AdjustBatch::getBatchCode, AdjustBatch::getBatchName)
                .like(CharSequenceUtil.isNotBlank(adjustBatchName), AdjustBatch::getBatchName, adjustBatchName)
                .orderByDesc(AdjustBatch::getId)
        ));
    }

    @GetMapping("/getPublishBatchList")
    @ApiOperation(value = "调价-发布批次列表", notes = "调价-发布批次列表")
    public R<List<OperationPublishBatch>> getPublishBatchList(@RequestParam(required = false) String publishBatchName) {
        return R.ok(operationPublishBatchService.list(Wrappers.<OperationPublishBatch>lambdaQuery()
                .select(OperationPublishBatch::getBatchCode, OperationPublishBatch::getBatchName)
                .like(CharSequenceUtil.isNotBlank(publishBatchName), OperationPublishBatch::getBatchName, publishBatchName)
                .orderByDesc(OperationPublishBatch::getId)
        ));
    }

    /**
     * 调价-【电商采购专员】查询采购信息详情
     *
     * @param id 主键
     * @return 详情
     */
    @GetMapping("/getById")
    @ApiOperation(value = "调价-通过id查询详情", notes = "调价-通过id查询详情")
    public R<AdjustNeedsRequestVO> getAdjustNeedsRequestById(@RequestParam("id") Long id) {
        return R.ok(adjustNeedsRequestService.getAdjustNeedsRequestById(id));
    }

    @GetMapping("/getNeedsRequestPage")
    @ApiOperation(value = "调价-商品需求汇总页面分页查询", notes = "调价-商品需求汇总页面分页查询")
    public R<IPage<AdjustNeedsRequestListVO>> getNeedsRequestPage(Page<AdjustNeedsRequest> page, AdjustOperationProductQuery query) {
        return R.ok(adjustNeedsRequestService.getNeedsRequestPage(page, query));
    }

    @PostMapping("/update")
    @ApiOperation(value = "调价-更新", notes = "调价-更新")
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/update", deleteFlag = false, currentUserCheck = false, suffix = "#dto.id")
    public R<Boolean> updateNeedsRequestById(@RequestBody @Param("dto") AdjustNeedsRequestAddDTO dto) {
        return R.ok(adjustNeedsRequestService.updateNeedsRequestById(dto));
    }

    @PostMapping("/onShelfBatch")
    @ApiOperation(value = "批量上架", notes = "批量上架")
    @Transactional(rollbackFor = Exception.class)
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/onShelfBatch", deleteFlag = false)
    public R<Boolean> onShelfBatch(@RequestBody AdjustBatchShelfDTO shelfDto) {
        if (CollUtil.isEmpty(shelfDto.getIdList())) {
            throw new ValidateCodeException("请选择下架商品");
        }
        adjustNeedsRequestService.update(Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                .set(AdjustNeedsRequest::getOperationShelfState, StandardCommodityConstant.PUT_ON_SHELF)
                .set(AdjustNeedsRequest::getRemoveRemark, shelfDto.getRemoveRemark())
                .in(AdjustNeedsRequest::getId, shelfDto.getIdList())
        );
        return R.ok(true);
    }

    @PostMapping("/removeShelfBatch")
    @ApiOperation(value = "批量下架", notes = "批量下架")
    @Transactional(rollbackFor = Exception.class)
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/removeShelfBatch", deleteFlag = false)
    public R<Boolean> removeShelfBatch(@RequestBody AdjustBatchShelfDTO shelfDto) {
        if (CollUtil.isEmpty(shelfDto.getIdList())) {
            throw new ValidateCodeException("请选择上架商品");
        }
        adjustNeedsRequestService.update(Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                .set(AdjustNeedsRequest::getOperationShelfState, StandardCommodityConstant.REMOVE_FROM_SHELF)
                .set(AdjustNeedsRequest::getRemoveRemark, shelfDto.getRemoveRemark())
                .set(AdjustNeedsRequest::getDelistingRemark, shelfDto.getDelistingRemark())
                .in(AdjustNeedsRequest::getId, shelfDto.getIdList())
        );
        return R.ok(true);
    }

    @ApiOperation(value = "调价-运营专员-批量审核通过", notes = "调价-运营专员-批量审核通过")
    @PostMapping("/toApprove")
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/toApprove", deleteFlag = false)
    public R<Boolean> toApprove(@RequestBody @Validated AdjustOperationApproveDTO operationApproveDTO) {
        return R.ok(adjustNeedsRequestService.approveRequest(operationApproveDTO));
    }

    @ApiOperation(value = "运营-复审-通过", notes = "运营-复审-通过")
    @PostMapping("/reviewPassRequest")
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/reviewPassRequest", deleteFlag = false)
    public R<Boolean> reviewPassRequest(@RequestBody @Validated AdjustOperationReviewDTO dto) {
        return R.ok(adjustNeedsRequestService.reviewPassRequest(dto));
    }

    @ApiOperation(value = "运营-复审-驳回", notes = "运营-复审-驳回")
    @PostMapping("/reviewBackRequest")
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/reviewBackRequest", deleteFlag = false)
    public R<Boolean> reviewBackRequest(@RequestBody @Validated AdjustOperationReviewDTO dto) {
        return R.ok(adjustNeedsRequestService.reviewBackRequest(dto));
    }

    /**
     * 组长单位初审通过
     *
     * @param teamLeaderUnitAuditDTO 初审通过参数
     * @return Boolean
     */
    @PostMapping("/initialReviewPassed")
    @ApiOperation(value = "组长单位初审通过", notes = "组长单位初审通过")
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/initialReviewPassed", deleteFlag = false)
    public R<Boolean> initialReviewPassed(@RequestBody @Validated TeamLeaderUnitAuditDTO teamLeaderUnitAuditDTO) {
        return R.ok(adjustNeedsRequestService.initialReviewPassed(teamLeaderUnitAuditDTO));
    }

    /**
     * 组长单位初审驳回
     *
     * @param initialReviewRejectedDTO 初审驳回参数
     * @return Boolean
     */
    @PostMapping("/initialReviewRejected")
    @ApiOperation(value = "组长单位初审驳回", notes = "组长单位初审驳回")
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/initialReviewRejected", deleteFlag = false)
    public R<Boolean> initialReviewRejected(@RequestBody @Validated InitialReviewRejectedDTO initialReviewRejectedDTO) {
        return R.ok(adjustNeedsRequestService.initialReviewRejected(initialReviewRejectedDTO));
    }

    @PostMapping("/makeUpRequest")
    @ApiOperation(value = "补充a码 26码", notes = "补充a码 26码")
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/makeUpRequest", deleteFlag = false)
    public R<Boolean> makeUpRequest(@RequestBody AdjustRequestMakeUpCodeDTO makeUpCodeDto) {
        return R.ok(adjustNeedsRequestService.makeUpRequest(makeUpCodeDto));
    }

    @PostMapping("/makeUpRequestSubmission")
    @ApiOperation(value = "需求提报-补充a码 cnpc商品编码 26码", notes = "需求提报-补充a码 cnpc商品编码 26码")
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/makeUpRequestSubmission", deleteFlag = false)
    public R<Boolean> makeUpRequestSubmission(@RequestBody AdjustRequestMakeUpCodeDTO makeUpCodeDto) {
        return R.ok(adjustNeedsRequestService.makeUpRequestSubmission(makeUpCodeDto));
    }

    /**
     * 需求提报补充a码26码 -批量提交
     * @param needsRequestIds 需求提报id列表
     * @return b
     */
    @PostMapping("/makeUpRequestSubmissionBatch")
    @ApiOperation(value = "需求提报补充a码 cnpc商品编码 26码 -批量提交", notes = "需求提报补充a码 cnpc商品编码 26码 -批量提交")
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/makeUpRequestSubmissionBatch", deleteFlag = false)
    public R<Boolean> makeUpRequestSubmissionBatch(@RequestBody List<Long> needsRequestIds){
        return R.ok(adjustNeedsRequestService.makeUpRequestSubmissionBatch(needsRequestIds));
    }

    /**
     * 调价商品补充a码26码 -批量提交
     * @param needsRequestIds 需求提报id列表
     * @return b
     */
    @PostMapping("/makeUpRequestBatch")
    @ApiOperation(value = "调价商品补充a码26码 -批量提交", notes = "调价商品补充a码26码 -批量提交")
    @PreventDuplicateSubmit(prefix = "/standardcommodity/adjustneedsrequest/makeUpRequestBatch", deleteFlag = false)
    public R<Boolean> makeUpRequestBatch(@RequestBody List<Long> needsRequestIds){
        return R.ok(adjustNeedsRequestService.makeUpRequestBatch(needsRequestIds));
    }

    /**
     * 导入商品
     *
     * @param file 文件
     * @return
     */
    @PostMapping("/importAdjustExcel")
    @ApiOperation(value = "补充A码26码-调价-导入商品", notes = "补充A码26码-调价-导入商品")
    public R<ImportAdjustResultVO> importAdjustExcel(@RequestParam("file") MultipartFile file) {
        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //设置必需校验
            importParams.setNeedVerify(true);
            // 设置表头行数为2行（前两行作为表头或需要跳过的行），数据从第三行开始读取
            importParams.setHeadRows(2);
            //从excel表格中提取数据
            ExcelImportResult<AdjustExcelDTO> result = ExcelImportUtil.importExcelMore(file.getInputStream(), AdjustExcelDTO.class, importParams);
            //导入
            return R.ok(adjustNeedsRequestExcelService.excelImport(result));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @ApiOperation(value = "补充A码26码-调价-导出", notes = "补充A码26码-调价-导出")
    @PostMapping("/export")
    public void export(@RequestBody AdjustOperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        adjustNeedsRequestExcelService.export(query, req, resp);
    }

    /**
     * 导入商品
     *
     * @param file 文件
     * @return
     */
    @PostMapping("/importReqExcel")
    @ApiOperation(value = "补充A码 cnpc商品编码 26码-需求提报-导入商品", notes = "补充A码 cnpc商品编码 26码-需求提报-导入商品")
    public R<ImportReportDataVO> importReqExcel(@RequestParam("file") MultipartFile file) {
        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //设置必需校验
            importParams.setNeedVerify(true);
            // 设置表头行数为2行（前两行作为表头或需要跳过的行），数据从第三行开始读取
            importParams.setHeadRows(2);
            //从excel表格中提取数据
            ExcelImportResult<ReportDataDTO> result = ExcelImportUtil.importExcelMore(file.getInputStream(), ReportDataDTO.class, importParams);
            //导入
            return R.ok(adjustNeedsRequestExcelService.import26CodeForReqReport(result));
        } catch (Exception e) {
            e.printStackTrace();
            throw new ValidateCodeException(e.getMessage());
        }
    }

    @ApiOperation(value = "补充A码 cnpc商品编码 26码-需求提报-导出", notes = "补充A码 cnpc商品编码 26码-需求提报-导出")
    @PostMapping("/reqExport")
    public void reqExport(@RequestBody AdjustOperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        adjustNeedsRequestExcelService.export26CodeForReqReport(query, req, resp);
    }

    /**
     * 电商采购申请查看变更信息
     *
     * @param id
     * @return R
     */
    @ApiOperation(value = "电商采购申请查看变更信息", notes = "电商采购申请查看变更信息")
    @SysLog("电商采购申请查看变更信息")
    @GetMapping("/queryBusinessChangeInfoById")
    public R<List<RequestEditInfoVO>> queryBusinessChangeInfoById(@RequestParam("needRequestId") Long id) {
        List<RequestEditInfoVO> editListVOS = adjustNeedsRequestService.queryBusinessChangeInfoById(id);
        return R.ok(editListVOS);
    }

    /**
     * 获取调价组长单位审核统计信息
     * @param query 自定义查询参数
     * @return auditVo
     */
    @ApiOperation(value = "获取调价组长单位审核统计信息", notes = "获取调价组长单位审核统计信息")
    @SysLog("获取调价组长单位审核统计信息")
    @GetMapping("/getAdjustTeamUnitAuditStatistic")
    public R<AdjustTeamUnitAuditVO> getAdjustTeamUnitAuditStatistic(AdjustOperationProductQuery query){
        return R.ok(adjustNeedsRequestService.getAdjustTeamUnitAuditStatistic(query));
    }
}
