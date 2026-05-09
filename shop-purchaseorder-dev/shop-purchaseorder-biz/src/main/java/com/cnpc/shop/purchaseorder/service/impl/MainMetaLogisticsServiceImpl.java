package com.cnpc.shop.purchaseorder.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.MainMetaLogistics;
import com.cnpc.shop.purchaseorder.mapper.MainMetaLogisticsMapper;
import com.cnpc.shop.purchaseorder.service.MainMetaLogisticsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 全平台物流信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
@Service
public class MainMetaLogisticsServiceImpl extends ServiceImpl<MainMetaLogisticsMapper, MainMetaLogistics> implements MainMetaLogisticsService {

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpLogisticsIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpLogisticsIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MainMetaLogistics> metaLogisticsList) {
        if (CollectionUtils.isEmpty(metaLogisticsList)) {
            return;
        }
        List<String> allSourceIds = metaLogisticsList.stream().map(MainMetaLogistics::getSourceEcpLogisticsId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MainMetaLogistics> list = this.list(Wrappers.<MainMetaLogistics>lambdaQuery()
                .in(MainMetaLogistics::getSourceEcpLogisticsId, allSourceIds)
                .select(MainMetaLogistics::getSourceEcpLogisticsId, MainMetaLogistics::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MainMetaLogistics::getSourceEcpLogisticsId,
                    MainMetaLogistics::getId
            ));
            // 更新数据
            List<MainMetaLogistics> updateDatas = metaLogisticsList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpLogisticsId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpLogisticsId()));
            });
            this.updateBatchById(updateDatas);
            metaLogisticsList = metaLogisticsList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpLogisticsId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(metaLogisticsList);
    }
}
