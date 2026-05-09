package com.cnpc.shop.purchaseorder.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.purchaseorder.constant.OrderConstant;
import com.cnpc.shop.purchaseorder.dto.orderimport.PurchaseOrderImport;
import com.cnpc.shop.purchaseorder.service.PurchaseOrderService;

import java.util.ArrayList;
import java.util.List;
/**
 * @author liu2Yuan
 * @date 2025/5/22 9:43
 * @description: 云梦泽订单excel解析监听
 */
public class AsyncYmzBatchListener extends AnalysisEventListener<PurchaseOrderImport> {

    private PurchaseOrderService purchaseOrderService = SpringContextHolder.getBean(PurchaseOrderService.class);
    private static final int BATCH_SIZE = 2000;
    private List<PurchaseOrderImport> cachedList = new ArrayList<>(BATCH_SIZE);

    @Override
    public void invoke(PurchaseOrderImport data, AnalysisContext context) {
        cachedList.add(data);
        if (cachedList.size() >= BATCH_SIZE) {
            purchaseOrderService.saveData(OrderConstant.DATASOURCE_YMZ,cachedList);
            cachedList.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!cachedList.isEmpty()) {
            purchaseOrderService.saveData(OrderConstant.DATASOURCE_YMZ,cachedList);
            cachedList.clear();
        }
    }
}