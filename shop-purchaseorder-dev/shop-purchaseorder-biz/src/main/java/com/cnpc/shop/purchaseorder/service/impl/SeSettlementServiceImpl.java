package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.constant.OrderConstant;
import com.cnpc.shop.purchaseorder.dto.settlement.FillRetrieveRemarkDTO;
import com.cnpc.shop.purchaseorder.dto.settlement.SettlementAddDTO;
import com.cnpc.shop.purchaseorder.dto.settlement.UpdateTailDifferenceDTO;
import com.cnpc.shop.purchaseorder.entity.*;
import com.cnpc.shop.purchaseorder.enums.SettlementCreateStatusEnum;
import com.cnpc.shop.purchaseorder.enums.SettlementInvoiceEnum;
import com.cnpc.shop.purchaseorder.enums.SettlementRetrieveEnum;
import com.cnpc.shop.purchaseorder.enums.WhetherEnum;
import com.cnpc.shop.purchaseorder.mapper.*;
import com.cnpc.shop.purchaseorder.query.settlement.SettlementOrderQuery;
import com.cnpc.shop.purchaseorder.query.settlement.SettlementQuery;
import com.cnpc.shop.purchaseorder.service.SeSettlementOrderMapService;
import com.cnpc.shop.purchaseorder.service.SeSettlementService;
import com.cnpc.shop.purchaseorder.util.NumUtil;
import com.cnpc.shop.purchaseorder.vo.SettlementOrderVO;
import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import com.cnpc.shop.purchaseorder.vo.invoice.SettlementInvoiceMapVO;
import com.cnpc.shop.purchaseorder.vo.retrievemoney.SettlementRetrieveMapVO;
import com.cnpc.shop.purchaseorder.vo.settlement.SettlementAndInvoiceExport;
import com.cnpc.shop.purchaseorder.vo.settlement.SettlementAndInvoiceVO;
import com.cnpc.shop.purchaseorder.vo.settlement.SettlementVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 结算单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Service
@RequiredArgsConstructor
public class SeSettlementServiceImpl extends ServiceImpl<SeSettlementMapper, SeSettlement> implements SeSettlementService {

    private final SeSettlementMapper seSettlementMapper;
    private final SeReconciliationOrderMapper seReconciliationOrderMapper;
    private final SeSettlementOrderMapMapper seSettlementOrderMapMapper;
    private final SeSettlementOrderMapService seSettlementOrderMapService;
    private final SupplierMapper supplierMapper;
    private final SeReconciliationBatchMapper seReconciliationBatchMapper;
    private final SeSettlementRetrieveMapMapper seSettlementRetrieveMapMapper;
    private final SeSettlementInvoiceMapMapper seSettlementInvoiceMapMapper;
    private final SeRefundDetailsMapper seRefundDetailsMapper;
    private final SeRefundMapper seRefundMapper;
    private final SeSettlementTailLogMapper seSettlementTailLogMapper;
    private final Executor customThreadPool;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveSettlement(SettlementAddDTO dto) {
        //校验供应商是否存在
        Supplier supplier = checkSupplier(dto.getSupplierCode());
        //查询批次
        SeReconciliationBatch batch = checkBatch(dto.getReconciliationBatchCode());
        //1.校验结算单code、名称 2.校验订单是否被别的结算单使用
        checkCodeAndOrders(dto);
        List<SeReconciliationOrder> orders = seReconciliationOrderMapper.selectList(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .eq(SeReconciliationOrder::getReconciliationBatchCode, batch.getReconciliationBatchCode())
                .isNotNull(SeReconciliationOrder::getReceivableQuantity)
        );
        if (orders.isEmpty()) {
            throw new ValidateCodeException("对账批次下没有可用订单，请先调整");
        }
        //新增结算单
        SeSettlement insertSettlement = new SeSettlement();
        BeanUtil.copyProperties(dto, insertSettlement);
        //生成结算单号
        insertSettlement.setSettlementCode(generateSettlementCode());
        insertSettlement.setSupplierName(supplier.getSupplierName());
        insertSettlement.setReconciliationBatchName(batch.getReconciliationBatchName());
        //创建人
        insertSettlement.setCreatedByFullName(SecurityUtils.getUser().getFullname());
        insertSettlement.setUpdatedByFullName(SecurityUtils.getUser().getFullname());
        insertSettlement.setSettleTotalOrderAmount(BigDecimal.ZERO);
        //应收金额
        insertSettlement.setAmountReceivable(BigDecimal.ZERO);
        //回款金额
        insertSettlement.setRetrieveMoneyTotal(BigDecimal.ZERO);
        insertSettlement.setRetrieveMoneyStatus(SettlementRetrieveEnum.NOT_RETRIEVED.getCode());
        insertSettlement.setInvoicingStatus(SettlementInvoiceEnum.NOT_INVOICED.getCode());
        //开票金额
        insertSettlement.setInvoicingMoneyTotal(BigDecimal.ZERO);
        //提交开票申请(默认未开票)
        insertSettlement.setApplyInvoiceStatus(WhetherEnum.NO.getCode());
        //异步创建状态
        insertSettlement.setCreateStatus(SettlementCreateStatusEnum.CREATING.getCode());
        baseMapper.insert(insertSettlement);
        //异步创建数据
        CompletableFuture.runAsync(() -> {
            syncInsertOrderMap(orders, insertSettlement, batch, dto);
        }, customThreadPool);
        return Boolean.TRUE;
    }

