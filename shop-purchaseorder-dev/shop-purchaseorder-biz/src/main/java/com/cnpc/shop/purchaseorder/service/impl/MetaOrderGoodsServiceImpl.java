package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.*;
import com.cnpc.shop.purchaseorder.mapper.MainMetaOrderMapper;
import com.cnpc.shop.purchaseorder.mapper.MetaAfterSalesOrderGoodsMapper;
import com.cnpc.shop.purchaseorder.mapper.MetaLogisticsGoodsMapper;
import com.cnpc.shop.purchaseorder.mapper.MetaOrderGoodsMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsPurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.service.MetaOrderGoodsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单商品信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MetaOrderGoodsServiceImpl extends ServiceImpl<MetaOrderGoodsMapper, MetaOrderGoods> implements MetaOrderGoodsService {

    private final EsPurchaseOrderMapper esPurchaseOrderMapper;

    private final MainMetaOrderMapper mainMetaOrderMapper;

    private final MetaLogisticsGoodsMapper metaLogisticsGoodsMapper;

    private final MetaAfterSalesOrderGoodsMapper metaAfterSalesOrderGoodsMapper;

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpOrderGoodsIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpOrderGoodsIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MetaOrderGoods> metaOrderGoodsList) {
        if (CollectionUtils.isEmpty(metaOrderGoodsList)) {
            return;
        }
        List<String> allSourceIds = metaOrderGoodsList.stream().map(MetaOrderGoods::getSourceEcpOrderGoodsId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MetaOrderGoods> list = this.list(Wrappers.<MetaOrderGoods>lambdaQuery()
                .in(MetaOrderGoods::getSourceEcpOrderGoodsId, allSourceIds)
                .select(MetaOrderGoods::getSourceEcpOrderGoodsId, MetaOrderGoods::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MetaOrderGoods::getSourceEcpOrderGoodsId,
                    MetaOrderGoods::getId
            ));
            // 更新数据
            List<MetaOrderGoods> updateDatas = metaOrderGoodsList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpOrderGoodsId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpOrderGoodsId()));
            });
            this.updateBatchById(updateDatas);
            metaOrderGoodsList = metaOrderGoodsList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpOrderGoodsId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(metaOrderGoodsList);
    }

    @Override
    public List<MetaOrderGoods> getGoodsList(String sourceEcpOrderNo) {
        //查询
        List<MetaOrderGoods> list = this.list(Wrappers.<MetaOrderGoods>lambdaQuery()
                .eq(MetaOrderGoods::getSourceEcpOrderNo, sourceEcpOrderNo));
        //校验空
        if(ObjectUtil.isEmpty(list)){
            return new ArrayList<>();
        }
        //查询物流轨迹表 根据订单号和itemCode查询
//        List<String> itemCodes = list.stream().filter(e -> ObjectUtil.isNotEmpty(e.getItemCode())).map(MetaOrderGoods::getItemCode).collect(Collectors.toList());
        List<String> skus = list.stream().filter(e -> ObjectUtil.isNotEmpty(e.getGoodsSku())).map(MetaOrderGoods::getGoodsSku).collect(Collectors.toList());
        //拿到对应订单号
        String sourceEcpOrder = list.get(0).getSourceEcpOrderNo();
        //拿到对应物流每个商品已发货数量
        Map<String, Integer> itemCodeQuantityMap = null;
        //拿到退换货对应每个商品已退换货数量
        Map<String, Integer> afterSalesOrderGoodsMap = null;
        if(ObjectUtil.isNotEmpty(skus)){
            //构建物流轨迹Map
            itemCodeQuantityMap = buildMetaLogisticsGoods(skus,sourceEcpOrder);
            //构建退换货数量
            afterSalesOrderGoodsMap = buildAfterSalesOrderGoods(skus,sourceEcpOrder);

        }


 /*       String result = null;
        // 先判断字符串是否为空，避免空指针异常
        if (sourceEcpOrder != null) {
            // 找到第一个下划线的位置（若不存在，返回-1）
            int underlineIndex = sourceEcpOrder.indexOf("_");
            // 截取结果：若有下划线，取0到下划线位置的子串；若无，返回原字符串
            result = (underlineIndex != -1) ? sourceEcpOrder.substring(0, underlineIndex) : sourceEcpOrder;
            // 输出结果
            System.out.println("截取后的数据：" + result);
        } else {
            // 处理字符串为空的情况（如返回空或提示）
            System.out.println("源字符串为空");
        }*/
        //拿到对应中石油订单号
        MainMetaOrder order = mainMetaOrderMapper.selectOne(Wrappers.<MainMetaOrder>lambdaQuery()
                .eq(MainMetaOrder::getSourceEcpOrderNo, sourceEcpOrder)
                .last("LIMIT 1")
        );

        //从es查询品牌规格等信息
//        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
//        wrapper.eq(EsPurchaseOrder::getPurchaseOrderNo, order.getPurchaseOrderNo());
//        wrapper.in(EsPurchaseOrder::getMaterialCode,itemCodes);
//        List<EsPurchaseOrder> esPurchaseOrders = esPurchaseOrderMapper.selectList(wrapper);
//        // 转换逻辑：key为materialCode，重复时保留第一个出现的对象
//        Map<String, EsPurchaseOrder> materialOrderMap = esPurchaseOrders == null ? new HashMap<>() :
//                esPurchaseOrders.stream()
//                        .collect(Collectors.toMap(
//                                // key映射：获取对象的materialCode作为key
//                                EsPurchaseOrder::getMaterialCode,
//                                // value映射：直接使用对象本身作为value
//                                orderEntity -> orderEntity,
//                                // 合并函数：当key重复时，保留已存在的value（即第一个出现的对象）
//                                (existingValue, newValue) -> existingValue
//                        ));
        //处理数据
            for (MetaOrderGoods metaOrderGoods : list) {
                //处理数据
//                buildEsPurchaseOrder(metaOrderGoods,materialOrderMap,itemCodeQuantityMap,afterSalesOrderGoodsMap);
                buildEsPurchaseOrder(metaOrderGoods,null,itemCodeQuantityMap,afterSalesOrderGoodsMap);
            }

        return list;
    }

    private Map<String, Integer> buildAfterSalesOrderGoods(List<String> skus, String sourceEcpOrder) {

        //定义返回类型
        Map<String, Integer> afterSalesOrderGoodsMap;
        List<MetaAfterSalesOrderGoods> metaLogisticsGoods = metaAfterSalesOrderGoodsMapper.selectList(Wrappers.<MetaAfterSalesOrderGoods>lambdaQuery()
                .in(MetaAfterSalesOrderGoods::getGoodsSku, skus)
                .eq(MetaAfterSalesOrderGoods::getSourceEcpSalesOrderNo,sourceEcpOrder)
        );
        if(ObjectUtil.isNotEmpty(metaLogisticsGoods)){
            // 处理列表可能为null的情况，直接使用stream处理
            afterSalesOrderGoodsMap = metaLogisticsGoods
                    .stream()
                    // 过滤itemCode为null的元素
                    .filter(goods -> goods.getGoodsSku() != null)
                    .collect(Collectors.groupingBy(
                            MetaAfterSalesOrderGoods::getGoodsSku,  // 按itemCode分组
                            Collectors.summingInt(goods -> {
                                // 处理goodsNumber为null的情况，默认为0
                                Integer num = goods.getGoodsNum();
                                return num != null ? num : 0;
                            })
                    ));
        }else{
            return new HashMap<>();
        }

        return afterSalesOrderGoodsMap;
    }

    private Map<String, Integer> buildMetaLogisticsGoods(List<String> skus,String sourceEcpOrder) {
        //定义返回类型
        Map<String, Integer> itemCodeQuantityMap;
        List<MetaLogisticsGoods> metaLogisticsGoods = metaLogisticsGoodsMapper.selectList(Wrappers.<MetaLogisticsGoods>lambdaQuery()
                .in(MetaLogisticsGoods::getGoodsSku, skus)
                .eq(MetaLogisticsGoods::getSourceEcpLogisticsNo,sourceEcpOrder)
        );
        if(ObjectUtil.isNotEmpty(metaLogisticsGoods)){
            // 处理列表可能为null的情况，直接使用stream处理
            itemCodeQuantityMap = metaLogisticsGoods
                    .stream()
                    // 过滤itemCode为null的元素
                    .filter(goods -> goods.getGoodsSku() != null)
                    .collect(Collectors.groupingBy(
                            MetaLogisticsGoods::getGoodsSku,  // 按itemCode分组
                            Collectors.summingInt(goods -> {
                                // 处理goodsNumber为null的情况，默认为0
                                Integer num = goods.getGoodsNumber();
                                return num != null ? num : 0;
                            })
                    ));
        }else{
            return new HashMap<>();
        }

        return itemCodeQuantityMap;
    }

    private void buildEsPurchaseOrder(MetaOrderGoods metaOrderGoods, Map<String, EsPurchaseOrder> materialOrderMap,Map<String, Integer> itemCodeQuantityMap,Map<String, Integer> afterSalesOrderGoodsMap) {
        //拿到对应商品名称
        if(ObjectUtil.isNotEmpty(metaOrderGoods) && ObjectUtil.isNotEmpty(metaOrderGoods.getGoodsSku())){
//            if (ObjectUtils.isNotEmpty(materialOrderMap)) {
//                EsPurchaseOrder esPurchaseOrder = materialOrderMap.get(metaOrderGoods.getItemCode());
////                //设置商品名称
////                if(ObjectUtil.isNotEmpty(esPurchaseOrder) && ObjectUtil.isEmpty(metaOrderGoods.getGoodsName())){
////                    //设置商品规格
////                    metaOrderGoods.setMaterialDescription(esPurchaseOrder.getMaterialDescription());
////                    //设置物料编码
////                    metaOrderGoods.setMaterialCode(esPurchaseOrder.getMaterialCode());
////                }
////                //设置单位
////                if(ObjectUtil.isNotEmpty(esPurchaseOrder)){
////                    //设置单位
////                    metaOrderGoods.setMeasurementUnit(esPurchaseOrder.getMeasurementUnit()==null?"":esPurchaseOrder.getMeasurementUnit());
////                }
//            }
            //设置已发货数量
            if(ObjectUtil.isNotEmpty(itemCodeQuantityMap) && ObjectUtil.isNotEmpty(itemCodeQuantityMap.get(metaOrderGoods.getGoodsSku()))){
                Integer integer = itemCodeQuantityMap.get(metaOrderGoods.getGoodsSku());
                //已发货数量
                metaOrderGoods.setShippedQuantity(integer);
            }
            //设置退换货数量
            if(ObjectUtil.isNotEmpty(afterSalesOrderGoodsMap) && ObjectUtil.isNotEmpty(afterSalesOrderGoodsMap.get(metaOrderGoods.getGoodsSku()))){
                Integer returnedQuantity = afterSalesOrderGoodsMap.get(metaOrderGoods.getGoodsSku());
                metaOrderGoods.setReturnedQuantity(returnedQuantity);
            }
            // 设置待发货数量
            //订单数量
            int goodsNumber = ObjectUtil.isEmpty(metaOrderGoods.getGoodsNumber())?0:metaOrderGoods.getGoodsNumber();
            // 待发货数量 = 订单数量 - 已发货数量
            int pendingShipmentQuantity = goodsNumber - (ObjectUtils.isNotEmpty(metaOrderGoods.getShippedQuantity()) ? metaOrderGoods.getShippedQuantity() : 0);
            // 设置待发货数量（确保结果不为负数，可根据业务需求决定是否保留此判断）
            metaOrderGoods.setPendingShipmentQuantity (Math.max (pendingShipmentQuantity, 0));
        }
    }
}