package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.entity.SysRole;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.biz.ShopSAPageInfo;
import com.cnpc.shop.purchaseorder.constant.OrderConstant;
import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;
import com.cnpc.shop.purchaseorder.dto.*;
import com.cnpc.shop.purchaseorder.entity.*;
import com.cnpc.shop.purchaseorder.enums.*;
import com.cnpc.shop.purchaseorder.mapper.SeReconciliationBatchMapper;
import com.cnpc.shop.purchaseorder.mapper.SeReconciliationOrderMapper;
import com.cnpc.shop.purchaseorder.mapper.SeSettlementOrderMapMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsOverduePurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.query.overdueorder.NewOverdueOrderPageQuery;
import com.cnpc.shop.purchaseorder.query.reconciliationbatch.ReconciliationBatchListQuery;
import com.cnpc.shop.purchaseorder.service.*;
import com.cnpc.shop.purchaseorder.vo.ReconciliationBatchOverview;
import com.cnpc.shop.purchaseorder.vo.ReconciliationBatchVO;
import com.cnpc.shop.purchaseorder.vo.reconciliationbatch.BatchCancelDetailVO;
import com.cnpc.shop.purchaseorder.vo.statistic.BatchPageStatisticsVO;
import com.cnpc.shop.purchaseorder.vo.statistic.ReconciliationBatchStatisticsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.elasticsearch.action.admin.indices.refresh.RefreshRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.joda.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * 对账批次表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeReconciliationBatchServiceImpl extends ServiceImpl<SeReconciliationBatchMapper, SeReconciliationBatch> implements SeReconciliationBatchService {

    private final EsOverduePurchaseOrderMapper esOverduePurchaseOrderMapper;

    private final SeReconciliationOrderService seReconciliationOrderService;
    private final SeReconciliationOrderMapper seReconciliationOrderMapper;
    private final SeSettlementOrderMapMapper seSettlementOrderMapMapper;

    private final SeCommunicationEditLogService seCommunicationEditLogService;

    private final SeReconciliationAuditLogService seReconciliationAuditLogService;

    private final OverduePurchaseOrderService overduePurchaseOrderService;

    private final RestHighLevelClient restHighLevelClient;

    private final Executor customThreadPool;
    private final RemoteRoleService remoteRoleService;
    private final SupplierService supplierService;
    private final RemoteDictService remoteDictService;
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public Boolean createBatch(ReconciliationBatchParamDTO batchParamDTO) {
//        ShopUser user = SecurityUtils.getUser();
////        List<SeReconciliationOrder> insertOrder = new ArrayList<>();
//        // 1.校验所选行项目是否已创建了对账 EsOverduePurchaseOrder 表中 商品是否存在批次编号，如果存在，则不能创建
////        List<EsOverduePurchaseOrder> purchaseOrders = esOverduePurchaseOrderMapper.selectList(EsWrappers.lambdaQuery(EsOverduePurchaseOrder.class).in(EsOverduePurchaseOrder::getId, batchParamDTO.getReconciliationOrderIdList()));
////        if (CollectionUtils.isEmpty(purchaseOrders)) {
////            throw new ValidateCodeException("订单商品无法查询，请选择正确的订单商品信息！");
////        }
//
////        for (EsOverduePurchaseOrder purchaseOrder : purchaseOrders) {
////            if (StringUtils.isNotBlank(purchaseOrder.getReconciliationBatchCode())) {
////                throw new ValidateCodeException("所选的订单商品已创建过对账批次，不可重复创建！");
////            }
////            SeReconciliationOrder order = new SeReconciliationOrder();
////            BeanUtil.copyProperties(purchaseOrder, order, "id");
////            order.setOrderEsId(purchaseOrder.getId());
////            insertOrder.add(order);
////        }
//        // 校验批次编号名称是否已存在
//        int count = this.count(Wrappers.<SeReconciliationBatch>lambdaQuery().eq(SeReconciliationBatch::getReconciliationBatchCode, batchParamDTO.getReconciliationBatchCode()));
//        if (count > 0) {
//            throw new ValidateCodeException("批次编号已存在，请重新输入！");
//        }
//        int count1 = this.count(Wrappers.<SeReconciliationBatch>lambdaQuery().eq(SeReconciliationBatch::getReconciliationBatchName, batchParamDTO.getReconciliationBatchName()));
//        if (count1 > 0) {
//            throw new ValidateCodeException("批次名称已存在，请重新输入！");
//        }
////        // 校验供应商是否匹配
////        Long aLong = esOverduePurchaseOrderMapper.selectCount(EsWrappers.lambdaQuery(EsOverduePurchaseOrder.class)
////                .in(EsOverduePurchaseOrder::getId, batchParamDTO.getReconciliationOrderIdList())
////                .eq(EsOverduePurchaseOrder::getSupplierCode, batchParamDTO.getSupplierCode())
////        );
////        if (!aLong.equals((long) batchParamDTO.getReconciliationOrderIdList().size())) {
////            throw new ValidateCodeException("供应商与所选订单不匹配，请检查！");
////        }
//        // 2.存储批次信息进入主表
//        SeReconciliationBatch insertBatch = new SeReconciliationBatch();
//        insertBatch.setReconciliationBatchCode(batchParamDTO.getReconciliationBatchCode());
//        insertBatch.setReconciliationBatchName(batchParamDTO.getReconciliationBatchName());
////        insertBatch.setReconciliationStatus(ReconciliationBatchStatusEnum.PENDING.getCode());
//        insertBatch.setReconciliationRemark(batchParamDTO.getReconciliationRemark());
//        insertBatch.setCreatedByFullName(user.getFullname());
//        insertBatch.setSupplierCode(batchParamDTO.getSupplierCode());
//        insertBatch.setSupplierName(batchParamDTO.getSupplierName());
//        this.save(insertBatch);

    /// /        // 3.根据订单号行项目号查询订单行项目信息，存储到tb_se_reconciliation_order中
    /// /        insertOrder.forEach(order -> {
    /// /
    /// /            order.setReconciliationBatchCode(insertBatch.getReconciliationBatchCode());
    /// /            order.setReconciliationBatchName(insertBatch.getReconciliationBatchName());
    /// /        });
    /// /        seReconciliationOrderService.saveBatch(insertOrder);
//        return Boolean.TRUE;
//    }
    @Override
    public ReconciliationBatchVO getInfoByBatchCode(String batchCode) {
        SeReconciliationBatch reconciliationBatch = this.getOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, batchCode)
        );
        if (ObjectUtils.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("该对账批次无法查询！");
        }
        ReconciliationBatchVO result = new ReconciliationBatchVO();
        BeanUtil.copyProperties(reconciliationBatch, result);
        // 单独调用接口分页查询
//        List<SeReconciliationOrder> orders = seReconciliationOrderService.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
//                .eq(SeReconciliationOrder::getReconciliationBatchCode, reconciliationBatch.getReconciliationBatchCode())
//        );
//        result.setOrders(orders);
        return result;
    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public Boolean updateBatch(ReconciliationBatchParamDTO batchParamDTO) {
//        SeReconciliationBatch batch = this.getById(batchParamDTO.getBatchId());
//        // 原批次编码
//        String originalBatchCode = batch.getReconciliationBatchCode();
//        if (ObjectUtils.isEmpty(batch)) {
//            return Boolean.FALSE;
//        }
//        if (!ReconciliationBatchStatusEnum.CREATING.getCode().equals(batch.getReconciliationStatus())) {
//            throw new ValidateCodeException("请等待数据同步完成后在进行编辑！");
//        }
//        if (!(ReconciliationBatchStatusEnum.PENDING.getCode().equals(batch.getReconciliationStatus()) || ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(batch.getReconciliationStatus()))) {
//            throw new ValidateCodeException("当前批次状态不是待处理或处理中，不能修改！");
//        }
//        // 查询批次号和批次名称是否已存在
//        int count = this.count(Wrappers.<SeReconciliationBatch>lambdaQuery()
//                .ne(SeReconciliationBatch::getId, batchParamDTO.getBatchId())
//                .and(o -> o.eq(SeReconciliationBatch::getReconciliationBatchCode, batch.getReconciliationBatchCode())
//                        .or().eq(SeReconciliationBatch::getReconciliationBatchName, batch.getReconciliationBatchName())
//                )
//        );
//        if (count > 0) {
//            throw new ValidateCodeException("批次号或批次名称已存在！");
//        }
//        // 校验供应商是否匹配
////        List<String> orderIdList = batchParamDTO.getReconciliationOrderIdList();
////        Long aLong = esOverduePurchaseOrderMapper.selectCount(EsWrappers.lambdaQuery(EsOverduePurchaseOrder.class)
////                .in(EsOverduePurchaseOrder::getId, orderIdList)
////                .eq(EsOverduePurchaseOrder::getSupplierCode, batch.getSupplierCode())
////        );
////        if (!aLong.equals((long) batchParamDTO.getReconciliationOrderIdList().size())) {
////            throw new ValidateCodeException("供应商与所选订单不匹配，请检查！");
////        }
//

    /// /        // 筛选出新增商品和删除商品
    /// /        List<SeReconciliationOrder> originalOrders = seReconciliationOrderService.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
    /// /                .eq(SeReconciliationOrder::getReconciliationBatchCode, originalBatchCode)
    /// /                .select(SeReconciliationOrder::getOrderEsId)
    /// /        );
    /// /        if (CollectionUtils.isNotEmpty(originalOrders)) {
    /// /            // 处理新增、删除商品
    /// /            List<String> originalEsIdSet = originalOrders.stream().map(SeReconciliationOrder::getOrderEsId).distinct().collect(Collectors.toList());
    /// /            List<String> esIdSet = new ArrayList<>(orderIdList);
    /// /            List<String> addEsIds = esIdSet.stream()
    /// /                    .filter(id -> !originalEsIdSet.contains(id))
    /// /                    .collect(Collectors.toList());
    /// /            List<String> removeEsIds = originalEsIdSet.stream()
    /// /                    .filter(id -> !esIdSet.contains(id))
    /// /                    .collect(Collectors.toList());
    /// /            if (CollectionUtils.isNotEmpty(removeEsIds)) {
    /// /                // 删除商品
    /// /                seReconciliationOrderService.remove(Wrappers.<SeReconciliationOrder>lambdaQuery()
    /// /                        .in(SeReconciliationOrder::getOrderEsId, removeEsIds)
    /// /                        .eq(SeReconciliationOrder::getSupplierCode, originalBatchCode)
    /// /                );
    /// /                // 移除删除商品的es存储的批次
    /// /                esOverduePurchaseOrderMapper.update(null, EsWrappers.lambdaUpdate(EsOverduePurchaseOrder.class)
    /// /                        .set(EsOverduePurchaseOrder::getSupplierCode, null)
    /// /                        .in(EsOverduePurchaseOrder::getId, removeEsIds)
    /// /                );
    /// /            }
    /// /            if (CollectionUtils.isNotEmpty(addEsIds)) {
    /// /                // 新增商品
    /// /                List<EsOverduePurchaseOrder> purchaseOrders = esOverduePurchaseOrderMapper.selectList(EsWrappers.lambdaQuery(EsOverduePurchaseOrder.class)
    /// /                        .in(EsOverduePurchaseOrder::getId, addEsIds)
    /// /                );
    /// /                List<SeReconciliationOrder> insertOrders = new ArrayList<>();
    /// /                for (EsOverduePurchaseOrder purchaseOrder : purchaseOrders) {
    /// /                    SeReconciliationOrder order = new SeReconciliationOrder();
    /// /                    BeanUtil.copyProperties(purchaseOrder, order, "id");
    /// /                    order.setOrderEsId(purchaseOrder.getId());
    /// /                    order.setSupplierCode(batchParamDTO.getSupplierCode());
    /// /                    order.setSupplierName(batchParamDTO.getSupplierName());
    /// /                    order.setReconciliationBatchName(batchParamDTO.getReconciliationBatchName());
    /// /                    order.setReconciliationBatchCode(batchParamDTO.getReconciliationBatchCode());
    /// /                    insertOrders.add(order);
    /// /                }
    /// /                seReconciliationOrderService.saveBatch(insertOrders);
    /// /            }
    /// /
    /// /        }
//
//        // 更新es中的批次号
//        esOverduePurchaseOrderMapper.update(null, EsWrappers.lambdaUpdate(EsOverduePurchaseOrder.class)
//                .set(EsOverduePurchaseOrder::getReconciliationBatchCode, batchParamDTO.getReconciliationBatchCode())
//                .eq(EsOverduePurchaseOrder::getReconciliationBatchCode, originalBatchCode)
//        );
//
//        // 更新批次号和批次名称
//        SeReconciliationBatch seReconciliationBatch = new SeReconciliationBatch();
//        seReconciliationBatch.setId(batch.getId());
//        seReconciliationBatch.setReconciliationBatchCode(batchParamDTO.getReconciliationBatchCode());
//        seReconciliationBatch.setReconciliationBatchName(batchParamDTO.getReconciliationBatchName());
//        seReconciliationBatch.setSupplierCode(batchParamDTO.getSupplierCode());
//        seReconciliationBatch.setSupplierName(batchParamDTO.getSupplierName());
//        this.updateById(seReconciliationBatch);
//
//        seReconciliationOrderService.update(Wrappers.<SeReconciliationOrder>lambdaUpdate()
//                .eq(SeReconciliationOrder::getReconciliationBatchCode, originalBatchCode)
//                .set(SeReconciliationOrder::getReconciliationBatchCode, batchParamDTO.getReconciliationBatchCode())
//                .set(SeReconciliationOrder::getReconciliationBatchName, batchParamDTO.getReconciliationBatchName())
//        );
//        return Boolean.TRUE;
//    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchSetOrderStatus(ReconciliationSetOrderStatusDTO orderStatusDTO) {
        ShopUser user = SecurityUtils.getUser();
        // 1. 校验reconciliationStatus参数
        String status = orderStatusDTO.getReconciliationStatus();

//        OrderReconciliationStatusEnum statusEnum = OrderReconciliationStatusEnum.getEnumByCode(orderStatusDTO.getReconciliationStatus());
        if (StringUtils.isBlank(status)) {
            throw new ValidateCodeException("状态不能为空！");
        }
//        if (ObjectUtils.isEmpty(statusEnum)) {
//            throw new ValidateCodeException("状态不能为空！");
//        }
        // 2. 校验对账批次状态
        SeReconciliationOrder reconciliationOrder = seReconciliationOrderService.getById(orderStatusDTO.getReconciliationOrderId());
        if (ObjectUtils.isEmpty(reconciliationOrder)) {
            throw new ValidateCodeException("请选择正确的订单行项目数据！");
        }
        SeReconciliationBatch reconciliationBatch = this.getOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, reconciliationOrder.getReconciliationBatchCode())
                .last("limit 1")
                .select(SeReconciliationBatch::getId, SeReconciliationBatch::getReconciliationStatus)
        );
        if (ObjectUtils.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("当前订单无对应的对账批次！");
        }
        if (!ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus())
        ) {
            throw new ValidateCodeException("对账批次未创建完成，不能设置！");
        }
        SeReconciliationOrder updateOrder = new SeReconciliationOrder();
        BigDecimal disputeQuantity = ObjectUtils.isNotEmpty(reconciliationOrder.getDisputeQuantity()) ? reconciliationOrder.getDisputeQuantity() : BigDecimal.ZERO;
        BigDecimal receivableQuantity = ObjectUtils.isNotEmpty(reconciliationOrder.getReceivableQuantity()) ? reconciliationOrder.getReceivableQuantity() : BigDecimal.ZERO;
