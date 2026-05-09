package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.constant.RefundConstant;
import com.cnpc.shop.purchaseorder.dto.refund.RefundAddDTO;
import com.cnpc.shop.purchaseorder.dto.refund.RefundDetailsAddDTO;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationOrder;
import com.cnpc.shop.purchaseorder.entity.SeRefund;
import com.cnpc.shop.purchaseorder.entity.SeRefundDetails;
import com.cnpc.shop.purchaseorder.entity.SeSettlement;
import com.cnpc.shop.purchaseorder.mapper.*;
import com.cnpc.shop.purchaseorder.query.refund.RefundQuery;
import com.cnpc.shop.purchaseorder.query.settlement.SettlementOrderQuery;
import com.cnpc.shop.purchaseorder.service.SeRefundService;
import com.cnpc.shop.purchaseorder.vo.SettlementOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 退款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@Service
@RequiredArgsConstructor
public class SeRefundServiceImpl extends ServiceImpl<SeRefundMapper, SeRefund> implements SeRefundService {

    private final SeRefundMapper seRefundMapper;
    private final SeRefundDetailsMapper seRefundDetailsMapper;
    private final SeReconciliationOrderMapper seReconciliationOrderMapper;
    private final SeSettlementMapper seSettlementMapper;
    private final SeSettlementOrderMapMapper seSettlementOrderMapMapper;

