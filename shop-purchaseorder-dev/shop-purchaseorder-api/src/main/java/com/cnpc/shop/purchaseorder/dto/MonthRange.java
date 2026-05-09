package com.cnpc.shop.purchaseorder.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

/**
 * 月份范围实体
 *
 * @author LXT
 */
@Data
@AllArgsConstructor
public class MonthRange {

    private LocalDate start;
    private LocalDate end;
}