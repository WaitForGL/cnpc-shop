package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MetaLogisticsTracking;

import java.util.List;

/**
 * 物流轨迹
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
public interface MetaLogisticsTrackingService extends IService<MetaLogisticsTracking> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpLogisticsTrackIds);

    void saveOrUpdateBatchBySourceIds(List<MetaLogisticsTracking> logisticsTrackingList);
}
