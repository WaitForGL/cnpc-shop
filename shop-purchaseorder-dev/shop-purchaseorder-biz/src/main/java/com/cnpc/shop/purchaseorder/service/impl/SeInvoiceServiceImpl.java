package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.dto.invoice.AllocationInvoiceDTO;
import com.cnpc.shop.purchaseorder.dto.invoice.InvoiceQuery;
import com.cnpc.shop.purchaseorder.dto.invoice.IssueInvoiceDTO;
import com.cnpc.shop.purchaseorder.dto.invoice.SettlementInvoiceMapDTO;
import com.cnpc.shop.purchaseorder.entity.SeInvoice;
import com.cnpc.shop.purchaseorder.entity.SeInvoiceApply;
import com.cnpc.shop.purchaseorder.entity.SeSettlement;
import com.cnpc.shop.purchaseorder.entity.SeSettlementInvoiceMap;
import com.cnpc.shop.purchaseorder.enums.SettlementInvoiceEnum;
import com.cnpc.shop.purchaseorder.mapper.*;
import com.cnpc.shop.purchaseorder.service.SeInvoiceApplyService;
import com.cnpc.shop.purchaseorder.service.SeInvoiceService;
import com.cnpc.shop.purchaseorder.service.SeSettlementService;
import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import com.cnpc.shop.purchaseorder.vo.invoice.InvoiceListVO;
import com.cnpc.shop.purchaseorder.vo.invoice.SettlementInvoiceMapVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 开票
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Service
@RequiredArgsConstructor
public class SeInvoiceServiceImpl extends ServiceImpl<SeInvoiceMapper, SeInvoice> implements SeInvoiceService {
    private final SeSettlementMapper seSettlementMapper;
    private final SeSettlementService seSettlementService;
    private final SeInvoiceApplyService seInvoiceApplyService;
    private final SeInvoiceApplyMapper seInvoiceApplyMapper;
    private final SupplierMapper supplierMapper;
    private final SeSettlementInvoiceMapMapper seSettlementInvoiceMapMapper;

    @Override
    public IPage<InvoiceListVO> getSeInvoicePage(Page<SeInvoice> page, InvoiceQuery query) {
        Page<InvoiceListVO> resultPage = baseMapper.getSeInvoicePage(page, query);
        //开票问题
        Map<Long, List<SettlementInvoiceMapVO>> invoiceMap = new HashMap<>();
        if (!resultPage.getRecords().isEmpty()) {
            List<Long> ids = resultPage.getRecords().stream().map(InvoiceListVO::getId).collect(Collectors.toList());
            List<SettlementInvoiceMapVO> retrieveMapVOList = seSettlementMapper.getInvoiceSettlementList(ids);
            invoiceMap = retrieveMapVOList.stream().collect(Collectors.groupingBy(SettlementInvoiceMapVO::getInvoiceId));
        }
        Map<Long, List<SettlementInvoiceMapVO>> finalInvoiceMap = invoiceMap;
        return resultPage.convert(r -> {
            //附件列表
            r.setInvoiceFileList(JSON.parseArray(r.getInvoiceUrls(), SupportingDocument.class));
            //设置发票分配明细
            List<SettlementInvoiceMapVO> retrieveMapVOList = finalInvoiceMap.get(r.getId());
            if (retrieveMapVOList != null) {
                r.setInvoiceMaplist(retrieveMapVOList);
            }
            return r;
        });
    }


//    public SeSettlement checkSeSettlementCanInvoice(SeSettlement currentSettlement, IssueInvoiceDTO dto) {
//
//        SeSettlement updateSettlement = new SeSettlement();
//        updateSettlement.setId(currentSettlement.getId());
//        updateSettlement.setRevision(currentSettlement.getRevision());
//        //尾差金额
//        BigDecimal tailDifference = currentSettlement.getTailDifference() == null ? BigDecimal.ZERO : currentSettlement.getTailDifference();
//        //未开票金额
//        BigDecimal notInvoicingMoneyTotal = currentSettlement.getRetrieveMoneyTotal().subtract(currentSettlement.getInvoicingMoneyTotal()).add(tailDifference);
//        //历史开票总金额 + 当前开票总金额
//        BigDecimal futureInvoicingMoneyTotal = dto.getInvoiceAmount().add(currentSettlement.getInvoicingMoneyTotal()).setScale(2, RoundingMode.HALF_UP);
//        //当前开票金额 大于 剩余开票金额
//        if (dto.getInvoiceAmount().compareTo(notInvoicingMoneyTotal) > 0) {
//            throw new ValidateCodeException("开票金额已超出未开票金额，请重新设置");
//        }
//        //当前开票金额 等于 剩余开票金额
//        else if (dto.getInvoiceAmount().compareTo(notInvoicingMoneyTotal) == 0) {
//            //开票金额与应收金额一致
//            if (futureInvoicingMoneyTotal.add(tailDifference).compareTo(currentSettlement.getAmountReceivable()) == 0) {
//                updateSettlement.setInvoicingStatus(SettlementInvoiceEnum.INVOICED.getCode());
//            } else {
//                updateSettlement.setInvoicingStatus(SettlementInvoiceEnum.PART_INVOICED.getCode());
//            }
//        } else {
//            updateSettlement.setInvoicingStatus(SettlementInvoiceEnum.PART_INVOICED.getCode());
//        }
//        updateSettlement.setInvoicingMoneyTotal(futureInvoicingMoneyTotal);
//        return updateSettlement;
//    }


