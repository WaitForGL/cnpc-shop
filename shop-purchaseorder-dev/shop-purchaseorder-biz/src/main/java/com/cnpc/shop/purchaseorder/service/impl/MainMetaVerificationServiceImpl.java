package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.MainMetaOrder;
import com.cnpc.shop.purchaseorder.entity.MainMetaVerification;
import com.cnpc.shop.purchaseorder.entity.MetaVerificationFlow;
import com.cnpc.shop.purchaseorder.mapper.MainMetaOrderMapper;
import com.cnpc.shop.purchaseorder.mapper.MainMetaVerificationMapper;
import com.cnpc.shop.purchaseorder.mapper.MetaVerificationFlowMapper;
import com.cnpc.shop.purchaseorder.service.MainMetaVerificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单核销主表
 *
 * @author yangmingquan
 * @date 2025-06-20 10:04:06
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MainMetaVerificationServiceImpl extends ServiceImpl<MainMetaVerificationMapper, MainMetaVerification> implements MainMetaVerificationService {

    /**
     * 对账流水
     */
    private final MetaVerificationFlowMapper metaVerificationFlowMapper;
    private final MainMetaOrderMapper mainMetaOrderMapper;

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpVerificationIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpVerificationIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MainMetaVerification> metaVerificationList) {
        if (CollectionUtils.isEmpty(metaVerificationList)) {
            return;
        }
        List<String> allSourceIds = metaVerificationList.stream().map(MainMetaVerification::getSourceEcpVerificationId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MainMetaVerification> list = this.list(Wrappers.<MainMetaVerification>lambdaQuery()
                .in(MainMetaVerification::getSourceEcpVerificationId, allSourceIds)
                .select(MainMetaVerification::getSourceEcpVerificationId, MainMetaVerification::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MainMetaVerification::getSourceEcpVerificationId,
                    MainMetaVerification::getId
            ));
            // 更新数据
            List<MainMetaVerification> updateDatas = metaVerificationList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpVerificationId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpVerificationId()));
            });
            this.updateBatchById(updateDatas);
            metaVerificationList = metaVerificationList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpVerificationId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(metaVerificationList);
    }

    @Override
    public List<MainMetaVerification> getVerificationInfoList(String esOrderNumber) {
        //拿到所有的数据
        List<MainMetaVerification> list = this.list(Wrappers.<MainMetaVerification>lambdaQuery()
                .like(MainMetaVerification::getOrderNumbers, esOrderNumber));
        //校验空
        if(ObjectUtil.isEmpty(list)){
            return new ArrayList<>();
        }
        //根据订单编号查询子项信息
        List<String> associatedIdentifierList = list.stream().map(MainMetaVerification::getAssociatedIdentifier).collect(Collectors.toList());
        Map<String, List<MetaVerificationFlow>> verificationFlowMap;
        if(ObjectUtil.isNotEmpty(associatedIdentifierList)){
            //查询子项表
            List<MetaVerificationFlow> metaVerificationFlows = metaVerificationFlowMapper.selectList(Wrappers.<MetaVerificationFlow>lambdaQuery()
                    .in(MetaVerificationFlow::getSourceEcpVerificationNo, associatedIdentifierList)
            );
            //根据订单号转Map
            if(ObjectUtil.isNotEmpty(metaVerificationFlows)){
                verificationFlowMap = metaVerificationFlows.stream()
                        //过滤掉sourceEcpVerificationNo为null或空字符串的记录
                        .filter(flow -> flow.getSourceEcpVerificationNo() != null
                                && !flow.getSourceEcpVerificationNo().trim().isEmpty())
                        //按sourceEcpVerificationNo分组
                        .collect(Collectors.groupingBy(MetaVerificationFlow::getSourceEcpVerificationNo));
            } else {
                verificationFlowMap = null;
            }
        } else {
            verificationFlowMap = null;
        }
        list.forEach(e ->{
            //处理银行流水信息
            buildMetaVerificationFlows(e,verificationFlowMap);
        });
        //查询订单
        MainMetaOrder mainMetaOrder = mainMetaOrderMapper.selectOne(Wrappers.<MainMetaOrder>lambdaQuery()
                .eq(MainMetaOrder::getSourceEcpOrderNo, esOrderNumber)
                .last(" limit 1 ")
        );
        if(ObjectUtil.isNotNull(mainMetaOrder)){
            list.forEach( l -> {
                if(ObjectUtil.isNull(l.getWriteOffStatus())){
                    l.setWriteOffStatus(mainMetaOrder.getCheckinStatus());
                }
                if(ObjectUtil.isNull(l.getWriteOffStatus())){
                    if(ObjectUtil.isNotNull(l.getVerifiableAmount())&&l.getVerifiableAmount().compareTo(BigDecimal.ZERO)>0){
                        l.setWriteOffStatus("1");
                    }else {
                        l.setWriteOffStatus("0");
                    }
                }
                //来款金额合计
                BigDecimal backAmount = l.getMetaVerificationFlows().stream().map(MetaVerificationFlow::getAllAmount).filter(ObjectUtil::isNotNull).reduce(BigDecimal.ZERO, BigDecimal::add);
                //已核销金额
                if(ObjectUtil.isNull(l.getVerifiableAmount())){
                    l.setVerifiableAmount(BigDecimal.ZERO);
                }
                l.setCheckableAmount(backAmount.subtract(l.getVerifiableAmount()).setScale(2, RoundingMode.HALF_UP));
            });
        }
        return list;
    }

    private void buildMetaVerificationFlows(MainMetaVerification e, Map<String, List<MetaVerificationFlow>> verificationFlowMap) {
        if(ObjectUtil.isNotEmpty(verificationFlowMap) && ObjectUtil.isNotEmpty(verificationFlowMap.get(e.getAssociatedIdentifier()))){
            List<MetaVerificationFlow> metaVerificationFlows = verificationFlowMap.get(e.getAssociatedIdentifier());
            e.setMetaVerificationFlows(metaVerificationFlows);
        }
    }
}
