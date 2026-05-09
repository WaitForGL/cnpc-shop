package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cnpc.shop.standardcommodity.entity.ReferencePriceEditLog;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/10/14 17:08
 * @description: 价格链接修改记录
 */
public interface ReferencePriceEditLogService {

    List<ReferencePriceEditLog> getList(LambdaQueryWrapper<ReferencePriceEditLog> queryWrapper);
}
