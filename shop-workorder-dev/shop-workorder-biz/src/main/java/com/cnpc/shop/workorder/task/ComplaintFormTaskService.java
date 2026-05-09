package com.cnpc.shop.workorder.task;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.workorder.entity.Holidays;
import com.cnpc.shop.workorder.entity.WorkOrder;
import com.cnpc.shop.workorder.enums.OrderTypeEnum;
import com.cnpc.shop.workorder.enums.WorkOrderStatusEnum;
import com.cnpc.shop.workorder.service.HolidaysService;
import com.cnpc.shop.workorder.service.WorkOrderService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
@AllArgsConstructor
public class ComplaintFormTaskService {

    private final HolidaysService holidaysService;

    private final WorkOrderService workOrderService;

    /**
     * 每分钟执行，判断当前日期与诉求生效日期是否>=五天，是则改变状态。投诉单根据日期轮询，如果执行日期已经过了五个工作日，则即为投诉单转为正式投诉单。
     */
    @XxlJob("pollingComplaintOrderDates")
    public void pollingComplaintOrderDates() {
        // 获取当前日期
        LocalDate today = LocalDate.now();
        XxlJobHelper.log(today + "投诉单日期轮询开始！");
        // 获取年份
        int todayYear = today.getYear();
        // 计算上一年的年份（当前年份 - 1）
        int lastYear = today.getYear() - 1;
        // 查询近两年的节假日
        List<Holidays> holidays = holidaysService.list(Wrappers.<Holidays>lambdaQuery()
                .in(Holidays::getYear, String.valueOf(todayYear), String.valueOf(lastYear))
        );
        if (CollectionUtils.isEmpty(holidays)) {
            throw new ValidateCodeException("节假日记录为空！");
        }
        Set<LocalDate> holidayDateSet = holidays.stream().map(Holidays::getDate).collect(Collectors.toSet());
        // 当前时间 往前推五个工作日
        LocalDate comparisonDate = null;
        int num = 0;
        // 如果找到了比较日期，也就是当前时间的前五个工作日的日期，则退出循环
        while (num < 5) {
            // 获取今天的前一天的日期
            today = today.minusDays(1);
            // 判断日期是不是节假日
            if (holidayDateSet.contains(today)) {
                continue;
            }
            comparisonDate = today;
            // 不是节假日，则num + 1
            num++;
        }
        workOrderService.transferFormalComplaint(comparisonDate);
        XxlJobHelper.log(today + "投诉单日期轮询处理结束！");
    }

    /**
     * 每日凌晨执行，提报问题解决完成，发起让用户确认时，如果用户没有确认2个工作日系统自动确认
     */
    @XxlJob("workOrderSystemAutoConfirm")
    public void workOrderSystemAutoConfirm() {
        workOrderService.workOrderSystemAutoConfirm();
    }
}