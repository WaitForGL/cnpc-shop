package com.cnpc.shop.purchaseorder.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.MetaLogisticsSign;
import com.cnpc.shop.purchaseorder.mapper.MetaLogisticsSignMapper;
import com.cnpc.shop.purchaseorder.service.MetaLogisticsSignService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 物流签收信息表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Service
public class MetaLogisticsSignServiceImpl extends ServiceImpl<MetaLogisticsSignMapper, MetaLogisticsSign> implements MetaLogisticsSignService {

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpLogisticsSignIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpLogisticsSignIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MetaLogisticsSign> logisticsSignList) {
        if (CollectionUtils.isEmpty(logisticsSignList)) {
            return;
        }
        List<String> allSourceIds = logisticsSignList.stream().map(MetaLogisticsSign::getSourceEcpLogisticsSignId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MetaLogisticsSign> list = this.list(Wrappers.<MetaLogisticsSign>lambdaQuery()
                .in(MetaLogisticsSign::getSourceEcpLogisticsSignId, allSourceIds)
                .select(MetaLogisticsSign::getSourceEcpLogisticsSignId, MetaLogisticsSign::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MetaLogisticsSign::getSourceEcpLogisticsSignId,
                    MetaLogisticsSign::getId
            ));
            // 更新数据
            List<MetaLogisticsSign> updateDatas = logisticsSignList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpLogisticsSignId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpLogisticsSignId()));
            });
            this.updateBatchById(updateDatas);
            logisticsSignList = logisticsSignList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpLogisticsSignId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(logisticsSignList);
    }
}
