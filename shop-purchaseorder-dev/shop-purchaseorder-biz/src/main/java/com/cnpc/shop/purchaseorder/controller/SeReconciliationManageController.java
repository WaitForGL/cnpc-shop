package com.cnpc.shop.purchaseorder.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysRole;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.constant.OrderConstant;
import com.cnpc.shop.purchaseorder.dto.*;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationBatch;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationOrder;
import com.cnpc.shop.purchaseorder.entity.SeYmzAftermarket;
import com.cnpc.shop.purchaseorder.query.ReconciliationOrderQuery;
import com.cnpc.shop.purchaseorder.query.reconciliationbatch.ReconciliationBatchListQuery;
import com.cnpc.shop.purchaseorder.service.SeReconciliationBatchService;
import com.cnpc.shop.purchaseorder.service.SeReconciliationOrderService;
import com.cnpc.shop.purchaseorder.vo.ReconciliationBatchVO;
import com.cnpc.shop.purchaseorder.vo.reconciliationbatch.BatchCancelDetailVO;
import com.cnpc.shop.purchaseorder.vo.statistic.ReconciliationBatchStatisticsVO;
import com.cnpc.shop.purchaseorder.vo.ymzAftermarket.OrderMatchYmzAfterExportVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * 对账批次表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@RestController
@AllArgsConstructor
@RequestMapping("/reconciliationManage")
@Api(value = "reconciliationBatch", tags = "对账批次管理")
public class SeReconciliationManageController {

    /**
     * 对账批次
     */
    private final SeReconciliationBatchService seReconciliationBatchService;

    /**
     * 对账订单
     */
    private final SeReconciliationOrderService seReconciliationOrderService;
    private final RemoteRoleService remoteRoleService;

    @ApiOperation(value = "对账批次分页查询", notes = "对账批次分页查询")
    @GetMapping("/batchPage")
    public R<IPage<SeReconciliationBatch>> batchPage(Page<SeReconciliationBatch> page, ReconciliationBatchListQuery query) {
        return R.ok(seReconciliationBatchService.batchPageAndRole(page, query, null));
    }

    @ApiOperation(value = "对账批次初审分页查询", notes = "对账批次初审分页查询")
    @GetMapping("/batchFirstPage")
    public R<IPage<SeReconciliationBatch>> batchFirstPage(Page<SeReconciliationBatch> page, ReconciliationBatchListQuery query) {
        String roleCode = "";
        //获取角色id列表
        List<Integer> roleIds = SecurityUtils.getRoles();
        //获取角色列表
        List<SysRole> roles = remoteRoleService.getRoleListByIds(roleIds, SecurityConstants.FROM_IN).getData();
        //角色编码集
        Set<String> roleCodes = roles.stream().map(SysRole::getRoleCode).collect(Collectors.toSet());
        if (roleCodes.contains(OrderConstant.ROLE_CODE_SE_BATCH_FIRST_AUDIT)) {
            roleCode = OrderConstant.ROLE_CODE_SE_BATCH_FIRST_AUDIT;
        }
        return R.ok(seReconciliationBatchService.batchPageAndRole(page, query, roleCode));
    }


    @ApiOperation(value = "对账批次复审分页查询", notes = "对账批次复审分页查询")
    @GetMapping("/batchSecondPage")
    public R<IPage<SeReconciliationBatch>> batchSecondPage(Page<SeReconciliationBatch> page, ReconciliationBatchListQuery query) {
        String roleCode = "";
        //获取角色id列表
        List<Integer> roleIds = SecurityUtils.getRoles();
        //获取角色列表
        List<SysRole> roles = remoteRoleService.getRoleListByIds(roleIds, SecurityConstants.FROM_IN).getData();
        //角色编码集
        Set<String> roleCodes = roles.stream().map(SysRole::getRoleCode).collect(Collectors.toSet());
        if (roleCodes.contains(OrderConstant.ROLE_CODE_SE_BATCH_RE_AUDIT)) {
            roleCode = OrderConstant.ROLE_CODE_SE_BATCH_RE_AUDIT;
        }
        return R.ok(seReconciliationBatchService.batchPageAndRole(page, query, roleCode));
    }

