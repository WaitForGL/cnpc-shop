package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MetaLogisticsSign;

import java.util.List;

/**
 * 物流签收信息表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
public interface MetaLogisticsSignService extends IService<MetaLogisticsSign> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpLogisticsSignIds);

    void saveOrUpdateBatchBySourceIds(List<MetaLogisticsSign> logisticsSignList);
}
