package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.OverduePurchaseEditLog;
import com.cnpc.shop.purchaseorder.query.overdueeditlog.OverduePurchaseEditLogQuery;

import java.util.List;

/**
 * 超时订单超时原因修改记录
 *
 * @author yangmingquan
 * @date 2025-07-10 15:23:32
 */
public interface OverduePurchaseEditLogService extends IService<OverduePurchaseEditLog> {

    List<OverduePurchaseEditLog> getList(OverduePurchaseEditLogQuery query);

    Page<OverduePurchaseEditLog> getPage(Page<OverduePurchaseEditLog> page, OverduePurchaseEditLogQuery query);
}
