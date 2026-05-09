package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.api.feign.RemoteMdgCategoryWeightService;
import com.cnpc.shop.mdgcode.entity.MdgCategoryWeight;
import com.cnpc.shop.standardcommodity.dto.SavePricingFormulaDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustAuditReferencePrice;
import com.cnpc.shop.standardcommodity.entity.AuditReferencePrice;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.mapper.AdjustAuditReferencePriceMapper;
import com.cnpc.shop.standardcommodity.mapper.AuditReferencePriceMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.service.AuditReferencePriceService;
import com.cnpc.shop.standardcommodity.service.PricingFormulaTemplateService;
import com.cnpc.shop.standardcommodity.util.CalculateUtil;
import com.cnpc.shop.standardcommodity.util.MyStringUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
  *@ClassName PricingFormulaTemplateServiceImpl
  *@Description 商品定价计算
  *@Author liu2Yuan
  *@Date 2025/2/18 14:58
  */
@Service
@RequiredArgsConstructor
public class PricingFormulaTemplateServiceImpl implements PricingFormulaTemplateService {

    //历史品名权重
    private static final String WEIGHT_TYPE_HISTORY = "1";
    //品名关联第三方权重
    private static final String WEIGHT_TYPE_PLATFORM = "2";
    private final NeedsRequestMapper needsRequestMapper;
    private final RemoteMdgCategoryWeightService remoteMdgCategoryWeightService;
    private final AuditReferencePriceMapper auditReferencePriceMapper;
    private final AuditReferencePriceService auditReferencePriceService;
    private final AdjustAuditReferencePriceMapper adjustAuditReferencePriceMapper;

    @Override
    public Map<Long, BigDecimal> getAddedPrice(List<Long> needsRequestIds) {
        //空校验
        if(ObjectUtil.isEmpty(needsRequestIds)){
            return new HashMap<>();
        }
        //需求表列表
        List<NeedsRequest> needsRequests = needsRequestMapper.selectBatchIds(needsRequestIds);
        //删除needsRequests.stream().map(NeedsRequest::getMdmCatCode).collect(Collectors.toList())
        //删除品名列表remoteMdgCategoryWeightService.getMdgWeightMap(mdmCateCodes, SecurityConstants.FROM_IN).getData()
        //初始化结果map
        Map<Long, BigDecimal> priceMap = new HashMap<>();
        //遍历
        for (NeedsRequest needsRequest : needsRequests) {
            BigDecimal productPrice = needsRequest.getReferenceGoodsPrice();
            //删除mdgWeightMap.get(needsRequest.getMdmCatCode())
            //添加到map
            priceMap.put(needsRequest.getId(), CalculateUtil.roundingCalculate(productPrice));
        }
        //结果
        return priceMap;
    }

    @Override
    public BigDecimal calculateAddedPrice(SavePricingFormulaDTO savePricingFormulaDto) {
        String catCode = savePricingFormulaDto.getMdgCatCode();
        List<AuditReferencePrice> referencePriceList = savePricingFormulaDto.getReferencePriceList();
        //空校验
        if(ObjectUtil.isEmpty(referencePriceList)){
            return null;
        }
        //品名列表
        Map<String, List<MdgCategoryWeight>> mdgWeightMap = remoteMdgCategoryWeightService.getMdgWeightMap(Collections.singletonList(catCode), SecurityConstants.FROM_IN).getData();
        //定义取平均数
        BigDecimal productPrice = referencePriceList.stream().map(AuditReferencePrice::getProductPrice).reduce(BigDecimal.ZERO, BigDecimal::add).divide(new BigDecimal(referencePriceList.size()), 2, RoundingMode.HALF_UP);
        if(CollUtil.isNotEmpty(mdgWeightMap)){
            List<MdgCategoryWeight> mdgCategoryWeights = mdgWeightMap.get(catCode);
            //依据来源转map
            Map<String, BigDecimal> map = mdgCategoryWeights.stream().filter(m -> WEIGHT_TYPE_PLATFORM.equals(m.getType())).collect(Collectors.toMap(MdgCategoryWeight::getThirdPartySource, MdgCategoryWeight::getThirdPartyWeight));
            //过滤
            if(CollUtil.isNotEmpty(map)){
                BigDecimal weightPrice = BigDecimal.ZERO;
                BigDecimal weight = BigDecimal.ZERO;
                //遍历计算
                for (AuditReferencePrice dto : referencePriceList) {
                    //获取主流电商权重
                    BigDecimal w = map.get(dto.getThirdPartySource());
                    if(ObjectUtil.isNull(w)){
                        continue;
                    }
                    weightPrice = weightPrice.add(dto.getProductPrice().multiply(w));
                    weight = weight.add(w);
                }
                //权重不为0时进行加权计算
                if(weight.compareTo(BigDecimal.ZERO)>0){
                    productPrice = weightPrice.divide(weight, 6, RoundingMode.HALF_UP);
                }
            }
        }
        //取整结果
        return CalculateUtil.roundingCalculate(productPrice);
    }

    @Override
    public Boolean saveAuditReferencePriceList(Long needRequestId, List<AuditReferencePrice> auditReferencePrices) {
        //鉴别
        if(CollUtil.isEmpty(auditReferencePrices)){
            throw new ValidateCodeException("参考链接不能为空");
        }
        //替换链接的特殊字符
        auditReferencePrices.forEach(auditReferencePrice -> {
            if (StringUtils.isNotBlank(auditReferencePrice.getPricingUrl())) {
                String pricingUrl = MyStringUtils.characterEscapeReplace(auditReferencePrice.getPricingUrl().trim());
                auditReferencePrice.setPricingUrl(pricingUrl);
            }
        });
        //删除参考链接
        List<Long> collectIds = auditReferencePrices.stream().map(AuditReferencePrice::getId).filter(ObjectUtil::isNotNull).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(collectIds)){
            auditReferencePriceMapper.delete(Wrappers.<AuditReferencePrice>lambdaQuery()
                    .eq(AuditReferencePrice::getNeedRequestId, needRequestId)
                    .notIn(AuditReferencePrice::getId,collectIds));
        }else {
            auditReferencePriceMapper.delete(Wrappers.<AuditReferencePrice>lambdaQuery().eq(AuditReferencePrice::getNeedRequestId, needRequestId));
        }
        //保存
        auditReferencePrices.forEach(a -> {
            a.setNeedRequestId(needRequestId);
            a.setRevision(null);
        });
        auditReferencePriceService.saveOrUpdateBatch(auditReferencePrices);
        return true;
    }

    @Override
    public Boolean saveAdjustAuditReferencePriceList(Long needRequestId, List<AdjustAuditReferencePrice> auditReferencePrices) {
        //鉴别
        if(CollUtil.isEmpty(auditReferencePrices)){
            throw new ValidateCodeException("参考链接不能为空");
        }
        //删除参考链接
        adjustAuditReferencePriceMapper.delete(Wrappers.<AdjustAuditReferencePrice>lambdaQuery()
                .eq(AdjustAuditReferencePrice::getNeedRequestId, needRequestId)
        );
        //保存
        auditReferencePrices.forEach(a -> {
            a.setId(null);
            a.setNeedRequestId(needRequestId);
            a.setDelFlag(0);
            a.setRevision(0);
        });
        adjustAuditReferencePriceMapper.insertBatchSomeColumn(auditReferencePrices);
        return true;
    }
}
