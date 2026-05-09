package com.cnpc.shop.purchaseorder.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.MetaVerificationFlow;
import com.cnpc.shop.purchaseorder.mapper.MetaVerificationFlowMapper;
import com.cnpc.shop.purchaseorder.service.MetaVerificationFlowService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单核销流水表
 *
 * @author yangmingquan
 * @date 2025-06-20 10:04:06
 */
@Service
public class MetaVerificationFlowServiceImpl extends ServiceImpl<MetaVerificationFlowMapper, MetaVerificationFlow> implements MetaVerificationFlowService {

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpVerificationFlowIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpVerificationFlowIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MetaVerificationFlow> verificationFlowList) {
        if (CollectionUtils.isEmpty(verificationFlowList)) {
            return;
        }
        List<String> allSourceIds = verificationFlowList.stream().map(MetaVerificationFlow::getSourceEcpVerificationFlowId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MetaVerificationFlow> list = this.list(Wrappers.<MetaVerificationFlow>lambdaQuery()
                .in(MetaVerificationFlow::getSourceEcpVerificationFlowId, allSourceIds)
                .select(MetaVerificationFlow::getSourceEcpVerificationFlowId, MetaVerificationFlow::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MetaVerificationFlow::getSourceEcpVerificationFlowId,
                    MetaVerificationFlow::getId
            ));
            // 更新数据
            List<MetaVerificationFlow> updateDatas = verificationFlowList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpVerificationFlowId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpVerificationFlowId()));
            });
            this.updateBatchById(updateDatas);
            verificationFlowList = verificationFlowList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpVerificationFlowId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(verificationFlowList);
    }
}
