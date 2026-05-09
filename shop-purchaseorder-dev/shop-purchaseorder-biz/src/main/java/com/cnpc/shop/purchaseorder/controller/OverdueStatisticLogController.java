package com.cnpc.shop.purchaseorder.controller;

import com.cnpc.shop.purchaseorder.service.OverdueStatisticLogService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 超时订单历史统计
 *
 * @author yangmingquan
 * @date 2025-07-15 16:24:33
 */
@RestController
@AllArgsConstructor
@RequestMapping("/overduestatisticlog" )
@Api(value = "overduestatisticlog", tags = "超时订单历史统计管理")
public class OverdueStatisticLogController {

    private final OverdueStatisticLogService overdueStatisticLogService;

}
