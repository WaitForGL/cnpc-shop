package com.cnpc.shop.mdgcode.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.mdgcode.dto.importparam.RpaAttributiveImport;
import com.cnpc.shop.mdgcode.service.AttributiveService;

import java.util.ArrayList;
import java.util.List;

public class RpaAsyncBatchListener extends AnalysisEventListener<RpaAttributiveImport> {

    private AttributiveService attributiveService = SpringContextHolder.getBean(AttributiveService.class);
    private static final int BATCH_SIZE = 2000;
    private List<RpaAttributiveImport> cachedList = new ArrayList<>(BATCH_SIZE);

    @Override
    public void invoke(RpaAttributiveImport data, AnalysisContext context) {
        cachedList.add(data);
        if (cachedList.size() >= BATCH_SIZE) {
            attributiveService.saveAttributiveRpa(cachedList);
            cachedList.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!cachedList.isEmpty()) {
            attributiveService.saveAttributiveRpa(cachedList);
            cachedList.clear();
        }
    }
}