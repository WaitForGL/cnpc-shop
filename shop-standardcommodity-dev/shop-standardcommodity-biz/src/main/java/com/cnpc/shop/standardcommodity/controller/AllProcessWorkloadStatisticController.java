package com.cnpc.shop.standardcommodity.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.query.workload.WorkloadListQuery;
import com.cnpc.shop.standardcommodity.service.AllProcessWorkloadStatisticService;
import com.cnpc.shop.standardcommodity.vo.workload.AllProcessWorkloadListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * 全流程工作量统计
 *
 * @author liuxingtao
 * @date 2025-12-17 10:22:23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/allProcessWorkloadStatistic")
@Api(value = "allProcessWorkloadStatistic", tags = "全流程工作量统计")
public class AllProcessWorkloadStatisticController {
    private final AllProcessWorkloadStatisticService allProcessWorkloadStatisticService;

    /**
     * 工作量列表查询
     *
     * @param query 采购申请表
     * @return
     */
    @ApiOperation(value = "工作量列表查询", notes = "工作量列表查询")
    @GetMapping("/workloadList")
    public R<List<AllProcessWorkloadListVO>> getWorkloadList(@Validated WorkloadListQuery query) {
        return R.ok(allProcessWorkloadStatisticService.getWorkloadList(query));
    }
}