    @Override
    public Page<SeRefund> getSeRefundPage(Page<SeRefund> page, RefundQuery query) {
        Page<SeRefund> refundPage =  baseMapper.selectPage(page, Wrappers.<SeRefund>lambdaQuery()
                .ge(ObjectUtil.isNotNull(query.getStartDate()), SeRefund::getCreatedTime, query.getStartDate())
                .le(ObjectUtil.isNotNull(query.getEndDate()), SeRefund::getCreatedTime, query.getEndDate())
                .like(CharSequenceUtil.isNotBlank(query.getSettlementCode()), SeRefund::getSettlementCode, query.getSettlementCode())
                .like(CharSequenceUtil.isNotBlank(query.getRefundCode()), SeRefund::getRefundCode, query.getRefundCode())
                .like(CharSequenceUtil.isNotBlank(query.getRefundName()), SeRefund::getRefundName, query.getRefundName())
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeRefund::getSupplierCode, query.getSupplierCode())
                .orderByDesc(SeRefund::getCreatedTime)
        );
        if(CollUtil.isEmpty(refundPage.getRecords())) {
            return refundPage;
        }
        //处理退款明细
        List<SeRefundDetails> refundDetails = seRefundDetailsMapper.selectList(Wrappers.<SeRefundDetails>lambdaQuery()
                .in(SeRefundDetails::getRefundId, refundPage.getRecords().stream().map(SeRefund::getId).collect(Collectors.toList()))
        );
        Map<Long, List<SeRefundDetails>> group = refundDetails.stream().collect(Collectors.groupingBy(SeRefundDetails::getRefundId));
        //查询关联采购订单
        Map<Long, BigDecimal> priceMap = new HashMap<>(64);
        if(CollUtil.isNotEmpty(refundDetails)) {
            List<SeReconciliationOrder> orderList = seReconciliationOrderMapper.selectList(Wrappers.<SeReconciliationOrder>lambdaQuery()
                    .in(SeReconciliationOrder::getId, refundDetails.stream().map(SeRefundDetails::getPurchaseOrderId).distinct().collect(Collectors.toList()))
            );
            if(CollUtil.isNotEmpty(orderList)) {
                priceMap = orderList.stream().collect(Collectors.toMap(SeReconciliationOrder::getId, SeReconciliationOrder::getTaxIncludedUnitPrice));
            }
        }
        //关联结算单
        List<SeSettlement> settlementList = seSettlementMapper.selectList(Wrappers.<SeSettlement>lambdaQuery()
                .in(SeSettlement::getId, refundPage.getRecords().stream().map(SeRefund::getSettlementId).collect(Collectors.toList()))
        );
        Map<Long, String> settlementMap = new HashMap<>(32);
        if(CollUtil.isNotEmpty(settlementList)) {
            settlementMap = settlementList.stream().collect(Collectors.toMap(SeSettlement::getId, SeSettlement::getSettlementName));
        }
        Map<Long, String> finalSettlementMap = settlementMap;
        //遍历组装
        Map<Long, BigDecimal> finalPriceMap = priceMap;
        refundPage.getRecords().forEach(refund -> {
            List<SeRefundDetails> details = group.get(refund.getId());
            if(CollUtil.isNotEmpty(details)) {
                details.forEach(detail -> {
                    detail.setSupplierCode(refund.getSupplierCode());
                    detail.setSupplierName(refund.getSupplierName());
                    detail.setSettlementCode(refund.getSettlementCode());
                    detail.setSettlementName(finalSettlementMap.get(refund.getSettlementId()));
                    detail.setTaxIncludedUnitPrice(finalPriceMap.get(detail.getPurchaseOrderId()));
                });
                refund.setRefundDetails(details);
            }
        });
        return refundPage;
    }

    @Override
    public List<SeRefundDetails> getRefundDetails(Long refundId) {
        return seRefundDetailsMapper.selectList(Wrappers.<SeRefundDetails>lambdaQuery()
                .eq(SeRefundDetails::getRefundId, refundId)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveRefund(RefundAddDTO dto) {
        //生成退款单号
        dto.setRefundCode(generateRefundCodeNext());
        //校验退款单name
        checkCode(dto);
        //校验退款数量是否超过总数量
        checkRefundDetails(dto);
        //插入退款单
        SeRefund insert = new SeRefund();
        BeanUtil.copyProperties(dto, insert);
        //合计金额
        BigDecimal sum = dto.getDetails().stream().map(RefundDetailsAddDTO::getRefundAmount).filter(ObjectUtil::isNotNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        insert.setRefundTotalAmount(sum);
        ShopUser user = SecurityUtils.getUser();
        insert.setCreatedByFullName(user.getFullname());
        insert.setUpdatedByFullName(user.getFullname());
        baseMapper.insert(insert);
        //插入明细
        List<SeRefundDetails> refundDetails = new ArrayList<>();
        for (RefundDetailsAddDTO detailsAddDTO : dto.getDetails()) {
            SeRefundDetails seRefundDetails = new SeRefundDetails();
            BeanUtil.copyProperties(detailsAddDTO, seRefundDetails);
            //补全信息
            seRefundDetails.setRefundId(insert.getId());
            seRefundDetails.setSettlementId(dto.getSettlementId());
            seRefundDetails.setRefundCode(dto.getRefundCode());
            seRefundDetails.setRefundName(dto.getRefundName());
            seRefundDetails.setDelFlag(0);
            seRefundDetails.setRevision(0);
            seRefundDetails.setCreatedByFullName(user.getFullname());
            seRefundDetails.setUpdatedByFullName(user.getFullname());
            refundDetails.add(seRefundDetails);
        }
        seRefundDetailsMapper.insertBatchSomeColumn(refundDetails);
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean editRefund(RefundAddDTO dto) {
        SeRefund refund = baseMapper.selectById(dto.getRefundId());
        if (refund == null) {
            throw new ValidateCodeException("退款单不存在！");
        }
        //校验退款数量是否超过总数量
        checkRefundDetails(dto);
        //插入退款单
        SeRefund insert = new SeRefund();
        //合计金额
        BigDecimal sum = dto.getDetails().stream().map(RefundDetailsAddDTO::getRefundAmount).filter(ObjectUtil::isNotNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        insert.setRefundTotalAmount(sum);
        insert.setId(dto.getRefundId());
        baseMapper.updateById(insert);
        seRefundDetailsMapper.delete(Wrappers.<SeRefundDetails>lambdaQuery().eq(SeRefundDetails::getRefundId, refund.getId()));
        //插入明细
        List<SeRefundDetails> refundDetails = new ArrayList<>();
        ShopUser user = SecurityUtils.getUser();
        for (RefundDetailsAddDTO detailsAddDTO : dto.getDetails()) {
            SeRefundDetails seRefundDetails = new SeRefundDetails();
            BeanUtil.copyProperties(detailsAddDTO, seRefundDetails);
            //补全信息
            seRefundDetails.setRefundId(refund.getId());
            seRefundDetails.setSettlementId(dto.getSettlementId());
            seRefundDetails.setRefundCode(dto.getRefundCode());
            seRefundDetails.setRefundName(dto.getRefundName());
            seRefundDetails.setDelFlag(0);
            seRefundDetails.setRevision(0);
            seRefundDetails.setCreatedByFullName(user.getFullname());
            seRefundDetails.setUpdatedByFullName(user.getFullname());
            refundDetails.add(seRefundDetails);
        }
        seRefundDetailsMapper.insertBatchSomeColumn(refundDetails);
        return Boolean.TRUE;
    }

    /**
     * 生成下一个单号
     * @return 符合格式的单号字符串
     */
    private String generateRefundCodeNext() {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        // 获取当前日期字符串
        String today = LocalDate.now().format(dateTimeFormatter);
        // 确保序号不超过6位最大值
        int currentCount = baseMapper.currentDateCount();
        if (currentCount > 9999) {
            throw new ValidateCodeException("今日退款单号已达最大值（9999），无法继续生成");
        }
        // 拼接单号：前缀+日期+6位序号（不足补0）
        return String.format("%s%s%04d", RefundConstant.REFUND_PREFIX, today, currentCount+1);
    }

    /**
     * 校验单号
     * @param dto d
     */
    public void checkCode(RefundAddDTO dto) {
        //查询退款单是否存在
        int settlementCount = baseMapper.selectCount(Wrappers.<SeRefund>lambdaQuery()
                .and(w -> {
                    w.eq(SeRefund::getRefundName, dto.getRefundName());
                })
        );
        if (settlementCount > 0) {
            throw new ValidateCodeException("退款单名称已存在！");
        }
    }

    public void checkRefundDetails(RefundAddDTO dto) {
        if(CollUtil.isEmpty(dto.getDetails())) {
            throw new ValidateCodeException("退款明细不能为空！");
        }
        Map<Long, Long> result = dto.getDetails().stream()
                .collect(Collectors.groupingBy(RefundDetailsAddDTO::getPurchaseOrderId, Collectors.counting()))
                .entrySet().stream()
                .filter(e -> e.getValue() > 1)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        if (!result.isEmpty()) {
            throw new ValidateCodeException("不能添加重复的订单");
        }
        Map<Long, RefundDetailsAddDTO> refundDetailsMap = dto.getDetails().stream().collect(Collectors.toMap(RefundDetailsAddDTO::getPurchaseOrderId, Function.identity()));

        //查询订单信息并分组
        List<Long> orderIds = dto.getDetails().stream().map(RefundDetailsAddDTO::getPurchaseOrderId).collect(Collectors.toList());
        List<SettlementOrderVO> orderList = getSettlementOrderList(Long.parseLong(dto.getSettlementId()), orderIds);
        if (orderList.size() < orderIds.size()) {
            throw new ValidateCodeException("订单不存在，请刷新后重试！");
        }
        Map<Long, SettlementOrderVO> orderMap = orderList.stream().collect(Collectors.toMap(SettlementOrderVO::getPurchaseOrderId, Function.identity(),
                (existing, replacement) -> existing));

        //查询退款明细，并按照订单分组
        List<SeRefundDetails> currentDetails = seRefundDetailsMapper.selectList(Wrappers.<SeRefundDetails>lambdaQuery()
                .in(SeRefundDetails::getPurchaseOrderId, orderIds)
        );
        Map<Long, List<SeRefundDetails>> detailsMap = new HashMap<>(32);
        if (!currentDetails.isEmpty()) {
            detailsMap = currentDetails.stream().collect(Collectors.groupingBy(SeRefundDetails::getPurchaseOrderId));
        }
        for (Map.Entry<Long, RefundDetailsAddDTO> refundDetailEntry : refundDetailsMap.entrySet()) {
            Long purchaseOrderId = refundDetailEntry.getKey();
            RefundDetailsAddDTO detailsAddDTO = refundDetailEntry.getValue();
            //货物总量
            SettlementOrderVO order = orderMap.get(purchaseOrderId);
            BigDecimal quantity = order.getSettleNum();
            //退货数量
            BigDecimal refundNum = detailsAddDTO.getRefundNum();
            //历史退货数量
            List<SeRefundDetails> hisRefundDetails = detailsMap.get(purchaseOrderId);
            BigDecimal hisRefundNum = BigDecimal.ZERO;
            if (hisRefundDetails != null) {
                hisRefundNum = hisRefundDetails.stream().map(SeRefundDetails::getRefundNum).reduce(BigDecimal.ZERO, BigDecimal::add);
            }
            BigDecimal totalRefundNum = refundNum.add(hisRefundNum);
            if (totalRefundNum.compareTo(quantity)>0) {
                throw new ValidateCodeException(String.format("单号%s 行项目号%s 当前退货数量及历史退货数量超出现有总数", order.getPurchaseOrderNo(), order.getLineItemNo()));
            }
        }
    }

    public List<SettlementOrderVO> getSettlementOrderList(Long settlementId,List<Long> orderIds) {
        Page<SeReconciliationOrder> page = new Page<>(-1, -1);
        SettlementOrderQuery query = new SettlementOrderQuery();
        query.setSettlementId(settlementId);
        query.setPurchaseOrderIds(orderIds);
        return seSettlementOrderMapMapper.getSettlementOrderPage(page, query).getRecords();
    }
}
