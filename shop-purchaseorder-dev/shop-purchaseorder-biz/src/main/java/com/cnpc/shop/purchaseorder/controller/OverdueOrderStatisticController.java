package com.cnpc.shop.purchaseorder.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;
import com.cnpc.shop.purchaseorder.query.overdueorder.OverduePokExcelVO;
import com.cnpc.shop.purchaseorder.query.overdueorder.OverdueStatisticQuery;
import com.cnpc.shop.purchaseorder.query.overdueorder.TimelyDeliveryQuery;
import com.cnpc.shop.purchaseorder.service.OverdueOrderStatisticService;
import com.cnpc.shop.purchaseorder.vo.statistic.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/7/23 16:32
 * @description: 超时订单看板控制层
 */
@RestController
@AllArgsConstructor
@RequestMapping("/overdueOrderStatistic")
@Api(value = "overdueOrderStatistic", tags = "超时订单看板")
public class OverdueOrderStatisticController {

    private final OverdueOrderStatisticService overdueOrderStatisticService;

    @ApiOperation(value = "合计新增、超时已发货、待跟进订单数量", notes = "合计新增、超时已发货、待跟进订单数量")
    @GetMapping("/getOverdueOrderCount")
    public R<List<OverdueTimeScopeProportionVO>> getOverdueOrderCount(OverdueStatisticQuery query) {
        dealQueryStartDate(query);
        List<OverdueTimeScopeProportionVO> data = overdueOrderStatisticService.getOverdueOrderCount(query);
        return R.ok(data);
    }

    private void dealQueryStartDate(OverdueStatisticQuery query) {
        if(CharSequenceUtil.isBlank(query.getStartDate())){
            query.setStartDate(OverdueStatisticConstant.OVERDUE_START_TIME);
        }
        if(CharSequenceUtil.isBlank(query.getEndDate())){
            // 获取当前日期时间
            LocalDateTime currentTime = LocalDateTime.now();
            // 定义格式化模式
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            // 格式化当前时间
            String formattedTime = currentTime.format(formatter);
            query.setEndDate(formattedTime);
        }
    }

    @ApiOperation(value = "历史折线图-超时新增", notes = "历史折线图-超时新增")
    @GetMapping("/getOverdueCountHistoryAdd")
    public R<List<OverdueCountHistoryVO>> getOverdueCountHistoryAdd(OverdueStatisticQuery query) {
        dealQueryStartDate(query);
        List<OverdueCountHistoryVO> data = overdueOrderStatisticService.getOverdueCountHistoryAdd(query);
        return R.ok(data);
    }

    @ApiOperation(value = "历史折线图-超时已发货", notes = "历史折线图-超时已发货")
    @GetMapping("/getOverdueCountHistoryShipped")
    public R<List<OverdueCountHistoryVO>> getOverdueCountHistoryShipped(OverdueStatisticQuery query) {
        dealQueryStartDate(query);
        List<OverdueCountHistoryVO> data = overdueOrderStatisticService.getOverdueCountHistoryShipped(query);
        return R.ok(data);
    }

    @ApiOperation(value = "历史折线图-待跟进订单", notes = "历史折线图-待跟进订单")
    @GetMapping("/getOverdueCountHistoryFollow")
    public R<List<OverdueCountHistoryVO>> getOverdueCountHistoryFollow(OverdueStatisticQuery query) {
        dealQueryStartDate(query);
        List<OverdueCountHistoryVO> data = overdueOrderStatisticService.getOverdueCountHistoryFollow(query);
        return R.ok(data);
    }

    @ApiOperation(value = "超时天数在所有超时订单中的占比", notes = "超时天数在所有超时订单中的占比")
    @GetMapping("/getOverdueTimeScopeProportion")
    public R<List<OverdueTimeScopeProportionVO>> getOverdueTimeScopeProportion(OverdueStatisticQuery query) {
        dealQueryStartDate(query);
        return R.ok(overdueOrderStatisticService.getOverdueTimeScopeProportion(query));
    }

    @ApiOperation(value = "超时原因（类型）在所有超时订单中的占比", notes = "超时原因（类型）在所有超时订单中的占比")
    @GetMapping("/getOverdueReasonProportion")
    public R<List<OverdueTimeScopeProportionVO>> getOverdueReasonProportion(OverdueStatisticQuery query) {
        dealQueryStartDate(query);
        List<OverdueTimeScopeProportionVO> list = overdueOrderStatisticService.getOverdueReasonProportion(query);
        return R.ok(list);
    }

    @ApiOperation(value = "获取top商品列表", notes = "获取top商品列表")
    @GetMapping("/getTopItemRankingVos")
    public R<List<TopItemRankingVO>> getTopItemRankingVos(OverdueStatisticQuery query) {
        dealQueryStartDate(query);
        return R.ok(overdueOrderStatisticService.getTopItemRankingVos(query));
    }

    @ApiOperation(value = "到货及时率同比环比列表", notes = "到货及时率同比环比列表")
    @GetMapping("/getTimelyDeliveryHistory")
    public R<List<TimelyDeliveryHistoryVO>> getTimelyDeliveryHistory(TimelyDeliveryQuery query) {
        return R.ok(overdueOrderStatisticService.getTimelyDeliveryHistory(query));
    }

    @SneakyThrows
    @ApiOperation(value = "超时订单看板支持数据导出", notes = "超时订单看板支持数据导出")
    @GetMapping("/exportOverduePok")
    public void exportOverduePok(OverdueStatisticQuery query, HttpServletRequest req, HttpServletResponse resp) {
        dealQueryStartDate(query);
        //获取列表
        List<OverduePokExcelVO> excels = overdueOrderStatisticService.exportOverduePok(query);
        FileUtils.writeExcel(req, resp, excels, "超时订单看板数据列表.xlsx", "超时订单看板数据", OverduePokExcelVO.class);
    }
}