    public void syncInsertOrderMap(List<SeReconciliationOrder> orders, SeSettlement insertSettlement, SeReconciliationBatch batch, SettlementAddDTO dto) {
        Long settlementId = insertSettlement.getId();
        try {
            BigDecimal settleTotalAmountReceivable = BigDecimal.ZERO;
            //计算订单总金额
            BigDecimal settleTotalOrderAmount = BigDecimal.ZERO;
            List<SeSettlementOrderMap> settlementOrderMapList = seSettlementOrderMapMapper.selectOrderSettleCount(batch.getId());
            Map<Long, SeSettlementOrderMap> settlementOrderMap = settlementOrderMapList.stream().collect(Collectors.toMap(SeSettlementOrderMap::getPurchaseOrderId, Function.identity()));
            //插入关联关系
            List<SeSettlementOrderMap> insertSettlementOrderMapList = new ArrayList<>();
            for (SeReconciliationOrder order : orders) {
                //判断当前订单是否已经结算完成
                SeSettlementOrderMap settleOrderMap = settlementOrderMap.get(order.getId());
                BigDecimal haveSettleNum = Optional.ofNullable(settleOrderMap).map(SeSettlementOrderMap::getSettleNum).orElse(BigDecimal.ZERO);
                if (order.getReceivableQuantity() == null || order.getTaxIncludedUnitPrice() == null || (settleOrderMap != null && order.getReceivableQuantity().compareTo(haveSettleNum) <= 0)) {
                    continue;
                }
                SeSettlementOrderMap seSettlementOrderMap = new SeSettlementOrderMap();
                seSettlementOrderMap.setPurchaseOrderId(order.getId());
                seSettlementOrderMap.setSettlementId(settlementId);
                seSettlementOrderMap.setRevision(0);
                seSettlementOrderMap.setDelFlag(0);
                seSettlementOrderMap.setReconciliationBatchId(batch.getId());
                //结算数量
                BigDecimal currentSettleNum = order.getReceivableQuantity().subtract(haveSettleNum);
                seSettlementOrderMap.setSettleNum(currentSettleNum);
                //结算金额
                BigDecimal settleMoney = currentSettleNum.multiply(order.getTaxIncludedUnitPrice());
                seSettlementOrderMap.setSettleMoney(settleMoney);
                insertSettlementOrderMapList.add(seSettlementOrderMap);
                //单条行项目应收金额
                BigDecimal simpleOrderAmount = Optional.ofNullable(calculateAmountInfo(settleMoney, dto)).orElse(BigDecimal.ZERO);
                //累加应收金额
                settleTotalAmountReceivable = settleTotalAmountReceivable.add(simpleOrderAmount);
                //累加订单总金额
                settleTotalOrderAmount = settleTotalOrderAmount.add(settleMoney);
            }
            seSettlementOrderMapService.saveBatch(insertSettlementOrderMapList);
            SeSettlement updateSettlement = calculateAmountInfo(settleTotalOrderAmount, settleTotalAmountReceivable);
            updateSettlement.setId(settlementId);
            updateSettlement.setCreateStatus(SettlementCreateStatusEnum.CREATED_SUCCESS.getCode());
            baseMapper.updateById(updateSettlement);
        } catch (Exception e) {
            log.error("", e);
            seSettlementOrderMapService.remove(Wrappers.<SeSettlementOrderMap>lambdaQuery()
                    .eq(SeSettlementOrderMap::getSettlementId, settlementId)
            );
            SeSettlement updateSettlement = new SeSettlement();
            updateSettlement.setId(settlementId);
            updateSettlement.setCreateStatus(SettlementCreateStatusEnum.CREATION_FAILED.getCode());
            baseMapper.updateById(updateSettlement);
        }

    }

