package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.constant.OrderConstant;
import com.cnpc.shop.purchaseorder.dto.invoice.ApplyInvoiceBatchDTO;
import com.cnpc.shop.purchaseorder.dto.invoice.ApplyInvoiceDTO;
import com.cnpc.shop.purchaseorder.dto.invoice.InvoiceAddDTO;
import com.cnpc.shop.purchaseorder.dto.invoice.IssueInvoiceDTO;
import com.cnpc.shop.purchaseorder.entity.*;
import com.cnpc.shop.purchaseorder.enums.ApplyInvoiceEnum;
import com.cnpc.shop.purchaseorder.enums.WhetherEnum;
import com.cnpc.shop.purchaseorder.mapper.*;
import com.cnpc.shop.purchaseorder.query.invoice.InvoiceApplyListQuery;
import com.cnpc.shop.purchaseorder.service.SeInvoiceApplyService;
import com.cnpc.shop.purchaseorder.util.NumUtil;
import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import com.cnpc.shop.purchaseorder.vo.invoice.SettlementInvoiceMapVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 开票
 *
 * @author lxt
 * @date 2025-10-30 09:32:28
 */
@Service
@RequiredArgsConstructor
public class SeInvoiceApplyServiceImpl extends ServiceImpl<SeInvoiceApplyMapper, SeInvoiceApply> implements SeInvoiceApplyService {

    private final SeInvoiceMapper seInvoiceMapper;
    private final SupplierMapper supplierMapper;
    private final SeSettlementMapper seSettlementMapper;
    private final SupplierContactMapper supplierContactMapper;
    private final SeSettlementInvoiceMapMapper seSettlementInvoiceMapMapper;