    @ApiOperation(value = "对账批次删除初审分页查询", notes = "对账批次删除初审分页查询")
    @GetMapping("/batchDeleteFirstPage")
    public R<IPage<SeReconciliationBatch>> batchDeleteFirstPage(Page<SeReconciliationBatch> page, ReconciliationBatchListQuery query) {
        String roleCode = "";
        //获取角色id列表
        List<Integer> roleIds = SecurityUtils.getRoles();
        //获取角色列表
        List<SysRole> roles = remoteRoleService.getRoleListByIds(roleIds, SecurityConstants.FROM_IN).getData();
        //角色编码集
        Set<String> roleCodes = roles.stream().map(SysRole::getRoleCode).collect(Collectors.toSet());
        if (roleCodes.contains(OrderConstant.ROLE_CODE_SE_BAT_DEL_FST_AUD)) {
            roleCode = OrderConstant.ROLE_CODE_SE_BAT_DEL_FST_AUD;
        }
        return R.ok(seReconciliationBatchService.batchPageAndRole(page, query, roleCode));
    }

    @ApiOperation(value = "对账批次删除审批", notes = "对账批次删除审批")
    @SysLog("对账批次批量删除审批")
    @PostMapping("/batchDeleteOrderStatus")
    public R<Boolean> batchDeleteOrderStatus(@RequestBody  SeReconciliationOrderBatchDTO seReconciliationOrderBatchDTO) {
        return R.ok(seReconciliationBatchService.batchDeleteOrderStatus(seReconciliationOrderBatchDTO));
    }


    @ApiOperation(value = "通过对账批次号查询对账批次", notes = "通过对账批次号查询对账批次")
    @GetMapping("/getInfoByBatchCode")
    public R<ReconciliationBatchVO> getInfoByBatchCode(@RequestParam("batchCode") String batchCode) {
        return R.ok(seReconciliationBatchService.getInfoByBatchCode(batchCode));
    }

    @ApiOperation(value = "对账的订单行项目分页查询", notes = "对账的订单行项目分页查询")
    @GetMapping("/orderPage")
    public R<IPage<SeReconciliationOrder>> orderPage(Page<SeReconciliationOrder> page, ReconciliationOrderQuery query) {
        return R.ok(seReconciliationOrderService.orderPage(page, query));
    }

    @ApiOperation(value = "对账的订单行项目复审分页查询", notes = "对账的订单行项目复审分页查询")
    @GetMapping("/orderSecondPage")
    public R<IPage<SeReconciliationOrder>> orderSecondPage(Page<SeReconciliationOrder> page, ReconciliationOrderQuery query) {
        return R.ok(seReconciliationOrderService.orderSecondPage(page, query));
    }

    @PreventDuplicateSubmit(prefix = "/purchaseorder/reconciliationManage/createReconciliationPackage")
    @ApiOperation(value = "创建对账批次包", notes = "创建对账批次包")
    @SysLog("创建对账批次包")
    @PostMapping("/createReconciliationPackage")
    public R<Boolean> createReconciliationPackage(@RequestBody @Validated ReconciliationPackageParamDTO packageParamDTO) {
        return R.ok(seReconciliationBatchService.createReconciliationPackage(packageParamDTO));
    }

    @PreventDuplicateSubmit(prefix = "/purchaseorder/reconciliationManage/updateBatchName")
    @ApiOperation(value = "修改对账批次名称", notes = "修改对账批次名称")
    @SysLog("修改对账批次名称")
    @PostMapping("/updateBatchName")
    public R<Boolean> updateBatchName(@RequestBody ReconciliationBatchParamDTO batchParamDTO) {
        if (ObjectUtils.isEmpty(batchParamDTO.getBatchId())) {
            return R.failed("请选择需要修改的对账批次！");
        }
        if (StringUtils.isBlank(batchParamDTO.getReconciliationBatchName()))
            return R.failed("批次名称不能为空！");
        return R.ok(seReconciliationBatchService.updateBatchName(batchParamDTO));
    }

    @ApiOperation(value = "对账批次列表查询", notes = "对账批次列表查询")
    @GetMapping("/queryList")
    public R<List<SeReconciliationBatch>> queryList(SeReconciliationBatch seReconciliationBatch) {
        return R.ok(seReconciliationBatchService.list(Wrappers.query(seReconciliationBatch)));
    }

