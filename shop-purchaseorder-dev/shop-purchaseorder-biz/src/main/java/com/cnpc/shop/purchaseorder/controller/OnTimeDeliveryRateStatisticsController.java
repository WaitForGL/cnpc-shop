package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.dto.OnTimeDeliveryRateStatisticsListDTO;
import com.cnpc.shop.purchaseorder.enums.StatisticsDimensionTypeEnum;
import com.cnpc.shop.purchaseorder.query.overdueorder.TimelyDeliveryQuery;
import com.cnpc.shop.purchaseorder.service.OnTimeDeliveryRateStatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/7/23 16:32
 * @description: 到货及时率统计
 */
@RestController
@AllArgsConstructor
@RequestMapping("/onTimeDeliveryRateStatistics")
@Api(value = "onTimeDeliveryRateStatistics", tags = "到货及时率统计")
public class OnTimeDeliveryRateStatisticsController {

    private final OnTimeDeliveryRateStatisticsService onTimeDeliveryRateStatisticsService;

    /**
     * 到货及时率供应商统计列表
     * @param query 查询参数
     * @return 返回值
     */
    @ApiOperation(value = "到货及时率供应商统计列表", notes = "到货及时率供应商统计列表")
    @GetMapping("/supplierStatisticsList")
    public R<List<OnTimeDeliveryRateStatisticsListDTO>> supplierStatisticsList(TimelyDeliveryQuery query) {
        if ("3".equals(query.getType()) && !ObjectUtils.isEmpty(query.getStartYear()) && !ObjectUtils.isEmpty(query.getEndYear())) {
            int i = query.getEndYear() - query.getStartYear();
            if (i >= 3) {
                return R.failed("年度区间请选择三年内！");
            }
        }
        List<OnTimeDeliveryRateStatisticsListDTO> result = onTimeDeliveryRateStatisticsService.supplierStatisticsList(query);
        return R.ok(result);
    }

    /**
     * 累计到货及时率供应商统计列表
     * @param query 查询参数
     * @return 返回值
     */
    @ApiOperation(value = "累计到货及时率供应商统计列表", notes = "累计到货及时率供应商统计列表")
    @GetMapping("/cumulativeSupplierStatisticsList")
    public R<List<OnTimeDeliveryRateStatisticsListDTO>> cumulativeSupplierStatisticsList(TimelyDeliveryQuery query) {
        List<OnTimeDeliveryRateStatisticsListDTO> result = onTimeDeliveryRateStatisticsService.cumulativeSupplierStatisticsList(query);
        return R.ok(result);
    }

    /**
     * 到货及时率供应商统计列表导出
     * @param query 查询条件
     * @param req
     * @param resp
     */
    @ApiOperation(value = "到货及时率供应商统计列表导出", notes = "到货及时率供应商统计列表导出")
    @PostMapping("/export")
    public void supplierStatisticsList(@RequestBody TimelyDeliveryQuery query, HttpServletRequest req, HttpServletResponse resp) {
        onTimeDeliveryRateStatisticsService.export(query,req,resp);
    }

    /**
     * 累计-到货及时率供应商统计列表导出
     * @param query 查询条件
     * @param req
     * @param resp
     */
    @ApiOperation(value = "累计-到货及时率供应商统计列表导出", notes = "累计-到货及时率供应商统计列表导出")
    @PostMapping("/exportCumulative")
    public void exportCumulative(@RequestBody TimelyDeliveryQuery query, HttpServletRequest req, HttpServletResponse resp) {
        onTimeDeliveryRateStatisticsService.exportCumulative(query,req,resp);
    }

    /**
     * 超时订单/有效订单导出
     * @param query 查询条件
     * @param req
     * @param resp
     */
    @ApiOperation(value = "超时订单/有效订单导出", notes = "超时订单/有效订单导出")
    @PostMapping("/overdueOrValidOrdersExport")
    public void overdueOrValidOrdersExport(@RequestBody TimelyDeliveryQuery query, HttpServletRequest req, HttpServletResponse resp) {
        if (!StatisticsDimensionTypeEnum.DATE.getCode().equals(query.getType()) || ObjectUtils.isEmpty(query.getStartDate()) || ObjectUtils.isEmpty(query.getEndDate())) {
            throw new ValidateCodeException("日期参数有误！");
        }
        try {
            onTimeDeliveryRateStatisticsService.overdueOrValidOrdersExport(query,req,resp);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
