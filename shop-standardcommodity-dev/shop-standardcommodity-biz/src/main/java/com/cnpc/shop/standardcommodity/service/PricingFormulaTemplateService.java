package com.cnpc.shop.standardcommodity.service;

import com.cnpc.shop.standardcommodity.dto.SavePricingFormulaDTO;
import com.cnpc.shop.standardcommodity.dto.teamleader.ProductSelectedDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustAuditReferencePrice;
import com.cnpc.shop.standardcommodity.entity.AuditReferencePrice;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName PricingFormulaTemplateService
 * @Description 商品价格计算模型
 * @Author liu2Yuan
 * @Date 2025/2/18 14:57
 */
public interface PricingFormulaTemplateService {

    /**
     * 计算商品基准价 -- 已经弃用
     * @param needsRequestIds  需求表id
     * @return map<Long, BigDecimal><需求表id/基准价> 基准价map
     */
    Map<Long, BigDecimal> getAddedPrice(List<Long> needsRequestIds);

    /**
     * 根据参考链接计算商品基准价
     * @param savePricingFormulaDto  dto
     * @return bigDecimal
     */
    BigDecimal calculateAddedPrice(SavePricingFormulaDTO savePricingFormulaDto);

    /**
     * 保存参考链接
     * @param needRequestId  需求id
     * @param auditReferencePrices  参考价格链接
     * @return boolean
     */
    Boolean saveAuditReferencePriceList(Long needRequestId,List<AuditReferencePrice> auditReferencePrices);

    /**
     * t调价-保存参考链接
     * @param needRequestId  需求id
     * @param auditReferencePrices  参考价格链接
     * @return boolean
     */
    Boolean saveAdjustAuditReferencePriceList(Long needRequestId,List<AdjustAuditReferencePrice> auditReferencePrices);
}
