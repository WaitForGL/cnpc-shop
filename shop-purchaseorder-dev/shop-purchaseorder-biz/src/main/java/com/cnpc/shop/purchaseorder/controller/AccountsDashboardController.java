package com.cnpc.shop.purchaseorder.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.query.AccountsStatisticQuery;
import com.cnpc.shop.purchaseorder.service.AccountsDashboardService;
import com.cnpc.shop.purchaseorder.vo.accounts.AccountsCountVO;
import com.cnpc.shop.purchaseorder.vo.accounts.AccountsHistoryVO;
import com.cnpc.shop.purchaseorder.vo.accounts.AccountsSumVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/8/6 14:35
 * @description: 账单看板控制层
 */
@RestController
@AllArgsConstructor
@RequestMapping("/accountsDashboard")
@Api(value = "accountsDashboard", tags = "账单看板")
public class AccountsDashboardController {

    private final AccountsDashboardService accountsDashboardService;


    @ApiOperation(value = "账款单统计",notes = "账款单统计")
    @GetMapping("/getAccountsCount")
    public R<AccountsCountVO> getAccountsCount(@Validated AccountsStatisticQuery query){
        return R.ok(accountsDashboardService.getAccountsCount(query));
    }

    @ApiOperation(value = "账款金额统计",notes = "账款金额统计")
    @GetMapping("/getAccountsSum")
    public R<AccountsSumVO> getAccountsSum(@Validated AccountsStatisticQuery query){
        return R.ok(accountsDashboardService.getAccountsSum(query));
    }

    @ApiOperation(value = "对账应收金额趋势",notes = "对账应收金额趋势")
    @GetMapping("/receivableTrend")
    public R<List<AccountsHistoryVO>> receivableTrend(@Validated AccountsStatisticQuery query){
        return R.ok(accountsDashboardService.receivableTrend(query));
    }

    @ApiOperation(value = "结算单金额趋势",notes = "结算单金额趋势")
    @GetMapping("/settlementTrend")
    public R<List<AccountsHistoryVO>> settlementTrend(@Validated AccountsStatisticQuery query){
        return R.ok(accountsDashboardService.settlementTrend(query));
    }

    @ApiOperation(value = "回款单金额趋势",notes = "回款单金额趋势")
    @GetMapping("/retrieveTrend")
    public R<List<AccountsHistoryVO>> retrieveTrend(@Validated AccountsStatisticQuery query){
        return R.ok(accountsDashboardService.retrieveTrend(query));
    }
}
