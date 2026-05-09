package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.purchaseorder.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.purchaseorder.dto.settlement.FillRetrieveRemarkDTO;
import com.cnpc.shop.purchaseorder.dto.settlement.SettlementAddDTO;
import com.cnpc.shop.purchaseorder.dto.settlement.UpdateTailDifferenceDTO;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationOrder;
import com.cnpc.shop.purchaseorder.entity.SeSettlement;
import com.cnpc.shop.purchaseorder.enums.SettlementInvoiceEnum;
import com.cnpc.shop.purchaseorder.query.settlement.SettlementOrderQuery;
import com.cnpc.shop.purchaseorder.query.settlement.SettlementQuery;
import com.cnpc.shop.purchaseorder.service.SeSettlementService;
import com.cnpc.shop.purchaseorder.vo.SettlementOrderVO;
import com.cnpc.shop.purchaseorder.vo.settlement.SettlementVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;


/**
 * 结算单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@RestController
@AllArgsConstructor
@RequestMapping("/seSettlement")
@Api(value = "seSettlement", tags = "结算单管理")
public class SeSettlementController {

    private final SeSettlementService seSettlementService;

    /**
     * 分页查询
     *
     * @param page  分页对象
     * @param query 结算单
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<IPage<SettlementVO>> getSeSettlementPage(Page<SeSettlement> page, SettlementQuery query) {
        return R.ok(seSettlementService.getSeSettlementPage(page, query));
    }

    /**
     * 列表查询
     *
     * @param query 结算单
     * @return
     */
    @ApiOperation(value = "列表查询", notes = "列表查询")
    @GetMapping("/list")
    public R<List<SettlementVO>> getSeSettlementList(SettlementQuery query) {
        return R.ok(seSettlementService.getSeSettlementList(query));
    }

    /**
     * 查询未完全开票结算单列表
     *
     * @param query 结算单
     * @return
     */
    @ApiOperation(value = "查询未完全开票结算单列表", notes = "查询未完全开票结算单列表")
    @GetMapping("/unInvoiceList")
    public R<List<SettlementVO>> getUnInvoiceSettlementList(SettlementQuery query) {
        if (StringUtils.isBlank(query.getSupplierCode())) {
            throw new ValidateCodeException("供应商编码不能为空！");
        }
        String[] eqInvoicingStatuses = new String[]{SettlementInvoiceEnum.NOT_INVOICED.getCode(), SettlementInvoiceEnum.PART_INVOICED.getCode()};
        query.setEqInvoicingStatuses(Arrays.asList(eqInvoicingStatuses));
        return R.ok(seSettlementService.getSeSettlementList(query));
    }



    /**
     * 通过id查询结算单
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}")
    public R<SettlementVO> getById(@PathVariable("id") Long id) {
        return R.ok(seSettlementService.getSettlementById(id));
    }

    /**
     * 新增结算单
     *
     * @param dto 结算单
     * @return R
     */
    @ApiOperation(value = "新增结算单", notes = "新增结算单")
    @SysLog("新增结算单")
    @PostMapping("/save")
    @PreventDuplicateSubmit(prefix = "/purchaseOrder/seSettlement/save")
    public R<Boolean> saveSettlement(@RequestBody @Validated SettlementAddDTO dto) {
        return R.ok(seSettlementService.saveSettlement(dto));
    }

