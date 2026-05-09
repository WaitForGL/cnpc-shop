package com.cnpc.shop.purchaseorder.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.MetaStatementOrder;
import com.cnpc.shop.purchaseorder.mapper.MetaStatementOrderMapper;
import com.cnpc.shop.purchaseorder.service.MetaStatementOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 结算单订单关联表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Service
public class MetaStatementOrderServiceImpl extends ServiceImpl<MetaStatementOrderMapper, MetaStatementOrder> implements MetaStatementOrderService {

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpStatementIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpStatementIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MetaStatementOrder> statementOrderList) {
        if (CollectionUtils.isEmpty(statementOrderList)) {
            return;
        }
        List<String> allSourceIds = statementOrderList.stream().map(MetaStatementOrder::getSourceEcpOrderId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MetaStatementOrder> list = this.list(Wrappers.<MetaStatementOrder>lambdaQuery()
                .in(MetaStatementOrder::getSourceEcpOrderId, allSourceIds)
                .select(MetaStatementOrder::getSourceEcpOrderId, MetaStatementOrder::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MetaStatementOrder::getSourceEcpOrderId,
                    MetaStatementOrder::getId
            ));
            // 更新数据
            List<MetaStatementOrder> updateDatas = statementOrderList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpOrderId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpOrderId()));
            });
            this.updateBatchById(updateDatas);
            statementOrderList = statementOrderList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpOrderId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(statementOrderList);
    }
}
