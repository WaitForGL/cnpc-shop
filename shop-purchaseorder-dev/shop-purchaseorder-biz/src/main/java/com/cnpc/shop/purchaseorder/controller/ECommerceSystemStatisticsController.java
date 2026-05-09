package com.cnpc.shop.purchaseorder.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.service.ECommerceSystemStatisticsService;
import com.cnpc.shop.purchaseorder.vo.statistic.ECSystemStatisticsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/7/23 16:32
 * @description: 电商系统统计
 */
@RestController
@AllArgsConstructor
@RequestMapping("/eCommerceSystemStatistics")
@Api(value = "eCommerceSystemStatistics", tags = "电商系统统计")
public class ECommerceSystemStatisticsController {

    private ECommerceSystemStatisticsService eCommerceSystemStatisticsService;

    /**
     * 第三方商品池统计
     * @param type
     * @return
     */
    @ApiOperation(value = "第三方商品池统计", notes = "第三方商品池统计")
    @GetMapping("/thirdPartyProductPool")
    public R<List<ECSystemStatisticsVO>> thirdPartyProductPool(String type) {
        List<ECSystemStatisticsVO> result = eCommerceSystemStatisticsService.thirdPartyProductPool(type);
        return R.ok(result);
    }

    /**
     * 第三方商品池统计
     * @param type
     * @return
     */
    @ApiOperation(value = "限制标准库统计", notes = "限制标准库统计")
    @GetMapping("/rejectedProduct")
    public R<List<ECSystemStatisticsVO>> rejectedProduct(String type) {
        List<ECSystemStatisticsVO> result = eCommerceSystemStatisticsService.rejectedProduct(type);
        return R.ok(result);
    }

    /**
     * MDM商品库统计
     * @param type
     * @return
     */
    @ApiOperation(value = "MDM商品库统计", notes = "MDM商品库统计")
    @GetMapping("/cnpcMdmProduct")
    public R<List<ECSystemStatisticsVO>> cnpcMdmProduct(String type) {
        List<ECSystemStatisticsVO> result = eCommerceSystemStatisticsService.cnpcMdmProduct(type);
        return R.ok(result);
    }

    @ApiOperation(value = "计数总计", notes = "计数总计")
    @GetMapping("/totalQuantity")
    public R<List<ECSystemStatisticsVO>> totalQuantity() {
        List<ECSystemStatisticsVO> result = eCommerceSystemStatisticsService.totalQuantity();
        return R.ok(result);
    }

}