//        switch (statusEnum) {
//            case RECEIVABLE: // 争议转应收
        switch (status) {
            case "1": // 争议转应收
                if (orderStatusDTO.getQuantity().compareTo(disputeQuantity) > 0) {
                    throw new ValidateCodeException("输入的数量不能大于争议数量！");
                }
                updateOrder.setDisputeQuantity(disputeQuantity.subtract(orderStatusDTO.getQuantity()));
                updateOrder.setReceivableQuantity(receivableQuantity.add(orderStatusDTO.getQuantity()));
                break;
//            case CONTROVERSY: // 应收转争议
            case "3": // 应收转争议
                if (orderStatusDTO.getQuantity().compareTo(receivableQuantity) > 0) {
                    throw new ValidateCodeException("输入的数量不能大于应收数量！");
                }
                // 添加校验：审核状态 不是：-1.待审核,1.初审通过 的时候，才能操作应收转争议
                if (OrderAuditStateEnum.UNAUDITED.getCode().equals(reconciliationOrder.getAuditStatus()) ||
                        OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode().equals(reconciliationOrder.getAuditStatus())
                ) {
                    throw new ValidateCodeException("请等待审批通过后在进行操作！");
                }
                // 校验应收数量未创建结算单
                List<SeSettlementOrderMap> seSettlementOrderMaps = seSettlementOrderMapMapper.selectList(Wrappers.<SeSettlementOrderMap>lambdaQuery()
                        .eq(SeSettlementOrderMap::getReconciliationBatchId, reconciliationBatch.getId())
                        .eq(SeSettlementOrderMap::getPurchaseOrderId, reconciliationOrder.getId())
                        .select(SeSettlementOrderMap::getSettleNum)
                );
                if (CollectionUtils.isNotEmpty(seSettlementOrderMaps)) {
                    BigDecimal reduce = seSettlementOrderMaps.stream()
                            .map(SeSettlementOrderMap::getSettleNum)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    if (reduce.compareTo(receivableQuantity.subtract(orderStatusDTO.getQuantity())) > 0) {
                        throw new ValidateCodeException("应收订单已创建了结算单，不能转入到争议订单中！");
                    }
                }
                updateOrder.setReceivableQuantity(receivableQuantity.subtract(orderStatusDTO.getQuantity()));
                updateOrder.setDisputeQuantity(disputeQuantity.add(orderStatusDTO.getQuantity()));
                // 设置状态为待处理
                updateOrder.setAuditStatus(OrderAuditStateEnum.PENDING.getCode());
                break;
            case "10": //待处理
                // 当前商品状态是待提交，才能设置为待处理：清空证明材料，修改状态
                if (!OrderAuditStateEnum.UNSUBMITTED.getCode().equals(reconciliationOrder.getAuditStatus())) {
                    throw new ValidateCodeException("当前状态不是待提交状态！");
                }
                seReconciliationOrderService.update(Wrappers.<SeReconciliationOrder>lambdaUpdate()
                        .set(SeReconciliationOrder::getAuditStatus, OrderAuditStateEnum.PENDING.getCode())
                        .set(SeReconciliationOrder::getReconciliationFilePath, null)
                        .set(SeReconciliationOrder::getReconciliationFilePathName, null)
                        .eq(SeReconciliationOrder::getId, reconciliationOrder.getId())
                );
                return Boolean.TRUE;
            case "11": //待提交
                // 当前订单商品状态是待处理，才能设置为待提交：保存证明材料，修改状态
                if (!OrderAuditStateEnum.PENDING.getCode().equals(reconciliationOrder.getAuditStatus())) {
                    throw new ValidateCodeException("当前状态不是待处理状态！");
                }
                seReconciliationOrderService.update(Wrappers.<SeReconciliationOrder>lambdaUpdate()
                        .set(SeReconciliationOrder::getAuditStatus, OrderAuditStateEnum.UNSUBMITTED.getCode())
                        .set(SeReconciliationOrder::getReconciliationFilePath, orderStatusDTO.getReconciliationFilePath())
                        .set(SeReconciliationOrder::getReconciliationFilePathName, orderStatusDTO.getReconciliationFilePathName())
                        .eq(SeReconciliationOrder::getId, reconciliationOrder.getId())
                );
                return Boolean.TRUE;
            default:
                throw new ValidateCodeException("只能争议订单、应收订单互相转换！");
        }
        // 4.修改
        seReconciliationOrderService.update(updateOrder, Wrappers.<SeReconciliationOrder>lambdaUpdate()
                .set(SeReconciliationOrder::getReconciliationCount, reconciliationOrder.getReconciliationCount() + 1)
                .set(ObjectUtils.isEmpty(updateOrder.getDisputeQuantity()) || BigDecimal.ZERO.compareTo(updateOrder.getDisputeQuantity()) == 0, SeReconciliationOrder::getAuditStatus, OrderAuditStateEnum.NO_NEED_AUDIT.getCode())
                .set(ObjectUtils.isEmpty(updateOrder.getDisputeQuantity()) || BigDecimal.ZERO.compareTo(updateOrder.getDisputeQuantity()) == 0, SeReconciliationOrder::getAuditUserName, null)
                .set(ObjectUtils.isEmpty(updateOrder.getDisputeQuantity()) || BigDecimal.ZERO.compareTo(updateOrder.getDisputeQuantity()) == 0, SeReconciliationOrder::getAuditFullName, null)
                .set(ObjectUtils.isEmpty(updateOrder.getDisputeQuantity()) || BigDecimal.ZERO.compareTo(updateOrder.getDisputeQuantity()) == 0, SeReconciliationOrder::getAuditTime, null)
                .set(ObjectUtils.isEmpty(updateOrder.getDisputeQuantity()) || BigDecimal.ZERO.compareTo(updateOrder.getDisputeQuantity()) == 0, SeReconciliationOrder::getAuditRemark, null)
                .eq(SeReconciliationOrder::getId, reconciliationOrder.getId())
        );
        // 插入最新记录
        List<SeCommunicationEditLog> insertOrdersLog = new ArrayList<>(2);
        // 应收
        SeCommunicationEditLog editLogReceivable = buildSeCommunicationEditLog(user, orderStatusDTO, reconciliationOrder, EditLogOperationTypeEnum.SETTING);
        editLogReceivable.setReconciliationStatus(OrderReconciliationStatusEnum.RECEIVABLE.getCode());
        editLogReceivable.setInitialQuantity(receivableQuantity);
        BigDecimal receivableQuantity1 = ObjectUtils.isNotEmpty(updateOrder.getReceivableQuantity()) ? updateOrder.getReceivableQuantity() : BigDecimal.ZERO;
        editLogReceivable.setChangeQuantity(receivableQuantity1.subtract(receivableQuantity));
        editLogReceivable.setAfterChangeQuantity(receivableQuantity1);
        insertOrdersLog.add(editLogReceivable);
        // 争议
        SeCommunicationEditLog editLogControversy = buildSeCommunicationEditLog(user, orderStatusDTO, reconciliationOrder, EditLogOperationTypeEnum.SETTING);
        editLogControversy.setReconciliationStatus(OrderReconciliationStatusEnum.CONTROVERSY.getCode());
        editLogControversy.setInitialQuantity(disputeQuantity);
        BigDecimal disputeQuantity1 = ObjectUtils.isNotEmpty(updateOrder.getDisputeQuantity()) ? updateOrder.getDisputeQuantity() : BigDecimal.ZERO;
        editLogControversy.setChangeQuantity(disputeQuantity1.subtract(disputeQuantity));
        editLogControversy.setAfterChangeQuantity(disputeQuantity1);
        insertOrdersLog.add(editLogControversy);
        seCommunicationEditLogService.saveBatch(insertOrdersLog);
        return Boolean.TRUE;
    }

    /**
     *
     * @param user 用户
     * @param orderStatusDTO 入参
     * @param reconciliationOrder 原值
     * @return
     */
    private SeCommunicationEditLog buildSeCommunicationEditLog(ShopUser user, ReconciliationSetOrderStatusDTO orderStatusDTO, SeReconciliationOrder reconciliationOrder, EditLogOperationTypeEnum operationTypeEnum) {
        SeCommunicationEditLog editLogControversy = new SeCommunicationEditLog();
        editLogControversy.setReconciliationUserName(user.getUsername());
        editLogControversy.setReconciliationFullName(user.getFullname());
        editLogControversy.setReconciliationTime(LocalDateTime.now());
        if (ObjectUtils.isNotEmpty(orderStatusDTO)) {
            editLogControversy.setReconciliationCommunicationType(StringUtils.isNotBlank(orderStatusDTO.getReconciliationCommunicationType()) ? orderStatusDTO.getReconciliationCommunicationType() : "");
            editLogControversy.setReconciliationFilePath(StringUtils.isNotBlank(orderStatusDTO.getReconciliationFilePath()) ? orderStatusDTO.getReconciliationFilePath() : "");
            editLogControversy.setReconciliationFilePathName(StringUtils.isNotBlank(orderStatusDTO.getReconciliationFilePathName()) ? orderStatusDTO.getReconciliationFilePathName() : "");
            editLogControversy.setReconciliationRemark(orderStatusDTO.getRemark());
        }
        editLogControversy.setReconciliationOrderId(reconciliationOrder.getId());
        editLogControversy.setReconciliationBatchCode(reconciliationOrder.getReconciliationBatchCode());
        editLogControversy.setPurchaseOrderNo(reconciliationOrder.getPurchaseOrderNo());
        editLogControversy.setLineItemNo(reconciliationOrder.getLineItemNo());
        editLogControversy.setOperationType(operationTypeEnum.getCode());
        return editLogControversy;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean firstBatchAuditOrder(ReconciliationBatchAuditOrderDTO auditOrderDTO) {
        if (StringUtils.isBlank(auditOrderDTO.getReconciliationAuditStatus()) || (!"0".equals(auditOrderDTO.getReconciliationAuditStatus()) && !"1".equals(auditOrderDTO.getReconciliationAuditStatus()))) {
            throw new ValidateCodeException("审核状态不能为空！");
        }
        ShopUser user = SecurityUtils.getUser();
        List<Long> orderIdList = auditOrderDTO.getReconciliationOrderIdList();
        List<SeReconciliationOrder> orders = seReconciliationOrderService.list(Wrappers.lambdaQuery(SeReconciliationOrder.class)
                .in(SeReconciliationOrder::getId, orderIdList)
                .eq(SeReconciliationOrder::getAuditStatus, OrderAuditStateEnum.UNAUDITED.getCode())
        );
        if (orders.size() < orderIdList.size()) {
            throw new ValidateCodeException("当前商品未在待审核状态，请刷新后重试");
        }

        List<SeReconciliationOrder> updateOrders = new ArrayList<>();
        List<SeReconciliationAuditLog> insertOrdersAuditLog = new ArrayList<>();

        // 查询订单审核的争议数量
        List<SeCommunicationEditLog> disputedReviewsNumberList = seCommunicationEditLogService.queryDisputedReviewsNumberByOrderIds(orderIdList);
        if (ObjectUtils.isEmpty(disputedReviewsNumberList)) {
            throw new ValidateCodeException("无法查询需审核的订单争议数量！");
        }
        Map<Long, BigDecimal> disputedReviewsNumberMap = disputedReviewsNumberList.stream().collect(Collectors.toMap(SeCommunicationEditLog::getReconciliationOrderId, SeCommunicationEditLog::getInitialQuantity));
        List<SeCommunicationEditLog> insertOrdersLog = new ArrayList<>();
        for (SeReconciliationOrder order : orders) {
            if (!disputedReviewsNumberMap.containsKey(order.getId())) {
                throw new ValidateCodeException("无法查询需审核的订单争议数量！");
            }
            BigDecimal auditNumber = disputedReviewsNumberMap.get(order.getId());
            SeReconciliationOrder updateOrder = new SeReconciliationOrder();
            updateOrder.setId(order.getId());
            if (WhetherEnum.YES.getCode().equals(auditOrderDTO.getReconciliationAuditStatus())) {
                updateOrder.setAuditStatus(OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode());
            } else {
                // 初审驳回
                updateOrder.setAuditStatus(OrderAuditStateEnum.ONE_LEADER_AUDIT_REJECT.getCode());
                // 恢复争议数量
                updateOrder.setDisputeQuantity(order.getDisputeQuantity().add(auditNumber));
                BigDecimal cancelQuantity = ObjectUtils.isNotEmpty(order.getCancelQuantity()) ? order.getCancelQuantity() : BigDecimal.ZERO;
                updateOrder.setCancelQuantity(cancelQuantity.subtract(auditNumber));
                // 保存变更记录
                // 人工取消
                SeCommunicationEditLog editLogReceivable = buildSeCommunicationEditLog(user, null, order, EditLogOperationTypeEnum.AUDIT);
                editLogReceivable.setReconciliationStatus(OrderReconciliationStatusEnum.ARTIFICIAL_CANCEL.getCode());
                editLogReceivable.setInitialQuantity(cancelQuantity);
                editLogReceivable.setChangeQuantity(auditNumber.negate());
                editLogReceivable.setAfterChangeQuantity(updateOrder.getCancelQuantity());
                insertOrdersLog.add(editLogReceivable);
                // 争议
                SeCommunicationEditLog editLogControversy = buildSeCommunicationEditLog(user, null, order, EditLogOperationTypeEnum.AUDIT);
                editLogControversy.setReconciliationStatus(OrderReconciliationStatusEnum.CONTROVERSY.getCode());
                editLogControversy.setInitialQuantity(order.getDisputeQuantity());
                editLogControversy.setChangeQuantity(auditNumber);
                editLogControversy.setAfterChangeQuantity(updateOrder.getDisputeQuantity());
                insertOrdersLog.add(editLogControversy);
            }
            updateOrder.setAuditUserName(user.getUsername());
            updateOrder.setAuditFullName(user.getFullname());
            updateOrder.setAuditTime(LocalDateTime.now());
            updateOrder.setAuditRemark(StringUtils.isNotBlank(auditOrderDTO.getRemark()) ? auditOrderDTO.getRemark() : "");
            updateOrders.add(updateOrder);

            SeReconciliationAuditLog auditLog = new SeReconciliationAuditLog();
            auditLog.setReconciliationOrderId(order.getId());
            if (WhetherEnum.YES.getCode().equals(auditOrderDTO.getReconciliationAuditStatus())) {
                // 初审通过
                auditLog.setAuditStatus(OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode());
            } else {
                // 初审驳回
                auditLog.setAuditStatus(OrderAuditStateEnum.ONE_LEADER_AUDIT_REJECT.getCode());
            }
            auditLog.setAuditUsername(user.getUsername());
            auditLog.setAuditFullname(user.getFullname());
            auditLog.setAuditTime(LocalDateTime.now());
            auditLog.setAuditRemark(auditOrderDTO.getRemark());
            // 保存审核数量
            auditLog.setAuditNumber(auditNumber);
            insertOrdersAuditLog.add(auditLog);
        }
        if (CollectionUtils.isNotEmpty(updateOrders)) {
            seReconciliationOrderService.updateBatchById(updateOrders);
        }
        if (CollectionUtils.isNotEmpty(insertOrdersLog)) {
            seCommunicationEditLogService.saveBatch(insertOrdersLog);
        }
        if (CollectionUtils.isNotEmpty(insertOrdersAuditLog)) {
            seReconciliationAuditLogService.saveBatch(insertOrdersAuditLog);
        }
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchAuditOrder(ReconciliationBatchAuditOrderDTO auditOrderDTO) {
        if ((!"0".equals(auditOrderDTO.getReconciliationAuditStatus()) && !"1".equals(auditOrderDTO.getReconciliationAuditStatus()))) {
            throw new ValidateCodeException("审核状态错误！");
        }
        ShopUser user = SecurityUtils.getUser();
        List<Long> orderIdList = auditOrderDTO.getReconciliationOrderIdList();
        List<SeReconciliationOrder> orders = seReconciliationOrderService.listByIds(orderIdList);
        List<SeReconciliationOrder> updateOrders = new ArrayList<>();
        List<SeReconciliationAuditLog> insertOrdersAuditLog = new ArrayList<>();
        // 查询订单审核的争议数量
        List<SeCommunicationEditLog> disputedReviewsNumberList = seCommunicationEditLogService.queryDisputedReviewsNumberByOrderIds(orderIdList);
        if (ObjectUtils.isEmpty(disputedReviewsNumberList)) {
            throw new ValidateCodeException("无法查询需审核的订单争议数量！");
        }
        Map<Long, BigDecimal> disputedReviewsNumberMap = disputedReviewsNumberList.stream().collect(Collectors.toMap(SeCommunicationEditLog::getReconciliationOrderId, SeCommunicationEditLog::getInitialQuantity));

        List<SeCommunicationEditLog> insertOrdersLog = new ArrayList<>();
        for (SeReconciliationOrder order : orders) {
            if (!OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode().equals(order.getAuditStatus())) {
                throw new ValidateCodeException("当前状态不是初审通过！");
            }
            if (!disputedReviewsNumberMap.containsKey(order.getId())) {
                throw new ValidateCodeException("无法查询需审核的订单争议数量！");
            }
            BigDecimal auditNumber = disputedReviewsNumberMap.get(order.getId());

            SeReconciliationOrder updateOrder = new SeReconciliationOrder();
            updateOrder.setId(order.getId());
            updateOrder.setAuditUserName(user.getUsername());
            updateOrder.setAuditFullName(user.getFullname());
            updateOrder.setAuditTime(LocalDateTime.now());
            updateOrder.setAuditRemark(StringUtils.isNotBlank(auditOrderDTO.getRemark()) ? auditOrderDTO.getRemark() : "");
            BigDecimal disputeQuantity = ObjectUtils.isNotEmpty(order.getDisputeQuantity()) ? order.getDisputeQuantity() : BigDecimal.ZERO;
            BigDecimal cancelQuantity = ObjectUtils.isNotEmpty(order.getCancelQuantity()) ? order.getCancelQuantity() : BigDecimal.ZERO;
            if ("1".equals(auditOrderDTO.getReconciliationAuditStatus())) {
                updateOrder.setAuditStatus(OrderAuditStateEnum.TWO_LEADER_AUDIT_PASS.getCode());
            } else {
                updateOrder.setAuditStatus(OrderAuditStateEnum.TWO_LEADER_AUDIT_REJECT.getCode());
                // 恢复争议数量
                updateOrder.setDisputeQuantity(disputeQuantity.add(auditNumber));
                updateOrder.setCancelQuantity(cancelQuantity.subtract(auditNumber));
                // 保存变更记录
                // 人工取消
                SeCommunicationEditLog editLogReceivable = buildSeCommunicationEditLog(user, null, order, EditLogOperationTypeEnum.AUDIT);
                editLogReceivable.setReconciliationStatus(OrderReconciliationStatusEnum.ARTIFICIAL_CANCEL.getCode());
                editLogReceivable.setInitialQuantity(cancelQuantity);
                editLogReceivable.setChangeQuantity(auditNumber.negate());
                editLogReceivable.setAfterChangeQuantity(updateOrder.getCancelQuantity());
                insertOrdersLog.add(editLogReceivable);
                // 争议
                SeCommunicationEditLog editLogControversy = buildSeCommunicationEditLog(user, null, order, EditLogOperationTypeEnum.AUDIT);
                editLogControversy.setReconciliationStatus(OrderReconciliationStatusEnum.CONTROVERSY.getCode());
                editLogControversy.setInitialQuantity(disputeQuantity);
                editLogControversy.setChangeQuantity(auditNumber);
                editLogControversy.setAfterChangeQuantity(updateOrder.getDisputeQuantity());
                insertOrdersLog.add(editLogControversy);
            }
            updateOrders.add(updateOrder);

            SeReconciliationAuditLog auditLog = new SeReconciliationAuditLog();
            auditLog.setReconciliationOrderId(order.getId());
            if (WhetherEnum.YES.getCode().equals(auditOrderDTO.getReconciliationAuditStatus())) {
                // 复审通过
                auditLog.setAuditStatus(OrderAuditStateEnum.TWO_LEADER_AUDIT_PASS.getCode());
            } else {
                // 复审驳回
                auditLog.setAuditStatus(OrderAuditStateEnum.TWO_LEADER_AUDIT_REJECT.getCode());
            }
            auditLog.setAuditUsername(user.getUsername());
            auditLog.setAuditFullname(user.getFullname());
            auditLog.setAuditTime(LocalDateTime.now());
            auditLog.setAuditRemark(auditOrderDTO.getRemark());
            insertOrdersAuditLog.add(auditLog);
        }
        if (CollectionUtils.isNotEmpty(updateOrders)) {
            seReconciliationOrderService.updateBatchById(updateOrders);
        }
        if (CollectionUtils.isNotEmpty(insertOrdersLog)) {
            seCommunicationEditLogService.saveBatch(insertOrdersLog);
        }
        if (CollectionUtils.isNotEmpty(insertOrdersAuditLog)) {
            seReconciliationAuditLogService.saveBatch(insertOrdersAuditLog);
        }
        return Boolean.TRUE;
    }

    @Override
    public BatchCancelDetailVO getBatchCancelDetail(List<Long> orderIds) {
        BatchCancelDetailVO detailVo = new BatchCancelDetailVO();
        if(CollUtil.isEmpty(orderIds)){
            detailVo.setDisputeQuantity(BigDecimal.ZERO);
            detailVo.setTransactionAmount(BigDecimal.ZERO);
            detailVo.setTransactionFee(BigDecimal.ZERO);
            return detailVo;
        }
        //查询勾选的订单
        // 校验批次下是否都已经设置了
        List<SeReconciliationOrder> orders = seReconciliationOrderService.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .in(SeReconciliationOrder::getId, orderIds)
        );
        if (CollectionUtils.isEmpty(orders)) {
            throw new ValidateCodeException("请选择正确的商品！");
        }
        long count = orders.stream().map(SeReconciliationOrder::getAuditStatus).filter(o-> !OrderAuditStateEnum.UNSUBMITTED.getCode().equals(o) &&
                !OrderAuditStateEnum.ONE_LEADER_AUDIT_REJECT.getCode().equals(o) &&
                !OrderAuditStateEnum.TWO_LEADER_AUDIT_REJECT.getCode().equals(o)).count();
        if (count > 0) {
            throw new ValidateCodeException("所选的商品状态不是待提交或已驳回，不能提交审批！");
        }
        //商品数量
        BigDecimal disputeQuantity = orders.stream().map(SeReconciliationOrder::getDisputeQuantity).filter(ObjectUtil::isNotNull).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        //计算交易额
        BigDecimal transactionAmount = orders.stream().filter(o -> ObjectUtil.isNotNull(o.getDisputeQuantity())&&ObjectUtil.isNotNull(o.getTaxIncludedUnitPrice()))
                .map( o -> o.getDisputeQuantity().multiply(o.getTaxIncludedUnitPrice()).setScale(2,RoundingMode.HALF_UP)).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        //交易费
        BigDecimal transactionFee = transactionAmount.multiply(new BigDecimal(0.008)).setScale(2, RoundingMode.HALF_UP);
        //设置
        detailVo.setDisputeQuantity(disputeQuantity);
        detailVo.setTransactionAmount(transactionAmount);
        detailVo.setTransactionFee(transactionFee);
        return detailVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchSubmitApproval(List<Long> orderIds) {
        // 校验批次下是否都已经设置了
        List<SeReconciliationOrder> orders = seReconciliationOrderService.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .in(SeReconciliationOrder::getId, orderIds)
        );
        if (CollectionUtils.isEmpty(orders)) {
            throw new ValidateCodeException("请选择正确的商品！");
        }
        long count = orders.stream().map(SeReconciliationOrder::getAuditStatus).filter(o-> !OrderAuditStateEnum.UNSUBMITTED.getCode().equals(o) &&
                !OrderAuditStateEnum.ONE_LEADER_AUDIT_REJECT.getCode().equals(o) &&
                !OrderAuditStateEnum.TWO_LEADER_AUDIT_REJECT.getCode().equals(o)).count();
        if (count > 0) {
            throw new ValidateCodeException("所选的商品状态不是待提交或已驳回，不能提交审批！");
        }

        // 更新订单商品信息，争议数量转入到取消数量中
        ShopUser user = SecurityUtils.getUser();
        List<SeReconciliationOrder> updateOrders = new ArrayList<>();
        List<SeCommunicationEditLog> insertOrdersLog = new ArrayList<>(orders.size()*2);
        for (SeReconciliationOrder reconciliationOrder : orders) {
            // 校验证明材料是否为空
            if (StringUtils.isBlank(reconciliationOrder.getReconciliationFilePath()) || StringUtils.isBlank(reconciliationOrder.getReconciliationFilePathName())) {
                throw new ValidateCodeException("证明材料不能为空！");
            }
            // 更新订单商品信息
            SeReconciliationOrder order = new SeReconciliationOrder();
            order.setId(reconciliationOrder.getId());
            order.setAuditStatus(OrderAuditStateEnum.UNAUDITED.getCode());
            order.setDisputeQuantity(BigDecimal.ZERO);
            BigDecimal cancelQuantity = ObjectUtils.isNotEmpty(reconciliationOrder.getCancelQuantity()) ? reconciliationOrder.getCancelQuantity() : BigDecimal.ZERO;
            BigDecimal disputeQuantity = ObjectUtils.isNotEmpty(reconciliationOrder.getDisputeQuantity()) ? reconciliationOrder.getDisputeQuantity() : BigDecimal.ZERO;
            order.setCancelQuantity(cancelQuantity.add(disputeQuantity));
            updateOrders.add(order);
            // 保存操作记录
            // 争议
            SeCommunicationEditLog editLogReceivable = buildSeCommunicationEditLog(user, null, reconciliationOrder, EditLogOperationTypeEnum.AUDIT);
            editLogReceivable.setReconciliationStatus(OrderReconciliationStatusEnum.CONTROVERSY.getCode());
            editLogReceivable.setInitialQuantity(disputeQuantity);
            editLogReceivable.setChangeQuantity(disputeQuantity.negate());
            editLogReceivable.setAfterChangeQuantity(BigDecimal.ZERO);
            insertOrdersLog.add(editLogReceivable);
            // 人工取消
            SeCommunicationEditLog editLogControversy = buildSeCommunicationEditLog(user, null, reconciliationOrder, EditLogOperationTypeEnum.AUDIT);
            editLogControversy.setReconciliationStatus(OrderReconciliationStatusEnum.ARTIFICIAL_CANCEL.getCode());
            editLogControversy.setInitialQuantity(cancelQuantity);
            editLogControversy.setChangeQuantity(disputeQuantity);
            editLogControversy.setAfterChangeQuantity(cancelQuantity.add(disputeQuantity));
            insertOrdersLog.add(editLogControversy);
        }
        seReconciliationOrderService.updateBatchById(updateOrders);
        seReconciliationOrderService.update(Wrappers.<SeReconciliationOrder>lambdaUpdate()
                .in(SeReconciliationOrder::getId, orderIds)
                .set(SeReconciliationOrder::getAuditUserName, null)
                .set(SeReconciliationOrder::getAuditFullName, null)
                .set(SeReconciliationOrder::getAuditTime, null)
                .set(SeReconciliationOrder::getAuditRemark, null)
        );
        seCommunicationEditLogService.saveBatch(insertOrdersLog);
        return Boolean.TRUE;
    }

//    @Override
//    public ReconciliationOrderImportResult importReason(MultipartFile file) throws Exception {
//        ReconciliationOrderImportResult importResult = new ReconciliationOrderImportResult();
//        List<ReconciliationOrderImport> failList = new ArrayList<>();
//        // 使用EasyExcel进行读取，注册分页读取监听器
//        List<Integer> successList = new ArrayList<>();
//        EasyExcelFactory.read(file.getInputStream(), ReconciliationOrderImport.class, new ExcelBatchReadListener<ReconciliationOrderImport>(dataList -> {
//            for (int i = dataList.size() - 1; i >= 0; i--) {
//                ReconciliationOrderImport overdueOrderImport = dataList.get(i);
//                //校验必填项
//                String errorMsg = checkRequireColumn(overdueOrderImport);
//                if (org.apache.commons.lang3.StringUtils.isNotBlank(errorMsg)) {
//                    overdueOrderImport.setErrorMsg(errorMsg);
//                    failList.add(overdueOrderImport);
//                    dataList.remove(i);
//                }
//            }
//            if (dataList.isEmpty()) {
//                return;
//            }
//            //处理数据
//            List<SeCommunicationEditLog> logs = new ArrayList<>();
//            LambdaQueryWrapper<SeReconciliationOrder> orderQuery = Wrappers.lambdaQuery(SeReconciliationOrder.class);
//            for (ReconciliationOrderImport overdueOrderImport : dataList) {
//                orderQuery.or(w ->
//                        w.eq(SeReconciliationOrder::getPurchaseOrderNo, overdueOrderImport.getPurchaseOrderNo())
//                                .eq(SeReconciliationOrder::getLineItemNo, overdueOrderImport.getLineItemNo())
//                                .eq(SeReconciliationOrder::getReconciliationBatchCode, overdueOrderImport.getReconciliationBatchCode())
//                );
//            }
//            List<SeReconciliationOrder> orders = seReconciliationOrderService.list(orderQuery);
//            //处理超时数据
//            List<SeReconciliationOrder> updateOrders = processData(dataList, orders, failList, logs);
//            //更新数据
//            if (!updateOrders.isEmpty()) {
//                seReconciliationOrderService.updateBatchById(updateOrders);
//                successList.add(updateOrders.size());
//            }
//            //更新数据
//            if (!logs.isEmpty()) {
//                seCommunicationEditLogService.saveBatch(logs);
//            }
//        })).sheet().doRead();
//        importResult.setSuccessSize(successList.isEmpty() ? 0 : successList.stream().mapToInt(Integer::intValue).sum());
//        importResult.setFailSize(failList.size());
//        importResult.setErrorList(failList);
//        return importResult;
//    }

//    public List<SeReconciliationOrder> processData(List<ReconciliationOrderImport> successlist, List<SeReconciliationOrder> overdueOrders, List<ReconciliationOrderImport> failList,
//                                                   List<SeCommunicationEditLog> logs) {
//        //处理数据
//        List<SeReconciliationOrder> list = new ArrayList<>();
//        if (!overdueOrders.isEmpty() && !successlist.isEmpty()) {
//            Map<String, List<SeReconciliationOrder>> overdueOrderMap = overdueOrders.stream().collect(Collectors.groupingBy(SeReconciliationOrder::getPurchaseOrderNo));
//            Map<String, List<ReconciliationOrderImport>> reasonMap = successlist.stream().collect(Collectors.groupingBy(ReconciliationOrderImport::getPurchaseOrderNo));
//            reasonMap.forEach((purchaseOrderNo, reasonList) -> {
//                List<SeReconciliationOrder> overdueOrderGroup = overdueOrderMap.get(purchaseOrderNo);
//                if (overdueOrderGroup == null) {
//                    return;
//                }
//                for (ReconciliationOrderImport orderImport : reasonList) {
//                    // 获取符合条件的行项目
//                    Optional<SeReconciliationOrder> firstOverdueOrder = overdueOrderGroup.stream()
//                            .filter(esOverduePurchaseOrder ->
//                                    orderImport.getPurchaseOrderNo().equals(esOverduePurchaseOrder.getPurchaseOrderNo()) &&
//                                            orderImport.getLineItemNo().equals(esOverduePurchaseOrder.getLineItemNo())
//                            )
//                            .findFirst();
//
//                    // 处理结果
//                    if (firstOverdueOrder.isPresent()) {
//                        SeReconciliationOrder order = firstOverdueOrder.get();
//                        //只有不是【超时已发货】的数据可以修改原因
//                        SeReconciliationOrder esOverduePurchaseOrder = new SeReconciliationOrder();
//                        //设置主键
//                        esOverduePurchaseOrder.setId(order.getId());
//                        //订单对账状态

    /// /                        esOverduePurchaseOrder.setReconciliationStatus(OrderReconciliationStatusEnum.getCodeByDes(orderImport.getReconciliationStatus()));
    /// /                        esOverduePurchaseOrder.setReconciliationUserName(SecurityUtils.getUser().getUsername());
    /// /                        esOverduePurchaseOrder.setReconciliationTime(LocalDateTime.now());
//                        list.add(esOverduePurchaseOrder);
//
//                        //记录处理记录
//                        SeCommunicationEditLog overduePurchaseEditLog = new SeCommunicationEditLog();
//                        BeanUtil.copyProperties(esOverduePurchaseOrder, overduePurchaseEditLog, "id");
//                        overduePurchaseEditLog.setReconciliationOrderId(order.getId());
//                        overduePurchaseEditLog.setPurchaseOrderNo(order.getPurchaseOrderNo());
//                        overduePurchaseEditLog.setLineItemNo(order.getLineItemNo());
//                        overduePurchaseEditLog.setRevision(0);
//                        overduePurchaseEditLog.setDelFlag(0);
//                        logs.add(overduePurchaseEditLog);
//
//                    } else {
//                        orderImport.setErrorMsg("该批次中该订单不存在！");
//                        failList.add(orderImport);
//                    }
//                }
//            });
//        }
//        return list;
//    }

//    public String checkRequireColumn(ReconciliationOrderImport overdueOrderImport) {
//        String errorMsg = "";
//        if (StringUtils.isBlank(overdueOrderImport.getPurchaseOrderNo())) {
//            errorMsg += "采购订单编号不能为空!";
//        }
//        if (StringUtils.isBlank(overdueOrderImport.getLineItemNo())) {
//            errorMsg += "行项目号不能为空!";
//        }
//        if (StringUtils.isBlank(overdueOrderImport.getReconciliationBatchCode())) {
//            errorMsg += "对账批次code不能为空!";
//        }
//        if (StringUtils.isBlank(overdueOrderImport.getReconciliationStatus())) {
//            errorMsg += "订单对账状态不能为空!";
//        }
//        return errorMsg;
//    }
    @Override
    public IPage<SeReconciliationBatch> batchPage(Page<SeReconciliationBatch> page, ReconciliationBatchListQuery query) {
        //如果有采购订单编号查询条件，则先查询该订单号对应的批次code
        if (StringUtils.isNotBlank(query.getPurchaseOrderNo())) {
            List<String> reconciliationBatchCodeList = seReconciliationOrderMapper.selectList(Wrappers.<SeReconciliationOrder>lambdaQuery()
                    .select(SeReconciliationOrder::getReconciliationBatchCode)
                    .eq(SeReconciliationOrder::getPurchaseOrderNo, query.getPurchaseOrderNo())
            ).stream().map(SeReconciliationOrder::getReconciliationBatchCode).distinct().collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(reconciliationBatchCodeList)) {
                //如果有对账批次号，则放入查询条件中
                query.setReconciliationBatchCodes(reconciliationBatchCodeList);
            } else {
                return page;
            }
        }
        IPage<SeReconciliationBatch> result = this.baseMapper.batchPage(page, query);
        List<SeReconciliationBatch> records = result.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return page;
        }
        // 处理取消数量:人工取消待审核、人工取消初审通过、人工取消复审通过
        List<String> existCancelBatchCodes = new ArrayList<>();
        for (SeReconciliationBatch record : records) {
            // 存在取消数量的
            if (ObjectUtils.isNotEmpty(record.getCancel()) && BigDecimal.ZERO.compareTo(record.getCancel()) < 0) {
                existCancelBatchCodes.add(record.getReconciliationBatchCode());
            }
        }

        // 人工取消待审核数量
        Map<String, BigDecimal> batchCodePendingCancelMap = new HashMap<>();
        // 人工取消初审通过数量
        Map<String, BigDecimal> batchCodeFirstPassCancelMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(existCancelBatchCodes)) {
            // 查询存在人工取消的每个批次的商品中审核状态为：-1待审核、1初审通过的数据
            List<SeReconciliationOrder> orders = seReconciliationOrderService.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
                    .in(SeReconciliationOrder::getReconciliationBatchCode, existCancelBatchCodes)
                    .in(SeReconciliationOrder::getAuditStatus, OrderAuditStateEnum.UNAUDITED.getCode(), OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode())
                    .select(SeReconciliationOrder::getId, SeReconciliationOrder::getAuditStatus, SeReconciliationOrder::getReconciliationBatchCode)
            );
            if (!CollectionUtils.isEmpty(orders)) {
                // 人工取消待审核的具体数量：key=orderId, value=待审核的数量
                Map<Long, BigDecimal> orderIdPendingCancelMap = new HashMap<>();
                // 查询人工取消待审核数量
                List<Long> pendingOrderIds = orders.stream().filter(o -> OrderAuditStateEnum.UNAUDITED.getCode().equals(o.getAuditStatus())).map(SeReconciliationOrder::getId).collect(Collectors.toList());
                // 根据orders 查询出orderId对应的审核中的数量
                if (CollectionUtils.isNotEmpty(pendingOrderIds)) {
                    List<SeCommunicationEditLog> disputedReviewsNumberByOrderIds = seCommunicationEditLogService.queryDisputedReviewsNumberByOrderIds(pendingOrderIds);
                    if (!CollectionUtils.isEmpty(disputedReviewsNumberByOrderIds)) {
                        // 人工取消待审核的数量map
                        orderIdPendingCancelMap = disputedReviewsNumberByOrderIds.stream().collect(Collectors.toMap(SeCommunicationEditLog::getReconciliationOrderId, SeCommunicationEditLog::getInitialQuantity));
                    }
                }

                // 初审通过的具体数量：key=orderId, value=初审通过的数量
                Map<Long, BigDecimal> orderIdFirstAuditCancelMap = new HashMap<>();
                // 查询人工取消初审通过数量
                List<Long> firstAuditOrderIds = orders.stream().filter(o -> OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode().equals(o.getAuditStatus())).map(SeReconciliationOrder::getId).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(firstAuditOrderIds)) {
                    // 根据orders 查询出orderId对应的审核记录的审核数量
                    List<SeReconciliationAuditLog> cancelAuditQuantity = seReconciliationAuditLogService.queryCancelAuditQuantity(firstAuditOrderIds, OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode());
                    if (!CollectionUtils.isEmpty(cancelAuditQuantity)) {
                        // 人工取消初审通过的数量map
                        orderIdFirstAuditCancelMap = cancelAuditQuantity.stream().collect(Collectors.toMap(SeReconciliationAuditLog::getReconciliationOrderId, SeReconciliationAuditLog::getAuditNumber));
                    }
                }

                // 整理出待审核和初审通过分别对应的对账批次的数量
                for (SeReconciliationOrder order : orders) {
                    // 待审核状态处理, 订单id存在orderIdPendingCancelMap中的
                    if (OrderAuditStateEnum.UNAUDITED.getCode().equals(order.getAuditStatus()) && orderIdPendingCancelMap.containsKey(order.getId())) {
                        // 待审核数量
                        BigDecimal pendingCancelNumber = ObjectUtils.isNotEmpty(orderIdPendingCancelMap.get(order.getId())) ? orderIdPendingCancelMap.get(order.getId()) : BigDecimal.ZERO;
                        if (batchCodePendingCancelMap.containsKey(order.getReconciliationBatchCode())) {
                            batchCodePendingCancelMap.put(order.getReconciliationBatchCode(), batchCodePendingCancelMap.get(order.getReconciliationBatchCode()).add(pendingCancelNumber));
                        } else {
                            batchCodePendingCancelMap.put(order.getReconciliationBatchCode(), pendingCancelNumber);
                        }
                    }
                    // 初审通过状态处理
                    if (OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode().equals(order.getAuditStatus()) && orderIdFirstAuditCancelMap.containsKey(order.getId())) {
                        // 初审通过的数量
                        BigDecimal firstAuditNumber = ObjectUtils.isNotEmpty(orderIdFirstAuditCancelMap.get(order.getId())) ? orderIdFirstAuditCancelMap.get(order.getId()) : BigDecimal.ZERO;
                        if (batchCodeFirstPassCancelMap.containsKey(order.getReconciliationBatchCode())) {
                            batchCodeFirstPassCancelMap.put(order.getReconciliationBatchCode(), batchCodeFirstPassCancelMap.get(order.getReconciliationBatchCode()).add(firstAuditNumber));
                        } else {
                            batchCodeFirstPassCancelMap.put(order.getReconciliationBatchCode(), firstAuditNumber);
                        }
                    }
                }
            }
        }

        // 设置简述字段
        for (SeReconciliationBatch record : records) {
            BigDecimal pendingNum = BigDecimal.ZERO;
            BigDecimal firstAuditNum = BigDecimal.ZERO;
            BigDecimal cancelNum = ObjectUtils.isNotEmpty(record.getCancel()) ? record.getCancel() : BigDecimal.ZERO;
            // 人工取消待审核数量
            if (batchCodePendingCancelMap.containsKey(record.getReconciliationBatchCode())) {
                pendingNum = batchCodePendingCancelMap.get(record.getReconciliationBatchCode());
            }
            // 人工取消初审通过数量
            if (batchCodeFirstPassCancelMap.containsKey(record.getReconciliationBatchCode())) {
                firstAuditNum = batchCodeFirstPassCancelMap.get(record.getReconciliationBatchCode());
            }
            // 复审通过数量 = 取消数量 - 待审核数量 - 初审通过数量
            BigDecimal secondAuditNum = cancelNum.subtract(pendingNum).subtract(firstAuditNum);
            record.setCancelQuantityPending(pendingNum);
            record.setCancelQuantityFirstPass(firstAuditNum);
            record.setCancelQuantityReviewPass(secondAuditNum);
            record.setNoFeedbackQuantity(record.getTotalCount().subtract(record.getReceivableQuantity()).subtract(record.getAfterSaleQuantity()));
            record.setOverview(record.getOverview() + "，人工取消订单(待审核)：" + pendingNum.setScale(0, RoundingMode.DOWN) + "，人工取消订单(初审通过)：" + firstAuditNum.setScale(0, RoundingMode.DOWN) + "，人工取消订单(复审通过)：" + secondAuditNum.setScale(0, RoundingMode.DOWN));
        }

        Map<String, String> dictMap = getDictSupplierMap(OverdueStatisticConstant.SETTLEMENT_TAX_RATE_DICT);
        Integer rate = null;
        if (!dictMap.isEmpty()) {
            for (String key : dictMap.keySet()) {
                rate = Integer.valueOf(key);
            }
        }
        Integer finalRate = rate;
        return result.convert(vo -> {
            if (finalRate != null) {
                //应收订单总金额
                BigDecimal settleTotalOrderAmount = vo.getReceivableTotalOrderAmount();
                //计算应收金额（乘以 7，除以 1000。设置精度和舍入模式.这里保留2位小数，采用四舍五入模式）
                BigDecimal multiplied = settleTotalOrderAmount.multiply(new BigDecimal(finalRate));
                BigDecimal amountReceivable = multiplied.divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP);
                vo.setReceivableAmount(amountReceivable);
            }
            //设置预览对象
            ReconciliationBatchOverview reconciliationBatchOverview = new ReconciliationBatchOverview();
            BeanUtil.copyProperties(vo,reconciliationBatchOverview);
            vo.setReconciliationBatchOverview(reconciliationBatchOverview);
            return vo;
        });
    }

    @Override
    public IPage<SeReconciliationBatch> batchPageAndRole(Page<SeReconciliationBatch> page, ReconciliationBatchListQuery query, String roleCode) {
        IPage<SeReconciliationBatch> result;
//        Map<String, OrderCountVO> map;
//        List<String> reconciliationBatchCodes;
        List<String> auditStates = new ArrayList<>();
        //初审人员
        if (OrderConstant.ROLE_CODE_SE_BATCH_FIRST_AUDIT.equals(roleCode)) {
            auditStates.add(OrderAuditStateEnum.UNAUDITED.getCode());
            result = this.batchPageOnAudit(page, query, "1");
//            reconciliationBatchCodes = result.getRecords().stream().map(SeReconciliationBatch::getReconciliationBatchCode).collect(Collectors.toList());
        }
        //复审人员
        else if (OrderConstant.ROLE_CODE_SE_BATCH_RE_AUDIT.equals(roleCode)) {
            auditStates.add(OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode());
            result = this.batchPageOnAudit(page, query, "2");
//            reconciliationBatchCodes = result.getRecords().stream().map(SeReconciliationBatch::getReconciliationBatchCode).collect(Collectors.toList());
        }
        //已编辑可删除初审人员
        else if(OrderConstant.ROLE_CODE_SE_BAT_DEL_FST_AUD.equals(roleCode)){
            // 对账批次管理
            auditStates.add(OrderAuditStateEnum.UNAUDITED.getCode());
            auditStates.add(OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode());
            result = this.batchPage(page, query);
//            reconciliationBatchCodes = result.getRecords().stream().map(SeReconciliationBatch::getReconciliationBatchCode).collect(Collectors.toList());
        } else {
            // 对账批次管理
            auditStates.add(OrderAuditStateEnum.UNAUDITED.getCode());
            auditStates.add(OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode());
            result = this.batchPage(page, query);
//            reconciliationBatchCodes = result.getRecords().stream().map(SeReconciliationBatch::getReconciliationBatchCode).collect(Collectors.toList());
        }
//        List<OrderCountVO> list = baseMapper.selectReconciliationOrderCount(auditStates, reconciliationBatchCodes);
//        map = list.stream().collect(Collectors.toMap(OrderCountVO::getReconciliationBatchCode, Function.identity(),
//                (exist, replace) -> exist));
//
//        Map<String, OrderCountVO> finalMap = map;
//        return result.convert(vo -> {
//            OrderCountVO countVO = finalMap.get(vo.getReconciliationBatchCode());
//            if (countVO != null) {
//                String appendMsg = vo.getOverview() + "，审核中：" + countVO.getAuditNumber();
//                vo.setOverview(appendMsg);
//            }
//            return vo;
//        });
        return result;
    }

    private IPage<SeReconciliationBatch> batchPageOnAudit(Page<SeReconciliationBatch> page, ReconciliationBatchListQuery query, String i) {
        //如果有采购订单编号查询条件，则先查询该订单号对应的批次code
        if (StringUtils.isNotBlank(query.getPurchaseOrderNo())) {
            List<String> reconciliationBatchCodeList = seReconciliationOrderMapper.selectList(Wrappers.<SeReconciliationOrder>lambdaQuery()
                    .select(SeReconciliationOrder::getReconciliationBatchCode)
                    .eq(SeReconciliationOrder::getPurchaseOrderNo, query.getPurchaseOrderNo())
            ).stream().map(SeReconciliationOrder::getReconciliationBatchCode).distinct().collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(reconciliationBatchCodeList)) {
                //如果有对账批次号，则放入查询条件中
                query.setReconciliationBatchCodes(reconciliationBatchCodeList);
            } else {
                return page;
            }
        }
        IPage<SeReconciliationBatch> result;
        if ("1".equals(i)) {
            result = this.baseMapper.batchPageOnFirstAudit(page, query);
        } else if ("2".equals(i)) {
            result = this.baseMapper.batchPageOnSecondAudit(page, query);
        }else {
            return page;
        }
        List<SeReconciliationBatch> records = result.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return page;
        }
        // 处理取消数量:人工取消待审核、人工取消初审通过、人工取消复审通过
        List<String> existCancelBatchCodes = new ArrayList<>();
        for (SeReconciliationBatch record : records) {
            // 存在取消数量的
            if (ObjectUtils.isNotEmpty(record.getCancel()) && BigDecimal.ZERO.compareTo(record.getCancel()) < 0) {
                existCancelBatchCodes.add(record.getReconciliationBatchCode());
            }
        }

        // 人工取消待审核数量
        Map<String, BigDecimal> batchCodePendingCancelMap = new HashMap<>();
        // 人工取消初审通过数量
        Map<String, BigDecimal> batchCodeFirstPassCancelMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(existCancelBatchCodes)) {
            // 查询存在人工取消的每个批次的商品中审核状态为：-1待审核、1初审通过的数据
            List<SeReconciliationOrder> orders = seReconciliationOrderService.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
                    .in(SeReconciliationOrder::getReconciliationBatchCode, existCancelBatchCodes)
                    .in(SeReconciliationOrder::getAuditStatus, OrderAuditStateEnum.UNAUDITED.getCode(), OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode())
                    .select(SeReconciliationOrder::getId, SeReconciliationOrder::getAuditStatus, SeReconciliationOrder::getReconciliationBatchCode)
            );
            if (!CollectionUtils.isEmpty(orders)) {
                // 人工取消待审核的具体数量：key=orderId, value=待审核的数量
                Map<Long, BigDecimal> orderIdPendingCancelMap = new HashMap<>();
                // 查询人工取消待审核数量
                List<Long> pendingOrderIds = orders.stream().filter(o -> OrderAuditStateEnum.UNAUDITED.getCode().equals(o.getAuditStatus())).map(SeReconciliationOrder::getId).collect(Collectors.toList());
                // 根据orders 查询出orderId对应的审核中的数量
                if (CollectionUtils.isNotEmpty(pendingOrderIds)) {
                    List<SeCommunicationEditLog> disputedReviewsNumberByOrderIds = seCommunicationEditLogService.queryDisputedReviewsNumberByOrderIds(pendingOrderIds);
                    if (!CollectionUtils.isEmpty(disputedReviewsNumberByOrderIds)) {
                        // 人工取消待审核的数量map
                        orderIdPendingCancelMap = disputedReviewsNumberByOrderIds.stream().collect(Collectors.toMap(SeCommunicationEditLog::getReconciliationOrderId, SeCommunicationEditLog::getInitialQuantity));
                    }
                }

                // 初审通过的具体数量：key=orderId, value=初审通过的数量
                Map<Long, BigDecimal> orderIdFirstAuditCancelMap = new HashMap<>();
                // 查询人工取消初审通过数量
                List<Long> firstAuditOrderIds = orders.stream().filter(o -> OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode().equals(o.getAuditStatus())).map(SeReconciliationOrder::getId).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(firstAuditOrderIds)) {
                    // 根据orders 查询出orderId对应的审核记录的审核数量
                    List<SeReconciliationAuditLog> cancelAuditQuantity = seReconciliationAuditLogService.queryCancelAuditQuantity(firstAuditOrderIds, OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode());
                    if (!CollectionUtils.isEmpty(cancelAuditQuantity)) {
                        // 人工取消初审通过的数量map
                        orderIdFirstAuditCancelMap = cancelAuditQuantity.stream().collect(Collectors.toMap(SeReconciliationAuditLog::getReconciliationOrderId, SeReconciliationAuditLog::getAuditNumber));
                    }
                }

                // 整理出待审核和初审通过分别对应的对账批次的数量
                for (SeReconciliationOrder order : orders) {
                    // 待审核状态处理, 订单id存在orderIdPendingCancelMap中的
                    if (OrderAuditStateEnum.UNAUDITED.getCode().equals(order.getAuditStatus()) && orderIdPendingCancelMap.containsKey(order.getId())) {
                        // 待审核数量
                        BigDecimal pendingCancelNumber = ObjectUtils.isNotEmpty(orderIdPendingCancelMap.get(order.getId())) ? orderIdPendingCancelMap.get(order.getId()) : BigDecimal.ZERO;
                        if (batchCodePendingCancelMap.containsKey(order.getReconciliationBatchCode())) {
                            batchCodePendingCancelMap.put(order.getReconciliationBatchCode(), batchCodePendingCancelMap.get(order.getReconciliationBatchCode()).add(pendingCancelNumber));
                        } else {
                            batchCodePendingCancelMap.put(order.getReconciliationBatchCode(), pendingCancelNumber);
                        }
                    }
                    // 初审通过状态处理
                    if (OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode().equals(order.getAuditStatus()) && orderIdFirstAuditCancelMap.containsKey(order.getId())) {
                        // 初审通过的数量
                        BigDecimal firstAuditNumber = ObjectUtils.isNotEmpty(orderIdFirstAuditCancelMap.get(order.getId())) ? orderIdFirstAuditCancelMap.get(order.getId()) : BigDecimal.ZERO;
                        if (batchCodeFirstPassCancelMap.containsKey(order.getReconciliationBatchCode())) {
                            batchCodeFirstPassCancelMap.put(order.getReconciliationBatchCode(), batchCodeFirstPassCancelMap.get(order.getReconciliationBatchCode()).add(firstAuditNumber));
                        } else {
                            batchCodeFirstPassCancelMap.put(order.getReconciliationBatchCode(), firstAuditNumber);
                        }
                    }
                }
            }
        }

        // 设置简述字段
        for (SeReconciliationBatch record : records) {
            BigDecimal pendingNum = BigDecimal.ZERO;
            BigDecimal firstAuditNum = BigDecimal.ZERO;
            BigDecimal cancelNum = ObjectUtils.isNotEmpty(record.getCancel()) ? record.getCancel() : BigDecimal.ZERO;
            // 人工取消待审核数量
            if (batchCodePendingCancelMap.containsKey(record.getReconciliationBatchCode())) {
                pendingNum = batchCodePendingCancelMap.get(record.getReconciliationBatchCode());
            }
            // 人工取消初审通过数量
            if (batchCodeFirstPassCancelMap.containsKey(record.getReconciliationBatchCode())) {
                firstAuditNum = batchCodeFirstPassCancelMap.get(record.getReconciliationBatchCode());
            }
            // 复审通过数量 = 取消数量 - 待审核数量 - 初审通过数量
            BigDecimal secondAuditNum = cancelNum.subtract(pendingNum).subtract(firstAuditNum);
            record.setCancelQuantityPending(pendingNum);
            record.setCancelQuantityFirstPass(firstAuditNum);
            record.setCancelQuantityReviewPass(secondAuditNum);
            record.setNoFeedbackQuantity(record.getTotalCount().subtract(record.getReceivableQuantity()).subtract(record.getAfterSaleQuantity()));
            record.setOverview(record.getOverview() + "，人工取消订单(待审核)：" + pendingNum.setScale(0, RoundingMode.DOWN) + "，人工取消订单(初审通过)：" + firstAuditNum.setScale(0, RoundingMode.DOWN) + "，人工取消订单(复审通过)：" + secondAuditNum.setScale(0, RoundingMode.DOWN));
        }

        Map<String, String> dictMap = getDictSupplierMap(OverdueStatisticConstant.SETTLEMENT_TAX_RATE_DICT);
        Integer rate = null;
        if (!dictMap.isEmpty()) {
            for (String key : dictMap.keySet()) {
                rate = Integer.valueOf(key);
            }
        }
        Integer finalRate = rate;
        return result.convert(vo -> {
            if (finalRate != null) {
                //应收订单总金额
                BigDecimal settleTotalOrderAmount = vo.getReceivableTotalOrderAmount();
                //计算应收金额（乘以 7，除以 1000。设置精度和舍入模式.这里保留2位小数，采用四舍五入模式）
                BigDecimal multiplied = settleTotalOrderAmount.multiply(new BigDecimal(finalRate));
                BigDecimal amountReceivable = multiplied.divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP);
                vo.setReceivableAmount(amountReceivable);
            }
            //设置预览对象
            ReconciliationBatchOverview reconciliationBatchOverview = new ReconciliationBatchOverview();
            BeanUtil.copyProperties(vo,reconciliationBatchOverview);
            vo.setReconciliationBatchOverview(reconciliationBatchOverview);
            return vo;
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchProcessingDisputeOrderAnnex(BatchProcessingDisputeOrderAnnexParam param) {
        if (CollectionUtils.isEmpty(param.getReconciliationOrderId())) {
            throw new ValidateCodeException("请选择要设置的商品！");
        }
        List<SeReconciliationOrder> orders = seReconciliationOrderService.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .in(SeReconciliationOrder::getId, param.getReconciliationOrderId())
                // 待处理，待提交，已驳回的都可以设置
                .in(SeReconciliationOrder::getAuditStatus, OrderAuditStateEnum.PENDING.getCode(),
                        OrderAuditStateEnum.UNSUBMITTED.getCode(),
                        OrderAuditStateEnum.ONE_LEADER_AUDIT_REJECT.getCode(),
                        OrderAuditStateEnum.TWO_LEADER_AUDIT_REJECT.getCode()
                )
        );
        if (CollectionUtils.isEmpty(orders)) {
            throw new ValidateCodeException("没有满足设置条件的商品！");
        }
        List<SeReconciliationOrder> updateBatch = new ArrayList<>();
        for (SeReconciliationOrder order : orders) {
            SeReconciliationOrder reconciliationOrder = new SeReconciliationOrder();
            reconciliationOrder.setId(order.getId());
            reconciliationOrder.setReconciliationFilePath(param.getReconciliationFilePath());
            reconciliationOrder.setReconciliationFilePathName(param.getReconciliationFilePathName());
//            if (OrderAuditStateEnum.PENDING.getCode().equals(order.getAuditStatus())) {
//                reconciliationOrder.setAuditStatus(OrderAuditStateEnum.UNSUBMITTED.getCode());
//            }
            updateBatch.add(reconciliationOrder);
        }
        seReconciliationOrderService.updateBatchById(updateBatch);
        return Boolean.TRUE;
    }

    @Override
    public Boolean batchDeleteOrderStatus(SeReconciliationOrderBatchDTO seReconciliationOrderBatchDTO) {

        //部门经理批量删除功能
        if(ObjectUtil.isNotEmpty(seReconciliationOrderBatchDTO.getDeleteAuthorizerStatus())){
            //审批通过/驳回，如果删除审批通过则同时删除当前这条数据，如果驳回，则回显驳回原因
            SeReconciliationBatch seReconciliationBatch = new SeReconciliationBatch();
            BeanUtil.copyProperties(seReconciliationOrderBatchDTO,seReconciliationBatch);
            if("1".equals(seReconciliationOrderBatchDTO.getDeleteAuthorizerStatus())){
                //公共数据
                buildSeReconciliationOrderBatch(seReconciliationOrderBatchDTO,seReconciliationBatch);
                this.baseMapper.updateById(seReconciliationBatch);
                //删除信息
                this.removeBatch(seReconciliationBatch.getId());
            }else if("2".equals(seReconciliationOrderBatchDTO.getDeleteAuthorizerStatus())){
                //公共数据
                buildSeReconciliationOrderBatch(seReconciliationOrderBatchDTO,seReconciliationBatch);
                //设置审批状态为空
                this.baseMapper.updateById(seReconciliationBatch);
            }else{
                SeReconciliationBatch reconciliationBatch = this.getById(seReconciliationOrderBatchDTO.getId());
                if (ObjectUtils.isEmpty(reconciliationBatch)) {
                    throw new ValidateCodeException("当前对账批次不存在！");
                }
                if (!(ReconciliationBatchStatusEnum.FAILED.getCode().equals(reconciliationBatch.getReconciliationStatus()) ||
                        ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus()))) {
                    throw new ValidateCodeException("对账批次创建中，不能删除！");
                }
                //当对账批次存在审批通过（初审或复审）的订单取消数据、已生成结算单的订单则该对账批次不能发起删除。
                Integer count = seSettlementOrderMapMapper.selectCount(Wrappers.<SeSettlementOrderMap>lambdaQuery()
                        .eq(SeSettlementOrderMap::getReconciliationBatchId, reconciliationBatch.getId())
                );
                if (count > 0) {
                    throw new ValidateCodeException("当前对账批次已经生成了结算单，不能删除！");
                }
                Integer countCancel = seReconciliationOrderMapper.selectCount(Wrappers.<SeReconciliationOrder>lambdaQuery()
                        .eq(SeReconciliationOrder::getReconciliationBatchCode, reconciliationBatch.getReconciliationBatchCode())
                        .gt(SeReconciliationOrder::getCancelQuantity, BigDecimal.ZERO)
                        .in(SeReconciliationOrder::getAuditStatus, OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode(), OrderAuditStateEnum.TWO_LEADER_AUDIT_PASS.getCode())
                );
                if(countCancel > 0){
                    throw new ValidateCodeException("当前对账批次存在审批通过的订单取消数据，不能删除！");
                }
                //用户提交删除时更新为待审批
                this.baseMapper.updateById(seReconciliationBatch);
            }

        }
        return Boolean.TRUE;
    }

    private void buildSeReconciliationOrderBatch(SeReconciliationOrderBatchDTO seReconciliationOrderBatchDTO,SeReconciliationBatch seReconciliationBatch) {
        //设置当前登录人
        seReconciliationBatch.setDeleteAuthorizer(SecurityUtils.getUser().getUsername());
        //设置当前登陆人全名
        seReconciliationBatch.setDeleteAuthorizerFullName(SecurityUtils.getUser().getFullname());
        //设置当前审批时间
        seReconciliationBatch.setDeleteAuthorizerTime(LocalDateTime.now());
    }

    private Set<String> getRoleCodes() {
        //获取角色id列表
        List<Integer> roleIds = SecurityUtils.getRoles();
        //获取角色列表
        List<SysRole> roles = remoteRoleService.getRoleListByIds(roleIds, SecurityConstants.FROM_IN).getData();
        //角色编码集
        return roles.stream().map(SysRole::getRoleCode).collect(Collectors.toSet());
    }


    /**
     * 字典map
     *
     * @return map
     */
    private Map<String, String> getDictSupplierMap(String dictCode) {
        List<SysDictItem> supplierDictItem = remoteDictService.getDictByTypeFromIn(dictCode, SecurityConstants.FROM_IN).getData();
        if (CollUtil.isEmpty(supplierDictItem)) {
            return new HashMap<>(4);
        }
        //转字典map
        return supplierDictItem.stream().filter(d -> CharSequenceUtil.isNotBlank(d.getValue())).collect(Collectors.toMap(SysDictItem::getValue, SysDictItem::getLabel));
    }

