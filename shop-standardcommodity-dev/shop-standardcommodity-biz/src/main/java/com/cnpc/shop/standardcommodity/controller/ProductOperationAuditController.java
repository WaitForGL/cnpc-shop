package com.cnpc.shop.standardcommodity.controller;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.dto.NeedsArmedUnitRequestBatchInExportDTO;
import com.cnpc.shop.standardcommodity.dto.NeedsRequestBatchInExportDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustExcelDTO;
import com.cnpc.shop.standardcommodity.dto.productoperationaudit.*;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.query.OperationBatchDetailQuery;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.service.OperationAuditService;
import com.cnpc.shop.standardcommodity.vo.*;
import com.cnpc.shop.standardcommodity.vo.adjust.ImportAdjustResultVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description 运营机构业务审核
 * @date Created in 2024/12/28 11:25
 * @modified by ***
 */
@RestController
@AllArgsConstructor
@RequestMapping("/productOperationAudit")
@Api(value = "productOperationAudit", tags = "运营机构业务审核")
public class ProductOperationAuditController {

    private final OperationAuditService operationAuditService;

    /**
     * 电商运营专员未审核分页查询
     *
     * @param page
     * @param query
     * @return
     */
    @GetMapping("/page/unaudited")
    @ApiOperation(value = "电商运营专员未审核分页查询", notes = "电商运营专员未审核分页查询")
    public R<Page<OperationProductGroupVO>> getOperationProductGroupPage(Page<OperationProductGroupVO> page, OperationProductQuery query) {
        return R.ok(operationAuditService.getOperationProductGroupPage(page, query));
    }

    /**
     * 电商运营专员审核分页查询
     *
     * @param page
     * @param query
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "电商运营专员审核分页查询", notes = "电商运营专员审核分页查询")
    public R<IPage<NeedsRequestListVO>> getOperationRequestPage(Page<NeedsRequestListVO> page, OperationProductQuery query) {
        return R.ok(operationAuditService.getNeedsRequestPage(page, query));
    }

    @GetMapping("/queryAllRequestId")
    @ApiOperation(value = "查询所有业务id", notes = "查询所有业务id")
    public R<List<Long>> queryAllRequestId(OperationProductQuery query) {
        return R.ok(operationAuditService.queryAllRequestId(query));
    }

    /**
     * 评审批次内-存疑与未标记存疑商品分页查询
     *
     * @param page 页面参数
     * @param query 自定义参数
     * @return page
     */
    @GetMapping("/getDoubtfulNeedsRequestPage")
    @ApiOperation(value = "评审批次内-存疑与未标记存疑商品分页查询", notes = "评审批次内-存疑与未标记存疑商品分页查询")
    public R<IPage<NeedsRequestListVO>> getDoubtfulNeedsRequestPage(Page<NeedsRequestListVO> page, OperationProductQuery query) {
        return R.ok(operationAuditService.getDoubtfulNeedsRequestPage(page,query));
    }

//    @ApiOperation(value = "委托审核", notes = "委托审核")
//    @PostMapping("/mandateAudit")
//    public R<List<ProductInMdmInfoVO>> mandateAudit(@RequestBody @Validated MandateAuditDTO mandateAuditDTO) {
//        return operationAuditService.mandateAudit(mandateAuditDTO);
//    }

    @ApiOperation(value = "运营专员-批量审核-通过", notes = "运营专员-批量审核-通过")
    @PostMapping("/toApprove")
    public R<List<ProductInMdmInfoVO>> toApprove(@RequestBody @Validated OperationApproveDTO operationApproveDTO) {
        return operationAuditService.approveRequest(operationApproveDTO);
    }

//    @ApiOperation(value = "运营专员-页面审核-通过", notes = "运营专员-页面审核-通过")
//    @PostMapping("/toPageApprove")
//    public R<List<ProductInMdmInfoVO>> toPageApprove(@RequestBody @Validated PageApproveDTO dto) {
//        return operationAuditService.toPageApprove(dto);
//    }

