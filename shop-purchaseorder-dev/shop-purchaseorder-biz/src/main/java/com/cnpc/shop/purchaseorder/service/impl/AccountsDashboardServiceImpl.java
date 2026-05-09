package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.purchaseorder.entity.*;
import com.cnpc.shop.purchaseorder.mapper.*;
import com.cnpc.shop.purchaseorder.query.AccountsStatisticQuery;
import com.cnpc.shop.purchaseorder.service.AccountsDashboardService;
import com.cnpc.shop.purchaseorder.vo.accounts.AccountsCountVO;
import com.cnpc.shop.purchaseorder.vo.accounts.AccountsHistoryVO;
import com.cnpc.shop.purchaseorder.vo.accounts.AccountsSumVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liu2Yuan
 * @date 2025/8/6 9:39
 * @description: 账款看板业务实现
 */
@Service
@RequiredArgsConstructor
public class AccountsDashboardServiceImpl implements AccountsDashboardService {

    private final SeReconciliationBatchMapper reconciliationBatchMapper;
    private final SeReconciliationOrderMapper reconciliationOrderMapper;
    private final SeSettlementMapper settlementMapper;
    private final SeRetrieveMoneyMapper retrieveMoneyMapper;
    private final SeInvoiceMapper invoiceMapper;
    private final SeRefundMapper refundMapper;
    private final AccountsDashboardMapper accountsDashboardMapper;