    @PreventDuplicateSubmit(prefix = "/purchaseorder/reconciliationManage/batchSetOrderStatus")
    @ApiOperation(value = "运营批量设置订单状态", notes = "运营批量设置订单状态")
    @SysLog("运营批量设置订单状态")
    @PostMapping("/batchSetOrderStatus")
    public R<Boolean> batchSetOrderStatus(@RequestBody @Validated ReconciliationSetOrderStatusDTO orderStatusDTO) {
        return R.ok(seReconciliationBatchService.batchSetOrderStatus(orderStatusDTO));
    }

    @PreventDuplicateSubmit(prefix = "/purchaseorder/reconciliationManage/batchProcessingDisputeOrderAnnex")
    @ApiOperation(value = "争议订单批量上传证明材料", notes = "争议订单批量上传证明材料")
    @SysLog("争议订单批量上传证明材料")
    @PostMapping("/batchProcessingDisputeOrderAnnex")
    public R<Boolean> batchProcessingDisputeOrderAnnex(@RequestBody BatchProcessingDisputeOrderAnnexParam param) {
        return R.ok(seReconciliationBatchService.batchProcessingDisputeOrderAnnex(param));
    }

//    @PreventDuplicateSubmit(prefix = "/purchaseorder/reconciliationManage/batchEmptyDisputeOrderAnnex")
//    @ApiOperation(value = "争议订单批量移除证明材料", notes = "争议订单批量移除证明材料")
//    @SysLog("争议订单批量移除证明材料")
//    @PostMapping("/batchEmptyDisputeOrderAnnex")
//    public R<Boolean> batchEmptyDisputeOrderAnnex(@RequestBody List<Long> orderIds) {
//        return R.ok(seReconciliationBatchService.batchEmptyDisputeOrderAnnex(orderIds));
//    }

    @PreventDuplicateSubmit(prefix = "/purchaseorder/reconciliationManage/batchSubmitApproval")
    @ApiOperation(value = "运营批量提交审批", notes = "运营批量提交审批")
    @SysLog("运营批量提交审批")
    @PostMapping("/batchSubmitApproval")
    public R<Boolean> batchSubmitApproval(@RequestBody List<Long> orderIds) {
        if (CollectionUtils.isEmpty(orderIds)) {
            return R.failed("请选择商品！");
        }
        return R.ok(seReconciliationBatchService.batchSubmitApproval(orderIds));
    }

    @ApiOperation(value = "对账订单提交取消合计详情", notes = "对账订单提交取消合计详情")
    @SysLog("对账订单提交取消合计详情")
    @PostMapping("/getBatchCancelDetail")
    public R<BatchCancelDetailVO> getBatchCancelDetail(@RequestBody List<Long> orderIds){
        if (CollectionUtils.isEmpty(orderIds)) {
            return R.failed("请选择商品！");
        }
        return R.ok(seReconciliationBatchService.getBatchCancelDetail(orderIds));
    }

    @PreventDuplicateSubmit(prefix = "/purchaseorder/reconciliationManage/batchAuditOrder")
    @ApiOperation(value = "领导审核订单行项目", notes = "领导审核订单行项目")
    @SysLog("领导审核订单行项目")
    @PostMapping("/batchAuditOrder")
    public R<Boolean> batchAuditOrder(@RequestBody @Validated ReconciliationBatchAuditOrderDTO auditOrderDTO) {
        return R.ok(seReconciliationBatchService.batchAuditOrder(auditOrderDTO));
    }

    @PreventDuplicateSubmit(prefix = "/purchaseorder/reconciliationManage/firstBatchAuditOrder")
    @ApiOperation(value = "领导初审订单行项目", notes = "领导初审订单行项目")
    @SysLog("领导初审订单行项目")
    @PostMapping("/firstBatchAuditOrder")
    public R<Boolean> firstBatchAuditOrder(@RequestBody @Validated ReconciliationBatchAuditOrderDTO auditOrderDTO) {
        return R.ok(seReconciliationBatchService.firstBatchAuditOrder(auditOrderDTO));
    }

