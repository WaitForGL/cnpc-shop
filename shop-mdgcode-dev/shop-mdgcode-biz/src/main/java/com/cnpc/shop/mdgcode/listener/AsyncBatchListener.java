package com.cnpc.shop.mdgcode.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.mdgcode.dto.importparam.AttributiveValueImport;
import com.cnpc.shop.mdgcode.service.AttributiveValueService;

import java.util.ArrayList;
import java.util.List;

public class AsyncBatchListener extends AnalysisEventListener<AttributiveValueImport> {

    private AttributiveValueService attributiveValueService = SpringContextHolder.getBean(AttributiveValueService.class);
    private static final int BATCH_SIZE = 2000;
    private List<AttributiveValueImport> cachedList = new ArrayList<>(BATCH_SIZE);

    @Override
    public void invoke(AttributiveValueImport data, AnalysisContext context) {
        cachedList.add(data);
        if (cachedList.size() >= BATCH_SIZE) {
            attributiveValueService.saveImportData(cachedList);
            cachedList.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!cachedList.isEmpty()) {
            attributiveValueService.saveImportData(cachedList);
            cachedList.clear();
        }
    }
}