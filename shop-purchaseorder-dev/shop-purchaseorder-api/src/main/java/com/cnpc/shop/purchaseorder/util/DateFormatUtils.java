package com.cnpc.shop.purchaseorder.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

public class DateFormatUtils {
    static DateTimeFormatter SLASH_FORMATTER = new DateTimeFormatterBuilder()
            .appendPattern("yyyy/")
            .appendValue(ChronoField.MONTH_OF_YEAR, 1, 2, java.time.format.SignStyle.NOT_NEGATIVE)
            .appendPattern("/")
            .appendValue(ChronoField.DAY_OF_MONTH, 1, 2, java.time.format.SignStyle.NOT_NEGATIVE)
            .toFormatter();

    static DateTimeFormatter ROD_FORMATTER = new DateTimeFormatterBuilder()
            .appendPattern("yyyy-")
            .appendValue(ChronoField.MONTH_OF_YEAR, 1, 2, java.time.format.SignStyle.NOT_NEGATIVE)
            .appendPattern("-")
            .appendValue(ChronoField.DAY_OF_MONTH, 1, 2, java.time.format.SignStyle.NOT_NEGATIVE)
            .toFormatter();


    public static LocalDate getDate(String dateStr) {
        // 构建灵活的日期格式解析器（支持一位数的月/日）
        LocalDate date = null;
        try {
            date = LocalDate.parse(dateStr, SLASH_FORMATTER);
        } catch (Exception e) {
            try {
                date = LocalDate.parse(dateStr, ROD_FORMATTER);
            } catch (Exception ignored) {
            }
        }
        return date;
    }
}