    @Override
    public AccountsCountVO getAccountsCount(AccountsStatisticQuery query) {
        AccountsCountVO accountsCountVo = new AccountsCountVO();
        //对账批次数量
        int reconciliationBatchCount = reconciliationBatchMapper.selectCount(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeReconciliationBatch::getSupplierCode, query.getSupplierCode())
                .ge(SeReconciliationBatch::getCreatedTime, query.getStartDate().atStartOfDay())
                .lt(SeReconciliationBatch::getCreatedTime, query.getEndDate().plusDays(1).atStartOfDay())
        );
        accountsCountVo.setReconciliationBatchCount(reconciliationBatchCount);
        //结算单数量
        int settleCount = settlementMapper.selectCount(Wrappers.<SeSettlement>lambdaQuery()
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeSettlement::getSupplierCode, query.getSupplierCode())
                .ge(SeSettlement::getCreatedTime, query.getStartDate().atStartOfDay())
                .lt(SeSettlement::getCreatedTime, query.getEndDate().plusDays(1).atStartOfDay())
        );
        accountsCountVo.setSettlementCount(settleCount);
        //回款单数量
        int retrieveCount = retrieveMoneyMapper.selectCount(Wrappers.<SeRetrieveMoney>lambdaQuery()
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeRetrieveMoney::getSupplierCode, query.getSupplierCode())
                .ge(SeRetrieveMoney::getCreatedTime, query.getStartDate().atStartOfDay())
                .lt(SeRetrieveMoney::getCreatedTime, query.getEndDate().plusDays(1).atStartOfDay())
        );
        accountsCountVo.setRetrieveCount(retrieveCount);
        //开票数量
        int invoiceCount = invoiceMapper.selectCount(Wrappers.<SeInvoice>lambdaQuery()
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeInvoice::getSupplierCode, query.getSupplierCode())
                .ge(SeInvoice::getCreatedTime, query.getStartDate().atStartOfDay())
                .lt(SeInvoice::getCreatedTime, query.getEndDate().plusDays(1).atStartOfDay())
        );
        accountsCountVo.setInvoiceCount(invoiceCount);
        //挂帐数量
        int onAccountCount = settlementMapper.selectCount(Wrappers.<SeSettlement>lambdaQuery()
                //回款未完成就是挂账
                .ne(SeSettlement::getRetrieveMoneyStatus, "2")
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeSettlement::getSupplierCode, query.getSupplierCode())
                .ge(SeSettlement::getCreatedTime, query.getStartDate().atStartOfDay())
                .lt(SeSettlement::getCreatedTime, query.getEndDate().plusDays(1).atStartOfDay())
        );
        accountsCountVo.setOnAccountCount(onAccountCount);
        //取消数量
        int cancelCount = reconciliationOrderMapper.selectCount(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .isNotNull(SeReconciliationOrder::getCancelQuantity)
                .gt(SeReconciliationOrder::getCancelQuantity, BigDecimal.ZERO)
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeReconciliationOrder::getSupplierCode, query.getSupplierCode())
                .ge(SeReconciliationOrder::getOrderConfirmationDate, query.getStartDate().atStartOfDay())
                .lt(SeReconciliationOrder::getOrderConfirmationDate, query.getEndDate().plusDays(1).atStartOfDay())
        );
        accountsCountVo.setCancelCount(cancelCount);
        return accountsCountVo;
    }

    @Override
    public AccountsSumVO getAccountsSum(AccountsStatisticQuery query) {
        AccountsSumVO accountsSumVo = new AccountsSumVO();
        accountsSumVo.setOnAcAmountAmount(BigDecimal.ZERO);
        accountsSumVo.setRetrieveAmount(BigDecimal.ZERO);
        accountsSumVo.setRefundAmount(BigDecimal.ZERO);
        accountsSumVo.setSettlementAmount(BigDecimal.ZERO);
        accountsSumVo.setInvoiceAmount(BigDecimal.ZERO);
        accountsSumVo.setReconciliationBatchAmount(BigDecimal.ZERO);
        accountsSumVo.setCancelAmount(BigDecimal.ZERO);
        //退款金额
        List<Object> refundAmountList = refundMapper.selectObjs(Wrappers.<SeRefund>lambdaQuery()
                .select(SeRefund::getRefundTotalAmount)
                .isNotNull(SeRefund::getRefundTotalAmount)
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeRefund::getSupplierCode, query.getSupplierCode())
                .ge(SeRefund::getCreatedTime, query.getStartDate().atStartOfDay())
                .lt(SeRefund::getCreatedTime, query.getEndDate().plusDays(1).atStartOfDay())
        );
        if (CollUtil.isNotEmpty(refundAmountList)) {
            BigDecimal refundTotalAmount = refundAmountList.stream().map(obj -> new BigDecimal(obj.toString())).reduce(BigDecimal.ZERO, BigDecimal::add);
            accountsSumVo.setRefundAmount(refundTotalAmount.setScale(2, RoundingMode.HALF_UP));
        }
        //查询批次
        List<SeReconciliationBatch> batchList = reconciliationBatchMapper.selectList(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .select(SeReconciliationBatch::getReconciliationBatchCode)
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeReconciliationBatch::getSupplierCode, query.getSupplierCode())
                .ge(SeReconciliationBatch::getCreatedTime, query.getStartDate().atStartOfDay())
                .lt(SeReconciliationBatch::getCreatedTime, query.getEndDate().plusDays(1).atStartOfDay())
        );
        //对账批次应收金额
        if (CollUtil.isNotEmpty(batchList)) {
            List<Object> batchReceivableAmountList = reconciliationOrderMapper.selectObjs(Wrappers.<SeReconciliationOrder>lambdaQuery()
                    .select(SeReconciliationOrder::getLineItemTotalPrice)
                    .isNotNull(SeReconciliationOrder::getLineItemTotalPrice)
                    .in(SeReconciliationOrder::getReconciliationBatchCode, batchList.stream().map(SeReconciliationBatch::getReconciliationBatchCode).collect(Collectors.toList()))
            );
            if (ObjectUtil.isNotNull(batchReceivableAmountList)) {
                BigDecimal batchReceivableAmount = batchReceivableAmountList.stream().map(obj -> new BigDecimal(obj.toString())).reduce(BigDecimal.ZERO, BigDecimal::add);
                accountsSumVo.setReconciliationBatchAmount(batchReceivableAmount.multiply(new BigDecimal("0.008")).setScale(2, RoundingMode.HALF_UP));
            }
        }
        //结算单金额
        List<Object> settleAmountList = settlementMapper.selectObjs(Wrappers.<SeSettlement>lambdaQuery()
                .select(SeSettlement::getAmountReceivable)
                .isNotNull(SeSettlement::getAmountReceivable)
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeSettlement::getSupplierCode, query.getSupplierCode())
                .ge(SeSettlement::getCreatedTime, query.getStartDate().atStartOfDay())
                .lt(SeSettlement::getCreatedTime, query.getEndDate().plusDays(1).atStartOfDay())
        );
        if (ObjectUtil.isNotNull(settleAmountList)) {
            BigDecimal settleAmount = settleAmountList.stream().map(obj -> new BigDecimal(obj.toString())).reduce(BigDecimal.ZERO, BigDecimal::add);
            accountsSumVo.setSettlementAmount(settleAmount.setScale(2, RoundingMode.HALF_UP));
        }
        //回款单金额
        List<Object> retrieveAmountList = settlementMapper.selectObjs(Wrappers.<SeSettlement>lambdaQuery()
                .select(SeSettlement::getRetrieveMoneyTotal)
                .isNotNull(SeSettlement::getRetrieveMoneyTotal)
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeSettlement::getSupplierCode, query.getSupplierCode())
                .ge(SeSettlement::getCreatedTime, query.getStartDate().atStartOfDay())
                .lt(SeSettlement::getCreatedTime, query.getEndDate().plusDays(1).atStartOfDay())
        );
        if (CollUtil.isNotEmpty(retrieveAmountList)) {
            BigDecimal retrieveAmount = retrieveAmountList.stream().map(obj -> new BigDecimal(obj.toString())).reduce(BigDecimal.ZERO, BigDecimal::add);
            accountsSumVo.setRetrieveAmount(retrieveAmount.setScale(2, RoundingMode.HALF_UP));
        }
        //开票金额
        List<Object> invoiceAmountList = settlementMapper.selectObjs(Wrappers.<SeSettlement>lambdaQuery()
                .select(SeSettlement::getInvoicingMoneyTotal)
                .isNotNull(SeSettlement::getInvoicingMoneyTotal)
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeSettlement::getSupplierCode, query.getSupplierCode())
                .ge(SeSettlement::getCreatedTime, query.getStartDate().atStartOfDay())
                .lt(SeSettlement::getCreatedTime, query.getEndDate().plusDays(1).atStartOfDay())
        );
        if (CollUtil.isNotEmpty(invoiceAmountList)) {
            BigDecimal invoiceAmount = invoiceAmountList.stream().map(obj -> new BigDecimal(obj.toString())).reduce(BigDecimal.ZERO, BigDecimal::add);
            accountsSumVo.setInvoiceAmount(invoiceAmount.setScale(2, RoundingMode.HALF_UP));
        }
        //挂账金额，结算金额减去回款金额
        accountsSumVo.setOnAcAmountAmount(accountsSumVo.getSettlementAmount().subtract(accountsSumVo.getRetrieveAmount()));
        //取消金额
        List<Object> cancelAmountList = reconciliationOrderMapper.selectObjs(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .select(SeReconciliationOrder::getCancelQuantity)
                .isNotNull(SeReconciliationOrder::getCancelQuantity)
                .eq(CharSequenceUtil.isNotBlank(query.getSupplierCode()), SeReconciliationOrder::getSupplierCode, query.getSupplierCode())
                .ge(SeReconciliationOrder::getOrderConfirmationDate, query.getStartDate().atStartOfDay())
                .lt(SeReconciliationOrder::getOrderConfirmationDate, query.getEndDate().plusDays(1).atStartOfDay())
        );
        if (CollUtil.isNotEmpty(cancelAmountList)) {
            BigDecimal cancelAmount = cancelAmountList.stream().map(obj -> new BigDecimal(obj.toString())).reduce(BigDecimal.ZERO, BigDecimal::add);
            accountsSumVo.setCancelAmount(cancelAmount.setScale(2, RoundingMode.HALF_UP));
        }
        return accountsSumVo;
    }

    @Override
    public List<AccountsHistoryVO> receivableTrend(AccountsStatisticQuery query) {
        List<AccountsHistoryVO> accountsHistoryList = generateAccountsList(query.getStartDate(), query.getEndDate());
        //查询结算金额
        List<AccountsHistoryVO> settlementHistoryList = accountsDashboardMapper.getReceivableTrendAccountsHistory(query);
        if (CollUtil.isNotEmpty(settlementHistoryList)) {
            Map<String, BigDecimal> dateMap = settlementHistoryList.stream().collect(Collectors.toMap(AccountsHistoryVO::getDate, AccountsHistoryVO::getAmount));
            accountsHistoryList.forEach(a -> {
                BigDecimal settlementAmount = dateMap.get(a.getDate());
                if (ObjectUtil.isNotNull(settlementAmount)) {
                    a.setAmount(settlementAmount.setScale(2, RoundingMode.HALF_UP));
                }
            });
        }
        //遍历组装
        return accountsHistoryList;
    }

    @Override
    public List<AccountsHistoryVO> settlementTrend(AccountsStatisticQuery query) {
        List<AccountsHistoryVO> accountsHistoryList = generateAccountsList(query.getStartDate(), query.getEndDate());
        //查询结算金额
        List<AccountsHistoryVO> settlementHistoryList = accountsDashboardMapper.getSettlementAccountsHistory(query);
        if (CollUtil.isNotEmpty(settlementHistoryList)) {
            Map<String, BigDecimal> dateMap = settlementHistoryList.stream().collect(Collectors.toMap(AccountsHistoryVO::getDate, AccountsHistoryVO::getAmount));
            accountsHistoryList.forEach(a -> {
                BigDecimal settlementAmount = dateMap.get(a.getDate());
                if (ObjectUtil.isNotNull(settlementAmount)) {
                    a.setAmount(settlementAmount.setScale(2, RoundingMode.HALF_UP));
                }
            });
        }
        //遍历组装
        return accountsHistoryList;
    }

    @Override
    public List<AccountsHistoryVO> retrieveTrend(AccountsStatisticQuery query) {
        List<AccountsHistoryVO> accountsHistoryList = generateAccountsList(query.getStartDate(), query.getEndDate());
        //查询结算金额
        List<AccountsHistoryVO> settlementHistoryList = accountsDashboardMapper.getRetrieveAccountsHistory(query);
        if (CollUtil.isNotEmpty(settlementHistoryList)) {
            Map<String, BigDecimal> dateMap = settlementHistoryList.stream().collect(Collectors.toMap(AccountsHistoryVO::getDate, AccountsHistoryVO::getAmount));
            accountsHistoryList.forEach(a -> {
                BigDecimal settlementAmount = dateMap.get(a.getDate());
                if (ObjectUtil.isNotNull(settlementAmount)) {
                    a.setAmount(settlementAmount.setScale(2, RoundingMode.HALF_UP));
                }
            });
        }
        //遍历组装
        return accountsHistoryList;
    }

    /**
     * 历史趋势计数Vo
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return list
     */
    private List<AccountsHistoryVO> generateAccountsList(LocalDate startDate, LocalDate endDate) {
        List<AccountsHistoryVO> accountsHistoryVOList = new ArrayList<>();
        LocalDate date = startDate;
        while (!date.isAfter(endDate)) {
            AccountsHistoryVO accountsHistoryVO = new AccountsHistoryVO();
            accountsHistoryVO.setDate(date.toString());
            accountsHistoryVO.setAmount(BigDecimal.ZERO);
            accountsHistoryVOList.add(accountsHistoryVO);
            date = date.plusDays(1);
        }
        return accountsHistoryVOList;
    }
}
