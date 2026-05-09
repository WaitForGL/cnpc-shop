package com.cnpc.shop.purchaseorder.util;

/**
 * @author liu2Yuan
 * @date 2026/1/15 14:30
 * @description: 分页工具
 */
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.purchaseorder.vo.accountsddashboard.GrossMerchandiseVolumeVO;
import org.apache.poi.ss.formula.functions.T;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 列表假分页工具类
 */
public class PageUtils {

    /**
     * 对List进行假分页处理
     * @param list 全量数据列表
     * @param page 分页参数（pageNum、pageSize）
     * @return 分页后的Page对象
     */
    public static Page<GrossMerchandiseVolumeVO> fakePage(List<GrossMerchandiseVolumeVO> list, Page<T> page) {
        // 1. 初始化返回的分页对象
        Page<GrossMerchandiseVolumeVO> resultPage = new Page<>();

        // 2. 处理空列表（直接返回空分页）
        if (list == null || list.isEmpty()) {
            resultPage.setCurrent(page.getCurrent());
            resultPage.setSize(page.getSize());
            resultPage.setTotal(0L);
            resultPage.setRecords(Collections.emptyList());
            return resultPage;
        }

        // 3. 校验并修正分页参数（避免非法值）
        long pageNum = ObjectUtil.isNull(page.getCurrent()) || page.getCurrent() < 1L ? 1 : page.getCurrent();
        long pageSize = ObjectUtil.isNull(page.getSize()) || page.getSize() < 1 ? 10 : page.getSize();

        // 4. 计算总条数、起始索引、结束索引
        long total = list.size();
        int startIndex = ((int)pageNum - 1) * (int) pageSize;
        // 结束索引不能超过总条数，避免数组越界
//        int endIndex = Math.min(startIndex + (int) pageSize, list.size());

        // 5. 截取分页数据（若起始索引≥总条数，返回空列表）
        List<GrossMerchandiseVolumeVO> pageList;
        if (startIndex >= total) {
            pageList = Collections.emptyList();
        } else {
            pageList = list.stream()
                    .skip(startIndex) // 跳过前面的元素
                    .limit(pageSize)  // 取指定数量的元素
                    .collect(Collectors.toList());
            // 也可以用subList：pageList = list.subList(startIndex, endIndex);
        }

        // 6. 封装返回结果
        resultPage.setCurrent(pageNum);
        resultPage.setSize(pageSize);
        resultPage.setTotal(total);
        resultPage.setRecords(pageList);
        return resultPage;
    }
}