package com.cnpc.shop.standardcommodity.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.query.ReviewProductionQuery;
import com.cnpc.shop.standardcommodity.service.CategoryGroupStatisticsService;
import com.cnpc.shop.standardcommodity.vo.ReviewProductionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author gongzhenhuan
 */
@RestController
@AllArgsConstructor
@RequestMapping("/categoryGroupStatistics" )
@Api(value = "categoryGroupStatistics", tags = "品类组统计管理")
public class CategoryGroupStatisticsController {

    private CategoryGroupStatisticsService categoryGroupStatisticsService;

    /**
     * 品类组审核统计
     * @param query 查询条件
     * @return 查询结果
     */
    @ApiOperation(value = "品类组审核统计", notes = "品类组审核统计")
    @GetMapping("/reviewProductionList" )
    public R<List<ReviewProductionVO>> reviewProductionList(ReviewProductionQuery query) {
        return R.ok(categoryGroupStatisticsService.reviewProductionList(query));
    }

    /**
     * 品类组审核统计导出
     * @param response response
     * @param query 查询条件
     */
    @ApiOperation(value = "品类组审核统计导出", notes = "品类组审核统计导出")
    @GetMapping("/reviewProductionExport" )
    public void reviewProductionExport(HttpServletResponse response, ReviewProductionQuery query) {
        this.categoryGroupStatisticsService.reviewProductionExport(response, query);
    }
}
