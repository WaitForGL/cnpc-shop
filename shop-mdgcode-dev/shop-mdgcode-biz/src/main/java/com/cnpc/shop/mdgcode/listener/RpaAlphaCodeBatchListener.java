package com.cnpc.shop.mdgcode.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.mdgcode.service.AlphaCodeManageService;
import com.cnpc.shop.mdgcode.vo.alphacode.AlphaCodeImport;

import java.util.ArrayList;
import java.util.List;

public class RpaAlphaCodeBatchListener extends AnalysisEventListener<AlphaCodeImport> {

    private AlphaCodeManageService alphaCodeManageService = SpringContextHolder.getBean(AlphaCodeManageService.class);
    private static final int BATCH_SIZE = 2000;
    private List<AlphaCodeImport> cachedList = new ArrayList<>(BATCH_SIZE);

    @Override
    public void invoke(AlphaCodeImport data, AnalysisContext context) {
        cachedList.add(data);
        if (cachedList.size() >= BATCH_SIZE) {
            alphaCodeManageService.saveAlphaCodeRpa(cachedList);
            cachedList.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!cachedList.isEmpty()) {
            alphaCodeManageService.saveAlphaCodeRpa(cachedList);
            cachedList.clear();
        }
    }
}