    @ApiOperation(value = "运营专员-合并通过", notes = "运营专员-合并通过")
    @SysLog("运营专员-合并通过")
    @PostMapping("/toMergeApprove")
    public R<List<ProductInMdmInfoVO>> toMergeApprove(@RequestBody @Validated MergeAuditDTO dto) {
        return operationAuditService.toMergeApprove(dto);
    }

//    @ApiOperation(value = "运营专员-被驳回通过", notes = "运营专员-被驳回通过")
//    @SysLog("运营专员-被驳回通过")
//    @PostMapping("/toReturnApprove")
//    public R<List<ProductInMdmInfoVO>> toReturnApprove(@RequestBody @Validated OperationApproveDTO dto) {
//        return operationAuditService.toReturnApprove(dto);
//    }

//    @ApiOperation(value = "运营专员-页面审核-被驳回通过", notes = "运营专员-页面审核-被驳回通过")
//    @SysLog("运营专员-被驳回通过")
//    @PostMapping("/toPageReturnApprove")
//    public R<List<ProductInMdmInfoVO>> toPageReturnApprove(@RequestBody @Validated PageApproveDTO dto) {
//        return operationAuditService.toPageReturnApprove(dto);
//    }

    @ApiOperation(value = "运营专员-批量审核-拒绝", notes = "运营专员-批量审核-拒绝")
    @PostMapping("/toReject")
    public R<Boolean> toReject(@RequestBody @Validated OperationApproveDTO operationApproveDTO) {
        return R.ok(operationAuditService.rejectRequest(operationApproveDTO));
    }

    @ApiOperation(value = "运营专员-批量审核-驳回", notes = "运营专员-批量审核-驳回")
    @PostMapping("/sendBack")
    public R<Boolean> sendBack(@RequestBody @Validated OperationSendBackDTO operationApproveDTO) {
        return R.ok(operationAuditService.sendBackRequest(operationApproveDTO));
    }

    @ApiOperation(value = "运营-复审-通过", notes = "运营-复审-通过")
    @PostMapping("/reviewPassRequest")
    public R<Boolean> reviewPassRequest(@RequestBody @Validated OperationReviewDTO dto) {
        return R.ok(operationAuditService.reviewPassRequest(dto));
    }

    @ApiOperation(value = "运营-复审-驳回", notes = "运营-复审-驳回")
    @PostMapping("/reviewBackRequest")
    public R<Boolean> reviewBackRequest(@RequestBody @Validated OperationReviewDTO dto) {
        return R.ok(operationAuditService.reviewBackRequest(dto));
    }

    @ApiOperation(value = "运营-复审-驳回到品类组", notes = "运营-复审-驳回到品类组")
    @PostMapping("/reviewBackToPre")
    public R<Boolean> reviewBackToPre(@RequestBody @Validated OperationReviewDTO dto) {
        return R.ok(operationAuditService.reviewBackRequestPre(dto));
    }

//    @ApiOperation(value = "赋予报审批次号", notes = "赋予报审批次号")
//    @PostMapping("/assignAndExport")
//    public R<Boolean> assignAndExport(@RequestBody @Validated OperationProductQuery query) {
//        operationAuditService.assignAndExport(query);
//        return R.ok(Boolean.TRUE);
//    }
//
//    @ApiOperation(value = "赋予后导出", notes = "赋予后导出")
//    @PostMapping("/assignAndExportAfter")
//    public void assignAndExportAfter(@RequestBody @Validated OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
//        operationAuditService.assignAndExportAfter(query, req, resp);
//    }

    @ApiOperation(value = "导出", notes = "导出")
    @PostMapping("/export")
    public void export(@RequestBody @Validated OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        operationAuditService.export(query, req, resp);
    }

    @ApiOperation(value = "无A码商品导出", notes = "无A码商品导出")
    @PostMapping("/noAlphaCodeExport")
    public void noAlphaCodeExport(@RequestBody OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        operationAuditService.noAlphaCodeExport(query, req, resp);
    }

    @ApiOperation(value = "管理小组批次内商品-导出", notes = "管理小组批次内商品-导出")
    @PostMapping("/exportDoubtful")
    public void exportDoubtful(@RequestBody OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        operationAuditService.exportDoubtful(query, req, resp);
    }

    @ApiOperation(value = "工程和物装管理部批次内商品-导出", notes = "工程和物装管理部批次内商品-导出")
    @PostMapping("/exportArmedForcesDoubtful")
    public void exportArmedForcesDoubtful(@RequestBody OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        operationAuditService.exportArmedForcesDoubtful(query, req, resp);
    }