//    /**
//     * 修改结算单
//     * @param seSettlement 结算单
//     * @return R
//     */
//    @ApiOperation(value = "修改结算单", notes = "修改结算单")
//    @SysLog("修改结算单" )
//    @PutMapping
//    public R updateById(@RequestBody SeSettlement seSettlement) {
//        return R.ok(seSettlementService.updateById(seSettlement));
//    }

    /**
     * 通过id删除结算单
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除结算单", notes = "通过id删除结算单")
    @SysLog("通过id删除结算单")
    @DeleteMapping("/deleteById/{id}")
    @PreventDuplicateSubmit(prefix = "/purchaseOrder/seSettlement/deleteById")
    public R<Boolean> deleteById(@PathVariable Long id) {
        return R.ok(seSettlementService.deleteById(id));
    }

//    /**
//     * 分页查询可以结算订单列表
//     *
//     * @param query 入参
//     * @return R
//     */
//    @ApiOperation(value = "分页查询可以结算订单列表", notes = "分页查询可以结算订单列表")
//    @GetMapping("/getCanSettlementOrderPage")
//    public R<Page<SeReconciliationOrder>> getCanSettlementOrderPage(Page<SeReconciliationOrder> page, @Validated CanSettlementOrderQuery query) {
//        return R.ok(seSettlementService.getCanSettlementOrderPage(page, query));
//    }


    /**
     * 分页查询结算单订单列表
     *
     * @param query 入参
     * @return R
     */
    @ApiOperation(value = "分页查询结算单订单列表", notes = "分页查询结算单订单列表")
    @GetMapping("/getSettlementOrderPage")
    public R<Page<SettlementOrderVO>> getSettlementOrderPage(Page<SeReconciliationOrder> page, @Validated SettlementOrderQuery query) {
        return R.ok(seSettlementService.getSettlementOrderPage(page, query));
    }


    /**
     * 全量查询结算单订单列表
     *
     * @param query 入参
     * @return R
     */
    @ApiOperation(value = "全量查询结算单退货订单分页", notes = "全量查询结算单退货订单分页")
    @GetMapping("/getSettlementOrderList")
    public R<Page<SettlementOrderVO>> getSettlementOrderList(Page<SeReconciliationOrder> page, @Validated SettlementOrderQuery query) {
        return R.ok(seSettlementService.getSettlementOrderList(page, query));
    }

    /**
     * 尾差调整
     *
     * @param dto 结算单
     * @return R
     */
    @ApiOperation(value = "尾差调整", notes = "尾差调整")
    @SysLog("新增结算单")
    @PostMapping("/updateTailDifference")
    @PreventDuplicateSubmit(prefix = "/purchaseOrder/seSettlement/updateTailDifference")
    public R<Boolean> updateTailDifference(@RequestBody @Validated UpdateTailDifferenceDTO dto) {
        return R.ok(seSettlementService.updateTailDifference(dto));
    }

    /**
     * 导出
     *
     * @return R
     */
    @ApiOperation(value = "导出", notes = "导出")
    @SysLog("导出")
    @PostMapping("/exportSettleAndInvoice")
    public void exportSettleAndInvoice(HttpServletRequest req, HttpServletResponse resp, @RequestBody SettlementQuery query) {
        seSettlementService.exportSettleAndInvoice(req, resp, query);
    }

    /**
     * 增加回款备注
     *
     * @param dto 入参
     * @return R
     */
    @ApiOperation(value = "增加回款备注", notes = "增加回款备注")
    @SysLog("增加回款备注")
    @PostMapping("/fillRetrieveRemark")
    @PreventDuplicateSubmit(prefix = "/purchaseOrder/seSettlement/fillRetrieveRemark", timeout = 2)
    public R<Boolean> fillRetrieveRemark(@RequestBody @Validated FillRetrieveRemarkDTO dto) {
        return R.ok(seSettlementService.fillRetrieveRemark(dto));
    }

//
//    /**
//     * 新增订单
//     *
//     * @param dto 入参
//     * @return R
//     */
//    @ApiOperation(value = "新增订单", notes = "新增订单")
//    @SysLog("新增订单")
//    @PostMapping("/addOrders")
//    public R<Boolean> addOrders(@RequestBody @Validated SettlementUpdateDTO dto) {
//        return R.ok(seSettlementService.addOrders(dto));
//    }
//
//
//    /**
//     * 删除订单
//     *
//     * @param dto 入参
//     * @return R
//     */
//    @ApiOperation(value = "删除订单", notes = "删除订单")
//    @SysLog("删除订单")
//    @PostMapping("/removeOrders")
//    public R<Boolean> removeOrders(@RequestBody @Validated SettlementUpdateDTO dto) {
//        return R.ok(seSettlementService.removeOrders(dto));
//    }

//    /**
//     * 一键全选
//     *
//     * @param dto 入参
//     * @return R
//     */
//    @ApiOperation(value = "一键全选", notes = "一键全选")
//    @SysLog("一键全选")
//    @PostMapping("/allAddOrders")
//    @PreventDuplicateSubmit(prefix = "/purchaseOrder/seSettlement/allAddOrders",timeout = 10)
//    public R<Boolean> allAddOrders(@RequestBody @Validated SettlementAllOrderDTO dto) {
//        return R.ok(seSettlementService.allAddOrders(dto));
//    }
}
