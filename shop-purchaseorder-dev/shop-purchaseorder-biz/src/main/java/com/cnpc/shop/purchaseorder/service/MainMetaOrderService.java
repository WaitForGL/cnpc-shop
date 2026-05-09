package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MainMetaOrder;

import java.util.List;

/**
 * 全平台订单
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
public interface MainMetaOrderService extends IService<MainMetaOrder> {

    /**
     * 获取订单分页
     *
     * @param page          分页参数
     * @param mainMetaOrder 查询条件
     * @return 分页
     */
    IPage<MainMetaOrder> getOrderPage(Page<MainMetaOrder> page, MainMetaOrder mainMetaOrder);

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpOrderIds);

    /**
     * 获取订单详情
     *
     * @param id 数据库id
     * @return 对象
     */
    MainMetaOrder getOrderInfo(String id);

    /**
     * 根据数据来源+id字段批量更新或新增
     *
     * @param orderList
     */
    void saveOrUpdateBatchBySourceIds(List<MainMetaOrder> orderList);
}
