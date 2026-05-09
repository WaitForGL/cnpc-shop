package com.cnpc.shop.workorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.workorder.entity.Holidays;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 假期表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
public interface HolidaysService extends IService<Holidays> {
    /**
     * 查询工作日天数
     * @param map
     * @return
     */
    Map<String, Integer> queryWorkingDays(Map<String, List<LocalDate>> map);

    /**
     * 查询指定工作日后的日期
     * @param limitingDateMap
     * @param i 工作日天数
     * @return
     */
    Map<String, LocalDateTime> queryWorkingLimitingDate(Map<String, LocalDateTime> limitingDateMap, int i);
}
