package com.cnpc.shop.purchaseorder.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.MetaStatementInvoice;
import com.cnpc.shop.purchaseorder.mapper.MetaStatementInvoiceMapper;
import com.cnpc.shop.purchaseorder.service.MetaStatementInvoiceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 结算单的发票信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Service
public class MetaStatementInvoiceServiceImpl extends ServiceImpl<MetaStatementInvoiceMapper, MetaStatementInvoice> implements MetaStatementInvoiceService {

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpInvoiceIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpInvoiceIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MetaStatementInvoice> statementInvoiceList) {
        if (CollectionUtils.isEmpty(statementInvoiceList)) {
            return;
        }
        List<String> allSourceIds = statementInvoiceList.stream().map(MetaStatementInvoice::getSourceEcpInvoiceId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MetaStatementInvoice> list = this.list(Wrappers.<MetaStatementInvoice>lambdaQuery()
                .in(MetaStatementInvoice::getSourceEcpInvoiceId, allSourceIds)
                .select(MetaStatementInvoice::getSourceEcpInvoiceId, MetaStatementInvoice::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MetaStatementInvoice::getSourceEcpInvoiceId,
                    MetaStatementInvoice::getId
            ));
            // 更新数据
            List<MetaStatementInvoice> updateDatas = statementInvoiceList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpInvoiceId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpInvoiceId()));
            });
            this.updateBatchById(updateDatas);
            statementInvoiceList = statementInvoiceList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpInvoiceId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(statementInvoiceList);
    }
}
