package com.cnpc.shop.purchaseorder.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.entity.OverduePurchaseEditLog;
import com.cnpc.shop.purchaseorder.query.overdueeditlog.OverduePurchaseEditLogQuery;
import com.cnpc.shop.purchaseorder.service.OverduePurchaseEditLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * 超时订单超时原因修改记录
 *
 * @author yangmingquan
 * @date 2025-07-10 15:23:32
 */
@RestController
@AllArgsConstructor
@RequestMapping("/timeoutPurchaseEditLog" )
@Api(value = "timeoutPurchaseEditLog", tags = "超时订单超时原因修改记录管理")
public class OverduePurchaseEditLogController {

    private final  OverduePurchaseEditLogService overduePurchaseEditLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param query 查询条件
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<Page<OverduePurchaseEditLog>> getOverduePurchaseEditLogPage(Page<OverduePurchaseEditLog>page, OverduePurchaseEditLogQuery query) {
        return R.ok(overduePurchaseEditLogService.getPage(page, query));
    }

    /**
     * 分页查询
     * @param query 查询条件
     * @return
     */
    @ApiOperation(value = "列表查询", notes = "列表查询")
    @GetMapping("/list" )
    public R<List<OverduePurchaseEditLog>> getList(OverduePurchaseEditLogQuery query) {
        return R.ok(overduePurchaseEditLogService.getList(query));
    }

    /**
     * 通过id查询超时订单超时原因修改记录
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}" )
    public R<OverduePurchaseEditLog> getById(@PathVariable("id" ) Long id) {
        return R.ok(overduePurchaseEditLogService.getById(id));
    }

}