    @Override
    public IPage<SeInvoiceApply> getSeInvoiceApplyPage(Page<SeInvoiceApply> page, InvoiceApplyListQuery query) {
        //查询申请记录
        Page<SeInvoiceApply> resultPage = baseMapper.getSeInvoiceApplyPage(page, query);
        //发票列表
        Map<Long, List<SeInvoice>> invoiceMap = new HashMap<>();
        Map<String, List<SupplierContact>> supplierContactMap = new HashMap<>();
        if (!resultPage.getRecords().isEmpty()) {
            List<Long> ids = resultPage.getRecords().stream().map(SeInvoiceApply::getId).collect(Collectors.toList());
            List<SeInvoice> invoiceList = seInvoiceMapper.selectList(Wrappers.<SeInvoice>lambdaQuery()
                    .in(SeInvoice::getInvoiceApplyId, ids));
            invoiceMap = invoiceList.stream().peek(vo -> {
                        if (StringUtils.isNotBlank(vo.getInvoiceUrls())) {
                            vo.setInvoiceFileList(JSON.parseArray(vo.getInvoiceUrls(), SupportingDocument.class));
                        }
                    })
                    .collect(Collectors.groupingBy(SeInvoice::getInvoiceApplyId));

            List<String> supplierCodes = resultPage.getRecords().stream().map(SeInvoiceApply::getSupplierCode).collect(Collectors.toList());
            List<SupplierContact> supplierContactList = supplierContactMapper.selectMainSupplierContact(supplierCodes);
            supplierContactMap = supplierContactList.stream().collect(Collectors.groupingBy(SupplierContact::getSupplierCode));
        }
        Map<Long, List<SeInvoice>> finalInvoiceMap = invoiceMap;
        Map<String, List<SupplierContact>> finalSupplierContactMap = supplierContactMap;
        return resultPage.convert(r -> {
            //设置发票明细
            List<SeInvoice> retrieveMapVOList = finalInvoiceMap.get(r.getId());
            if (retrieveMapVOList != null) {
                r.setInvoiceList(retrieveMapVOList);
            }
            if (StringUtils.isNotBlank(r.getApplyFileUrls())) {
                r.setApplyFileUrlList(JSON.parseArray(r.getApplyFileUrls(), SupportingDocument.class));
            }

            //设置联系人信息
            if (null != finalSupplierContactMap.get(r.getSupplierCode())) {
                SupplierContact supplierContact = finalSupplierContactMap.get(r.getSupplierCode()).get(0);
                r.setSupplierName(supplierContact.getSupplierName());
                r.setSupplierContact(supplierContact.getSupplierContact());
                r.setSupplierEmail(supplierContact.getEmail());
                r.setSupplierContactPhone(supplierContact.getSupplierContactPhone());
            }
            return r;
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean applyInvoice(ApplyInvoiceBatchDTO dto) {
        //1.校验结算单信息
        List<Long> settlementIds = dto.getApplyInvoiceDTOList().stream().map(ApplyInvoiceDTO::getSettlementId).collect(Collectors.toList());
        List<SeSettlement> settlements = seSettlementMapper.selectBatchIds(settlementIds);
        if (settlements.size() < settlementIds.size()) {
            throw new ValidateCodeException("结算单不存在，请刷新后重试");
        }
        Map<Long, SeSettlement> settlementMap = settlements.stream().collect(Collectors.toMap(SeSettlement::getId, Function.identity()));
        //已提开票但财务未录入发票号且未关联结算单时，此条结算单不能再次申请开票
        checkApplyNotUsed(settlements);

        //2.校验供应商信息
        List<SeInvoiceApply> applies = new ArrayList<>();
        List<SeSettlement> updateSettlementList = new ArrayList<>();
        //查询供应商信息
        Set<String> supplierCodes = dto.getApplyInvoiceDTOList().stream().map(ApplyInvoiceDTO::getSupplierCode).collect(Collectors.toSet());
        List<Supplier> supplierList = supplierMapper.selectList(Wrappers.<Supplier>lambdaQuery()
                .in(Supplier::getSupplierCode, supplierCodes));
        Map<String, Supplier> supplierMap = supplierList.stream().collect(Collectors.toMap(Supplier::getSupplierCode, Function.identity(),
                (exist, replace) -> exist));

        //编号前缀
        String pre = generateSerialNumberPre();
        Integer maxRecord = baseMapper.selectMaxInvoiceCodeNum(pre);
        if (null == maxRecord) {
            maxRecord = 0;
        }
        //3.遍历入参，生成发票申请
        for (ApplyInvoiceDTO applyInvoiceDTO : dto.getApplyInvoiceDTOList()) {
            //新增
            SeInvoiceApply seInvoiceApply = new SeInvoiceApply();
            BeanUtil.copyProperties(applyInvoiceDTO, seInvoiceApply);
            seInvoiceApply.setSerialNumber(generateSerialNumber(pre, maxRecord));
            maxRecord += 1;
            seInvoiceApply.setCreatedByFullName(SecurityUtils.getUser().getFullname());
            seInvoiceApply.setUpdatedByFullName(SecurityUtils.getUser().getFullname());
            Supplier supplier = supplierMap.get(applyInvoiceDTO.getSupplierCode());
            if (null != supplier) {
                seInvoiceApply.setSocialCreditCode(supplier.getSocialCreditCode());
            }
            seInvoiceApply.setInvoicingApplyTime(LocalDate.now());
            seInvoiceApply.setApplyFlag(ApplyInvoiceEnum.NOT_INVOICED.getCode());
            seInvoiceApply.setInvoiceAmountTotal(BigDecimal.ZERO);
            seInvoiceApply.setRevision(0);
            seInvoiceApply.setDelFlag(0);
            if (applyInvoiceDTO.getApplyFileUrlList() != null && !applyInvoiceDTO.getApplyFileUrlList().isEmpty()) {
                seInvoiceApply.setApplyFileUrls(JSON.toJSONString(applyInvoiceDTO.getApplyFileUrlList()));
            }
            applies.add(seInvoiceApply);

            //回填结算单状态
            SeSettlement currentSettlement = settlementMap.get(applyInvoiceDTO.getSettlementId());
            SeSettlement updateSettlement = new SeSettlement();
            updateSettlement.setId(currentSettlement.getId());
            updateSettlement.setRevision(currentSettlement.getRevision());
            updateSettlement.setLastInvoicingApplyTime(LocalDate.now());
            updateSettlement.setApplyInvoiceStatus(WhetherEnum.YES.getCode());
            updateSettlementList.add(updateSettlement);
        }
        //插入申请记录
        baseMapper.insertBatchSomeColumn(applies);
        //更新接榫但信息
        for (SeSettlement settlement : updateSettlementList) {
            int updateSettlementNum = seSettlementMapper.updateById(settlement);
            if (updateSettlementNum == 0) {
                throw new ValidateCodeException("数据已过期，请刷新后重试！");
            }
        }
        return Boolean.TRUE;
    }

    public String generateSerialNumber(String pre, Integer maxRecord) {
        return pre + NumUtil.getIntCode(4, maxRecord + 1);
    }

    public String generateSerialNumberPre() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        return OrderConstant.INVOICE_SERIAL_NUMBER_PRE + dateStr;
    }

    public void checkApplyNotUsed(List<SeSettlement> settlements) {
        //已提开票但财务未录入发票号且未关联结算单时，此条结算单不能再次申请开票
        List<Long> settlementIds = new ArrayList<>();
        for (SeSettlement settlement : settlements) {
            if (WhetherEnum.YES.getCode().equals(settlement.getApplyInvoiceStatus())) {
                settlementIds.add(settlement.getId());
            }
        }
        if (settlementIds.isEmpty()) {
            return;
        }
        //查询发票与结算单的关联关联表
        List<SettlementInvoiceMapVO> invoiceMapList = seSettlementInvoiceMapMapper.selectSettleApplyUsedList(settlementIds);
        Map<Long, List<SettlementInvoiceMapVO>> settlMap = invoiceMapList.stream().collect(Collectors.groupingBy(SettlementInvoiceMapVO::getSettlementId));
        List<String> noCanSettlList = new ArrayList<>();
        for (SeSettlement settlement : settlements) {
            if (!settlMap.containsKey(settlement.getId())){
                noCanSettlList.add(settlement.getSettlementCode());
            }
        }
        if (!noCanSettlList.isEmpty()) {
            throw new ValidateCodeException("部分结算单财务未开票！");
        }
    }

    @Override
    public Boolean issueInvoice(IssueInvoiceDTO dto) {
        SeInvoiceApply invoiceApply = baseMapper.selectById(dto.getInvoiceApplyId());
        if (invoiceApply == null) {
            throw new ValidateCodeException("发票申请不存在");
        }
        //查询供应商信息
        Supplier supplier = supplierMapper.selectOne(Wrappers.<Supplier>lambdaQuery()
                .eq(Supplier::getSupplierCode, invoiceApply.getSupplierCode())
                .last("limit 1")
        );
        if (null == supplier) {
            throw new ValidateCodeException("供应商不存在，请检查");
        }
        List<SeInvoice> insertInvoices = new ArrayList<>();
        //发票金额
        BigDecimal totalAmount = invoiceApply.getInvoiceAmountTotal();
        for (InvoiceAddDTO invoiceAddDTO : dto.getInvoiceAddList()) {
            totalAmount = totalAmount.add(invoiceAddDTO.getInvoiceAmount());
            //新增发票
            SeInvoice seInvoice = new SeInvoice();
            BeanUtil.copyProperties(invoiceAddDTO, seInvoice);
            //供应商信息
            seInvoice.setSupplierCode(invoiceApply.getSupplierCode());
            seInvoice.setSupplierName(invoiceApply.getSupplierName());
            seInvoice.setSupplierContact(invoiceApply.getSupplierContact());
            seInvoice.setSupplierContactPhone(invoiceApply.getSupplierContactPhone());
            seInvoice.setSupplierEmail(invoiceApply.getSupplierEmail());
            //发票信息
            seInvoice.setInvoiceApplyId(dto.getInvoiceApplyId());
            seInvoice.setCreatedByFullName(SecurityUtils.getUser().getFullname());
            seInvoice.setUpdatedByFullName(SecurityUtils.getUser().getFullname());
            seInvoice.setInvoiceUrls(JSON.toJSONString(invoiceAddDTO.getInvoiceFileList()));
            seInvoice.setUsedInvoiceAmount(BigDecimal.ZERO);
            seInvoice.setRevision(0);
            seInvoice.setDelFlag(0);
            seInvoice.setSocialCreditCode(supplier.getSocialCreditCode());
            insertInvoices.add(seInvoice);
        }
        int compareResult = totalAmount.compareTo(invoiceApply.getApplyInvoiceAmount());
        //如果发票总金额 > 申请开票金额
        if (compareResult > 0) {
            throw new ValidateCodeException("发票金额不能大于发票申请金额");
        } else if (compareResult == 0) {
            invoiceApply.setApplyFlag(ApplyInvoiceEnum.INVOICED.getCode());
        } else {
            invoiceApply.setApplyFlag(ApplyInvoiceEnum.PART_INVOICED.getCode());
        }
        invoiceApply.setInvoiceAmountTotal(totalAmount);
        int updateApplyRow = baseMapper.updateById(invoiceApply);
        if (updateApplyRow == 0) {
            throw new ValidateCodeException("数据已过期，请刷新后重试");
        }
        seInvoiceMapper.insertBatchSomeColumn(insertInvoices);
        return Boolean.TRUE;
    }

    @Override
    public Boolean deleteById(Long applyId) {
        SeInvoiceApply invoiceApply = baseMapper.selectById(applyId);
        if (invoiceApply == null) {
            throw new ValidateCodeException("申请不存在！");
        }
        int num = seInvoiceMapper.selectCount(Wrappers.<SeInvoice>lambdaQuery()
                .eq(SeInvoice::getInvoiceApplyId, applyId)
        );
        if (num > 0) {
            throw new ValidateCodeException("已添加发票，无法删除！");
        }
        int deleteNum = baseMapper.deleteById(applyId);
        //删除成功
        if (deleteNum > 0) {
            //查询结算单申请数量
            int settleApplyNum = baseMapper.selectCount(Wrappers.<SeInvoiceApply>lambdaQuery().eq(SeInvoiceApply::getSettlementId, invoiceApply.getSettlementId()));
            //如果结算单不存在申请，则变更结算单状态
            if (settleApplyNum == 0) {
                SeSettlement updateSettlement = new SeSettlement();
                updateSettlement.setId(invoiceApply.getSettlementId());
                updateSettlement.setApplyInvoiceStatus(WhetherEnum.NO.getCode());
                seSettlementMapper.updateById(updateSettlement);
            }
        }
        return Boolean.TRUE;
    }
}
