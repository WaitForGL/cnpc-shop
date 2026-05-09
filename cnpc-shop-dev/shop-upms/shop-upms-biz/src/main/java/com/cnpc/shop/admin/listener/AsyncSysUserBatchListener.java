package com.cnpc.shop.admin.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.cnpc.shop.admin.api.vo.excel.AddUserExcelImportVO;
import com.cnpc.shop.admin.service.SysUserService;
import com.cnpc.shop.common.core.util.SpringContextHolder;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/5/22 9:43
 * @description: 云梦泽订单excel解析监听
 */
public class AsyncSysUserBatchListener extends AnalysisEventListener<AddUserExcelImportVO> {

    private SysUserService sysUserService = SpringContextHolder.getBean(SysUserService.class);
    private static final int BATCH_SIZE = 200;
    private List<AddUserExcelImportVO> cachedList = new ArrayList<>(BATCH_SIZE);

    @Override
    public void invoke(AddUserExcelImportVO data, AnalysisContext context) {
        cachedList.add(data);
        if (cachedList.size() >= BATCH_SIZE) {
            sysUserService.batchAddUsers(cachedList);
            cachedList.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!cachedList.isEmpty()) {
            sysUserService.batchAddUsers(cachedList);
            cachedList.clear();
        }
    }
}