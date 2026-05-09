package com.cnpc.shop.purchaseorder.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.MainMetaStatement;
import com.cnpc.shop.purchaseorder.mapper.MainMetaStatementMapper;
import com.cnpc.shop.purchaseorder.service.MainMetaStatementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 全平台结算单信息表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Service
public class MainMetaStatementServiceImpl extends ServiceImpl<MainMetaStatementMapper, MainMetaStatement> implements MainMetaStatementService {

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpStatementIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpStatementIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MainMetaStatement> statementList) {
        if (CollectionUtils.isEmpty(statementList)) {
            return;
        }
        List<String> allSourceIds = statementList.stream().map(MainMetaStatement::getSourceEcpStatementId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MainMetaStatement> list = this.list(Wrappers.<MainMetaStatement>lambdaQuery()
                .in(MainMetaStatement::getSourceEcpStatementId, allSourceIds)
                .select(MainMetaStatement::getSourceEcpStatementId, MainMetaStatement::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MainMetaStatement::getSourceEcpStatementId,
                    MainMetaStatement::getId
            ));
            // 更新数据
            List<MainMetaStatement> updateDatas = statementList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpStatementId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpStatementId()));
            });
            this.updateBatchById(updateDatas);
            statementList = statementList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpStatementId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(statementList);
    }
}