//    @Override
//    public void export(HttpServletRequest req, HttpServletResponse resp, SeReconciliationOrder query) {
//        //获取列表
//        List<SeReconciliationOrder> orders = this.seReconciliationOrderService.list(Wrappers.query(query));
//        List<ReconciliationOrderExport> result = new ArrayList<>();
//        int i = 1;

    /// /        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
//        for (SeReconciliationOrder order : orders) {
//            ReconciliationOrderExport export = new ReconciliationOrderExport();
//            BeanUtil.copyProperties(order, export);
//            export.setSort(i);
//            export.setReconciliationStatus(OrderReconciliationStatusEnum.getDesByCode(order.getReconciliationStatus()));
//            result.add(export);
//            i++;
//        }
//        //文件下载
//        try (OutputStream outputStream = FileUtils.initDownload(req, resp, "对账订单列表.xlsx")) {
//            EasyExcelFactory.write(outputStream, ReconciliationOrderExport.class)
//                    .sheet("对账订单列表")
//                    .registerWriteHandler(new ReconciliationStatusHandler(i, 18))
//                    .doWrite(result);
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//    }
//
//    @Override
//    public void errorExport(HttpServletRequest req, HttpServletResponse resp, List<ReconciliationOrderImport> errorList) {
//        List<ReconciliationOrderImport> result = new ArrayList<>();
//        for (ReconciliationOrderImport orderImport : errorList) {
//            ReconciliationOrderImport errorExport = new ReconciliationOrderImport();
//            BeanUtil.copyProperties(orderImport, errorExport);
//            result.add(errorExport);
//        }
//        //文件下载
//        try (OutputStream outputStream = FileUtils.initDownload(req, resp, "对账订单列表.xlsx")) {
//            EasyExcelFactory.write(outputStream, ReconciliationOrderImport.class)
//                    .sheet("对账订单列表")
//                    .registerWriteHandler(new ReconciliationStatusHandler(errorList.size(), 19))
//                    .doWrite(result);
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public Boolean batchDeleteReconciliationOrder(ReconciliationOrderParamDTO reconciliationOrderParamDTO) {
//        SeReconciliationBatch batch = this.getById(reconciliationOrderParamDTO.getBatchId());
//        if (ObjectUtils.isEmpty(batch)) {
//            return Boolean.FALSE;
//        }
//        if (!(ReconciliationBatchStatusEnum.PENDING.getCode().equals(batch.getReconciliationStatus()) || ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(batch.getReconciliationStatus()))) {
//            throw new ValidateCodeException("当前批次状态不是待处理或处理中，不能修改！");
//        }
//
//        List<Long> reconciliationOrderIds = reconciliationOrderParamDTO.getReconciliationOrderIds();
//        List<SeReconciliationOrder> orders = seReconciliationOrderService.listByIds(reconciliationOrderIds);
//        if (CollectionUtils.isEmpty(orders)) {
//            return Boolean.FALSE;
//        }
//        List<String> esOrderIds = orders.stream().map(SeReconciliationOrder::getOrderEsId).distinct().collect(Collectors.toList());
//        // 更新es的批次设置为空
//        esOverduePurchaseOrderMapper.update(null, EsWrappers.lambdaUpdate(EsOverduePurchaseOrder.class)
//                .set(EsOverduePurchaseOrder::getReconciliationBatchCode, null)
//                .set(EsOverduePurchaseOrder::getReconciliationBatchName, null)
//                .in(EsOverduePurchaseOrder::getId, esOrderIds)
//        );
//        // 所有更新完成后，手动刷新索引
//        RefreshRequest refreshRequest = new RefreshRequest("overdue_purchase_order");
//        try {
//            restHighLevelClient.indices().refresh(refreshRequest, RequestOptions.DEFAULT);
//        } catch (IOException e) {
//            log.error("refresh overdue_purchase_order error", e);
//        }
//        // 物理删除
//        seReconciliationOrderService.physicalDeletionByIds(reconciliationOrderIds);
//        return Boolean.TRUE;
//    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public Boolean emptyReconciliationOrder(Long batchId) {
//        SeReconciliationBatch batch = this.getById(batchId);
//        if (ObjectUtils.isEmpty(batch)) {
//            return Boolean.FALSE;
//        }
//        if (!(ReconciliationBatchStatusEnum.PENDING.getCode().equals(batch.getReconciliationStatus()) || ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(batch.getReconciliationStatus()))) {
//            throw new ValidateCodeException("当前批次状态不是待处理或处理中，不能修改！");
//        }
//
//        List<SeReconciliationOrder> orders = seReconciliationOrderService.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
//                .eq(SeReconciliationOrder::getReconciliationBatchCode, batch.getReconciliationBatchCode())
//                .select(SeReconciliationOrder::getId, SeReconciliationOrder::getOrderEsId)
//        );
//        if (CollectionUtils.isEmpty(orders)) {
//            return Boolean.FALSE;
//        }
//        for (int i = 0; i <= orders.size(); i++) {
//            // 计算当前批次的起始索引和结束索引
//            int startIndex = i * 3000;
//            int endIndex = Math.min((i + 1) * 3000, orders.size());
//            // 截取当前批次的子集合
//            List<SeReconciliationOrder> subList = orders.subList(startIndex, endIndex);
//            List<String> esOrderIds = subList.stream().map(SeReconciliationOrder::getOrderEsId).distinct().collect(Collectors.toList());
//            List<Long> reconciliationOrderIds = subList.stream().map(SeReconciliationOrder::getId).distinct().collect(Collectors.toList());
//            // 执行当前批次的更新
//            // 更新es的批次设置为空
//            esOverduePurchaseOrderMapper.update(null, EsWrappers.lambdaUpdate(EsOverduePurchaseOrder.class)
//                    .set(EsOverduePurchaseOrder::getReconciliationBatchCode, null)
//                    .set(EsOverduePurchaseOrder::getReconciliationBatchName, null)
//                    .in(EsOverduePurchaseOrder::getId, esOrderIds)
//            );
//            // 所有更新完成后，手动刷新索引
//            RefreshRequest refreshRequest = new RefreshRequest("overdue_purchase_order");
//            try {
//                restHighLevelClient.indices().refresh(refreshRequest, RequestOptions.DEFAULT);
//            } catch (IOException e) {
//                log.error("refresh overdue_purchase_order error", e);
//            }
//            // 物理删除
//            seReconciliationOrderService.physicalDeletionByIds(reconciliationOrderIds);
//            if (endIndex >= orders.size()) {
//                break;
//            }
//        }
//        return Boolean.TRUE;
//    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public Boolean batchAddReconciliationOrder(Long batchId, List<String> orderEsIds) {
//        SeReconciliationBatch batch = this.getById(batchId);
//        if (ObjectUtils.isEmpty(batch)) {
//            return Boolean.FALSE;
//        }
//        if (!(ReconciliationBatchStatusEnum.PENDING.getCode().equals(batch.getReconciliationStatus()) || ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(batch.getReconciliationStatus()))) {
//            throw new ValidateCodeException("当前批次状态不是待处理或处理中，不能修改！");
//        }
//        // 校验供应商是否匹配
//        Long aLong = esOverduePurchaseOrderMapper.selectCount(EsWrappers.lambdaQuery(EsOverduePurchaseOrder.class)
//                .in(EsOverduePurchaseOrder::getId, orderEsIds)
//                .eq(EsOverduePurchaseOrder::getSupplierCode, batch.getSupplierCode())
//        );
//        if (!aLong.equals((long) orderEsIds.size())) {
//            throw new ValidateCodeException("供应商与所选订单不匹配，请检查！");
//        }
//
//        // 校验是否已被对账，如果没有则更新对账单批次号
//        List<EsOverduePurchaseOrder> purchaseOrders = esOverduePurchaseOrderMapper.selectBatchIds(orderEsIds);
//        if (CollectionUtils.isEmpty(purchaseOrders)) {
//            throw new ValidateCodeException("选择的商品有误，请刷新后重新选择！");
//        }
//        List<SeReconciliationOrder> insertOrders = new ArrayList<>();
//        for (EsOverduePurchaseOrder purchaseOrder : purchaseOrders) {
//            if (StringUtils.isNotBlank(purchaseOrder.getReconciliationBatchCode())) {
//                throw new ValidateCodeException("所选择的商品存在已对账的情况，请刷新后重新选择！");
//            }
//            SeReconciliationOrder order = new SeReconciliationOrder();
//            BeanUtil.copyProperties(purchaseOrder, order, "id");
//            order.setOrderEsId(purchaseOrder.getId());
//            order.setSupplierCode(batch.getSupplierCode());
//            order.setSupplierName(batch.getSupplierName());
//            order.setReconciliationBatchName(batch.getReconciliationBatchName());
//            order.setReconciliationBatchCode(batch.getReconciliationBatchCode());
//            insertOrders.add(order);
//        }
//        esOverduePurchaseOrderMapper.update(null, EsWrappers.lambdaUpdate(EsOverduePurchaseOrder.class)
//                .set(EsOverduePurchaseOrder::getReconciliationBatchCode, batch.getReconciliationBatchCode())
//                .in(EsOverduePurchaseOrder::getId, orderEsIds)
//        );
//        // 所有更新完成后，手动刷新索引
//        RefreshRequest refreshRequest = new RefreshRequest("overdue_purchase_order");
//        try {
//            restHighLevelClient.indices().refresh(refreshRequest, RequestOptions.DEFAULT);
//        } catch (IOException e) {
//            log.error("refresh overdue_purchase_order error", e);
//        }
//        seReconciliationOrderService.saveBatch(insertOrders);
//        return Boolean.TRUE;
//    }
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public Boolean searchAddReconciliationOrder(Long batchId, NewOverdueOrderPageQuery overdueOrderQuery) {
//        SeReconciliationBatch batch = this.getById(batchId);
//        if (ObjectUtils.isEmpty(batch)) {
//            return Boolean.FALSE;
//        }
//        if (!(ReconciliationBatchStatusEnum.PENDING.getCode().equals(batch.getReconciliationStatus()) || ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(batch.getReconciliationStatus()))) {
//            throw new ValidateCodeException("当前批次状态不是待处理或处理中，不能修改！");
//        }
//        // 校验供应商是否匹配
//        if (!batch.getSupplierCode().equals(overdueOrderQuery.getSupplierCode())) {
//            throw new ValidateCodeException("供应商与所选订单不匹配，请检查！");
//        }
//
//        overdueOrderQuery.setCurrency("1");
//        overdueOrderQuery.setNxtPage("0");
//        overdueOrderQuery.setSize(3000);
//
//        // 添加异步，更新es数据后接口返回
//        List<String> esIds = new ArrayList<>();
//
//        while (true) {
//            ShopSAPageInfo<EsOverduePurchaseOrder> esOrderPageInfo = overduePurchaseOrderService.ordersWithoutReconciliationPage(overdueOrderQuery);
//            List<EsOverduePurchaseOrder> purchaseOrders = esOrderPageInfo.getList();
//            if (CollectionUtils.isEmpty(purchaseOrders)) {
//                break;
//            }
//
//            // 设置下一页
//            overdueOrderQuery.setNextSearchAfter(esOrderPageInfo.getNextSearchAfter());
//            overdueOrderQuery.setNxtPage("1");
//            esIds.addAll(purchaseOrders.stream().map(EsOverduePurchaseOrder::getId).collect(Collectors.toList()));
//            esOverduePurchaseOrderMapper.update(null, EsWrappers.lambdaUpdate(EsOverduePurchaseOrder.class)
//                    .set(EsOverduePurchaseOrder::getReconciliationBatchCode, batch.getReconciliationBatchCode())
//                    .in(EsOverduePurchaseOrder::getId, purchaseOrders.stream().map(EsOverduePurchaseOrder::getId).collect(Collectors.toList()))
//            );
//        }
//        // 设置状态为同步进行中
//        SeReconciliationBatch seReconciliationBatch = new SeReconciliationBatch();
//        seReconciliationBatch.setId(batchId);
//        seReconciliationBatch.setSyncState("1");
//        this.updateById(seReconciliationBatch);
//        esIds = esIds.stream().distinct().collect(Collectors.toList());
//        // 开启异步线程
//        List<String> finalEsIds = esIds;
//        CompletableFuture.runAsync(() -> {
//            try {
//                log.info("子线程【{}】开始执行保存对账批次下的订单行项目信息", Thread.currentThread().getName());
//                // 计算总批次数
//                int totalSize = finalEsIds.size();
//                int totalBatches = (totalSize + 2000 - 1) / 2000;
//                // 循环处理每一批
//                for (int i = 0; i < totalBatches; i++) {
//                    // 计算当前批次的起始索引和结束索引
//                    int startIndex = i * 2000;
//                    int endIndex = Math.min((i + 1) * 2000, totalSize);
//                    // 截取当前批次的ID子列表
//                    List<String> batchIds = new ArrayList<>(finalEsIds.subList(startIndex, endIndex));
//                    List<SeReconciliationOrder> insertOrders = new ArrayList<>(batchIds.size());
//                    // 处理当前批次
//                    List<EsOverduePurchaseOrder> purchaseOrders = esOverduePurchaseOrderMapper.selectBatchIds(batchIds);
//                    for (EsOverduePurchaseOrder purchaseOrder : purchaseOrders) {
//                        SeReconciliationOrder order = new SeReconciliationOrder();
//                        BeanUtil.copyProperties(purchaseOrder, order, "id");
//                        order.setOrderEsId(purchaseOrder.getId());
//                        order.setSupplierCode(batch.getSupplierCode());
//                        order.setSupplierName(batch.getSupplierName());
//                        order.setReconciliationBatchName(batch.getReconciliationBatchName());
//                        order.setReconciliationBatchCode(batch.getReconciliationBatchCode());
//                        insertOrders.add(order);
//                    }
//                    ThreadUtil.sleep(1000);
//                    seReconciliationOrderService.saveBatch(insertOrders);
//                    insertOrders.clear();
//                }
//                // 设置状态为同步已完成
//                SeReconciliationBatch seReconciliationBatch1 = new SeReconciliationBatch();
//                seReconciliationBatch1.setId(batchId);
//                seReconciliationBatch1.setSyncState("2");
//                this.updateById(seReconciliationBatch1);
//            } catch (Exception e) {
//                // 将es中的批次清空
//                int totalSize = finalEsIds.size();
//                int totalBatches = (totalSize + 3000 - 1) / 3000;
//                // 循环处理每一批
//                for (int i = 0; i < totalBatches; i++) {
//                    // 计算当前批次的起始索引和结束索引
//                    int startIndex = i * 3000;
//                    int endIndex = Math.min((i + 1) * 3000, totalSize);
//                    // 截取当前批次的ID子列表
//                    List<String> batchIds = new ArrayList<>(finalEsIds.subList(startIndex, endIndex));
//                    // 处理当前批次
//                    esOverduePurchaseOrderMapper.update(null, EsWrappers.lambdaUpdate(EsOverduePurchaseOrder.class)
//                            .in(EsOverduePurchaseOrder::getId, batchIds)
//                            .set(EsOverduePurchaseOrder::getReconciliationBatchCode, null)
//                            .set(EsOverduePurchaseOrder::getReconciliationBatchName, null)
//                    );
//                    List<SeReconciliationOrder> orders = seReconciliationOrderService.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
//                            .in(SeReconciliationOrder::getOrderEsId, batchIds)
//                            .select(SeReconciliationOrder::getId)
//                    );
//                    if (CollectionUtils.isNotEmpty(orders)) {
//                        List<Long> ids = orders.stream().map(SeReconciliationOrder::getId).collect(Collectors.toList());
//                        seReconciliationOrderService.physicalDeletionByIds(ids);
//                    }
//                }
//                // 设置状态为同步失败
//                SeReconciliationBatch seReconciliationBatch2 = new SeReconciliationBatch();
//                seReconciliationBatch2.setId(batchId);
//                seReconciliationBatch2.setSyncState("-1");
//                this.updateById(seReconciliationBatch2);
//                log.error("对账批次一键全选商品行项目失败：", e);
//            }
//        }, customThreadPool);
//        // 所有更新完成后，手动刷新索引
//        RefreshRequest refreshRequest = new RefreshRequest("overdue_purchase_order");
//        try {
//            restHighLevelClient.indices().refresh(refreshRequest, RequestOptions.DEFAULT);
//        } catch (IOException e) {
//            log.error("refresh overdue_purchase_order error", e);
//        }
//        return Boolean.TRUE;
//    }
//
//    @Override
//    public Boolean updateBatchSupplier(Long batchId, String supplierCode, String supplierName) {
//        SeReconciliationBatch batch = this.getById(batchId);
//        if (ObjectUtils.isEmpty(batch)) {
//            throw new ValidateCodeException("该对账批次无法查询！");
//        }
//        if ("1".equals(batch.getSyncState())) {
//            throw new ValidateCodeException("请等待数据同步完成后在进行编辑！");
//        }
//        // 更新批次号和批次名称
//        SeReconciliationBatch seReconciliationBatch = new SeReconciliationBatch();
//        seReconciliationBatch.setId(batch.getId());
//        seReconciliationBatch.setSupplierCode(supplierCode);
//        seReconciliationBatch.setSupplierName(supplierName);
//        this.updateById(seReconciliationBatch);
//        return Boolean.TRUE;
//    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createReconciliationPackage(ReconciliationPackageParamDTO packageParamDTO) {
        // 对账批次号系统自动生成规则：供应商对应字母+年（当前年）+001（系统按顺序自动顺延）
        ShopUser user = SecurityUtils.getUser();
        // 查询供应商信息
        List<Supplier> suppliers = supplierService.list(Wrappers.<Supplier>lambdaQuery()
                .in(Supplier::getSupplierCode, packageParamDTO.getSupplierCodes())
        );
        if (CollectionUtils.isEmpty(suppliers) || suppliers.size() != packageParamDTO.getSupplierCodes().size()) {
            throw new ValidateCodeException("所选供应商数据有误，请刷新后重新选择！");
        }
        // 查询最新的供应商批次信息，然后批次号递增后插入主表
        List<SeReconciliationBatch> supplierBatchNumberList = baseMapper.querySupplierBatchNumber(packageParamDTO.getSupplierCodes());

        // 校验批次名称是否已存在
        List<String> names = suppliers.stream().map(Supplier::getSupplierNameAbbreviation).distinct().map(o -> o + packageParamDTO.getReconciliationBatchName()).collect(Collectors.toList());
        int count = this.count(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchName, names)
                .in(SeReconciliationBatch::getSupplierCode, packageParamDTO.getSupplierCodes())
        );
        if (count > 0) {
            throw new ValidateCodeException("批次名称已存在，请重新输入！");
        }

        // 供应商对应的批次编码map
        Map<String, String> supplierBatchCodeMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(supplierBatchNumberList)) {
            supplierBatchCodeMap = supplierBatchNumberList.stream().collect(Collectors.toMap(SeReconciliationBatch::getSupplierCode, SeReconciliationBatch::getReconciliationBatchCode));
        }
        int year = new LocalDate().getYear();
        List<SeReconciliationBatch> insertReconciliationBatchList = new ArrayList<>();
        // 初始化对账批次号：供应商对应字母+年（当前年）+001（系统按顺序自动顺延）
        for (Supplier supplier : suppliers) {
            String enAbbreviation = supplier.getEnAbbreviation();
            if (StringUtils.isBlank(enAbbreviation)) {
                throw new ValidateCodeException("所选供应商英文缩写不能为空！");
            }
            try {
                if (supplierBatchCodeMap.containsKey(supplier.getSupplierCode())) {
                    // 如果存在，则取出原来的顺延
                    String s = supplierBatchCodeMap.get(supplier.getSupplierCode());
                    if (String.valueOf(year).equals(s.replace(enAbbreviation, "").substring(0, 4))) {
                        supplierBatchCodeMap.put(supplier.getSupplierCode(), enAbbreviation + year + String.format("%03d", Integer.parseInt(s.replace(enAbbreviation, "").substring(4)) + 1));
                    } else {
                        supplierBatchCodeMap.put(supplier.getSupplierCode(), enAbbreviation + year + "001");
                    }
                } else {
                    // 初始化对账批次号
                    supplierBatchCodeMap.put(supplier.getSupplierCode(), enAbbreviation + year + "001");
                }
            } catch (Exception e) {
                throw new ValidateCodeException("生成对账批次号有误！");
            }
            // 存储批次信息进入主表
            SeReconciliationBatch insertBatch = new SeReconciliationBatch();
            insertBatch.setReconciliationBatchCode(supplierBatchCodeMap.get(supplier.getSupplierCode()));
            insertBatch.setReconciliationBatchName(supplier.getSupplierNameAbbreviation() + packageParamDTO.getReconciliationBatchName());
            insertBatch.setReconciliationStatus(ReconciliationBatchStatusEnum.CREATING.getCode());
            insertBatch.setCreatedByFullName(user.getFullname());
            insertBatch.setSupplierCode(supplier.getSupplierCode());
            insertBatch.setSupplierName(supplier.getSupplierName());
            insertBatch.setOrderConfirmationDateStart(packageParamDTO.getOrderConfirmationDateStart());
            insertBatch.setOrderConfirmationDateEnd(packageParamDTO.getOrderConfirmationDateEnd());
            insertReconciliationBatchList.add(insertBatch);
        }
        this.saveBatch(insertReconciliationBatchList);
        // 设置es状态为已创建批次
        NewOverdueOrderPageQuery overdueOrderQuery = new NewOverdueOrderPageQuery();
        overdueOrderQuery.setSupplierCodes(packageParamDTO.getSupplierCodes());
        overdueOrderQuery.setOrderConfirmationDateStart(packageParamDTO.getOrderConfirmationDateStart().atStartOfDay().format(dateTimeFormatter));
        overdueOrderQuery.setOrderConfirmationDateEnd(packageParamDTO.getOrderConfirmationDateEnd().atTime(23, 59, 59).format(dateTimeFormatter));
        overdueOrderQuery.setCurrency("1");
        overdueOrderQuery.setNxtPage("0");
        overdueOrderQuery.setSize(3000);

        // 添加异步，更新es数据后接口返回 将id以供应商维度分类进行处理
        // key:supplierCode, value:esIds
        Map<String, List<String>> esIdMap = new HashMap<>();

        // 此处使用search after的方式，也可以替换成滚动查询的方式，各有利弊
        while (true) {
            ShopSAPageInfo<EsOverduePurchaseOrder> esOrderPageInfo = overduePurchaseOrderService.ordersWithoutReconciliationPage(overdueOrderQuery);
            List<EsOverduePurchaseOrder> purchaseOrders = esOrderPageInfo.getList();
            if (CollectionUtils.isEmpty(purchaseOrders)) {
                break;
            }
            List<EsOverduePurchaseOrder> updateEsDates = new ArrayList<>();
            for (EsOverduePurchaseOrder purchaseOrder : purchaseOrders) {
                EsOverduePurchaseOrder updateDate = new EsOverduePurchaseOrder();
                updateDate.setId(purchaseOrder.getId());
                updateDate.setReconciliationBatchCode(supplierBatchCodeMap.get(purchaseOrder.getSupplierCode()));
                updateEsDates.add(updateDate);
                // 保存更新的esId，用于子线程进行处理
                if (esIdMap.containsKey(purchaseOrder.getSupplierCode())) {
                    esIdMap.get(purchaseOrder.getSupplierCode()).add(purchaseOrder.getId());
                } else {
                    esIdMap.put(purchaseOrder.getSupplierCode(), new ArrayList<String>() {{
                        add(purchaseOrder.getId());
                    }});
                }
            }
            // 设置下一页
            overdueOrderQuery.setNextSearchAfter(esOrderPageInfo.getNextSearchAfter());
            overdueOrderQuery.setNxtPage("1");
            // 更新
            esOverduePurchaseOrderMapper.updateBatchByIds(updateEsDates);
        }

        List<String> delBatchBySupplierCodeList = new ArrayList<>();
        for (String supplierCode : supplierBatchCodeMap.keySet()) {
            if (!esIdMap.containsKey(supplierCode) || esIdMap.get(supplierCode).isEmpty()) {
                // 供应商下无订单数据，则删除不创建对账批次
                delBatchBySupplierCodeList.add(supplierBatchCodeMap.get(supplierCode));
            }
        }

        if (CollectionUtils.isNotEmpty(delBatchBySupplierCodeList)) {
//            // 设置主表状态为 1.同步完成待处理
//            this.update(Wrappers.<SeReconciliationBatch>lambdaUpdate()
//                    .in(SeReconciliationBatch::getReconciliationBatchCode, delBatchBySupplierCodeList)
//                    .set(SeReconciliationBatch::getReconciliationStatus, ReconciliationBatchStatusEnum.PROCESSING.getCode())
//            );
            // 将无需生成订单的供应商对账批次删除不创建
            baseMapper.delete(Wrappers.<SeReconciliationBatch>lambdaQuery()
                    .in(SeReconciliationBatch::getReconciliationBatchCode, delBatchBySupplierCodeList)
            );
        }

        if (CollectionUtils.isNotEmpty(esIdMap)) {
            // 开启异步线程保存对账批次下的订单行项目信息
            Map<String, String> finalSupplierBatchCodeMap = supplierBatchCodeMap;
            CompletableFuture.runAsync(() -> {
                log.info("子线程【{}】开始执行保存对账批次下的订单行项目信息", Thread.currentThread().getName());
                // 计算总批次数
                // 以供应商维度进行处理
                for (String supplierCode : esIdMap.keySet()) {
                    List<String> esIds = esIdMap.get(supplierCode);
                    int totalSize = esIds.size();
                    int totalBatches = (totalSize + 2000 - 1) / 2000;
                    try {
                        // 循环处理每一批
                        for (int i = 0; i < totalBatches; i++) {
                            // 计算当前批次的起始索引和结束索引
                            int startIndex = i * 2000;
                            int endIndex = Math.min((i + 1) * 2000, totalSize);
                            // 截取当前批次的ID子列表
                            List<String> batchIds = new ArrayList<>(esIds.subList(startIndex, endIndex));
                            List<SeReconciliationOrder> insertOrders = new ArrayList<>(batchIds.size());
                            // 处理当前批次
                            List<EsOverduePurchaseOrder> purchaseOrders = esOverduePurchaseOrderMapper.selectBatchIds(batchIds);
                            for (EsOverduePurchaseOrder purchaseOrder : purchaseOrders) {
                                SeReconciliationOrder order = new SeReconciliationOrder();
                                BeanUtil.copyProperties(purchaseOrder, order, "id", "remark");
                                // 默认全部都是应收数量
//                            order.setReceivableQuantity(order.getQuantity());
                                order.setOrderEsId(purchaseOrder.getId());
                                order.setSupplierCode(purchaseOrder.getSupplierCode());
                                order.setSupplierName(purchaseOrder.getSupplierName());
                                order.setReconciliationBatchName(packageParamDTO.getReconciliationBatchName());
                                order.setReconciliationBatchCode(finalSupplierBatchCodeMap.get(supplierCode));
                                insertOrders.add(order);
                            }
                            ThreadUtil.sleep(1000);
                            seReconciliationOrderService.saveBatch(insertOrders);
                            insertOrders.clear();
                        }
                        // 供应商数据存储完成，设置主表状态为 0.同步完成待处理
                        this.update(Wrappers.<SeReconciliationBatch>lambdaUpdate()
                                .eq(SeReconciliationBatch::getReconciliationBatchCode, finalSupplierBatchCodeMap.get(supplierCode))
                                .set(SeReconciliationBatch::getReconciliationStatus, ReconciliationBatchStatusEnum.PROCESSING.getCode())
                        );
                    } catch (Exception e) {
                        // 将es中的批次清空
                        // 循环处理每一批
                        for (int i = 0; i < totalBatches; i++) {
                            // 计算当前批次的起始索引和结束索引
                            int startIndex = i * 3000;
                            int endIndex = Math.min((i + 1) * 3000, totalSize);
                            // 截取当前批次的ID子列表
                            List<String> batchIds = new ArrayList<>(esIds.subList(startIndex, endIndex));
                            // 处理当前批次
                            esOverduePurchaseOrderMapper.update(null, EsWrappers.lambdaUpdate(EsOverduePurchaseOrder.class)
                                    .in(EsOverduePurchaseOrder::getId, batchIds)
                                    .set(EsOverduePurchaseOrder::getReconciliationBatchCode, null)
                                    .set(EsOverduePurchaseOrder::getReconciliationBatchName, null)
                            );
                            List<SeReconciliationOrder> orders = seReconciliationOrderService.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
                                    .in(SeReconciliationOrder::getOrderEsId, batchIds)
                                    .select(SeReconciliationOrder::getId)
                            );
                            if (CollectionUtils.isNotEmpty(orders)) {
                                List<Long> ids = orders.stream().map(SeReconciliationOrder::getId).collect(Collectors.toList());
                                seReconciliationOrderService.physicalDeletionByIds(ids);
                            }
                        }
                        // 设置状态为同步失败
                        this.update(Wrappers.<SeReconciliationBatch>lambdaUpdate()
                                .eq(SeReconciliationBatch::getReconciliationBatchCode, finalSupplierBatchCodeMap.get(supplierCode))
                                .set(SeReconciliationBatch::getReconciliationStatus, ReconciliationBatchStatusEnum.FAILED.getCode())
                        );
                        log.error("对账批次一键全选商品行项目失败：", e);
                    }
                }
            }, customThreadPool);
        }
        // 更新完成后，手动刷新索引
        RefreshRequest refreshRequest = new RefreshRequest("overdue_purchase_order");
        try {
            restHighLevelClient.indices().refresh(refreshRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.error("refresh overdue_purchase_order error", e);
        }
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateBatchName(ReconciliationBatchParamDTO batchParamDTO) {
        SeReconciliationBatch batch = this.getById(batchParamDTO.getBatchId());
        if (ObjectUtils.isEmpty(batch)) {
            throw new ValidateCodeException("无法查询到对账批次！");
        }
        if (ReconciliationBatchStatusEnum.CREATING.getCode().equals(batch.getReconciliationStatus())) {
            throw new ValidateCodeException("请等待数据同步完成后在进行编辑！");
        }
        if (ReconciliationBatchStatusEnum.FAILED.getCode().equals(batch.getReconciliationStatus())) {
            throw new ValidateCodeException("当前对账批次生成失败，不能进行编辑！");
        }
        // 查询批次名称是否已存在，以供应商为维度进行查询，同一个供应商中的批次名称不能存在重复
        int count = this.count(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .ne(SeReconciliationBatch::getId, batch.getId())
                .eq(SeReconciliationBatch::getSupplierCode, batch.getSupplierCode())
                .eq(SeReconciliationBatch::getReconciliationBatchName, batch.getReconciliationBatchName())
        );
        if (count > 0) {
            throw new ValidateCodeException("保存失败，当前供应商下批次名称已存在！");
        }
        // 更新批次名称
        SeReconciliationBatch seReconciliationBatch = new SeReconciliationBatch();
        seReconciliationBatch.setId(batch.getId());
        seReconciliationBatch.setReconciliationBatchName(batchParamDTO.getReconciliationBatchName());
        this.updateById(seReconciliationBatch);

        seReconciliationOrderService.update(Wrappers.<SeReconciliationOrder>lambdaUpdate()
                .eq(SeReconciliationOrder::getReconciliationBatchCode, batch.getReconciliationBatchCode())
                .set(SeReconciliationOrder::getReconciliationBatchName, batchParamDTO.getReconciliationBatchName())
        );
        return Boolean.TRUE;
    }

    @Override
    public List<ReconciliationBatchStatisticsVO> batchStatistics(String batchCode) {
        Map<String, String> dictMap = getDictSupplierMap(OverdueStatisticConstant.SETTLEMENT_TAX_RATE_DICT);
        int rate = 8;
        if (!dictMap.isEmpty()) {
            for (String key : dictMap.keySet()) {
                rate = Integer.parseInt(key);
            }
        }
        List<BatchPageStatisticsVO> list = seReconciliationOrderMapper.batchStatistics(Collections.singletonList(batchCode));
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        BatchPageStatisticsVO batchPageStatisticsVO = list.get(0);
        //应收
        List<ReconciliationBatchStatisticsVO> result = new ArrayList<>();
        ReconciliationBatchStatisticsVO receivable = new ReconciliationBatchStatisticsVO();
        receivable.setMoney(batchPageStatisticsVO.getReceivableAmount());
        receivable.setNumber(batchPageStatisticsVO.getReceivableOrderQuantity());
        receivable.setTradingFee(caculateFee(batchPageStatisticsVO.getReceivableAmount(), rate));
        receivable.setReconciliationStatus(OrderReconciliationStatusEnum.RECEIVABLE.getCode());
        result.add(receivable);
        //售后
        ReconciliationBatchStatisticsVO afterSale = new ReconciliationBatchStatisticsVO();
        afterSale.setNumber(batchPageStatisticsVO.getAfterSaleOrderQuantity());
        afterSale.setMoney(batchPageStatisticsVO.getAfterSaleAmount());
        afterSale.setTradingFee(caculateFee(batchPageStatisticsVO.getAfterSaleAmount(), rate));
        afterSale.setReconciliationStatus(OrderReconciliationStatusEnum.AFTER_SALES.getCode());
        result.add(afterSale);

        //争议(待处理)
        ReconciliationBatchStatisticsVO disputePending = new ReconciliationBatchStatisticsVO();
        disputePending.setNumber(batchPageStatisticsVO.getDisputePendingOrderQuantity());
        disputePending.setMoney(batchPageStatisticsVO.getDisputePendingAmount());
        disputePending.setTradingFee(caculateFee(batchPageStatisticsVO.getDisputePendingAmount(), rate));
        disputePending.setReconciliationStatus("31");
        result.add(disputePending);

        //争议(待提交)
        ReconciliationBatchStatisticsVO disputeSubmitted = new ReconciliationBatchStatisticsVO();
        disputeSubmitted.setNumber(batchPageStatisticsVO.getDisputeSubmittedOrderQuantity());
        disputeSubmitted.setMoney(batchPageStatisticsVO.getDisputeSubmittedAmount());
        disputeSubmitted.setTradingFee(caculateFee(batchPageStatisticsVO.getDisputeSubmittedAmount(), rate));
        disputeSubmitted.setReconciliationStatus("32");
        result.add(disputeSubmitted);

//        //取消
//        ReconciliationBatchStatisticsVO cancel = new ReconciliationBatchStatisticsVO();
//        cancel.setNumber(batchPageStatisticsVO.getCancelOrderQuantity());
//        cancel.setMoney(batchPageStatisticsVO.getCancelAmount());
//        cancel.setTradingFee(caculateFee(batchPageStatisticsVO.getCancelAmount(), rate));
//        cancel.setReconciliationStatus(OrderReconciliationStatusEnum.ARTIFICIAL_CANCEL.getCode());
//        result.add(cancel);

        if (ObjectUtils.isEmpty(batchPageStatisticsVO.getCancelOrderQuantity()) ||
                BigDecimal.ZERO.compareTo(batchPageStatisticsVO.getCancelOrderQuantity()) >= 0
        ) {
            //人工取消(待初审)
            ReconciliationBatchStatisticsVO cancel1 = new ReconciliationBatchStatisticsVO();
            cancel1.setNumber(BigDecimal.ZERO);
            cancel1.setMoney(BigDecimal.ZERO);
            cancel1.setTradingFee(BigDecimal.ZERO);
            cancel1.setReconciliationStatus("41");
            result.add(cancel1);

            //人工取消(待复合)
            ReconciliationBatchStatisticsVO cancel2 = new ReconciliationBatchStatisticsVO();
            cancel2.setNumber(BigDecimal.ZERO);
            cancel2.setMoney(BigDecimal.ZERO);
            cancel2.setTradingFee(BigDecimal.ZERO);
            cancel2.setReconciliationStatus("42");
            result.add(cancel2);

            //人工取消(已取消)
            ReconciliationBatchStatisticsVO cancel3 = new ReconciliationBatchStatisticsVO();
            cancel3.setNumber(BigDecimal.ZERO);
            cancel3.setMoney(BigDecimal.ZERO);
            cancel3.setTradingFee(BigDecimal.ZERO);
            cancel3.setReconciliationStatus("43");
            result.add(cancel3);
            return result;
        }
        // 取消单独查询处理，如果存在取消，则筛选出审核状态存在初审待审核和复审待审核的订单。
        // 查询存在人工取消的每个批次的商品中审核状态为：-1待审核、1初审通过的数据
        List<SeReconciliationOrder> orders = seReconciliationOrderService.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .eq(SeReconciliationOrder::getReconciliationBatchCode, batchCode)
                .in(SeReconciliationOrder::getAuditStatus, OrderAuditStateEnum.UNAUDITED.getCode(), OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode())
        );
        Map<Long, BigDecimal> orderIdPendingCancelMap = new HashMap<>();
        Map<Long, BigDecimal> orderIdFirstAuditCancelMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(orders)) {
            // 人工取消待审核的具体数量：key=orderId, value=待审核的数量
            // 查询人工取消待审核数量
            List<Long> pendingOrderIds = orders.stream().filter(o -> OrderAuditStateEnum.UNAUDITED.getCode().equals(o.getAuditStatus())).map(SeReconciliationOrder::getId).collect(Collectors.toList());
            // 根据orders 查询出orderId对应的审核中的数量
            if (CollectionUtils.isNotEmpty(pendingOrderIds)) {
                List<SeCommunicationEditLog> disputedReviewsNumberByOrderIds = seCommunicationEditLogService.queryDisputedReviewsNumberByOrderIds(pendingOrderIds);
                if (!CollectionUtils.isEmpty(disputedReviewsNumberByOrderIds)) {
                    // 人工取消待审核的数量map
                    orderIdPendingCancelMap = disputedReviewsNumberByOrderIds.stream().collect(Collectors.toMap(SeCommunicationEditLog::getReconciliationOrderId, SeCommunicationEditLog::getInitialQuantity));
                }
            }

            // 初审通过的具体数量：key=orderId, value=初审通过的数量
            // 查询人工取消初审通过数量
            List<Long> firstAuditOrderIds = orders.stream().filter(o -> OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode().equals(o.getAuditStatus())).map(SeReconciliationOrder::getId).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(firstAuditOrderIds)) {
                // 根据orders 查询出orderId对应的审核记录的审核数量
                List<SeReconciliationAuditLog> cancelAuditQuantity = seReconciliationAuditLogService.queryCancelAuditQuantity(firstAuditOrderIds, OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode());
                if (!CollectionUtils.isEmpty(cancelAuditQuantity)) {
                    // 人工取消初审通过的数量map
                    orderIdFirstAuditCancelMap = cancelAuditQuantity.stream().collect(Collectors.toMap(SeReconciliationAuditLog::getReconciliationOrderId, SeReconciliationAuditLog::getAuditNumber));
                }
            }

            //人工取消(待审核)
            BigDecimal cancelPendingAuditNum = BigDecimal.ZERO;
            BigDecimal cancelPendingMoney = BigDecimal.ZERO;

            //人工取消(初审通过)
            BigDecimal cancelFirstPassNum = BigDecimal.ZERO;
            BigDecimal cancelFirstPassMoney = BigDecimal.ZERO;

            for (SeReconciliationOrder order : orders) {
                BigDecimal taxIncludedUnitPrice = order.getTaxIncludedUnitPrice();
                // 人工取消待审核
                if (orderIdPendingCancelMap.containsKey(order.getId())) {
                    BigDecimal pendingCancelNumber = orderIdPendingCancelMap.get(order.getId());
                    cancelPendingAuditNum = cancelPendingAuditNum.add(pendingCancelNumber);
                    cancelPendingMoney = cancelPendingMoney.add(taxIncludedUnitPrice.multiply(pendingCancelNumber));
                }
                // 人工取消初审通过
                if (orderIdFirstAuditCancelMap.containsKey(order.getId())) {
                    BigDecimal firstPassCancelNumber = orderIdFirstAuditCancelMap.get(order.getId());
                    cancelFirstPassNum = cancelFirstPassNum.add(firstPassCancelNumber);
                    cancelFirstPassMoney = cancelFirstPassMoney.add(taxIncludedUnitPrice.multiply(firstPassCancelNumber));
                }
            }

            //人工取消(待初审)
            ReconciliationBatchStatisticsVO cancel1 = new ReconciliationBatchStatisticsVO();
            cancel1.setNumber(cancelPendingAuditNum);
            cancel1.setMoney(cancelPendingMoney);
            cancel1.setTradingFee(caculateFee(cancelPendingMoney, rate));
            cancel1.setReconciliationStatus("41");
            result.add(cancel1);

            //人工取消(待复合)
            ReconciliationBatchStatisticsVO cancel2 = new ReconciliationBatchStatisticsVO();
            cancel2.setNumber(cancelFirstPassNum);
            cancel2.setMoney(cancelFirstPassMoney);
            cancel2.setTradingFee(caculateFee(cancelFirstPassMoney, rate));
            cancel2.setReconciliationStatus("42");
            result.add(cancel2);

            BigDecimal cancelOrderQuantity = ObjectUtils.isNotEmpty(batchPageStatisticsVO.getCancelOrderQuantity()) ? batchPageStatisticsVO.getCancelOrderQuantity() : BigDecimal.ZERO;
            BigDecimal cancelAmount = ObjectUtils.isNotEmpty(batchPageStatisticsVO.getCancelAmount()) ? batchPageStatisticsVO.getCancelAmount() : BigDecimal.ZERO;

            //人工取消(已取消)
            ReconciliationBatchStatisticsVO cancel3 = new ReconciliationBatchStatisticsVO();
            cancel3.setNumber(cancelOrderQuantity.subtract(cancelPendingAuditNum).subtract(cancelFirstPassNum));
            cancel3.setMoney(cancelAmount.subtract(cancelPendingMoney).subtract(cancelFirstPassMoney));
            cancel3.setTradingFee(caculateFee(cancel3.getMoney(), rate));
            cancel3.setReconciliationStatus("43");
            result.add(cancel3);
            return result;
        } else {
            // 全部都是已取消
            //人工取消(待初审)
            ReconciliationBatchStatisticsVO cancel1 = new ReconciliationBatchStatisticsVO();
            cancel1.setNumber(BigDecimal.ZERO);
            cancel1.setMoney(BigDecimal.ZERO);
            cancel1.setTradingFee(BigDecimal.ZERO);
            cancel1.setReconciliationStatus("41");
            result.add(cancel1);

            //人工取消(待复合)
            ReconciliationBatchStatisticsVO cancel2 = new ReconciliationBatchStatisticsVO();
            cancel2.setNumber(BigDecimal.ZERO);
            cancel2.setMoney(BigDecimal.ZERO);
            cancel2.setTradingFee(BigDecimal.ZERO);
            cancel2.setReconciliationStatus("42");
            result.add(cancel2);

            //人工取消(已取消)
            ReconciliationBatchStatisticsVO cancel3 = new ReconciliationBatchStatisticsVO();
            cancel3.setNumber(batchPageStatisticsVO.getCancelOrderQuantity());
            cancel3.setMoney(batchPageStatisticsVO.getCancelAmount());
            cancel3.setTradingFee(caculateFee(batchPageStatisticsVO.getCancelAmount(), rate));
            cancel3.setReconciliationStatus("43");
            result.add(cancel3);
            return result;
        }
    }

    public BigDecimal caculateFee(BigDecimal amount, Integer rate) {
        //计算应收金额（乘以 7，除以 1000。设置精度和舍入模式.这里保留2位小数，采用四舍五入模式）
        BigDecimal multiplied = amount.multiply(new BigDecimal(rate));
        BigDecimal fee = multiplied.divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP);
        return fee;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeBatch(Long id) {
        SeReconciliationBatch reconciliationBatch = this.getById(id);
        if (ObjectUtils.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("当前对账批次不存在！");
        }
        if (!(ReconciliationBatchStatusEnum.FAILED.getCode().equals(reconciliationBatch.getReconciliationStatus()) ||
                ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus()))) {
            throw new ValidateCodeException("对账批次创建中，不能删除！");
        }
        //当对账批次存在审批通过（初审或复审）的订单取消数据、已生成结算单的订单则该对账批次不能发起删除。
        Integer count = seSettlementOrderMapMapper.selectCount(Wrappers.<SeSettlementOrderMap>lambdaQuery()
                .eq(SeSettlementOrderMap::getReconciliationBatchId, reconciliationBatch.getId())
        );
        if (count > 0) {
            throw new ValidateCodeException("当前对账批次已经生成了结算单，不能删除！");
        }
        Integer countCancel = seReconciliationOrderMapper.selectCount(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .eq(SeReconciliationOrder::getReconciliationBatchCode, reconciliationBatch.getReconciliationBatchCode())
                .gt(SeReconciliationOrder::getCancelQuantity, BigDecimal.ZERO)
                .in(SeReconciliationOrder::getAuditStatus, OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode(), OrderAuditStateEnum.TWO_LEADER_AUDIT_PASS.getCode())
        );
        if(countCancel > 0){
            throw new ValidateCodeException("当前对账批次存在审批通过的订单取消数据，不能删除！");
        }
        // 删除审批记录
        List<Long> orderIds = seReconciliationOrderMapper.selectList(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .eq(SeReconciliationOrder::getReconciliationBatchCode, reconciliationBatch.getReconciliationBatchCode())
        ).stream().map(SeReconciliationOrder::getId).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(orderIds)){
            seReconciliationAuditLogService.remove(Wrappers.<SeReconciliationAuditLog>lambdaQuery()
                    .in(SeReconciliationAuditLog::getReconciliationOrderId, orderIds)
            );
        }
        // 1.删除tb_se_reconciliation_order数据
        seReconciliationOrderService.physicalDelByBatchCode(reconciliationBatch.getReconciliationBatchCode());
        // 2.删除tb_se_communication_edit_log数据
        seCommunicationEditLogService.physicalDelByBatchCode(reconciliationBatch.getReconciliationBatchCode());
        // 3.删除tb_se_reconciliation_batch数据
        baseMapper.physicalDelById(reconciliationBatch.getId());
        // 4.恢复es中的商品
        try {
            esOverduePurchaseOrderMapper.update(null, EsWrappers.lambdaUpdate(EsOverduePurchaseOrder.class)
                    .eq(EsOverduePurchaseOrder::getReconciliationBatchCode, reconciliationBatch.getReconciliationBatchCode())
                    .set(EsOverduePurchaseOrder::getReconciliationBatchCode, null)
                    .set(EsOverduePurchaseOrder::getReconciliationBatchName, null)
            );
        } catch (Exception e) {
            log.error("删除对账批次更新es失败{}:进入一次重试", e.getMessage());
            // 重试一次
            try {
                esOverduePurchaseOrderMapper.update(null, EsWrappers.lambdaUpdate(EsOverduePurchaseOrder.class)
                        .eq(EsOverduePurchaseOrder::getReconciliationBatchCode, reconciliationBatch.getReconciliationBatchCode())
                        .set(EsOverduePurchaseOrder::getReconciliationBatchCode, null)
                        .set(EsOverduePurchaseOrder::getReconciliationBatchName, null)
                );
            } catch (Exception e1) {
                log.error("重试后失败:{}", e1.getMessage());
                throw new ValidateCodeException("因网络问题删除对账批次失败，请刷新后重试！");
            }
        }
        // 所有更新完成后，手动刷新索引
        RefreshRequest refreshRequest = new RefreshRequest(OverdueStatisticConstant.OVERDUE_ORDER_ES_NAME);
        try {
            restHighLevelClient.indices().refresh(refreshRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return Boolean.TRUE;
    }
}
