package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.entity.SeSettlementTailLog;
import com.cnpc.shop.purchaseorder.query.taillog.SettlementTailLogListQuery;
import com.cnpc.shop.purchaseorder.service.SeSettlementTailLogService;
import com.cnpc.shop.purchaseorder.vo.taillog.SettlementTailLogListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 结算单尾差调整记录
 *
 * @author yangmingquan
 * @date 2025-09-02 15:22:23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/settlementTailLog")
@Api(value = "settlementTailLog", tags = "结算单尾差调整记录管理")
public class SeSettlementTailLogController {

    private final SeSettlementTailLogService seSettlementTailLogService;

    /**
     * 分页查询
     *
     * @param page  分页对象
     * @param query 结算单尾差调整记录
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<IPage<SettlementTailLogListVO>> getSeSettlementTailLogPage(Page<SeSettlementTailLog>page, SettlementTailLogListQuery query) {
        return R.ok(seSettlementTailLogService.getSeSettlementTailLogPage(page, query));
    }


    /**
     * 通过id查询结算单尾差调整记录
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}")
    public R<SeSettlementTailLog> getById(@PathVariable("id") Long id) {
        return R.ok(seSettlementTailLogService.getById(id));
    }
}
