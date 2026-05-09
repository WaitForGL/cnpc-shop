package com.cnpc.shop.workorder.service.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.workorder.entity.Holidays;
import com.cnpc.shop.workorder.mapper.HolidaysMapper;
import com.cnpc.shop.workorder.service.HolidaysService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 假期表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Service
@AllArgsConstructor
public class HolidaysServiceImpl extends ServiceImpl<HolidaysMapper, Holidays> implements HolidaysService {
    @Override
    public Map<String, Integer> queryWorkingDays(Map<String, List<LocalDate>> map) {
        List<Holidays> holidays = this.list();
        Set<LocalDate> holidayDateSet = new HashSet<>();
        if (CollectionUtils.isNotEmpty(holidays)) {
            holidayDateSet = holidays.stream().map(Holidays::getDate).collect(Collectors.toSet());
        }
        Map<String, Integer> resultMap = new HashMap<>(map.size());
        for (String code : map.keySet()) {
            List<LocalDate> localDates = map.get(code);
            LocalDate startDate = localDates.get(0);
            LocalDate endDate = localDates.get(1);
            Set<LocalDate> finalHolidayDateSet = holidayDateSet;
            List<LocalDate> datesInRange = Stream.iterate(startDate, date -> date.plusDays(1))
                    .limit(ChronoUnit.DAYS.between(startDate, endDate) + 1)
                    .filter(o -> !finalHolidayDateSet.contains(o))
                    .collect(Collectors.toList());
            resultMap.put(code, CollectionUtils.isNotEmpty(datesInRange) ? datesInRange.size() : 0);
//            resultMap.put(code, CollectionUtils.isNotEmpty(datesInRange) ? datesInRange.size() == 1 ? 0 : datesInRange.size() - 1 : 0);
        }
        return resultMap;
    }

    @Override
    public Map<String, LocalDateTime> queryWorkingLimitingDate(Map<String, LocalDateTime> limitingDateMap, int dayNumber) {
        List<Holidays> holidays = this.list();
        Set<LocalDate> holidayDateSet = new HashSet<>();
        if (CollectionUtils.isNotEmpty(holidays)) {
            holidayDateSet = holidays.stream().map(Holidays::getDate).collect(Collectors.toSet());
        }
        for (String code : limitingDateMap.keySet()) {
            LocalDateTime localDateTime = limitingDateMap.get(code);
            LocalDate localDate = localDateTime.toLocalDate();
            LocalDate afterDate = searchAfterDate(localDate, dayNumber, holidayDateSet);
            LocalDateTime newDateTime = afterDate.atTime(localDateTime.toLocalTime());
            limitingDateMap.put(code, newDateTime);
        }
        return limitingDateMap;
    }

    /**
     * 查找未来指定天数的日期，只计算工作日，排除节假日
     *
     * @param localDate 指定需要计算的日期
     * @param dayNumber 指定天数
     * @param holidayDateSet 节假日集合
     * @return 未来的日期
     */
    private LocalDate searchAfterDate(LocalDate localDate, int dayNumber, Set<LocalDate> holidayDateSet) {
        while (dayNumber > 0) {
            if (holidayDateSet.contains(localDate)) {
                localDate = localDate.plusDays(1); // 加一天
                continue;
            }
            localDate = localDate.plusDays(1); // 加一天
            dayNumber--;
        }
        return localDate;
    }
}