    @ApiOperation(value = "删除对账批次", notes = "删除对账批次")
    @SysLog("删除对账批次")
    @PostMapping("/removeBatch")
    public R<Boolean> removeBatch(@RequestBody SeReconciliationBatch reconciliationBatch) {
        if (ObjectUtils.isEmpty(reconciliationBatch.getId())) {
            return R.failed("请选择要删除的对账批次！");
        }
        return R.ok(seReconciliationBatchService.removeBatch(reconciliationBatch.getId()));
    }

    @ApiOperation(value = "对账批次统计", notes = "对账批次统计")
    @GetMapping("/batchStatistics")
    public R<List<ReconciliationBatchStatisticsVO>> batchStatistics(@RequestParam("batchCode") String batchCode) {
        return R.ok(seReconciliationBatchService.batchStatistics(batchCode));
    }

    @ApiOperation(value = "对账下商品导出", notes = "对账下商品导出")
    @PostMapping("/export")
    public void export(HttpServletRequest req, HttpServletResponse resp, @RequestBody ReconciliationOrderQuery query) throws Exception {
        seReconciliationOrderService.export(req, resp, query);
    }

    @ApiOperation(value = "对账下售后商品导出", notes = "对账下售后商品导出")
    @PostMapping("/exportAfterSaleOrder")
    public void exportAfterSaleOrder(HttpServletRequest req, HttpServletResponse response, @RequestBody ReconciliationOrderQuery query) throws IOException {
        seReconciliationOrderService.exportAfterSaleOrder(req, response, query);
    }

    @ApiOperation(value = "争议订单重新匹配售后", notes = "争议订单重新匹配售后")
    @SysLog("争议订单重新匹配售后")
    @PostMapping("/reMatchAfterSales")
    public R<Boolean> reMatchAfterSales(@RequestBody SeReconciliationBatch batch) {
        if (StringUtils.isBlank(batch.getReconciliationBatchCode())) {
            return R.failed("对账批次参数不能为空！");
        }
        return R.ok(seReconciliationOrderService.reMatchAfterSales(batch.getReconciliationBatchCode()));
    }

    @ApiOperation(value = "根据批次号查询争议订单商品数据以及匹配售后数据", notes = "根据批次号查询争议订单商品数据以及匹配售后数据")
    @GetMapping("/queryOrderPageOnMatchYmzAfter")
    public R<IPage<SeReconciliationOrder>> queryOrderPageOnMatchYmzAfter(Page<SeYmzAftermarket> page, @RequestParam("batchCode") String batchCode) {
        return R.ok(seReconciliationOrderService.queryOrderPageOnMatchYmzAfter(page, batchCode));
    }

    @ApiOperation(value = "争议订单商品数据以及匹配售后数据导出", notes = "争议订单商品数据以及匹配售后数据导出")
    @SysLog("争议订单商品数据以及匹配售后数据导出")
    @PostMapping("/orderPageOnMatchYmzAfterExport")
    public void orderPageOnMatchYmzAfterExport(@RequestParam("batchCode") String batchCode, HttpServletRequest req, HttpServletResponse resq) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resq, "匹配售后订单数据" + ".xlsx");
        //获取导出列表
        Page<SeYmzAftermarket> aftermarketPage = new Page<>(-1, -1);
        IPage<SeReconciliationOrder> orderIPage = seReconciliationOrderService.queryOrderPageOnMatchYmzAfter(aftermarketPage, batchCode);
        List<OrderMatchYmzAfterExportVO> dateList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(orderIPage.getRecords())) {
            int num = 1;
            for (SeReconciliationOrder record : orderIPage.getRecords()) {
                OrderMatchYmzAfterExportVO vo = new OrderMatchYmzAfterExportVO();
                BeanUtils.copyProperties(record, vo);
                vo.setRowNumber(num);
                num++;
                dateList.add(vo);
            }
        }
        //导出到excel
        try (Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("匹配售后数据", "数据"),
                OrderMatchYmzAfterExportVO.class, dateList)) {
            //写入信息
            workbook.write(outputStream);
        }
    }

