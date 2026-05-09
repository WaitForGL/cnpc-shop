package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import com.cnpc.shop.purchaseorder.query.OrderTimeoutWarningPageQuery;
import com.cnpc.shop.purchaseorder.service.PurchaseOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;


/**
 * 订单超时预警
 *
 * @author yangmingquan
 * @date 2025-05-23 14:00:11
 */
@RestController
@AllArgsConstructor
@RequestMapping("/orderTimeoutWarning" )
@Api(value = "orderTimeoutWarning", tags = "订单超时预警")
public class OrderTimeoutWarningController {

    private final PurchaseOrderService purchaseOrderService;

    /**
     * 超时预警分页查询
     * @param query 查询条件
     * @return page
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<SAPageInfo<EsPurchaseOrder>> getEsPurchaseOrderPage(OrderTimeoutWarningPageQuery query){
        if (StringUtils.isBlank(query.getUserType())) {
            return R.failed("用户类型不能为空！");
        }
        return R.ok(purchaseOrderService.getTimeoutWarningOrderPage(query));
    }

    @ApiOperation(value = "超时订单预警-订单总数", notes = "超时订单预警-订单总数")
    @GetMapping("/getTimeoutWarningOrderCount")
    public R<Integer> getTimeoutWarningOrderCount(OrderTimeoutWarningPageQuery query){
        return R.ok(purchaseOrderService.getTimeoutWarningOrderCount(query));
    }

    /**
     * 超时预警导出
     * @param query 查询条件
     * @param req
     * @param resp
     */
    @ApiOperation(value = "导出", notes = "导出")
    @PostMapping("/export")
    public void export(@RequestBody OrderTimeoutWarningPageQuery query, HttpServletRequest req, HttpServletResponse resp) {
        if (StringUtils.isBlank(query.getUserType())) {
            throw new ValidateCodeException("用户类型不能为空！");
        }
        purchaseOrderService.export(query,req,resp);
    }
}