package com.cnpc.shop.purchaseorder.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.MetaLogisticsTracking;
import com.cnpc.shop.purchaseorder.mapper.MetaLogisticsTrackingMapper;
import com.cnpc.shop.purchaseorder.service.MetaLogisticsTrackingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 物流轨迹
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Service
public class MetaLogisticsTrackingServiceImpl extends ServiceImpl<MetaLogisticsTrackingMapper, MetaLogisticsTracking> implements MetaLogisticsTrackingService {

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpLogisticsTrackIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpLogisticsTrackIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MetaLogisticsTracking> logisticsTrackingList) {
        if (CollectionUtils.isEmpty(logisticsTrackingList)) {
            return;
        }
        List<String> allSourceIds = logisticsTrackingList.stream().map(MetaLogisticsTracking::getSourceEcpLogisticsTrackId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MetaLogisticsTracking> list = this.list(Wrappers.<MetaLogisticsTracking>lambdaQuery()
                .in(MetaLogisticsTracking::getSourceEcpLogisticsTrackId, allSourceIds)
                .select(MetaLogisticsTracking::getSourceEcpLogisticsTrackId, MetaLogisticsTracking::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MetaLogisticsTracking::getSourceEcpLogisticsTrackId,
                    MetaLogisticsTracking::getId
            ));
            // 更新数据
            List<MetaLogisticsTracking> updateDatas = logisticsTrackingList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpLogisticsTrackId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpLogisticsTrackId()));
            });
            this.updateBatchById(updateDatas);
            logisticsTrackingList = logisticsTrackingList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpLogisticsTrackId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(logisticsTrackingList);
    }
}
