package com.cnpc.shop.purchaseorder.util;

import cn.hutool.core.text.CharSequenceUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author liu2Yuan
 * @date 2025/7/25 17:37
 * @description: 日期转换工具
 */
public class DateTransformUtils {

    public static String dateTimeStrToLocalDateStr(String dateTimeStr) {
        if(CharSequenceUtil.isBlank(dateTimeStr)){
            return null;
        }
        // 定义日期时间格式器
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 解析字符串为LocalDateTime
        LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr, formatter);
        // 提取LocalDate部分
        return dateTime.toLocalDate().toString();
    }
}