    @Override
    public SeInvoice getInvoiceById(Long id) {
        SeInvoice seInvoice = baseMapper.selectById(id);
        if (seInvoice != null) {
            seInvoice.setInvoiceFileList(JSON.parseArray(seInvoice.getInvoiceUrls(), SupportingDocument.class));
            List<SettlementInvoiceMapVO> retrieveMapVOList = seSettlementMapper.getInvoiceSettlementList(Collections.singletonList(id));
            seInvoice.setInvoiceMaplist(retrieveMapVOList);
        }
        return seInvoice;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteById(Long id) {
        int count = seSettlementInvoiceMapMapper.selectCount(Wrappers.<SeSettlementInvoiceMap>lambdaQuery()
                .eq(SeSettlementInvoiceMap::getInvoiceId, id)
        );
        if (count > 0) {
            throw new ValidateCodeException("当前发票已使用，无法删除");
        }
        SeInvoice invoice = baseMapper.selectById(id);
        if (invoice == null) {
            throw new ValidateCodeException("当前发票不存在");
        }
        int row = baseMapper.deleteById(id);
        if (row == 0) {
            throw new ValidateCodeException("发票删除失败，请刷新重试！");
        }
        //更新发票申请
        SeInvoiceApply apply = seInvoiceApplyMapper.selectById(invoice.getInvoiceApplyId());
        SeInvoiceApply updateApply = new SeInvoiceApply();
        updateApply.setId(apply.getId());
        updateApply.setRevision(apply.getRevision());
        updateApply.setInvoiceAmountTotal(apply.getInvoiceAmountTotal().subtract(invoice.getInvoiceAmount()));
        int updateApplyRow = seInvoiceApplyMapper.updateById(updateApply);
        if (updateApplyRow == 0) {
            throw new ValidateCodeException("数据已过期，请刷新后重试");
        }
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean allocationInvoice(AllocationInvoiceDTO dto) {
        //校验发票已有金额剩余多少
        SeInvoice invoice = checkInvoice(dto);
        //校验结算单
        List<SeSettlement> settlementList = checkSettlement(dto);
        //更新发票
        int num = baseMapper.updateById(invoice);
        if (num == 0) {
            throw new ValidateCodeException("分配失败，请刷新后重试");
        }
        List<SeSettlementInvoiceMap> list = new ArrayList<>();
        for (SettlementInvoiceMapDTO mapDTO : dto.getMapList()) {
            //生成关联关系实体
            SeSettlementInvoiceMap seSettlementInvoiceMap = new SeSettlementInvoiceMap();
            BeanUtil.copyProperties(mapDTO, seSettlementInvoiceMap);
            seSettlementInvoiceMap.setInvoiceApplyId(invoice.getInvoiceApplyId());
            seSettlementInvoiceMap.setInvoiceId(invoice.getId());
            seSettlementInvoiceMap.setRevision(0);
            seSettlementInvoiceMap.setDelFlag(0);
            seSettlementInvoiceMap.setCreatedByFullName(SecurityUtils.getUser().getFullname());
            seSettlementInvoiceMap.setUpdatedByFullName(SecurityUtils.getUser().getFullname());
            list.add(seSettlementInvoiceMap);
        }
        //插入分配关系
        seSettlementInvoiceMapMapper.insertBatchSomeColumn(list);
        //更新结算单信息
        for (SeSettlement settlement : settlementList) {
            int row = seSettlementMapper.updateById(settlement);
            if (row == 0) {
                throw new ValidateCodeException("数据过期，请刷新后重试！");
            }
        }
        return Boolean.TRUE;
    }

    public List<SeSettlement> checkSettlement(AllocationInvoiceDTO dto) {
        List<SeSettlement> updateList = new ArrayList<>();

        List<Long> settlementIds = dto.getMapList().stream().map(SettlementInvoiceMapDTO::getSettlementId).collect(Collectors.toList());
        //查询未开票的结算单
        List<SeSettlement> settlementList = seSettlementMapper.selectList(Wrappers.<SeSettlement>lambdaQuery()
                .in(SeSettlement::getId, settlementIds)
                .ne(SeSettlement::getInvoicingStatus, SettlementInvoiceEnum.INVOICED.getCode())
        );
        //校验结算单是否存在
        if (settlementList.size() != settlementIds.size()) {
            throw new ValidateCodeException("结算单不存在或已开票,请刷新后重试");
        }
        Map<Long, SeSettlement> settlementMap = settlementList.stream().collect(Collectors.toMap(SeSettlement::getId, Function.identity()
                , (exist, replace) -> exist
        ));
        for (SettlementInvoiceMapDTO mapDTO : dto.getMapList()) {
            SeSettlement settlement = settlementMap.get(mapDTO.getSettlementId());
            //尾差金额
            BigDecimal tailDifference = settlement.getTailDifference() == null ? BigDecimal.ZERO : settlement.getTailDifference();
            //可开票金额(回款金额+尾差)
            BigDecimal canInvoicingMoneyTotal;
            //最大开票金额
            BigDecimal maxInvoicingMoney;
            //当尾差大于0时，可开票金额(回款金额+尾差),最大开票金额（应收金额）
            if (tailDifference.compareTo(BigDecimal.ZERO) > 0) {
                canInvoicingMoneyTotal = settlement.getRetrieveMoneyTotal().add(tailDifference);
                maxInvoicingMoney = settlement.getAmountReceivable();
            }
            //当尾差小于等于0时，可开票金额(回款金额)
            else {
                canInvoicingMoneyTotal = settlement.getRetrieveMoneyTotal();
                maxInvoicingMoney = settlement.getAmountReceivable().subtract(tailDifference);
            }
            //当前开票总金额(历史开票总金额 + 当前开票金额)
            BigDecimal futureInvoicingMoneyTotal = mapDTO.getInvoiceMoneyNum().add(settlement.getInvoicingMoneyTotal()).setScale(2, RoundingMode.HALF_UP);
            //当前开票总金额 > 可开票金额
            if (futureInvoicingMoneyTotal.compareTo(canInvoicingMoneyTotal) > 0) {
                throw new ValidateCodeException("开票金额已超出最大开票金额，请重新设置");
            }
            //(可开票金额 = 当前开票总金额) and (可开票金额 = 应收金额)
            else if (canInvoicingMoneyTotal.compareTo(futureInvoicingMoneyTotal) == 0 && canInvoicingMoneyTotal.compareTo(maxInvoicingMoney) == 0) {
                settlement.setInvoicingStatus(SettlementInvoiceEnum.INVOICED.getCode());
            }
            //部分开票
            else {
                settlement.setInvoicingStatus(SettlementInvoiceEnum.PART_INVOICED.getCode());
            }
            settlement.setInvoicingMoneyTotal(futureInvoicingMoneyTotal);
            updateList.add(settlement);
        }
        return updateList;
    }

    public SeInvoice checkInvoice(AllocationInvoiceDTO dto) {
        SeInvoice invoice = baseMapper.selectById(dto.getInvoiceId());
        if (null == invoice) {
            throw new ValidateCodeException("发票申请不存在，请刷新后重试！");
        }
        //未开票金额
        BigDecimal notInvoicingMoneyTotal = invoice.getInvoiceAmount().subtract(invoice.getUsedInvoiceAmount());
        //当前总开票金额
        BigDecimal total = dto.getMapList().stream()
                // 提取price属性
                .map(SettlementInvoiceMapDTO::getInvoiceMoneyNum)
                // 求和，初始值为0，累加器将两个BigDecimal相加
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.compareTo(notInvoicingMoneyTotal) > 0) {
            throw new ValidateCodeException("开票金额已超出未开票金额，请重新设置");
        }
        //设置已使用金额
        BigDecimal usedInvoiceAmount = invoice.getUsedInvoiceAmount().add(total).setScale(2, RoundingMode.HALF_UP);
        invoice.setUsedInvoiceAmount(usedInvoiceAmount);
        return invoice;
    }



}
