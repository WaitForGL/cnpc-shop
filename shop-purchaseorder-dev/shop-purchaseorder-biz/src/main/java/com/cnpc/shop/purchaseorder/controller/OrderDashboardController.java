package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.query.CommodityTransactionVolumeQuery;
import com.cnpc.shop.purchaseorder.query.accountsddashboard.OrderDashboardQuery;
import com.cnpc.shop.purchaseorder.query.order.OrderMonthTransactionVolumeQuery;
import com.cnpc.shop.purchaseorder.query.overdueorder.OverduePokExcelVO;
import com.cnpc.shop.purchaseorder.query.overdueorder.OverdueStatisticQuery;
import com.cnpc.shop.purchaseorder.service.OrderDashboardService;
import com.cnpc.shop.purchaseorder.vo.accountsddashboard.*;
import com.cnpc.shop.purchaseorder.vo.order.CnpcTransactionVolumeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.redisson.api.RList;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/9/18 15:14
 * @description: 订单看板统计控制层
 */
@RestController
@AllArgsConstructor
@RequestMapping("/orderDashboard")
@Api(value = "orderDashboard", tags = "订单看板统计")
public class OrderDashboardController {

    private final OrderDashboardService orderDashboardService;

    @ApiOperation(value = "供应商分析", notes = "供应商分析")
    @GetMapping("/getVendorAnalysis")
    public R<List<OrderAmountStatisticVO>> getVendorAnalysis(OrderDashboardQuery query){
        return R.ok(orderDashboardService.getVendorAnalysis(query));
    }

    @ApiOperation(value = "采购单位分析", notes = "采购单位分析")
    @GetMapping("/getPurchasingUnitAnalysis")
    public R<List<OrderUserCountVO>> getPurchasingUnitAnalysis(OrderDashboardQuery query){
        return R.ok(orderDashboardService.getPurchasingUnitAnalysis(query));
    }

    @ApiOperation(value = "采购用户数统计", notes = "采购用户数统计")
    @GetMapping("/getOrderUserCountList")
    public R<List<OrderUserCountVO>> getOrderUserCountList(OrderDashboardQuery query){
        return R.ok(orderDashboardService.getOrderUserCountList(query));
    }

    @ApiOperation(value = "按照采购单位（局级）交易额排名前10的局级单位进行柱状图展示", notes = "按照采购单位（局级）交易额排名前10的局级单位进行柱状图展示")
    @GetMapping("/getOrderUserAmountList")
    public R<OrderUserAmountSummary> getOrderUserAmountList(OrderDashboardQuery query){
        return R.ok(orderDashboardService.getOrderUserAmountList(query));
    }

    @ApiOperation(value = "商品交易额统计-分页", notes = "商品交易额统计-分页")
    @GetMapping("/getGrossMerchandiseVolumePage")
    public R<GrossMerchandiseVolumeSumVO> getGrossMerchandiseVolumePage(@RequestParam(required = false) String yearMonth, Page page){
        return R.ok(orderDashboardService.getGrossMerchandiseVolumePage(yearMonth, page));
    }

    @SneakyThrows
    @ApiOperation(value = "商品交易额统计-导出", notes = "商品交易额统计-导出")
    @GetMapping("/exportVolumeList")
    public void exportVolumeList(@RequestParam(required = false)String yearMonth, HttpServletRequest req, HttpServletResponse resp) {
        //获取列表
        List<GrossMerchandiseVolumeExcelVO> excels = orderDashboardService.exportVolumeList(yearMonth);
        FileUtils.writeExcel(req, resp, excels, "商品交易额统计.xlsx", "商品交易额统计数据", GrossMerchandiseVolumeExcelVO.class);
    }

    @ApiOperation(value = "商品交易额统计(CPNC码交易额统计)", notes = "商品交易额统计(CPNC码交易额统计)")
    @GetMapping("/getGrossMerchandiseVolumeList")
    public R<CnpcTransactionVolumeVO> getGrossMerchandiseVolumeList(CommodityTransactionVolumeQuery query){
        return R.ok(orderDashboardService.commodityTransactionVolume(query));
    }

    @ApiOperation(value = "导出商品交易额统计(CPNC码交易额统计)", notes = "导出商品交易额统计(CPNC码交易额统计)")
    @GetMapping("/exportGrossMerchandiseVolume")
    public void exportGrossMerchandiseVolume(CommodityTransactionVolumeQuery query,HttpServletRequest req,HttpServletResponse resp) throws Exception{
        orderDashboardService.exportGrossMerchandiseVolume(query,req,resp);
    }
}
