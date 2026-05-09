package com.cnpc.shop.purchaseorder.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.query.PurchaseTransactionQuery;
import com.cnpc.shop.purchaseorder.service.PurchaseTransactionService;
import com.cnpc.shop.purchaseorder.vo.PurchaseTransactionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author wq
 * @date 2025-12-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("/purchaseTransaction" )
@Api(value = "purchaseTransaction", tags = "采购用户交易额统计表")
public class PurchaseTransactionController {

    private final PurchaseTransactionService purchaseTransactionService;

    @ApiOperation(value = "采购用户交易额统计表查询", notes = "采购用户交易额统计表查询")
    @PostMapping("/transactionVolumeStatistics")
    public R<List<PurchaseTransactionVO>> transactionVolumeStatistics(@RequestBody PurchaseTransactionQuery query) throws IOException{
        return R.ok(purchaseTransactionService.transactionVolumeStatistics(query));
    }

    @ApiOperation(value = "采购用户交易额统计表导出", notes = "采购用户交易额统计表导出")
    @PostMapping("/export")
    public void export(@RequestBody PurchaseTransactionQuery query, HttpServletResponse response) throws IOException{
        purchaseTransactionService.export(query, response);
    }
}
