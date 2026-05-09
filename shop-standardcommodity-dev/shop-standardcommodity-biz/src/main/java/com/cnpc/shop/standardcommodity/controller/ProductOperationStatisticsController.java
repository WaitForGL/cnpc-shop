package com.cnpc.shop.standardcommodity.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.query.operationstatistics.OperationStatisticsQuery;
import com.cnpc.shop.standardcommodity.query.operationstatistics.WorkloadStatisticsQuery;
import com.cnpc.shop.standardcommodity.service.ProductOperationStatisticsService;
import com.cnpc.shop.standardcommodity.vo.operationstatistics.ProductOperationStatisticsListVO;
import com.cnpc.shop.standardcommodity.vo.operationstatistics.WorkloadStatisticsListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description 运营机构业务统计
 * @date Created in 2024/12/28 11:25
 * @modified by ***
 */
@RestController
@AllArgsConstructor
@RequestMapping("/productOperationStatistics")
@Api(value = "productOperationStatistics", tags = "运营机构业务统计")
public class ProductOperationStatisticsController {

    private final ProductOperationStatisticsService productOperationStatisticsService;


    /**
     * 运营人员统计审核数量
     *
     * @param query
     * @return
     */
    @GetMapping("/getStatistics")
    @ApiOperation(value = "运营人员统计审核数量", notes = "运营人员统计审核数量")
    public R<ProductOperationStatisticsListVO> getStatistics(@Validated OperationStatisticsQuery query) {
        return R.ok(productOperationStatisticsService.getStatistics(query));
    }



    /**
     * 工作量统计
     *
     * @param query
     * @return
     */
    @GetMapping("/getWorkloadStatistics")
    @ApiOperation(value = "工作量统计", notes = "工作量统计")
    public R<List<WorkloadStatisticsListVO>> getWorkloadStatistics(@Validated WorkloadStatisticsQuery query) {
        return R.ok(productOperationStatisticsService.getWorkloadStatistics(query));
    }
}
