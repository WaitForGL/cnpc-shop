package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MainMetaLogistics;

import java.util.List;

/**
 * 全平台物流信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
public interface MainMetaLogisticsService extends IService<MainMetaLogistics> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpLogisticsIds);

    void saveOrUpdateBatchBySourceIds(List<MainMetaLogistics> metaLogisticsList);
}
