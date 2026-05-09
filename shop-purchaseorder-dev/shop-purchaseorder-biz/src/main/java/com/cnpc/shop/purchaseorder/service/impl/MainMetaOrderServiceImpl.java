package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import com.cnpc.shop.purchaseorder.entity.MainMetaOrder;
import com.cnpc.shop.purchaseorder.mapper.MainMetaOrderMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsPurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.service.MainMetaOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 全平台订单
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MainMetaOrderServiceImpl extends ServiceImpl<MainMetaOrderMapper, MainMetaOrder> implements MainMetaOrderService {

    private final EsPurchaseOrderMapper esPurchaseOrderMapper;

    @Override
    public IPage<MainMetaOrder> getOrderPage(Page<MainMetaOrder> page, MainMetaOrder mainMetaOrder) {
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        IPage<MainMetaOrder> pages = this.page(page, Wrappers.<MainMetaOrder>lambdaQuery()
                .eq(ObjectUtil.isNotEmpty(mainMetaOrder.getEcpOrderId()), MainMetaOrder::getEcpOrderId, mainMetaOrder.getEcpOrderId())
                .like(ObjectUtil.isNotEmpty(mainMetaOrder.getPurchaseOrderNo()), MainMetaOrder::getPurchaseOrderNo, mainMetaOrder.getPurchaseOrderNo())
                .like(ObjectUtil.isNotEmpty(mainMetaOrder.getOrderNumber()), MainMetaOrder::getOrderNumber, mainMetaOrder.getOrderNumber())
                .like(ObjectUtil.isNotEmpty(mainMetaOrder.getDataSource()), MainMetaOrder::getDataSource, mainMetaOrder.getDataSource())
                .like(ObjectUtil.isNotEmpty(mainMetaOrder.getRegionalCorporationName()), MainMetaOrder::getRegionalCorporationName, mainMetaOrder.getRegionalCorporationName())
                .ge(ObjectUtil.isNotEmpty(mainMetaOrder.getStartTime()), MainMetaOrder::getOrderTime, mainMetaOrder.getStartTime())
                .le(ObjectUtil.isNotEmpty(mainMetaOrder.getEndTime()), MainMetaOrder::getOrderTime, mainMetaOrder.getEndTime())
                .like(ObjectUtil.isNotEmpty(mainMetaOrder.getOrderPlacer()), MainMetaOrder::getOrderPlacer, mainMetaOrder.getOrderPlacer())
                .eq(ObjectUtil.isNotEmpty(mainMetaOrder.getOrderStatus()), MainMetaOrder::getOrderStatus, mainMetaOrder.getOrderStatus())
                .between(ObjectUtils.isNotEmpty(mainMetaOrder.getStartTime()) && ObjectUtils.isNotEmpty(mainMetaOrder.getEndTime()),
                        MainMetaOrder::getConfirmOrderTime, mainMetaOrder.getStartTime(), mainMetaOrder.getEndTime())
                .orderByDesc(MainMetaOrder::getConfirmOrderTime)
        );
        //拼接从es带来的数据
        List<MainMetaOrder> orderList = pages.getRecords();
        List<String> orderNoList = orderList.stream().map(MainMetaOrder::getPurchaseOrderNo).filter(ObjectUtil::isNotEmpty).collect(Collectors.toList());
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.in(EsPurchaseOrder::getPurchaseOrderNo, orderNoList);
//        List<EsPurchaseOrder> esPurchaseOrders = esPurchaseOrderMapper.selectList(wrapper);
//        Map<String, List<EsPurchaseOrder>> orderNoMap = esPurchaseOrders.stream().collect(Collectors.groupingBy(EsPurchaseOrder::getPurchaseOrderNo));
//        orderList.forEach(order -> {
//            List<EsPurchaseOrder> esPurchaseOrderList = orderNoMap.get(order.getPurchaseOrderNo());
//            if (ObjectUtil.isNotEmpty(esPurchaseOrderList)) {
//                order.setRegionalCorporationId(esPurchaseOrderList.stream().map(EsPurchaseOrder::getRegionCompany).distinct().collect(Collectors.joining(",")));
//                order.setRegionalCorporationName(esPurchaseOrderList.stream().map(EsPurchaseOrder::getRegionCompanyName).distinct().collect(Collectors.joining(",")));
//                order.setOrderPlacer(esPurchaseOrderList.stream().map(EsPurchaseOrder::getCreator).distinct().collect(Collectors.joining(",")));
//                order.setOrderTimeString(esPurchaseOrderList.stream().map(esPurchaseOrder -> esPurchaseOrder.getOrderCreationDate().format(formatter)).distinct().collect(Collectors.joining(",")));
//                // 供应商编码
//                order.setSupplierCode(esPurchaseOrderList.get(0).getSupplierCode());
//                // 供应商名称
//                order.setSupplierName(esPurchaseOrderList.get(0).getSupplierName());
//            }
//        });
        pages.setRecords(orderList);
        return pages;
    }

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpOrderIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpOrderIds);
    }

    @Override
    public MainMetaOrder getOrderInfo(String id) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        MainMetaOrder mainMetaOrder = this.getById(id);
        if (ObjectUtil.isNotEmpty(mainMetaOrder.getPurchaseOrderNo())) {
            LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
            wrapper.eq(EsPurchaseOrder::getPurchaseOrderNo, mainMetaOrder.getPurchaseOrderNo());
            List<EsPurchaseOrder> esPurchaseOrders = esPurchaseOrderMapper.selectList(wrapper);
            if (ObjectUtil.isNotEmpty(esPurchaseOrders)) {
                mainMetaOrder.setRegionalCorporationId(esPurchaseOrders.stream().map(EsPurchaseOrder::getRegionCompany).distinct().collect(Collectors.joining(",")));
                mainMetaOrder.setRegionalCorporationName(esPurchaseOrders.stream().map(EsPurchaseOrder::getRegionCompanyName).distinct().collect(Collectors.joining(",")));
                mainMetaOrder.setOrderPlacer(esPurchaseOrders.stream().map(EsPurchaseOrder::getCreator).distinct().collect(Collectors.joining(",")));
                mainMetaOrder.setOrderTimeString(esPurchaseOrders.stream().map(esPurchaseOrder -> esPurchaseOrder.getOrderCreationDate().format(formatter)).distinct().collect(Collectors.joining(",")));
            }
        }
        return mainMetaOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MainMetaOrder> orderList) {
        if (CollectionUtils.isEmpty(orderList)) {
            return;
        }
        List<String> allSourceIds = orderList.stream().map(MainMetaOrder::getSourceEcpOrderId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MainMetaOrder> list = this.list(Wrappers.<MainMetaOrder>lambdaQuery()
                .in(MainMetaOrder::getSourceEcpOrderId, allSourceIds)
                .select(MainMetaOrder::getSourceEcpOrderId, MainMetaOrder::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MainMetaOrder::getSourceEcpOrderId,
                    MainMetaOrder::getId
            ));
            // 更新数据
            List<MainMetaOrder> updateDatas = orderList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpOrderId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpOrderId()));
            });
            this.updateBatchById(updateDatas);
            orderList = orderList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpOrderId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(orderList);
    }
}