    public BigDecimal calculateAmountInfo(BigDecimal orderAmount, SettlementAddDTO dto) {
        //计算应收金额（乘以 8，除以 1000。设置精度和舍入模式.这里保留2位小数，采用四舍五入模式）
        BigDecimal multiplied = orderAmount.multiply(new BigDecimal(dto.getTaxRate()));
        return multiplied.divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP);
    }

    public String generateSettlementCode() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        String pre = OrderConstant.SETTLEMENT_CODE_PRE + dateStr;
        Integer maxRecord = baseMapper.selectMaxSettlementCodeNum(pre);
        if (null == maxRecord) {
            maxRecord = 0;
        }
        return pre + NumUtil.getIntCode(4, maxRecord + 1);
    }

    public SeSettlement calculateAmountInfo(BigDecimal settleTotalOrderAmount, BigDecimal amountReceivable) {
        SeSettlement updateSettlement = new SeSettlement();
        //订单总金额
        updateSettlement.setSettleTotalOrderAmount(settleTotalOrderAmount);
        //应收金额
        updateSettlement.setAmountReceivable(amountReceivable);
        //回款金额
        updateSettlement.setRetrieveMoneyTotal(BigDecimal.ZERO);
        updateSettlement.setRetrieveMoneyStatus(SettlementRetrieveEnum.NOT_RETRIEVED.getCode());
        updateSettlement.setInvoicingStatus(SettlementInvoiceEnum.NOT_INVOICED.getCode());
        //开票金额
        updateSettlement.setInvoicingMoneyTotal(BigDecimal.ZERO);
        return updateSettlement;
    }

    public BigDecimal getSettleTotalOrderAmount(Long reconciliationBatchId, Long settlementId) {
        BigDecimal result = seSettlementOrderMapMapper.selectSettleTotalPrice(reconciliationBatchId, settlementId);
        return result == null ? BigDecimal.ZERO : new BigDecimal(result.toString());
    }

    public Supplier checkSupplier(String supplierCode) {
        Supplier supplier = supplierMapper.selectOne(Wrappers.<Supplier>lambdaQuery()
                .eq(Supplier::getSupplierCode, supplierCode)
                .last("limit 1")
        );
        if (supplier == null) {
            throw new ValidateCodeException("供应商不存在");
        }
        return supplier;
    }

    public SeReconciliationBatch checkBatch(String reconciliationBatchCode) {
        SeReconciliationBatch batch = seReconciliationBatchMapper.selectOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, reconciliationBatchCode)
                .last("limit 1")
        );
        if (batch == null) {
            throw new ValidateCodeException("对账批次不存在!");
        }
        return batch;
    }

    public void checkCodeAndOrders(SettlementAddDTO dto) {
        //查询结算单是否存在
        int settlementCount = baseMapper.selectCount(Wrappers.<SeSettlement>lambdaQuery()
                .and(w -> {
                    w.eq(SeSettlement::getSettlementName, dto.getSettlementName());
                })
        );
        if (settlementCount > 0) {
            throw new ValidateCodeException("结算单名称已存在！");
        }
    }

    @Override
    public SettlementVO getSettlementById(Long id) {
        SeSettlement settlement = baseMapper.selectById(id);
        SettlementVO vo = new SettlementVO();
        BeanUtil.copyProperties(settlement, vo);
        //回款明细
        List<SettlementRetrieveMapVO> retrieveMapVOList = seSettlementRetrieveMapMapper.selectMapList(Collections.singletonList(id));
        vo.setRetrieveMapList(retrieveMapVOList);

        //发票分配明细
        List<SettlementInvoiceMapVO> invoiceMapVOList = seSettlementInvoiceMapMapper.selectMapList(Collections.singletonList(id));
        vo.setInvoiceMaplist(invoiceMapVOList);

        //设置退款明细
        List<SeRefund> refundDetails = seRefundMapper.selectList(Wrappers.<SeRefund>lambdaQuery()
                .in(SeRefund::getSettlementId, id)
        );
        vo.setRefundDetails(refundDetails);

        //设置回款附件
        if (StringUtils.isNotBlank(vo.getRetrieveFile())) {
            vo.setRetrieveFileList(JSON.parseArray(vo.getRetrieveFile(), SupportingDocument.class));
        }
        return vo;
    }


    @Override
    public Page<SettlementOrderVO> getSettlementOrderPage(Page<SeReconciliationOrder> page, SettlementOrderQuery query) {
        Page<SettlementOrderVO> resultPage = seSettlementOrderMapMapper.getSettlementOrderPage(page, query);
        return resultPage;
    }

    @Override
    public Page<SettlementOrderVO> getSettlementOrderList(Page<SeReconciliationOrder> page, SettlementOrderQuery query) {
        Page<SettlementOrderVO> resultPage = seSettlementOrderMapMapper.getSettlementOrderPage(page, query);
        if (CollUtil.isEmpty(resultPage.getRecords())) {
            return resultPage;
        }
        if (CollUtil.isNotEmpty(resultPage.getRecords())) {
            List<SeRefundDetails> details = seRefundDetailsMapper.selectList(Wrappers.<SeRefundDetails>lambdaQuery()
                    .in(SeRefundDetails::getPurchaseOrderId, resultPage.getRecords().stream().map(SettlementOrderVO::getPurchaseOrderId).collect(Collectors.toList()))
            );
            //未售后数量默认赋值
            resultPage.getRecords().forEach(r -> {
                r.setUnRefundQuantity(r.getSettleNum());
            });
            //根据订单id分组
            if (CollUtil.isNotEmpty(details)) {
                Map<Long, BigDecimal> refundQuantityMap = details.stream().collect(Collectors.groupingBy(SeRefundDetails::getPurchaseOrderId, Collectors.reducing(BigDecimal.ZERO, SeRefundDetails::getRefundNum, BigDecimal::add)));
                //遍历设置未售后数量
                resultPage.getRecords().forEach(r -> {
                    BigDecimal refundQuantity = refundQuantityMap.get(r.getPurchaseOrderId());
                    if (ObjectUtil.isNull(refundQuantity)) {
                        refundQuantity = BigDecimal.ZERO;
                    }
                    r.setUnRefundQuantity(r.getSettleNum().subtract(refundQuantity).setScale(2, RoundingMode.HALF_UP));
                });
            }
        }
        return resultPage;
    }

    // 定义允许排序的字段：key=实体属性名，value=对应的 Lambda 表达式
    private static final Map<String, SFunction<SeSettlement, ?>> SORT_FIELD_MAP = new HashMap<>();

    // 静态代码块初始化排序字段映射（仅允许指定字段排序）
    static {
        SORT_FIELD_MAP.put("retrieveMoneyTotal", SeSettlement::getRetrieveMoneyTotal);         // 到账金额
        SORT_FIELD_MAP.put("tailDifference", SeSettlement::getTailDifference);           // 尾差金额
        SORT_FIELD_MAP.put("retrieveTime", SeSettlement::getRetrieveTime); //到账时间
    }

    public LambdaQueryWrapper<SeSettlement> getLambdaQueryWrapper(SettlementQuery query) {
        LambdaQueryWrapper<SeSettlement> lambdaQuery = new LambdaQueryWrapper<>();
        if (query.getSortColumns() != null && !query.getSortColumns().isEmpty()) {
            for (OrderItem orderItem : query.getSortColumns()) {
                // 1. 校验并获取排序字段对应的 Lambda 表达式
                SFunction<SeSettlement, ?> sortLambda = SORT_FIELD_MAP.get(orderItem.getColumn());
                if (sortLambda != null) {
                    // 3. 添加排序条件（LambdaQueryWrapper 的 orderBy 方法）
                    lambdaQuery.orderBy(true, orderItem.isAsc(), sortLambda);
                }
            }
        } else {
            // 若未指定合法排序字段，可设置默认排序（如按创建时间降序）
            lambdaQuery.orderByDesc(SeSettlement::getId);
        }
        return lambdaQuery;
    }

    @Override
    public IPage<SettlementVO> getSeSettlementPage(Page<SeSettlement> page, SettlementQuery query) {

        Page<SettlementVO> resultPage = baseMapper.getSeSettlementPage(page, query, getLambdaQueryWrapper(query));
        //回款问题
        Map<Long, List<SettlementRetrieveMapVO>> retrieveMap = new HashMap<>();
        if (!resultPage.getRecords().isEmpty()) {
            List<Long> ids = resultPage.getRecords().stream().map(SettlementVO::getId).collect(Collectors.toList());
            List<SettlementRetrieveMapVO> retrieveMapVOList = seSettlementRetrieveMapMapper.selectMapList(ids);
            retrieveMap = retrieveMapVOList.stream().collect(Collectors.groupingBy(SettlementRetrieveMapVO::getSettlementId));
        }
        //发票分配明细
        Map<Long, List<SettlementInvoiceMapVO>> invoiceMap = new HashMap<>();
        if (!resultPage.getRecords().isEmpty()) {
            List<Long> ids = resultPage.getRecords().stream().map(SettlementVO::getId).collect(Collectors.toList());
            List<SettlementInvoiceMapVO> retrieveMapVOList = seSettlementInvoiceMapMapper.selectMapList(ids);
            invoiceMap = retrieveMapVOList.stream().peek(vo -> {
                        if (StringUtils.isNotBlank(vo.getInvoiceUrls())) {
                            vo.setInvoiceFileList(JSON.parseArray(vo.getInvoiceUrls(), SupportingDocument.class));
                        }
                    })
                    .collect(Collectors.groupingBy(SettlementInvoiceMapVO::getSettlementId));
        }
        //退款明细
        Map<Long, List<SeRefund>> refundMap = new HashMap<>(32);
        Map<String, Long> refundCountMap = new HashMap<>(32);
        if (!resultPage.getRecords().isEmpty()) {
            List<Long> ids = resultPage.getRecords().stream().map(SettlementVO::getId).collect(Collectors.toList());
            List<SeRefund> refunds = seRefundMapper.selectList(Wrappers.<SeRefund>lambdaQuery()
                    .in(SeRefund::getSettlementId, ids)
            );
            refundMap = refunds.stream().collect(Collectors.groupingBy(SeRefund::getSettlementId));
            List<SeRefundDetails> rdList = seRefundDetailsMapper.selectList(Wrappers.<SeRefundDetails>lambdaQuery()
                    .in(SeRefundDetails::getSettlementId, ids)
            );
            refundCountMap = rdList.stream().collect(Collectors.groupingBy(SeRefundDetails::getRefundCode, Collectors.counting()));
        }
        Map<Long, List<SettlementRetrieveMapVO>> finalRetrieveMap = retrieveMap;
        Map<Long, List<SettlementInvoiceMapVO>> finalInvoiceMap = invoiceMap;
        Map<Long, List<SeRefund>> finalRefundMap = refundMap;
        Map<String, Long> finalRefundCountMap = refundCountMap;
        return resultPage.convert(r -> {
                    //设置回款明细
                    List<SettlementRetrieveMapVO> retrieveMapVOList = finalRetrieveMap.get(r.getId());
                    if (retrieveMapVOList != null) {
                        r.setRetrieveMapList(retrieveMapVOList);
                    }
                    //设置发票分配明细
                    List<SettlementInvoiceMapVO> invoiceMapVOS = finalInvoiceMap.get(r.getId());
                    if (invoiceMapVOS != null) {
                        r.setInvoiceMaplist(invoiceMapVOS);
                    }
                    //设置退款明细
                    List<SeRefund> details = finalRefundMap.get(r.getId());
                    if (CollUtil.isNotEmpty(details)) {
                        r.setRefundDetails(details);
                        details.forEach(d -> {
                            d.setSupplierCode(r.getSupplierCode());
                            d.setSupplierName(r.getSupplierName());
                            d.setDetailCount(finalRefundCountMap.get(d.getRefundCode()));
                        });
                    }
                    //设置未开票金额
                    r.setNotInvoicingMoneyTotal(r.getRetrieveMoneyTotal().subtract(r.getInvoicingMoneyTotal()));
                    //设置回款附件
                    if (StringUtils.isNotBlank(r.getRetrieveFile())) {
                        r.setRetrieveFileList(JSON.parseArray(r.getRetrieveFile(), SupportingDocument.class));
                    }
                    return r;
                }
        );
    }

    @Override
    public List<SettlementVO> getSeSettlementList(SettlementQuery query) {
        Page<SeSettlement> page = new Page<>(-1, -1);
        Page<SettlementVO> resultPage = baseMapper.getSeSettlementPage(page, query, getLambdaQueryWrapper(query));
        return resultPage.getRecords();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteById(Long id) {
        SeSettlement seSettlement = baseMapper.selectById(id);
        if (seSettlement == null) {
            throw new ValidateCodeException("结算单不存在！");
        }
        int retrieveCount = seSettlementRetrieveMapMapper.selectCount(Wrappers.<SeSettlementRetrieveMap>lambdaQuery()
                .eq(SeSettlementRetrieveMap::getSettlementId, id)
        );
        if (retrieveCount > 0) {
            throw new ValidateCodeException("结算单已回款无法删除");
        }

        int invoiceCount = seSettlementInvoiceMapMapper.selectCount(Wrappers.<SeSettlementInvoiceMap>lambdaQuery()
                .eq(SeSettlementInvoiceMap::getSettlementId, id)
        );
        if (invoiceCount > 0) {
            throw new ValidateCodeException("结算单已开票无法删除");
        }
        int refundCount = seRefundDetailsMapper.selectCount(Wrappers.<SeRefundDetails>lambdaQuery()
                .eq(SeRefundDetails::getSettlementId, id));
        if (refundCount > 0) {
            throw new ValidateCodeException("结算单有退款无法删除");
        }
        //删除结算单
        baseMapper.deleteById(id);
        //删除关联关系
        seSettlementOrderMapMapper.delete(Wrappers.<SeSettlementOrderMap>lambdaQuery().eq(SeSettlementOrderMap::getSettlementId, id));
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateTailDifference(UpdateTailDifferenceDTO dto) {
        SeSettlement seSettlement = baseMapper.selectById(dto.getSettlementId());
        if (seSettlement == null) {
            throw new ValidateCodeException("结算单不存在！");
        }
        //已回款之后不允许调整尾差
        if (SettlementRetrieveEnum.RETRIEVED.getCode().equals(seSettlement.getRetrieveMoneyStatus())) {
            throw new ValidateCodeException("结算单已回款不允许调整尾差！");
        }
        //未回款金额 = 应收金额 - 回款金额 - 尾差金额
        BigDecimal notRetrieveMoneyTotal = seSettlement.getAmountReceivable().subtract(seSettlement.getRetrieveMoneyTotal()).subtract(dto.getTailDifference());
        if (notRetrieveMoneyTotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidateCodeException("应收金额减去尾差金额不能小于收款金额！");
        }
        //更新结算单状态
        SeSettlement updateSettlement = new SeSettlement();
        updateSettlement.setId(dto.getSettlementId());
        updateSettlement.setTailDifference(dto.getTailDifference());
        //未回款金额为0
        if (notRetrieveMoneyTotal.compareTo(BigDecimal.ZERO) == 0) {
            updateSettlement.setRetrieveMoneyStatus(SettlementRetrieveEnum.RETRIEVED.getCode());
        }
        //应收金额大于0
        else if (seSettlement.getRetrieveMoneyTotal().compareTo(BigDecimal.ZERO) > 0) {
            updateSettlement.setRetrieveMoneyStatus(SettlementRetrieveEnum.PART_RETRIEVED.getCode());
        }
        updateSettlement.setRevision(seSettlement.getRevision());
        int updateNum = baseMapper.updateById(updateSettlement);
        if (updateNum == 0) {
            throw new ValidateCodeException("数据已过期，请刷新后重试！");
        }
        //插入尾差调整记录
        SeSettlementTailLog tailLog = new SeSettlementTailLog();
        tailLog.setSettlementId(seSettlement.getId());
        tailLog.setCreatedByFullName(SecurityUtils.getUser().getFullname());
        tailLog.setUpdatedByFullName(SecurityUtils.getUser().getFullname());
        tailLog.setTailDifference(dto.getTailDifference());
        tailLog.setRetrieveMoneyTotal(seSettlement.getAmountReceivable().subtract(dto.getTailDifference()));
        tailLog.setAmountReceivable(seSettlement.getAmountReceivable());
        tailLog.setSettlementCode(seSettlement.getSettlementCode());
        tailLog.setSettlementName(seSettlement.getSettlementName());
        seSettlementTailLogMapper.insert(tailLog);
        return Boolean.TRUE;
    }

    @Override
    public void exportSettleAndInvoice(HttpServletRequest req, HttpServletResponse resp, SettlementQuery query) {
        List<SettlementAndInvoiceVO> list = seSettlementMapper.getSettleAndInvoice(query, getLambdaQueryWrapper(query));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<SettlementAndInvoiceExport> result = new ArrayList<>();
        for (SettlementAndInvoiceVO vo : list) {
            SettlementAndInvoiceExport export = new SettlementAndInvoiceExport();
            BeanUtil.copyProperties(vo, export);
            export.setInvoicingApplyTimeStr(null == vo.getInvoicingApplyTime() ? "" : formatter.format(vo.getInvoicingApplyTime()));
            export.setInvoicingDateStr(null == vo.getInvoicingDate() ? "" : formatter.format(vo.getInvoicingDate()));
            result.add(export);
        }

        //写入信息
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, "结算单开票信息.xlsx")) {
            EasyExcelFactory.write(outputStream, SettlementAndInvoiceExport.class)
                    .excelType(ExcelTypeEnum.XLSX).sheet("sheet")
                    .doWrite(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @Override
    public Boolean fillRetrieveRemark(FillRetrieveRemarkDTO dto) {
        SeSettlement current = seSettlementMapper.selectById(dto.getSettlementId());
        if (current == null) {
            throw new ValidateCodeException("结算单不存在！");
        }
        String retrieveFile = "";
        if (null != dto.getRetrieveFileList() && !dto.getRetrieveFileList().isEmpty()) {
            retrieveFile = JSON.toJSONString(dto.getRetrieveFileList());
        }
        int updateNum = seSettlementMapper.update(null, Wrappers.lambdaUpdate(SeSettlement.class)
                .set(SeSettlement::getRetrieveFile, retrieveFile)
                .set(SeSettlement::getRetrieveRemark, dto.getRetrieveRemark())
                .eq(SeSettlement::getId, current.getId())
                .eq(SeSettlement::getRevision, current.getRevision())
        );
        if (updateNum == 0) {
            throw new ValidateCodeException("数据已过期，请刷新后再试！");
        }
        return Boolean.TRUE;
    }
}
