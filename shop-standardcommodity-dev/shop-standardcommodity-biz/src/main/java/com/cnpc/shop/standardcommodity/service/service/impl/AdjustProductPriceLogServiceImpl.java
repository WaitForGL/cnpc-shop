package com.cnpc.shop.standardcommodity.service.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.entity.AdjustProductPriceLog;
import com.cnpc.shop.standardcommodity.mapper.AdjustProductPriceLogMapper;
import com.cnpc.shop.standardcommodity.service.service.AdjustProductPriceLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 商品调价价格变更表
 *
 * @author yangmingquan
 * @date 2025-08-15 13:39:27
 */
@Service
@RequiredArgsConstructor
public class AdjustProductPriceLogServiceImpl extends ServiceImpl<AdjustProductPriceLogMapper, AdjustProductPriceLog> implements AdjustProductPriceLogService {

}
