package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.purchaseorder.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.purchaseorder.dto.refund.RefundAddDTO;
import com.cnpc.shop.purchaseorder.entity.SeRefund;
import com.cnpc.shop.purchaseorder.entity.SeRefundDetails;
import com.cnpc.shop.purchaseorder.query.refund.RefundQuery;
import com.cnpc.shop.purchaseorder.service.SeRefundDetailsService;
import com.cnpc.shop.purchaseorder.service.SeRefundService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 退款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@RestController
@AllArgsConstructor
@RequestMapping("/seRefund")
@Api(value = "seRefund", tags = "退款单管理")
public class SeRefundController {

    private final SeRefundService seRefundService;
    private final SeRefundDetailsService seRefundDetailsService;

    /**
     * 分页查询
     *
     * @param page  分页对象
     * @param query 退款单
     * @return page
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<Page<SeRefund>> getRefundPage(Page<SeRefund> page, RefundQuery query) {
        return R.ok(seRefundService.getSeRefundPage(page, query));
    }

    /**
     * 查询退款单详情
     *
     * @param refundId 退款单Id
     * @return list
     */
    @ApiOperation(value = "查询退款单详情", notes = "查询退款单详情")
    @GetMapping("/getDetails/{refundId}")
    public R<List<SeRefundDetails>> getRefundDetails(@PathVariable("refundId") Long refundId) {
        return R.ok(seRefundService.getRefundDetails(refundId));
    }

    /**
     * 通过id查询退款单
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}")
    public R<SeRefund> getById(@PathVariable("id") Long id) {
        return R.ok(seRefundService.getById(id));
    }

    /**
     * 新增退款单
     *
     * @param dto 入参
     * @return R
     */
    @ApiOperation(value = "新增退款单", notes = "新增退款单")
    @SysLog("新增退款单")
    @PostMapping("/save")
    @PreventDuplicateSubmit(prefix = "/purchaseorder/seRefund/save")
    public R<Boolean> saveRefund(@RequestBody @Validated RefundAddDTO dto) {
        return R.ok(seRefundService.saveRefund(dto));
    }

    /**
     * 修改退款单
     *
     * @param dto 入参
     * @return R
     */
    @ApiOperation(value = "修改退款单", notes = "修改退款单")
    @SysLog("修改退款单")
    @PostMapping("/edit")
    @PreventDuplicateSubmit(prefix = "/purchaseorder/seRefund/edit")
    public R<Boolean> editRefund(@RequestBody @Validated RefundAddDTO dto) {
        return R.ok(seRefundService.editRefund(dto));
    }

    /**
     * 通过id删除退款单
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除退款单", notes = "通过id删除退款单")
    @SysLog("通过id删除退款单")
    @DeleteMapping("/removeById/{id}")
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> removeById(@PathVariable Long id) {
        seRefundDetailsService.remove(Wrappers.<SeRefundDetails>lambdaQuery()
                .eq(SeRefundDetails::getRefundId, id));
        seRefundService.removeById(id);
        return R.ok(true);
    }

}
