package com.cnpc.shop.purchaseorder.service;

import com.cnpc.shop.purchaseorder.vo.statistic.ECSystemStatisticsVO;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/7/23 15:33
 * @description: 电商系统统计
 */
public interface ECommerceSystemStatisticsService {
    List<ECSystemStatisticsVO> thirdPartyProductPool(String type);

    List<ECSystemStatisticsVO> rejectedProduct(String type);

    List<ECSystemStatisticsVO> cnpcMdmProduct(String type);

    /**
     * 计数总计：第三方商品池总数、限制标准库总数、MDM商品库总数
     * @return
     */
    List<ECSystemStatisticsVO> totalQuantity();
}
