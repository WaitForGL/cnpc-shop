package com.cnpc.shop.mdgcode.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.mdgcode.dto.importparam.CategoryEcSignExportVO;
import com.cnpc.shop.mdgcode.service.CategoryManageService;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/6/25 15:11
 * @description: 电商目标标识监听
 */
public class NonProductiveListener extends AnalysisEventListener<CategoryEcSignExportVO> {
    private CategoryManageService categoryManageService = SpringContextHolder.getBean(CategoryManageService.class);
    private static final int BATCH_SIZE = 2000;
    private List<CategoryEcSignExportVO> cachedList = new ArrayList<>(BATCH_SIZE);

    @Override
    public void invoke(CategoryEcSignExportVO data, AnalysisContext context) {
        cachedList.add(data);
        if (cachedList.size() >= BATCH_SIZE) {
            categoryManageService.editNonProductiveList(cachedList);
            cachedList.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!cachedList.isEmpty()) {
            categoryManageService.editNonProductiveList(cachedList);
            cachedList.clear();
        }
    }
}