//    @ApiOperation(value = "导入订单对账类型", notes = "导入订单对账类型")
//    @PostMapping("/importType")
//    public R<ReconciliationOrderImportResult> importType(@RequestPart MultipartFile file) throws Exception {
//        return R.ok(seReconciliationBatchService.importReason(file));
//    }
//
//    @ApiOperation(value = "导出", notes = "导出")
//    @PostMapping("/export")
//    public void export(HttpServletRequest req, HttpServletResponse resp, @RequestBody SeReconciliationOrder query) throws Exception {
//        seReconciliationBatchService.export(req, resp, query);
//    }
//
//    @ApiOperation(value = "错误信息导出", notes = "错误信息导出")
//    @PostMapping("/errorExport")
//    public void errorExport(HttpServletRequest req, HttpServletResponse resp, @RequestBody List<ReconciliationOrderImport> errorList) throws Exception {
//        seReconciliationBatchService.errorExport(req, resp, errorList);
//    }

//    @ApiOperation(value = "批量删除批次下的商品行项目", notes = "批量删除批次下的商品行项目")
//    @SysLog("批量删除批次下的商品行项目")
//    @PostMapping("/batchDeleteReconciliationOrder")
//    public R<Boolean> batchDeleteReconciliationOrder(@RequestBody ReconciliationOrderParamDTO reconciliationOrderParamDTO) {
//        if (ObjectUtils.isEmpty(reconciliationOrderParamDTO.getBatchId())) {
//            return R.failed("对账批次参数有误！");
//        }
//        if (CollectionUtils.isEmpty(reconciliationOrderParamDTO.getReconciliationOrderIds())) {
//            return R.failed("请选择要删除的数据！");
//        }
//        return R.ok(seReconciliationBatchService.batchDeleteReconciliationOrder(reconciliationOrderParamDTO));
//    }
//
//    @ApiOperation(value = "清空批次下的商品行项目", notes = "清空批次下的商品行项目")
//    @SysLog("清空批次下的商品行项目")
//    @PostMapping("/emptyReconciliationOrder")
//    public R<Boolean> emptyReconciliationOrder(@RequestBody ReconciliationOrderParamDTO reconciliationOrderParamDTO) {
//        if (ObjectUtils.isEmpty(reconciliationOrderParamDTO.getBatchId())) {
//            return R.failed("对账批次参数有误！");
//        }
//        return R.ok(seReconciliationBatchService.emptyReconciliationOrder(reconciliationOrderParamDTO.getBatchId()));
//    }
//
//    @ApiOperation(value = "批量添加批次下的商品行项目", notes = "批量添加批次下的商品行项目")
//    @SysLog("批量添加批次下的商品行项目")
//    @PostMapping("/batchAddReconciliationOrder")
//    public R<Boolean> batchAddReconciliationOrder(@RequestBody ReconciliationOrderParamDTO reconciliationOrderParamDTO) {
//        if (ObjectUtils.isEmpty(reconciliationOrderParamDTO.getBatchId())) {
//            return R.failed("对账批次参数有误！");
//        }
//        if (CollectionUtils.isEmpty(reconciliationOrderParamDTO.getOrderEsIds())) {
//            return R.failed("请选择要添加的商品！");
//        }
//        return R.ok(seReconciliationBatchService.batchAddReconciliationOrder(reconciliationOrderParamDTO.getBatchId(), reconciliationOrderParamDTO.getOrderEsIds()));
//    }
//
//    @ApiOperation(value = "根据搜索条件添加批次下的商品行项目", notes = "根据搜索条件添加批次下的商品行项目")
//    @SysLog("根据搜索条件添加批次下的商品行项目")
//    @PostMapping("/searchAddReconciliationOrder")
//    public R<Boolean> searchAddReconciliationOrder(@RequestBody ReconciliationOrderParamDTO reconciliationOrderParamDTO) {
//        if (ObjectUtils.isEmpty(reconciliationOrderParamDTO.getBatchId())) {
//            return R.failed("对账批次参数有误！");
//        }
//        return R.ok(seReconciliationBatchService.searchAddReconciliationOrder(reconciliationOrderParamDTO.getBatchId(), reconciliationOrderParamDTO.getOverdueOrderQuery()));
//    }


}