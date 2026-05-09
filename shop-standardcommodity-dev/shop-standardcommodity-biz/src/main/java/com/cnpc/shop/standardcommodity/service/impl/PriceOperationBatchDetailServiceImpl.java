package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.entity.PriceOperationBatchDetail;
import com.cnpc.shop.standardcommodity.mapper.PriceOperationBatchDetailMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 定价/调价批次商品详情表
 *
 * @author yangmingquan
 * @date 2024-12-14 16:46:03
 */
@Service
@RequiredArgsConstructor
public class PriceOperationBatchDetailServiceImpl extends ServiceImpl<PriceOperationBatchDetailMapper, PriceOperationBatchDetail> implements IService<PriceOperationBatchDetail> {

}
