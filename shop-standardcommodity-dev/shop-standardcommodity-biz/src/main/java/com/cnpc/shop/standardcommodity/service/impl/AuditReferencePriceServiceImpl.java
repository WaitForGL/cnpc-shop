package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.entity.AuditReferencePrice;
import com.cnpc.shop.standardcommodity.mapper.AuditReferencePriceMapper;
import com.cnpc.shop.standardcommodity.service.AuditReferencePriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author liu2Yuan
 * @date 2025/10/14 19:26
 * @description: 定价链接
 */
@Service
@RequiredArgsConstructor
public class AuditReferencePriceServiceImpl extends ServiceImpl<AuditReferencePriceMapper, AuditReferencePrice> implements AuditReferencePriceService {
}