    /**
     * 管理小组-更新审核状态
     *
     * @param file 文件
     * @return
     */
    @PostMapping("/needsArmedForcesImportExcel")
    @ApiOperation(value = "物装部导入-更新审核状态", notes = "物装部导入-更新审核状态")
    public R<ImportArmedUnitNeedsRequestResultVO> needsArmedForcesImportExcel(@RequestParam("file") MultipartFile file) {
        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //设置必需校验
            importParams.setNeedVerify(true);
            // 设置表头行数为2行（前两行作为表头或需要跳过的行），数据从第三行开始读取
            importParams.setHeadRows(2);
            //从excel表格中提取数据
            ExcelImportResult<NeedsArmedUnitRequestBatchInExportDTO> result = ExcelImportUtil.importExcelMore(file.getInputStream(), NeedsArmedUnitRequestBatchInExportDTO.class, importParams);
            //导入
            return R.ok(operationAuditService.needsArmedForcesImportExcel(result));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 管理小组-更新审核状态
     *
     * @param file 文件
     * @return
     */
    @PostMapping("/needsRequestBatchImportExcel")
    @ApiOperation(value = "管理小组-更新审核状态", notes = "管理小组-更新审核状态")
    public R<ImportNeedsRequestResultVO> needsRequestBatchImportExcel(@RequestParam("file") MultipartFile file) {
        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //设置必需校验
            importParams.setNeedVerify(true);
            // 设置表头行数为2行（前两行作为表头或需要跳过的行），数据从第三行开始读取
            importParams.setHeadRows(2);
            //从excel表格中提取数据
            ExcelImportResult<NeedsRequestBatchInExportDTO> result = ExcelImportUtil.importExcelMore(file.getInputStream(), NeedsRequestBatchInExportDTO.class, importParams);
            //导入
            return R.ok(operationAuditService.excelImport(result));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @ApiOperation(value = "获取登陆人角色code", notes = "获取登陆人角色code")
    @GetMapping("/getCurrentRoleCodes")
    public R<List<String>> getCurrentRoleCodes(){
        return R.ok(operationAuditService.getCurrentRoleCodes());
    }


    /**
     * 查询公示商品信息
     * @param page 分页信息
     * @param query 查询条件
     * @return
     */
    @ApiOperation(value = "查询公示商品信息", notes = "查询公示商品信息")
    @GetMapping("/getAnnouncementProduct")
    public R<IPage<OperationBatchDetailVO>> getAnnouncementProduct(Page<NeedsRequest> page, OperationBatchDetailQuery query){
        return R.ok(operationAuditService.getAnnouncementProduct(page, query));
    }

    /**
     * 公示商品信息导出
     * @param query 查询条件
     * @param req
     * @param resp
     */
    @ApiOperation(value = "公示商品信息导出", notes = "公示商品信息导出")
    @PostMapping("/announcementProductExport")
    public void announcementProductExport(@RequestBody OperationBatchDetailQuery query, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        operationAuditService.announcementProductExport(query, req, resp);
    }

    /**
     * 按照MDG分类情况导出特性值-待确认商品
     *
     * @param query 导出查询条件
     * @param req Request
     * @param resp Response
     */
    @ApiOperation(value = "按照MDG分类情况导出特性值-待确认商品", notes = "按照MDG分类情况导出特性值-待确认商品")
    @PostMapping("/exportMdgNotConfirmed")
    public void exportMdgNotConfirmed(@RequestBody @Validated OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        operationAuditService.exportMdgNotConfirmed(query, req, resp);
    }

    /**
     * 按照MDG分类情况导出特性值-已公示商品
     * @param query 查询条件
     * @param req Request
     * @param resp Response
     */
    @ApiOperation(value = "按照MDG分类情况导出特性值-已公示商品", notes = "按照MDG分类情况导出特性值-已公示商品")
    @PostMapping("/exportMdgAnnouncement")
    public void exportMdgAnnouncement(@RequestBody @Validated OperationBatchDetailQuery query, HttpServletRequest req, HttpServletResponse resp){
        operationAuditService.exportMdgAnnouncement(query, req, resp);
    }

    /**
     * 特性值导出前校验-待确认商品
     *
     * @param query 导出查询条件
     * @return 是否能导出
     */
    @ApiOperation(value = "特性值导出前校验-待确认商品", notes = "特性值导出前校验-待确认商品")
    @PostMapping("/preExportMdgNotConfirmed")
    public R<Boolean> preExportMdgNotConfirmed(@RequestBody @Validated OperationProductQuery query) {
        return R.ok(operationAuditService.preExportMdgNotConfirmed(query));
    }

    /**
     * 特性值导出前校验-已公示商品
     * @param query 导出查询条件
     * @return 是否能导出
     */
    @ApiOperation(value = "特性值导出前校验-已公示商品", notes = "特性值导出前校验-已公示商品")
    @PostMapping("/preExportMdgAnnouncement")
    public R<Boolean> preExportMdgAnnouncement(@RequestBody @Validated OperationBatchDetailQuery query){
        return R.ok(operationAuditService.preExportMdgAnnouncement(query));
    }
}
