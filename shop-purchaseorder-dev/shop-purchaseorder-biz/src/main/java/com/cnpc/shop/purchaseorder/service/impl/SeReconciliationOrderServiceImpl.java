package com.cnpc.shop.purchaseorder.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.EasyExcelFactory;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;
import com.cnpc.shop.purchaseorder.dto.FailExportMsgDTO;
import com.cnpc.shop.purchaseorder.dto.FailExportMsgOnDisputedDTO;
import com.cnpc.shop.purchaseorder.dto.FailExportMsgOnDisputedSetAuditStatusDTO;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationBatch;
import com.cnpc.shop.purchaseorder.entity.SeCommunicationEditLog;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationOrder;
import com.cnpc.shop.purchaseorder.entity.SeYmzAftermarket;
import com.cnpc.shop.purchaseorder.enums.EditLogOperationTypeEnum;
import com.cnpc.shop.purchaseorder.enums.OrderAuditStateEnum;
import com.cnpc.shop.purchaseorder.enums.ReconciliationBatchStatusEnum;
import com.cnpc.shop.purchaseorder.handler.OrderAfterSaleExcelMergeStrategyHandler;
import com.cnpc.shop.purchaseorder.handler.OrderAfterSaleTitleRowHandler;
import com.cnpc.shop.purchaseorder.listener.ExcelBatchReadListener;
import com.cnpc.shop.purchaseorder.mapper.SeReconciliationBatchMapper;
import com.cnpc.shop.purchaseorder.enums.OrderReconciliationStatusEnum;
import com.cnpc.shop.purchaseorder.mapper.SeReconciliationOrderMapper;
import com.cnpc.shop.purchaseorder.query.ReconciliationOrderQuery;
import com.cnpc.shop.purchaseorder.query.SeReconciliationOrderQuery;
import com.cnpc.shop.purchaseorder.service.SeCommunicationEditLogService;
import com.cnpc.shop.purchaseorder.service.SeReconciliationOrderService;
import com.cnpc.shop.purchaseorder.service.SeYmzAftermarketService;
import com.cnpc.shop.purchaseorder.vo.*;
import com.cnpc.shop.purchaseorder.vo.reconciliationorderexport.*;
import com.cnpc.shop.purchaseorder.vo.statistic.ImportOrderStatusNumberVO;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 对账批次订单表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Service
@RequiredArgsConstructor
public class SeReconciliationOrderServiceImpl extends ServiceImpl<SeReconciliationOrderMapper, SeReconciliationOrder> implements SeReconciliationOrderService {

    private final SeYmzAftermarketService seYmzAftermarketService;

    private final SeCommunicationEditLogService seCommunicationEditLogService;

    private final SeReconciliationBatchMapper seReconciliationBatchMapper;

    private final RemoteDictService remoteDictService;

    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reMatchAfterSales(String batchCode) {
        List<SeReconciliationOrder> orders = this.list(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .eq(SeReconciliationOrder::getReconciliationBatchCode, batchCode)
                .isNotNull(SeReconciliationOrder::getDisputeQuantity)
                .ne(SeReconciliationOrder::getDisputeQuantity, "0")
        );
        if (CollectionUtils.isEmpty(orders)) {
            return Boolean.TRUE;
        }
        List<String> orderNoAndLineNos = new ArrayList<>();
        orders.forEach(o->{
            String orderNo = org.apache.axis.utils.StringUtils.isEmpty(o.getPurchaseOrderNo()) ? "" : o.getPurchaseOrderNo();
            String lineItemNo = org.apache.axis.utils.StringUtils.isEmpty(o.getLineItemNo()) ? "" : o.getLineItemNo();
            orderNoAndLineNos.add(orderNo + "-" + lineItemNo);
        });
        // 订单号+行项目进行匹配
        List<SeYmzAftermarket> ymzAftermarkets = seYmzAftermarketService.queryYmzAfterListOnOrderNoLineNo(orderNoAndLineNos, null, null);
        if (CollectionUtils.isEmpty(ymzAftermarkets)) {
            return Boolean.TRUE;
        }
        // key: 订单号-行项目号 value： 售后数量
        Map<String, BigDecimal> aftermarketQuantityMap = new HashMap<>();
        // key: 订单号-行项目号 value： 售后数据idList
        Map<String, List<Long>> aftermarketKeyIdMap = new HashMap<>();
        List<Long> updateYmzAftermarketIds = new ArrayList<>();
        for (SeYmzAftermarket ymzAftermarket : ymzAftermarkets) {
            // 过滤出已售后状态的，只查询出未匹配的
            if (!"0".equals(ymzAftermarket.getStatus())) {
                continue;
            }
            if (com.baomidou.mybatisplus.core.toolkit.StringUtils.isNotBlank(ymzAftermarket.getLineItemNo())) {
                updateYmzAftermarketIds.add(ymzAftermarket.getId());
                String key = ymzAftermarket.getOrderNo() + "-" + ymzAftermarket.getLineItemNo();
                BigDecimal returnQuantity = com.baomidou.mybatisplus.core.toolkit.ObjectUtils.isNotEmpty(ymzAftermarket.getReturnQuantity()) ? ymzAftermarket.getReturnQuantity() : BigDecimal.ZERO;
                if (aftermarketQuantityMap.containsKey(key)) {
                    aftermarketQuantityMap.put(key, aftermarketQuantityMap.get(key).add(returnQuantity));
                } else {
                    aftermarketQuantityMap.put(key, returnQuantity);
                }
                if (aftermarketKeyIdMap.containsKey(key)) {
                    aftermarketKeyIdMap.get(key).add(ymzAftermarket.getId());
                } else {
                    aftermarketKeyIdMap.put(key, new ArrayList<Long>(){{add(ymzAftermarket.getId());}});
                }
            }
        }
        // 更新售后信息状态为已售后
        if (!CollectionUtils.isEmpty(aftermarketKeyIdMap)) {
            seYmzAftermarketService.update(Wrappers.<SeYmzAftermarket>lambdaUpdate()
                    .in(SeYmzAftermarket::getId, updateYmzAftermarketIds)
                    .set(SeYmzAftermarket::getStatus, "1")
            );
        }

//        // 于2025/09/24修改，原逻辑为根据旧的售后和争议与新的售后总数重新计算。
//        // 修改后的逻辑为，历史的旧售后数据不用看，只看争议与当前的新售后数量。
//        // 新的售后的数量 aftermarketQuantityMap
//        List<SeReconciliationOrder> updateOrders = new ArrayList<>();
//        List<SeCommunicationEditLog> insertEditLogs = new ArrayList<>();
//        for (SeReconciliationOrder order : orders) {
//            String key = order.getPurchaseOrderNo() + "-" + order.getLineItemNo();
//            if (aftermarketQuantityMap.containsKey(key)) {
//                // 新的总售后
//                BigDecimal newAfterSalesQuantity = aftermarketQuantityMap.get(key);
//                // 旧售后
//                BigDecimal afterSaleQuantity = org.springframework.util.ObjectUtils.isEmpty(order.getAfterSaleQuantity()) ? BigDecimal.ZERO : order.getAfterSaleQuantity();
//                // 旧争议
//                BigDecimal disputeQuantity = org.springframework.util.ObjectUtils.isEmpty(order.getDisputeQuantity()) ? BigDecimal.ZERO : order.getDisputeQuantity();
//                // 需要重新计算数量
//                // 判断 已有售后 < 新售后数量, 则争议 - 售后 +，其余情况不处理
//                if (afterSaleQuantity.compareTo(newAfterSalesQuantity) < 0) {
//                    BigDecimal newAfterSaleQuantity;
//                    BigDecimal newDisputeQuantity;
//                    BigDecimal bigDecimal = disputeQuantity.add(afterSaleQuantity).subtract(newAfterSalesQuantity);
//                    // 新争议 = （售后 + 争议） - 新售后 ， 负数则为0
//                    if (bigDecimal.compareTo(BigDecimal.ZERO) < 0) {
//                        newDisputeQuantity = BigDecimal.ZERO;
//                    } else {
//                        newDisputeQuantity = bigDecimal;
//                    }
//                    // 新售后 = （售后 + 争议） - 新售后 ， 大于0 则为新售后值； 小于0 则是（售后 + 争议）
//                    if (bigDecimal.compareTo(BigDecimal.ZERO) < 0) {
//                        newAfterSaleQuantity = disputeQuantity.add(afterSaleQuantity);
//                    } else {
//                        newAfterSaleQuantity = newAfterSalesQuantity;
//                    }
//                    SeReconciliationOrder reconciliationOrder = new SeReconciliationOrder();
//                    reconciliationOrder.setId(order.getId());
//                    reconciliationOrder.setDisputeQuantity(newDisputeQuantity);
//                    reconciliationOrder.setAfterSaleQuantity(newAfterSaleQuantity);
//                    updateOrders.add(reconciliationOrder);
//                    setEditLogsDate(order, afterSaleQuantity, newAfterSaleQuantity, disputeQuantity, newDisputeQuantity, insertEditLogs);
//                }
//            }
//        }
//        if (!CollectionUtils.isEmpty(updateOrders)) {
//            this.updateBatchById(updateOrders);
//        }
//        if (!CollectionUtils.isEmpty(insertEditLogs)) {
//            seCommunicationEditLogService.saveBatch(insertEditLogs);
//        }

        // 历史的旧售后数据不用看，只看争议与当前的新售后数量。
        // 新的售后的数量 aftermarketQuantityMap
        List<SeReconciliationOrder> updateOrders = new ArrayList<>();
        List<SeCommunicationEditLog> insertEditLogs = new ArrayList<>();
        for (SeReconciliationOrder order : orders) {
            String key = order.getPurchaseOrderNo() + "-" + order.getLineItemNo();
            if (aftermarketQuantityMap.containsKey(key)) {
                // 新的总售后
                BigDecimal newAfterSalesQuantity = aftermarketQuantityMap.get(key);
                // 旧售后
                BigDecimal afterSaleQuantity = org.springframework.util.ObjectUtils.isEmpty(order.getAfterSaleQuantity()) ? BigDecimal.ZERO : order.getAfterSaleQuantity();
                // 新增的售后数量
                BigDecimal incrementalAfterSaleQuantity = BigDecimal.ZERO;
                // 旧争议
                BigDecimal disputeQuantity = org.springframework.util.ObjectUtils.isEmpty(order.getDisputeQuantity()) ? BigDecimal.ZERO : order.getDisputeQuantity();
                // 需要重新计算数量
                if (newAfterSalesQuantity.compareTo(disputeQuantity) >= 0) {
                    // 旧争议是新增的售后数量
                    incrementalAfterSaleQuantity = disputeQuantity;
                    // 新争议 = 0
                } else if (newAfterSalesQuantity.compareTo(disputeQuantity) < 0) {
                    // 新的总售后就是新增的售后数量
                    incrementalAfterSaleQuantity = newAfterSalesQuantity;
                }

                if (incrementalAfterSaleQuantity.compareTo(BigDecimal.ZERO) > 0) {
                    SeReconciliationOrder reconciliationOrder = new SeReconciliationOrder();
                    reconciliationOrder.setId(order.getId());
                    reconciliationOrder.setDisputeQuantity(disputeQuantity.subtract(incrementalAfterSaleQuantity));
                    reconciliationOrder.setAfterSaleQuantity(afterSaleQuantity.add(incrementalAfterSaleQuantity));
                    updateOrders.add(reconciliationOrder);
                    setEditLogsDate(order, afterSaleQuantity, afterSaleQuantity.add(incrementalAfterSaleQuantity), disputeQuantity, disputeQuantity.subtract(incrementalAfterSaleQuantity), insertEditLogs, aftermarketKeyIdMap.get(key));
                }
            }
        }
        if (!CollectionUtils.isEmpty(updateOrders)) {
            this.updateBatchById(updateOrders);
        }
        if (!CollectionUtils.isEmpty(insertEditLogs)) {
            seCommunicationEditLogService.saveBatch(insertEditLogs);
        }
        return Boolean.TRUE;
    }

    /**
     * 插入修改操作记录
     *
     * @param order                商品数据
     * @param afterSaleQuantity    旧售后
     * @param newAfterSaleQuantity 新售后
     * @param disputeQuantity      旧争议
     * @param newDisputeQuantity   新争议
     * @param insertEditLogs       记录表
     * @param aftermarketKeyIds    ymz的售后涉及的idList
     */
    private void setEditLogsDate(SeReconciliationOrder order, BigDecimal afterSaleQuantity, BigDecimal newAfterSaleQuantity, BigDecimal disputeQuantity, BigDecimal newDisputeQuantity, List<SeCommunicationEditLog> insertEditLogs, List<Long> aftermarketKeyIds) {
        ShopUser user = SecurityUtils.getUser();
        // 处理售后数量
        if (afterSaleQuantity.compareTo(newAfterSaleQuantity) != 0) {
            SeCommunicationEditLog editLog = new SeCommunicationEditLog();
            editLog.setReconciliationStatus(OrderReconciliationStatusEnum.AFTER_SALES.getCode());
            editLog.setReconciliationUserName(user.getUsername());
            editLog.setReconciliationFullName(user.getFullname());
            editLog.setReconciliationTime(LocalDateTime.now());
            // 设置为供应商沟通
            editLog.setReconciliationCommunicationType("1");
            editLog.setReconciliationOrderId(order.getId());
            editLog.setReconciliationBatchCode(order.getReconciliationBatchCode());
            editLog.setPurchaseOrderNo(order.getPurchaseOrderNo());
            editLog.setLineItemNo(order.getLineItemNo());
            editLog.setReconciliationRemark(order.getRemark());
            // 初始数量
            editLog.setInitialQuantity(afterSaleQuantity);
            // 变化数量 = 变更后数量 - 初始数量
            editLog.setChangeQuantity(newAfterSaleQuantity.subtract(afterSaleQuantity));
            // 变更后数量
            editLog.setAfterChangeQuantity(newAfterSaleQuantity);
            editLog.setOperationType(EditLogOperationTypeEnum.MATCH.getCode());
            // 匹配的云梦泽售后单ids
            if (!CollectionUtils.isEmpty(aftermarketKeyIds)) {
                editLog.setMatchYmzAftermarketIds(aftermarketKeyIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
            }
            insertEditLogs.add(editLog);
        }
        // 处理争议数量
        if (disputeQuantity.compareTo(newDisputeQuantity) != 0) {
            SeCommunicationEditLog editLog = new SeCommunicationEditLog();
            editLog.setReconciliationStatus(OrderReconciliationStatusEnum.CONTROVERSY.getCode());
            editLog.setReconciliationUserName(user.getUsername());
            editLog.setReconciliationFullName(user.getFullname());
            editLog.setReconciliationTime(LocalDateTime.now());
            // 设置为供应商沟通
            editLog.setReconciliationCommunicationType("1");
            editLog.setReconciliationOrderId(order.getId());
            editLog.setReconciliationBatchCode(order.getReconciliationBatchCode());
            editLog.setPurchaseOrderNo(order.getPurchaseOrderNo());
            editLog.setLineItemNo(order.getLineItemNo());
            editLog.setReconciliationRemark(order.getRemark());
            // 初始数量
            editLog.setInitialQuantity(disputeQuantity);
            // 变化数量 = 变更后数量 - 初始数量
            editLog.setChangeQuantity(newDisputeQuantity.subtract(disputeQuantity));
            // 变更后数量
            editLog.setAfterChangeQuantity(newDisputeQuantity);
            editLog.setOperationType(EditLogOperationTypeEnum.MATCH.getCode());
            insertEditLogs.add(editLog);
        }
    }

    @Override
    public void physicalDeletionByIds(List<Long> reconciliationOrderIds) {
        baseMapper.physicalDeletionByIds(reconciliationOrderIds);
    }

    @Override
    public List<SeReconciliationOrderExportVO> exportSeReconciliationOrder(SeReconciliationOrderQuery seReconciliationOrderQuery) {
        if (StringUtils.isBlank(seReconciliationOrderQuery.getReconciliationBatchCode())) {
            throw new ValidateCodeException("对账批次号不能为空！");
        }
        //根据对账批次编号查询数据
        List<SeReconciliationOrder> seReconciliationOrders = baseMapper.selectList(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .eq(SeReconciliationOrder::getReconciliationBatchCode, seReconciliationOrderQuery.getReconciliationBatchCode())
                .in(!CollectionUtils.isEmpty(seReconciliationOrderQuery.getIds()), SeReconciliationOrder::getId, seReconciliationOrderQuery.getIds())
                .in(!CollectionUtils.isEmpty(seReconciliationOrderQuery.getAuditStatus()), SeReconciliationOrder::getAuditStatus, seReconciliationOrderQuery.getAuditStatus())
                // 供应商名称
                .like(StringUtils.isNotBlank(seReconciliationOrderQuery.getSupplierName()), SeReconciliationOrder::getSupplierName, seReconciliationOrderQuery.getSupplierName())
                // 订单编号
                .like(StringUtils.isNotBlank(seReconciliationOrderQuery.getPurchaseOrderNo()), SeReconciliationOrder::getPurchaseOrderNo, seReconciliationOrderQuery.getPurchaseOrderNo())
                // 物资编码
                .like(StringUtils.isNotBlank(seReconciliationOrderQuery.getMaterialCode()), SeReconciliationOrder::getMaterialCode, seReconciliationOrderQuery.getMaterialCode())
                // 物资描述
                .like(StringUtils.isNotBlank(seReconciliationOrderQuery.getMaterialDescription()), SeReconciliationOrder::getMaterialDescription, seReconciliationOrderQuery.getMaterialDescription())
                .last("ORDER BY DATE(order_confirmation_date) ASC, purchase_order_no ASC, CAST(line_item_no AS DECIMAL(10,0)) ASC")
        );
        //定义返回VO
        List<SeReconciliationOrderExportVO> seReconciliationOrderExportVOList = new ArrayList<>();
        //定义序号
        int serialNumber = 0;
        DateTimeFormatter formatterWithMs = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        if (ObjectUtils.isNotEmpty(seReconciliationOrders)) {
            for (int i = 0; i < seReconciliationOrders.size(); i++) {
                SeReconciliationOrderExportVO seReconciliationOrderExportVO = new SeReconciliationOrderExportVO();
                //属性复制
                BeanUtil.copyProperties(seReconciliationOrders.get(i), seReconciliationOrderExportVO);
                //添加序号
                ++serialNumber;
                seReconciliationOrderExportVO.setRowNumber(serialNumber);
                //定义时间
                seReconciliationOrderExportVO.setOrderConfirmationDate(seReconciliationOrders.get(i).getOrderConfirmationDate().format(formatterWithMs));
                // 设置默认都是应收
//                seReconciliationOrderExportVO.setFeedbackResult("全部确认");
                BigDecimal quantity = seReconciliationOrders.get(i).getQuantity().setScale(0, RoundingMode.DOWN);
                if (ObjectUtils.isNotEmpty(quantity)) {
                    seReconciliationOrderExportVO.setQuantity(quantity.toString());
//                    seReconciliationOrderExportVO.setConfirmedQuantity(quantity.toString());
                }
                seReconciliationOrderExportVOList.add(seReconciliationOrderExportVO);
            }
        }
        return seReconciliationOrderExportVOList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SereconciliationOrderResult importSeReconciliationOrderExport(String reconciliationBatchCode, ExcelImportResult<SeReconciliationOrderImportVO> result) {
        //校验对账批次状态是否为创建完成、已驳回
        SeReconciliationBatch reconciliationBatch = seReconciliationBatchMapper.selectOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, reconciliationBatchCode)
                .last(" limit 1 ")
        );
        if (ObjectUtil.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("当前对账批次或已被删除");
        }
        if (!ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus())) {
            throw new ValidateCodeException("对账批次需要处于创建完成状态");
        }
        //定义导出结果
        SereconciliationOrderResult sereconciliationOrderResult = new SereconciliationOrderResult();
        //获得成功数
        List<SeReconciliationOrderImportVO> list = result.getList();
        //创建失败数据集合
        List<SeReconciliationOrderImportVO> failList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(result.getFailList())) {
            //设置失败数据
            failList.addAll(result.getFailList());
        }
        //空excel
        if (CollectionUtils.isEmpty(list) && CollectionUtils.isEmpty(result.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //判断成功数据为空
        if (CollectionUtils.isEmpty(list)) {
            sereconciliationOrderResult.setFailSize(failList.size());
            //设置失败数据
            sereconciliationOrderResult.setErrorList(failList);
            //设置成功条数
            sereconciliationOrderResult.setSuccessSize(0);
            //设置成功数据
            sereconciliationOrderResult.setSuccessList(null);
            //返回
            return sereconciliationOrderResult;
        }
        //开始处理数据
        Map<String, Integer> resultMap = buildSuccessList(list);
        sereconciliationOrderResult.setReceivableSize(resultMap.get("receivableSize"));
        sereconciliationOrderResult.setDisputedSize(resultMap.get("disputedSize"));
        sereconciliationOrderResult.setAfterSaleSize(resultMap.get("afterSaleSize"));
        //重新整理数据
        List<SeReconciliationOrderImportVO> finalSuccessList = list.stream().filter(l -> CharSequenceUtil.isBlank(l.getErrorMsg())).collect(Collectors.toList());
        List<SeReconciliationOrderImportVO> finalFailList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getErrorMsg())).collect(Collectors.toList());
        finalFailList.addAll(failList);
        finalFailList = finalFailList.stream().sorted(Comparator.comparingInt(SeReconciliationOrderImportVO::getRowNum)).collect(Collectors.toList());
        //设置成功数据
        sereconciliationOrderResult.setSuccessSize(finalSuccessList.size());
        //设置成功数量
        sereconciliationOrderResult.setSuccessList(finalSuccessList);
        //设置失败数据
        sereconciliationOrderResult.setErrorList(finalFailList);
        //设置失败数量
        sereconciliationOrderResult.setFailSize(finalFailList.size());
        return sereconciliationOrderResult;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SereconciliationOrderResult newImportSeReconciliationOrderExport(String reconciliationBatchCode, MultipartFile upload) {
        //校验对账批次状态是否为创建完成、已驳回
        SeReconciliationBatch reconciliationBatch = seReconciliationBatchMapper.selectOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, reconciliationBatchCode)
                .last(" limit 1 ")
        );
        if (ObjectUtil.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("当前对账批次或已被删除");
        }
        if (!ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus())) {
            throw new ValidateCodeException("对账批次需要处于创建完成状态");
        }
        //定义导出结果
        List<SeReconciliationOrderImportVO> datas = new ArrayList<>();
        // 读取excel文件数据
        try {
            EasyExcelFactory.read(upload.getInputStream(), SeReconciliationOrderImportVO.class, new ExcelBatchReadListener<SeReconciliationOrderImportVO>(datas::addAll))
                    .ignoreEmptyRow(true)     // 跳过空行
                    .useScientificFormat(false)// 禁用科学计数法
                    .headRowNumber(3)      // 标题行位置
                    .sheet(0)         // 读取第一个sheet
                    .doRead();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        SereconciliationOrderResult sereconciliationOrderResult = new SereconciliationOrderResult();
        //空excel
        if (CollectionUtils.isEmpty(datas)) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //开始处理数据
        Map<String, Integer> resultMap = buildSuccessList(datas);
        sereconciliationOrderResult.setReceivableSize(resultMap.get("receivableSize"));
        sereconciliationOrderResult.setDisputedSize(resultMap.get("disputedSize"));
        sereconciliationOrderResult.setAfterSaleSize(resultMap.get("afterSaleSize"));
        //重新整理数据
        List<SeReconciliationOrderImportVO> finalSuccessList = datas.stream().filter(l -> CharSequenceUtil.isBlank(l.getErrorMsg())).collect(Collectors.toList());
        List<SeReconciliationOrderImportVO> finalFailList = datas.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getErrorMsg())).collect(Collectors.toList());
        finalFailList = finalFailList.stream().sorted(Comparator.comparingInt(SeReconciliationOrderImportVO::getRowNumber)).collect(Collectors.toList());
        //设置成功数据
        sereconciliationOrderResult.setSuccessSize(finalSuccessList.size());
        //设置成功数量
        sereconciliationOrderResult.setSuccessList(finalSuccessList);
        //设置失败数据
        sereconciliationOrderResult.setErrorList(finalFailList);
        //设置失败数量
        sereconciliationOrderResult.setFailSize(finalFailList.size());
        return sereconciliationOrderResult;
    }

    @Override
    public SereconciliationOrderResult importSeReconciliationOrderPrompt(String reconciliationBatchCode, ExcelImportResult<SeReconciliationOrderImportVO> result) {
        //校验对账批次状态是否为创建完成、已驳回
        SeReconciliationBatch reconciliationBatch = seReconciliationBatchMapper.selectOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, reconciliationBatchCode)
                .last(" limit 1 ")
        );
        if (ObjectUtil.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("当前对账批次或已被删除");
        }
        if (!ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus())) {
            throw new ValidateCodeException("对账批次需要处于创建完成状态");
        }
        //定义导出结果
        SereconciliationOrderResult sereconciliationOrderResult = new SereconciliationOrderResult();
        //获得成功数
        List<SeReconciliationOrderImportVO> list = result.getList();
        //创建失败数据集合
        List<SeReconciliationOrderImportVO> failList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(result.getFailList())) {
            //设置失败数据
            failList.addAll(result.getFailList());
        }
        //空excel
        if (CollectionUtils.isEmpty(list) && CollectionUtils.isEmpty(result.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //判断成功数据为空
        if (CollectionUtils.isEmpty(list)) {
            sereconciliationOrderResult.setFailSize(failList.size());
            //设置失败数据
            sereconciliationOrderResult.setErrorList(failList);
            //设置成功条数
            sereconciliationOrderResult.setSuccessSize(0);
            //设置成功数据
            sereconciliationOrderResult.setSuccessList(null);
            //设置统计金额
            sereconciliationOrderResult.setDisputedSize(0);
            sereconciliationOrderResult.setDisputedAmount(BigDecimal.ZERO);
            sereconciliationOrderResult.setReceivableSize(0);
            sereconciliationOrderResult.setReceivableAmount(BigDecimal.ZERO);
            //返回
            return sereconciliationOrderResult;
        }
        //开始处理数据
        Map<String, Integer> resultMap = buildSuccessListPrompt(list, sereconciliationOrderResult);
        sereconciliationOrderResult.setReceivableSize(resultMap.get("receivableSize"));
        sereconciliationOrderResult.setDisputedSize(resultMap.get("disputedSize"));
        sereconciliationOrderResult.setAfterSaleSize(resultMap.get("afterSaleSize"));
        //重新整理数据
        List<SeReconciliationOrderImportVO> finalSuccessList = list.stream().filter(l -> CharSequenceUtil.isBlank(l.getErrorMsg())).collect(Collectors.toList());
        List<SeReconciliationOrderImportVO> finalFailList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getErrorMsg())).collect(Collectors.toList());
        finalFailList.addAll(failList);
        finalFailList = finalFailList.stream().sorted(Comparator.comparingInt(SeReconciliationOrderImportVO::getRowNum)).collect(Collectors.toList());
        //设置商品数量
        sereconciliationOrderResult.setQuantity(list.stream().map(SeReconciliationOrderImportVO::getQuantity).filter(CharSequenceUtil::isNotBlank).map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP));
        //设置成功数据
        sereconciliationOrderResult.setSuccessSize(finalSuccessList.size());
        //设置成功数量
        sereconciliationOrderResult.setSuccessList(finalSuccessList);
        //设置失败数据
        sereconciliationOrderResult.setErrorList(finalFailList);
        //设置失败数量
        sereconciliationOrderResult.setFailSize(finalFailList.size());
        return sereconciliationOrderResult;
    }

    @Override
    public SereconciliationOrderResult newImportSeReconciliationOrderPrompt(String reconciliationBatchCode, MultipartFile upload) {
        //校验对账批次状态是否为创建完成、已驳回
        SeReconciliationBatch reconciliationBatch = seReconciliationBatchMapper.selectOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, reconciliationBatchCode)
                .last(" limit 1 ")
        );
        if (ObjectUtil.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("当前对账批次或已被删除");
        }
        if (!ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus())) {
            throw new ValidateCodeException("对账批次需要处于创建完成状态");
        }

        List<SeReconciliationOrderImportVO> datas = new ArrayList<>();
        // 读取excel文件数据
        try {
            EasyExcelFactory.read(upload.getInputStream(), SeReconciliationOrderImportVO.class, new ExcelBatchReadListener<SeReconciliationOrderImportVO>(datas::addAll))
                    .ignoreEmptyRow(true)     // 跳过空行
                    .useScientificFormat(false)// 禁用科学计数法
                    .headRowNumber(3)      // 标题行位置
                    .sheet(0)         // 读取第一个sheet
                    .doRead();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        //定义导出结果
        SereconciliationOrderResult sereconciliationOrderResult = new SereconciliationOrderResult();
        //空excel
        if (CollectionUtils.isEmpty(datas)) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //开始处理数据
        Map<String, Integer> resultMap = buildSuccessListPrompt(datas, sereconciliationOrderResult);
        sereconciliationOrderResult.setReceivableSize(resultMap.get("receivableSize"));
        sereconciliationOrderResult.setDisputedSize(resultMap.get("disputedSize"));
        sereconciliationOrderResult.setAfterSaleSize(resultMap.get("afterSaleSize"));
        //重新整理数据
        List<SeReconciliationOrderImportVO> finalSuccessList = datas.stream().filter(l -> CharSequenceUtil.isBlank(l.getErrorMsg())).collect(Collectors.toList());
        List<SeReconciliationOrderImportVO> finalFailList = datas.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getErrorMsg())).collect(Collectors.toList());
        finalFailList = finalFailList.stream().sorted(Comparator.comparingInt(SeReconciliationOrderImportVO::getRowNumber)).collect(Collectors.toList());
        //设置商品数量
        sereconciliationOrderResult.setQuantity(datas.stream().map(SeReconciliationOrderImportVO::getQuantity).filter(CharSequenceUtil::isNotBlank).map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP));
        //设置成功数据
        sereconciliationOrderResult.setSuccessSize(finalSuccessList.size());
        //设置成功数量
        sereconciliationOrderResult.setSuccessList(finalSuccessList);
        //设置失败数据
        sereconciliationOrderResult.setErrorList(finalFailList);
        //设置失败数量
        sereconciliationOrderResult.setFailSize(finalFailList.size());
        return sereconciliationOrderResult;
    }

    @Override
    public List<SeReconciliationOrderImportVO> failExportErrorList(FailExportMsgDTO dto) {
        //初始化列表
        List<SeReconciliationOrderImportVO> voList = new ArrayList<>();
        //鉴空
        if (ObjectUtil.isEmpty(dto.getErrorList())) {
            return voList;
        }
        //遍历属性复制
        int num = 1;
        for (SeReconciliationOrderImportVO e : dto.getErrorList()) {
            //初始化导入vo
            SeReconciliationOrderImportVO importVo = new SeReconciliationOrderImportVO();
            //属性复制
            BeanUtil.copyProperties(e, importVo);
            //添加到列表
            importVo.setRowNumber(num);
            voList.add(importVo);
            num++;
        }
        //返回列表
        return voList;
    }

    @Override
    public void physicalDelByBatchCode(String reconciliationBatchCode) {
        baseMapper.physicalDelByBatchCode(reconciliationBatchCode);
    }

    @Override
    public IPage<SeReconciliationOrder> orderPage(Page<SeReconciliationOrder> page, ReconciliationOrderQuery query) {
        QueryWrapper<SeReconciliationOrder> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(StringUtils.isNotBlank(query.getReconciliationBatchCode()), SeReconciliationOrder::getReconciliationBatchCode, query.getReconciliationBatchCode());
        if (StringUtils.isNotBlank(query.getReconciliationStatus())) {
            switch (query.getReconciliationStatus()) {
                case "1":
                    wrapper.and(o -> o.isNotNull("receivable_quantity").ne("receivable_quantity", 0));
                    wrapper.orderByAsc("DATE(order_confirmation_date)");
                    wrapper.orderByAsc("purchase_order_no");
                    wrapper.orderByAsc("CAST(line_item_no AS SIGNED)");
                    break;
                case "2":
                    wrapper.and(o -> o.isNotNull("after_sale_quantity").ne("after_sale_quantity", 0));
                    wrapper.orderByAsc("DATE(order_confirmation_date)");
                    wrapper.orderByAsc("purchase_order_no");
                    wrapper.orderByAsc("CAST(line_item_no AS SIGNED)");
                    break;
                case "3":
                    wrapper.and(o -> o.isNotNull("dispute_quantity").ne("dispute_quantity", 0));
                    wrapper.orderByAsc("DATE(order_confirmation_date)");
                    wrapper.orderByAsc("purchase_order_no");
                    wrapper.orderByAsc("CAST(line_item_no AS SIGNED)");
                    break;
                case "4":
                    wrapper.and(o -> o.isNotNull("cancel_quantity").ne("cancel_quantity", 0));
                    wrapper.orderByAsc("audit_status");
                    wrapper.orderByDesc("audit_time");
                    break;
                default:
                    wrapper.orderByAsc("DATE(order_confirmation_date)");
                    wrapper.orderByAsc("purchase_order_no");
                    wrapper.orderByAsc("CAST(line_item_no AS SIGNED)");
                    break;
            }
        } else {
            wrapper.orderByAsc("DATE(order_confirmation_date)");
            wrapper.orderByAsc("purchase_order_no");
            wrapper.orderByAsc("CAST(line_item_no AS SIGNED)");
        }
        // 订单确认时间
        if (org.apache.commons.lang3.ObjectUtils.isNotEmpty(query.getOrderConfirmationDateStart()) && org.apache.commons.lang3.ObjectUtils.isNotEmpty(query.getOrderConfirmationDateEnd())) {
            wrapper.lambda().between(SeReconciliationOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart().atStartOfDay().format(dateTimeFormatter), query.getOrderConfirmationDateEnd().atTime(23, 59, 59).format(dateTimeFormatter));
        }
        wrapper.lambda()
                // 供应商名称
                .like(StringUtils.isNotBlank(query.getSupplierName()), SeReconciliationOrder::getSupplierName, query.getSupplierName())
                // 订单编号
                .like(StringUtils.isNotBlank(query.getPurchaseOrderNo()), SeReconciliationOrder::getPurchaseOrderNo, query.getPurchaseOrderNo())
                // 物资编码
                .like(StringUtils.isNotBlank(query.getMaterialCode()), SeReconciliationOrder::getMaterialCode, query.getMaterialCode())
                // 物资描述
                .like(StringUtils.isNotBlank(query.getMaterialDescription()), SeReconciliationOrder::getMaterialDescription, query.getMaterialDescription())
                .in(!CollectionUtils.isEmpty(query.getIds()), SeReconciliationOrder::getId, query.getIds())
                .in(!CollectionUtils.isEmpty(query.getAuditStatus()), SeReconciliationOrder::getAuditStatus, query.getAuditStatus())
                // 地区公司名称
                .like(StringUtils.isNotBlank(query.getRegionCompanyName()), SeReconciliationOrder::getRegionCompanyName, query.getRegionCompanyName())
                // 内部组织名称
                .like(StringUtils.isNotBlank(query.getInternalOrganizationName()), SeReconciliationOrder::getInternalOrganizationName, query.getInternalOrganizationName());
        // 未上传
        if (StringUtils.isNotBlank(query.getUploadStatus()) && "0".equals(query.getUploadStatus())) {
            wrapper.lambda().and(o->o.isNull(SeReconciliationOrder::getReconciliationFilePath)
                    .or().eq(SeReconciliationOrder::getReconciliationFilePath, "")
            );
        }
        // 已上传
        if (StringUtils.isNotBlank(query.getUploadStatus()) && "1".equals(query.getUploadStatus())) {
            wrapper.lambda()
                    .isNotNull(SeReconciliationOrder::getReconciliationFilePath)
                    .ne(SeReconciliationOrder::getReconciliationFilePath, "");
        }

        return this.page(page, wrapper);
    }

    @Override
    public IPage<SeReconciliationOrder> orderSecondPage(Page<SeReconciliationOrder> page, ReconciliationOrderQuery query) {
        QueryWrapper<SeReconciliationOrder> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(StringUtils.isNotBlank(query.getReconciliationBatchCode()), SeReconciliationOrder::getReconciliationBatchCode, query.getReconciliationBatchCode());
        if (StringUtils.isNotBlank(query.getReconciliationStatus())) {
            switch (query.getReconciliationStatus()) {
                case "1":
                    wrapper.and(o -> o.isNotNull("receivable_quantity").ne("receivable_quantity", 0));
                    break;
                case "2":
                    wrapper.and(o -> o.isNotNull("after_sale_quantity").ne("after_sale_quantity", 0));
                    break;
                case "3":
                    wrapper.and(o -> o.isNotNull("dispute_quantity").ne("dispute_quantity", 0));
                    wrapper.in("audit_status", OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode()
                            , OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode()
                            , OrderAuditStateEnum.ONE_LEADER_AUDIT_PASS.getCode());
                    wrapper.orderByDesc("audit_time");
                    break;
                case "4":
                    wrapper.and(o -> o.isNotNull("cancel_quantity").ne("cancel_quantity", 0));
                    break;
            }
        }
        // 订单确认时间
        if (org.apache.commons.lang3.ObjectUtils.isNotEmpty(query.getOrderConfirmationDateStart()) && org.apache.commons.lang3.ObjectUtils.isNotEmpty(query.getOrderConfirmationDateEnd())) {
            wrapper.lambda().between(SeReconciliationOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart().atStartOfDay().format(dateTimeFormatter), query.getOrderConfirmationDateEnd().atTime(23, 59, 59).format(dateTimeFormatter));
        }
        wrapper.lambda()
                // 供应商名称
                .like(StringUtils.isNotBlank(query.getSupplierName()), SeReconciliationOrder::getSupplierName, query.getSupplierName())
                // 订单编号
                .like(StringUtils.isNotBlank(query.getPurchaseOrderNo()), SeReconciliationOrder::getPurchaseOrderNo, query.getPurchaseOrderNo())
                // 物资编码
                .like(StringUtils.isNotBlank(query.getMaterialCode()), SeReconciliationOrder::getMaterialCode, query.getMaterialCode())
                // 物资描述
                .like(StringUtils.isNotBlank(query.getMaterialDescription()), SeReconciliationOrder::getMaterialDescription, query.getMaterialDescription())
                .in(!CollectionUtils.isEmpty(query.getAuditStatus()), SeReconciliationOrder::getAuditStatus, query.getAuditStatus());

        return this.page(page, wrapper);
    }

    @Override
    public void export(HttpServletRequest req, HttpServletResponse resp, ReconciliationOrderQuery query) throws IOException {
        Page<SeReconciliationOrder> orderPage = new Page<>();
        orderPage.setSize(-1);
        orderPage.setCurrent(1);
        IPage<SeReconciliationOrder> orderIPage = this.orderPage(orderPage, query);
        List<String> statusList = new ArrayList<String>() {{
            add(OrderReconciliationStatusEnum.RECEIVABLE.getCode());
            add(OrderReconciliationStatusEnum.AFTER_SALES.getCode());
            add(OrderReconciliationStatusEnum.CONTROVERSY.getCode());
            add(OrderReconciliationStatusEnum.ARTIFICIAL_CANCEL.getCode());
        }};
        String orderReconciliationStatus = query.getReconciliationStatus();
        OutputStream outputStream;
        Workbook workbook;
        int count = 1;
        if (StringUtils.isBlank(orderReconciliationStatus) || !statusList.contains(orderReconciliationStatus)) {
            // 导出全部
            List<AllOrderExportVO> allExportList = new ArrayList<>();
            Map<Long, BigDecimal> disputedReviewsNumberMap = new HashMap<>();
            if (!CollectionUtils.isEmpty(orderIPage.getRecords())) {
                // 查询订单审核的争议数量
                List<SeCommunicationEditLog> disputedReviewsNumberList = seCommunicationEditLogService.queryDisputedReviewsNumberByOrderIds(orderIPage.getRecords().stream().map(SeReconciliationOrder::getId).collect(Collectors.toList()));
                if (!CollectionUtils.isEmpty(disputedReviewsNumberList)) {
                    disputedReviewsNumberMap = disputedReviewsNumberList.stream().collect(Collectors.toMap(SeCommunicationEditLog::getReconciliationOrderId, SeCommunicationEditLog::getInitialQuantity));
                }
                for (SeReconciliationOrder order : orderIPage.getRecords()) {
                    BigDecimal auditNumber = BigDecimal.ZERO;
                    if (ObjectUtils.isNotEmpty(disputedReviewsNumberMap) && disputedReviewsNumberMap.containsKey(order.getId())) {
                        auditNumber = disputedReviewsNumberMap.get(order.getId());
                    }
                    AllOrderExportVO exportVO = new AllOrderExportVO();
                    BeanUtil.copyProperties(order, exportVO, "orderConfirmationDate");
                    exportVO.setOrderConfirmationDate(order.getOrderConfirmationDate().toLocalDate());
                    BigDecimal quantity = ObjectUtils.isNotEmpty(exportVO.getQuantity()) ? exportVO.getQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
                    exportVO.setQuantity(quantity);
                    BigDecimal receivableQuantity = ObjectUtils.isNotEmpty(exportVO.getReceivableQuantity()) ? exportVO.getReceivableQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
                    exportVO.setReceivableQuantity(receivableQuantity);
                    BigDecimal afterSaleQuantity = ObjectUtils.isNotEmpty(exportVO.getAfterSaleQuantity()) ? exportVO.getAfterSaleQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
                    exportVO.setAfterSaleQuantity(afterSaleQuantity);
                    exportVO.setNumber(count);
                    BigDecimal disputeQuantity = ObjectUtils.isNotEmpty(order.getDisputeQuantity()) ? order.getDisputeQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
                    if ("-3".equals(order.getAuditStatus())) {
                        // 待处理
                        exportVO.setPendingQuantity(disputeQuantity);
                    } else if ("-2".equals(order.getAuditStatus())) {
                        // 待提交
                        exportVO.setUncommittedQuantity(disputeQuantity);
                    } else if ("0".equals(order.getAuditStatus()) || "2".equals(order.getAuditStatus())) {
                        // 已驳回
                        exportVO.setRejectedQuantity(disputeQuantity);
                    }
                    // 待审核
                    exportVO.setPendingReviewQuantity(auditNumber.setScale(0, RoundingMode.DOWN));
                    // 已审核
                    BigDecimal cancelQuantity = ObjectUtils.isNotEmpty(order.getCancelQuantity()) ? order.getCancelQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
                    exportVO.setAuditedQuantity(cancelQuantity);
                    allExportList.add(exportVO);
                    count++;
                }
            }
            //初始化文件下载
            outputStream = FileUtils.initDownload(req, resp, "全部订单" + ".xlsx");
            //导出到excel
            workbook = ExcelExportUtil.exportExcel(new ExportParams("全部订单", "数据"),
                    AllOrderExportVO.class, allExportList);
            //写入信息
            workbook.write(outputStream);
            outputStream.flush();
            outputStream.close();
            workbook.close();
            return;
        }

        OrderReconciliationStatusEnum statusEnum = OrderReconciliationStatusEnum.getEnumByCode(orderReconciliationStatus);
        if (null == statusEnum) {
            return;
        }
        switch (statusEnum) {
            case RECEIVABLE: // 应收订单
                List<ReceivableOrderExportVO> receivableExportList = new ArrayList<>();
                if (!CollectionUtils.isEmpty(orderIPage.getRecords())) {
                    for (SeReconciliationOrder order : orderIPage.getRecords()) {
                        ReceivableOrderExportVO exportVO = new ReceivableOrderExportVO();
                        BeanUtil.copyProperties(order, exportVO, "orderConfirmationDate");
                        exportVO.setOrderConfirmationDate(order.getOrderConfirmationDate().toLocalDate());
                        BigDecimal quantity = ObjectUtils.isNotEmpty(exportVO.getQuantity()) ? exportVO.getQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
                        exportVO.setQuantity(quantity);
                        BigDecimal receivableQuantity = ObjectUtils.isNotEmpty(exportVO.getReceivableQuantity()) ? exportVO.getReceivableQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
                        exportVO.setReceivableQuantity(receivableQuantity);
                        exportVO.setNumber(count);
                        receivableExportList.add(exportVO);
                        count++;
                    }
                }
                //初始化文件下载
                outputStream = FileUtils.initDownload(req, resp, "应收订单" + ".xlsx");
                //导出到excel
                workbook = ExcelExportUtil.exportExcel(new ExportParams("应收订单", "数据"),
                        ReceivableOrderExportVO.class, receivableExportList);
                //写入信息
                workbook.write(outputStream);
                outputStream.flush();
                outputStream.close();
                workbook.close();
                break;
//            case AFTER_SALES: // 售后订单
//                List<AfterSaleOrderExportVO> aterSaleExportList = new ArrayList<>();
//                if (!CollectionUtils.isEmpty(orderIPage.getRecords())) {
//                    for (SeReconciliationOrder order : orderIPage.getRecords()) {
//                        AfterSaleOrderExportVO exportVO = new AfterSaleOrderExportVO();
//                        BeanUtil.copyProperties(order, exportVO, "orderConfirmationDate");
//                        exportVO.setOrderConfirmationDate(order.getOrderConfirmationDate().toLocalDate());
//                        BigDecimal quantity = ObjectUtils.isNotEmpty(exportVO.getQuantity()) ? exportVO.getQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
//                        exportVO.setQuantity(quantity);
//                        BigDecimal afterSaleQuantity = ObjectUtils.isNotEmpty(exportVO.getAfterSaleQuantity()) ? exportVO.getAfterSaleQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
//                        exportVO.setAfterSaleQuantity(afterSaleQuantity);
//                        exportVO.setNumber(count);
//                        aterSaleExportList.add(exportVO);
//                        count++;
//                    }
//                }
//                //初始化文件下载
//                outputStream = FileUtils.initDownload(req, resp, "售后订单" + ".xlsx");
//                //导出到excel
//                workbook = ExcelExportUtil.exportExcel(new ExportParams("售后订单", "数据"),
//                        AfterSaleOrderExportVO.class, aterSaleExportList);
//                //写入信息
//                workbook.write(outputStream);
//                outputStream.flush();
//                outputStream.close();
//                workbook.close();
//                break;
            case CONTROVERSY: // 争议订单
                List<DisputeOrderExportVO> disputeExportList = new ArrayList<>();
                if (!CollectionUtils.isEmpty(orderIPage.getRecords())) {
                    for (SeReconciliationOrder order : orderIPage.getRecords()) {
                        DisputeOrderExportVO exportVO = new DisputeOrderExportVO();
                        BeanUtil.copyProperties(order, exportVO, "orderConfirmationDate");
                        exportVO.setOrderConfirmationDate(order.getOrderConfirmationDate().toLocalDate());
                        BigDecimal quantity = ObjectUtils.isNotEmpty(exportVO.getQuantity()) ? exportVO.getQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
                        exportVO.setQuantity(quantity);
                        BigDecimal disputeQuantity = ObjectUtils.isNotEmpty(order.getDisputeQuantity()) ? order.getDisputeQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
                        if ("-3".equals(order.getAuditStatus())) {
                            // 待处理
                            exportVO.setPendingQuantity(disputeQuantity);
                        } else if ("-2".equals(order.getAuditStatus())) {
                            // 待提交
                            exportVO.setSubmittedQuantity(disputeQuantity);
                        } else if ("0".equals(order.getAuditStatus())) {
                            // 初审驳回
                            exportVO.setFirstRejectQuantity(disputeQuantity);
                        } else if ("2".equals(order.getAuditStatus())) {
                            // 复审驳回
                            exportVO.setSecondRejectQuantity(disputeQuantity);
                        }
                        exportVO.setNumber(count);
                        disputeExportList.add(exportVO);
                        count++;
                    }
                }
                //初始化文件下载
                outputStream = FileUtils.initDownload(req, resp, "争议订单" + ".xlsx");
                //导出到excel
                workbook = ExcelExportUtil.exportExcel(new ExportParams("争议订单", "数据"),
                        DisputeOrderExportVO.class, disputeExportList);
                workbook.write(outputStream);
                outputStream.flush();
                outputStream.close();
                workbook.close();
                break;
            case ARTIFICIAL_CANCEL: // 人工取消订单
                List<CancelOrderExportVO> cancelExportList = new ArrayList<>();
                Map<Long, BigDecimal> disputedReviewsNumberMap = new HashMap<>();
                if (!CollectionUtils.isEmpty(orderIPage.getRecords())) {
                    // 查询订单审核的争议数量
                    List<SeCommunicationEditLog> disputedReviewsNumberList = seCommunicationEditLogService.queryDisputedReviewsNumberByOrderIds(orderIPage.getRecords().stream().map(SeReconciliationOrder::getId).collect(Collectors.toList()));
                    if (!CollectionUtils.isEmpty(disputedReviewsNumberList)) {
                        disputedReviewsNumberMap = disputedReviewsNumberList.stream().collect(Collectors.toMap(SeCommunicationEditLog::getReconciliationOrderId, SeCommunicationEditLog::getInitialQuantity));
                    }
                    for (SeReconciliationOrder order : orderIPage.getRecords()) {
                        BigDecimal auditNumber = BigDecimal.ZERO;
                        if (ObjectUtils.isNotEmpty(disputedReviewsNumberMap) && disputedReviewsNumberMap.containsKey(order.getId())) {
                            auditNumber = disputedReviewsNumberMap.get(order.getId());
                        }
                        CancelOrderExportVO exportVO = new CancelOrderExportVO();
                        BeanUtil.copyProperties(order, exportVO, "orderConfirmationDate");
                        exportVO.setOrderConfirmationDate(order.getOrderConfirmationDate().toLocalDate());
                        BigDecimal quantity = ObjectUtils.isNotEmpty(exportVO.getQuantity()) ? exportVO.getQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
                        exportVO.setQuantity(quantity);
                        // 待审核
                        exportVO.setPendingReviewQuantity(auditNumber.setScale(0, RoundingMode.DOWN));
                        // 已审核
                        BigDecimal cancelQuantity = ObjectUtils.isNotEmpty(order.getCancelQuantity()) ? order.getCancelQuantity() : BigDecimal.ZERO;
                        exportVO.setAuditedQuantity(cancelQuantity.subtract(auditNumber).setScale(0, RoundingMode.DOWN));
                        exportVO.setNumber(count);
                        cancelExportList.add(exportVO);
                        count++;
                    }
                }
                //初始化文件下载
                outputStream = FileUtils.initDownload(req, resp, "争议订单" + ".xlsx");
                //导出到excel
                workbook = ExcelExportUtil.exportExcel(new ExportParams("争议订单", "数据"),
                        CancelOrderExportVO.class, cancelExportList);
                //写入信息
                workbook.write(outputStream);
                outputStream.flush();
                outputStream.close();
                workbook.close();
                break;
        }
    }

    @Override
    public List<ImportDisputedOrderExportVO> exportDisputedOrder(ReconciliationOrderQuery query) {
        QueryWrapper<SeReconciliationOrder> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(StringUtils.isNotBlank(query.getReconciliationBatchCode()), SeReconciliationOrder::getReconciliationBatchCode, query.getReconciliationBatchCode());
        if (StringUtils.isNotBlank(query.getReconciliationStatus())) {
            switch (query.getReconciliationStatus()) {
                case "1":
                    wrapper.and(o -> o.isNotNull("receivable_quantity").ne("receivable_quantity", 0));
                    break;
                case "2":
                    wrapper.and(o -> o.isNotNull("after_sale_quantity").ne("after_sale_quantity", 0));
                    break;
                case "3":
                    wrapper.and(o -> o.isNotNull("dispute_quantity").ne("dispute_quantity", 0));
                    break;
                case "4":
                    wrapper.and(o -> o.isNotNull("cancel_quantity").ne("cancel_quantity", 0));
                    wrapper.orderByAsc("audit_status");
                    wrapper.orderByDesc("audit_time");
                    break;
            }
        }
        // 订单确认时间
        if (org.apache.commons.lang3.ObjectUtils.isNotEmpty(query.getOrderConfirmationDateStart()) && org.apache.commons.lang3.ObjectUtils.isNotEmpty(query.getOrderConfirmationDateEnd())) {
            wrapper.lambda().between(SeReconciliationOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart().atStartOfDay().format(dateTimeFormatter), query.getOrderConfirmationDateEnd().atTime(23, 59, 59).format(dateTimeFormatter));
        }
        wrapper.lambda()
                // 供应商名称
                .like(StringUtils.isNotBlank(query.getSupplierName()), SeReconciliationOrder::getSupplierName, query.getSupplierName())
                // 订单编号
                .like(StringUtils.isNotBlank(query.getPurchaseOrderNo()), SeReconciliationOrder::getPurchaseOrderNo, query.getPurchaseOrderNo())
                // 物资编码
                .like(StringUtils.isNotBlank(query.getMaterialCode()), SeReconciliationOrder::getMaterialCode, query.getMaterialCode())
                // 物资描述
                .like(StringUtils.isNotBlank(query.getMaterialDescription()), SeReconciliationOrder::getMaterialDescription, query.getMaterialDescription())
                .in(!CollectionUtils.isEmpty(query.getIds()), SeReconciliationOrder::getId, query.getIds());
        List<SeReconciliationOrder> orders = this.list(wrapper);
        List<ImportDisputedOrderExportVO> vos = new ArrayList<>();
        int count = 1;
        for (SeReconciliationOrder order : orders) {
            ImportDisputedOrderExportVO exportVO = new ImportDisputedOrderExportVO();
            BeanUtil.copyProperties(order, exportVO);
            BigDecimal quantity = ObjectUtils.isNotEmpty(order.getQuantity()) ? order.getQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
            exportVO.setQuantity(quantity.toString());
            BigDecimal disputeQuantity = ObjectUtils.isNotEmpty(order.getDisputeQuantity()) ? order.getDisputeQuantity().setScale(0, RoundingMode.DOWN) : BigDecimal.ZERO;
            exportVO.setDisputeQuantity(disputeQuantity.toString());
            String orderConfirmationDate = ObjectUtils.isNotEmpty(order.getOrderConfirmationDate()) ? order.getOrderConfirmationDate().format(dateTimeFormatter) : "";
            exportVO.setOrderConfirmationDate(orderConfirmationDate);
            exportVO.setRowNumber(count);
            vos.add(exportVO);
            count++;
        }
        return vos;
    }

    @Override
    public DisputedOrderResult importDisputedOrderExport(String reconciliationBatchCode, ExcelImportResult<DisputedOrderImportVO> result) {
        //校验对账批次状态是否为创建完成、已驳回
        SeReconciliationBatch reconciliationBatch = seReconciliationBatchMapper.selectOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, reconciliationBatchCode)
                .last(" limit 1 ")
        );
        if (ObjectUtil.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("当前对账批次或已被删除");
        }
        if (!ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus())) {
            throw new ValidateCodeException("对账批次需要处于创建完成状态");
        }
        //定义导出结果
        DisputedOrderResult disputedOrderResult = new DisputedOrderResult();
        //获得成功数
        List<DisputedOrderImportVO> list = result.getList();
        //创建失败数据集合
        List<DisputedOrderImportVO> failList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(result.getFailList())) {
            //设置失败数据
            failList.addAll(result.getFailList());
        }
        //空excel
        if (CollectionUtils.isEmpty(list) && CollectionUtils.isEmpty(result.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //判断成功数据为空
        if (CollectionUtils.isEmpty(list)) {
            disputedOrderResult.setFailSize(failList.size());
            //设置失败数据
            disputedOrderResult.setErrorList(failList);
            //设置成功条数
            disputedOrderResult.setSuccessSize(0);
            //设置成功数据
            disputedOrderResult.setSuccessList(null);
            //返回
            return disputedOrderResult;
        }
        //开始处理数据
        buildSuccessListByDisputedOrderImport(list);
        //重新整理数据
        List<DisputedOrderImportVO> finalSuccessList = list.stream().filter(l -> CharSequenceUtil.isBlank(l.getErrorMsg())).collect(Collectors.toList());
        List<DisputedOrderImportVO> finalFailList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getErrorMsg())).collect(Collectors.toList());
        finalFailList.addAll(failList);
        finalFailList = finalFailList.stream().sorted(Comparator.comparingInt(DisputedOrderImportVO::getRowNum)).collect(Collectors.toList());
        //设置成功数据
        disputedOrderResult.setSuccessSize(finalSuccessList.size());
        //设置成功数量
        disputedOrderResult.setSuccessList(finalSuccessList);
        //设置失败数据
        disputedOrderResult.setErrorList(finalFailList);
        //设置失败数量
        disputedOrderResult.setFailSize(finalFailList.size());
        return disputedOrderResult;
    }

    @Override
    public List<DisputedOrderImportVO> failExportErrorListByDisputedOrder(FailExportMsgOnDisputedDTO dto) {
        //初始化列表
        List<DisputedOrderImportVO> voList = new ArrayList<>();
        //鉴空
        if (ObjectUtil.isEmpty(dto.getErrorList())) {
            return voList;
        }
        //遍历属性复制
        int num = 1;
        for (DisputedOrderImportVO e : dto.getErrorList()) {
            //初始化导入vo
            DisputedOrderImportVO importVo = new DisputedOrderImportVO();
            //属性复制
            BeanUtil.copyProperties(e, importVo);
            //添加到列表
            importVo.setRowNumber(num);
            voList.add(importVo);
            num++;
        }
        //返回列表
        return voList;
    }

    @Override
    public DisputedOrderSetAuditStatusResult importDisputedOrderExportSetAuditStatus(String reconciliationBatchCode, ExcelImportResult<DisputedOrderImportSetAuditStatusVO> result) {
        //校验对账批次状态是否为创建完成、已驳回
        SeReconciliationBatch reconciliationBatch = seReconciliationBatchMapper.selectOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, reconciliationBatchCode)
                .last(" limit 1 ")
        );
        if (ObjectUtil.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("当前对账批次或已被删除");
        }
        if (!ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus())) {
            throw new ValidateCodeException("对账批次需要处于创建完成状态");
        }
        //定义导出结果
        DisputedOrderSetAuditStatusResult disputedOrderResult = new DisputedOrderSetAuditStatusResult();
        //获得成功数
        List<DisputedOrderImportSetAuditStatusVO> list = result.getList();
        //创建失败数据集合
        List<DisputedOrderImportSetAuditStatusVO> failList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(result.getFailList())) {
            //设置失败数据
            failList.addAll(result.getFailList());
        }
        //空excel
        if (CollectionUtils.isEmpty(list) && CollectionUtils.isEmpty(result.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //判断成功数据为空
        if (CollectionUtils.isEmpty(list)) {
            disputedOrderResult.setFailSize(failList.size());
            //设置失败数据
            disputedOrderResult.setErrorList(failList);
            //设置成功条数
            disputedOrderResult.setSuccessSize(0);
            //设置成功数据
            disputedOrderResult.setSuccessList(null);
            //返回
            return disputedOrderResult;
        }
        //开始处理数据
        buildSuccessListByDisputedOrderSetAuditStatusImport(list);
        //重新整理数据
        List<DisputedOrderImportSetAuditStatusVO> finalSuccessList = list.stream().filter(l -> CharSequenceUtil.isBlank(l.getErrorMsg())).collect(Collectors.toList());
        List<DisputedOrderImportSetAuditStatusVO> finalFailList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getErrorMsg())).collect(Collectors.toList());
        finalFailList.addAll(failList);
        finalFailList = finalFailList.stream().sorted(Comparator.comparingInt(DisputedOrderImportSetAuditStatusVO::getRowNum)).collect(Collectors.toList());
        //设置成功数据
        disputedOrderResult.setSuccessSize(finalSuccessList.size());
        //设置成功数量
        disputedOrderResult.setSuccessList(finalSuccessList);
        //设置失败数据
        disputedOrderResult.setErrorList(finalFailList);
        //设置失败数量
        disputedOrderResult.setFailSize(finalFailList.size());
        return disputedOrderResult;
    }

    @Override
    public DisputedOrderSetAuditStatusResult newImportDisputedOrderExportSetAuditStatus(String reconciliationBatchCode, MultipartFile upload) {
        //校验对账批次状态是否为创建完成、已驳回
        SeReconciliationBatch reconciliationBatch = seReconciliationBatchMapper.selectOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, reconciliationBatchCode)
                .last(" limit 1 ")
        );
        if (ObjectUtil.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("当前对账批次或已被删除");
        }
        if (!ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus())) {
            throw new ValidateCodeException("对账批次需要处于创建完成状态");
        }
        List<DisputedOrderImportSetAuditStatusVO> datas = new ArrayList<>();
        // 读取excel文件数据
        try {
            EasyExcelFactory.read(upload.getInputStream(), DisputedOrderImportSetAuditStatusVO.class, new ExcelBatchReadListener<DisputedOrderImportSetAuditStatusVO>(datas::addAll))
                    .ignoreEmptyRow(true)     // 跳过空行
                    .useScientificFormat(false)// 禁用科学计数法
                    .headRowNumber(2)      // 标题行位置
                    .sheet(0)         // 读取第一个sheet
                    .doRead();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        //定义导出结果
        DisputedOrderSetAuditStatusResult disputedOrderResult = new DisputedOrderSetAuditStatusResult();
        //空excel
        if (CollectionUtils.isEmpty(datas)) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
//        //判断成功数据为空
//        if (CollectionUtils.isEmpty(list)) {
//            disputedOrderResult.setFailSize(failList.size());
//            //设置失败数据
//            disputedOrderResult.setErrorList(failList);
//            //设置成功条数
//            disputedOrderResult.setSuccessSize(0);
//            //设置成功数据
//            disputedOrderResult.setSuccessList(null);
//            //返回
//            return disputedOrderResult;
//        }
        //开始处理数据
        buildSuccessListByDisputedOrderSetAuditStatusImport(datas);
        //重新整理数据
        List<DisputedOrderImportSetAuditStatusVO> finalSuccessList = datas.stream().filter(l -> CharSequenceUtil.isBlank(l.getErrorMsg())).collect(Collectors.toList());
        List<DisputedOrderImportSetAuditStatusVO> finalFailList = datas.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getErrorMsg())).collect(Collectors.toList());
        finalFailList = finalFailList.stream().sorted(Comparator.comparingInt(DisputedOrderImportSetAuditStatusVO::getRowNumber)).collect(Collectors.toList());
        //设置成功数据
        disputedOrderResult.setSuccessSize(finalSuccessList.size());
        //设置成功数量
        disputedOrderResult.setSuccessList(finalSuccessList);
        //设置失败数据
        disputedOrderResult.setErrorList(finalFailList);
        //设置失败数量
        disputedOrderResult.setFailSize(finalFailList.size());
        return disputedOrderResult;
    }

    @Override
    public List<DisputedOrderImportSetAuditStatusVO> failExportErrorListByDisputedOrderSetAuditStatus(FailExportMsgOnDisputedSetAuditStatusDTO dto) {
        //初始化列表
        List<DisputedOrderImportSetAuditStatusVO> voList = new ArrayList<>();
        //鉴空
        if (ObjectUtil.isEmpty(dto.getErrorList())) {
            return voList;
        }
        //遍历属性复制
        int num = 1;
        for (DisputedOrderImportSetAuditStatusVO e : dto.getErrorList()) {
            //初始化导入vo
            DisputedOrderImportSetAuditStatusVO importVo = new DisputedOrderImportSetAuditStatusVO();
            //属性复制
            BeanUtil.copyProperties(e, importVo);
            //添加到列表
            importVo.setRowNumber(num);
            voList.add(importVo);
            num++;
        }
        //返回列表
        return voList;
    }

    @Override
    public ImportOrderStatusNumberVO disputedOrderExportSetAuditStatusNumbers(String reconciliationBatchCode, ExcelImportResult<DisputedOrderImportSetAuditStatusVO> voExcelImportResult) {
        ImportOrderStatusNumberVO result = new ImportOrderStatusNumberVO();
        result.setPendingNumber(0);
        result.setSubmittedNumber(0);
        //校验对账批次状态是否为创建完成、已驳回
        SeReconciliationBatch reconciliationBatch = seReconciliationBatchMapper.selectOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, reconciliationBatchCode)
                .last(" limit 1 ")
        );
        if (ObjectUtil.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("当前对账批次或已被删除");
        }
        if (!ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus())) {
            throw new ValidateCodeException("对账批次需要处于创建完成状态");
        }
        List<DisputedOrderImportSetAuditStatusVO> list = voExcelImportResult.getList();
        //空excel
        if (CollectionUtils.isEmpty(list) && CollectionUtils.isEmpty(voExcelImportResult.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        BigDecimal submittedNumber = new BigDecimal(0);
        BigDecimal pendingQuantity = new BigDecimal(0);
        for (DisputedOrderImportSetAuditStatusVO vo : list) {
            // 待提交数量
            if (CharSequenceUtil.isNotBlank(vo.getSubmittedQuantity()) &&
                    isBigDecimalByParse(vo.getSubmittedQuantity()) &&
                    BigDecimal.ZERO.compareTo(new BigDecimal(vo.getSubmittedQuantity())) < 0) {
                submittedNumber = submittedNumber.add(new BigDecimal(vo.getSubmittedQuantity()));
            }
            // 待处理数量
            if (CharSequenceUtil.isNotBlank(vo.getPendingQuantity()) &&
                    isBigDecimalByParse(vo.getPendingQuantity()) &&
                    BigDecimal.ZERO.compareTo(new BigDecimal(vo.getPendingQuantity())) < 0) {
                pendingQuantity = pendingQuantity.add(new BigDecimal(vo.getPendingQuantity()));
            }
        }
        result.setPendingNumber(pendingQuantity.intValue());
        result.setSubmittedNumber(submittedNumber.intValue());
        return result;
    }

    @Override
    public ImportOrderStatusNumberVO newDisputedOrderExportSetAuditStatusNumbers(String reconciliationBatchCode, MultipartFile upload) {
        ImportOrderStatusNumberVO result = new ImportOrderStatusNumberVO();
        result.setPendingNumber(0);
        result.setSubmittedNumber(0);
        //校验对账批次状态是否为创建完成、已驳回
        SeReconciliationBatch reconciliationBatch = seReconciliationBatchMapper.selectOne(Wrappers.<SeReconciliationBatch>lambdaQuery()
                .eq(SeReconciliationBatch::getReconciliationBatchCode, reconciliationBatchCode)
                .last(" limit 1 ")
        );
        if (ObjectUtil.isEmpty(reconciliationBatch)) {
            throw new ValidateCodeException("当前对账批次或已被删除");
        }
        if (!ReconciliationBatchStatusEnum.PROCESSING.getCode().equals(reconciliationBatch.getReconciliationStatus())) {
            throw new ValidateCodeException("对账批次需要处于创建完成状态");
        }

        List<DisputedOrderImportSetAuditStatusVO> datas = new ArrayList<>();
        // 读取excel文件数据
        try {
            EasyExcelFactory.read(upload.getInputStream(), DisputedOrderImportSetAuditStatusVO.class, new ExcelBatchReadListener<DisputedOrderImportSetAuditStatusVO>(datas::addAll))
                    .ignoreEmptyRow(true)     // 跳过空行
                    .useScientificFormat(false)// 禁用科学计数法
                    .headRowNumber(2)      // 标题行位置
                    .sheet(0)         // 读取第一个sheet
                    .doRead();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        //空excel
        if (CollectionUtils.isEmpty(datas)) {
            throw new ValidateCodeException("导入数据为空!");
        }
        BigDecimal submittedNumber = new BigDecimal(0);
        BigDecimal pendingQuantity = new BigDecimal(0);
        for (DisputedOrderImportSetAuditStatusVO vo : datas) {
            // 待提交数量
            if (CharSequenceUtil.isNotBlank(vo.getSubmittedQuantity()) &&
                    isBigDecimalByParse(vo.getSubmittedQuantity()) &&
                    BigDecimal.ZERO.compareTo(new BigDecimal(vo.getSubmittedQuantity())) < 0) {
                submittedNumber = submittedNumber.add(new BigDecimal(vo.getSubmittedQuantity()));
            }
            // 待处理数量
            if (CharSequenceUtil.isNotBlank(vo.getPendingQuantity()) &&
                    isBigDecimalByParse(vo.getPendingQuantity()) &&
                    BigDecimal.ZERO.compareTo(new BigDecimal(vo.getPendingQuantity())) < 0) {
                pendingQuantity = pendingQuantity.add(new BigDecimal(vo.getPendingQuantity()));
            }
        }
        result.setPendingNumber(pendingQuantity.intValue());
        result.setSubmittedNumber(submittedNumber.intValue());
        return result;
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

    @Override
    public IPage<SeReconciliationOrder> queryOrderPageOnMatchYmzAfter(Page<SeYmzAftermarket> page, String batchCode) {
        IPage<SeReconciliationOrder> orderIPage = baseMapper.queryOrderPageOnYmzAfterMatchQuery(page, batchCode);
        if (!CollectionUtils.isEmpty(orderIPage.getRecords())) {
            Map<String, String> dictMap = getDictSupplierMap(OverdueStatisticConstant.SETTLEMENT_TAX_RATE_DICT);
            int rate = 0;
            if (!dictMap.isEmpty()) {
                for (String key : dictMap.keySet()) {
                    rate = Integer.parseInt(key);
                }
            }
            for (SeReconciliationOrder record : orderIPage.getRecords()) {
                BigDecimal price = ObjectUtils.isNotEmpty(record.getTaxIncludedUnitPrice()) ? record.getTaxIncludedUnitPrice() : BigDecimal.ZERO;
                record.setIncrementalAfterSaleTotalPrice(price.multiply(record.getIncrementalAfterSaleQuantity()).setScale(2, RoundingMode.HALF_UP));
                BigDecimal multiplied = record.getIncrementalAfterSaleTotalPrice().multiply(new BigDecimal(rate));
                BigDecimal amountReceivable = multiplied.divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP);
                record.setIncrementalAfterSaleTransactionFee(amountReceivable);
            }
        }
        return orderIPage;
    }

    @Override
    public void exportAfterSaleOrder(HttpServletRequest req, HttpServletResponse response, ReconciliationOrderQuery query) throws IOException {
        List<AfterSaleOrderExportVO> dataList = new ArrayList<>();
        // 构建数据
        Page<SeReconciliationOrder> orderPage = new Page<>();
        orderPage.setSize(-1);
        orderPage.setCurrent(1);
        IPage<SeReconciliationOrder> orderIPage = this.orderPage(orderPage, query);
        List<SeReconciliationOrder> records = orderIPage.getRecords();
        if (!CollectionUtils.isEmpty(records)) {
            Map<String, List<SeYmzAftermarket>> ymzAftermarketMap = new HashMap<>();
            List<String> keys = records.stream().map(o -> o.getPurchaseOrderNo() + "-" + o.getLineItemNo()).collect(Collectors.toList());
            // 查询子集售后数据
            List<SeYmzAftermarket> ymzAftermarkets = seYmzAftermarketService.queryYmzAfterListOnOrderNoLineNo(keys, null, null);
            if (!CollectionUtils.isEmpty(ymzAftermarkets)) {
                for (SeYmzAftermarket ymzAftermarket : ymzAftermarkets) {
                    if (!"1".equals(ymzAftermarket.getStatus())) {
                        continue;
                    }
                    String key = ymzAftermarket.getOrderNo() + "-" + ymzAftermarket.getLineItemNo();
                    if (ymzAftermarketMap.containsKey(key)) {
                        ymzAftermarketMap.get(key).add(ymzAftermarket);
                    } else {
                        ymzAftermarketMap.put(key, new ArrayList<SeYmzAftermarket>() {{add(ymzAftermarket);}});
                    }
                }
            }
            int num = 1;
            for (SeReconciliationOrder record : records) {
                if (ymzAftermarketMap.containsKey(record.getPurchaseOrderNo() + "-" + record.getLineItemNo())) {
                    List<SeYmzAftermarket> aftermarkets = ymzAftermarketMap.get(record.getPurchaseOrderNo() + "-" + record.getLineItemNo());
                    for (SeYmzAftermarket aftermarket : aftermarkets) {
                        // 存在多行数据
                        // 将 SeReconciliationOrder record 转换成 AfterSaleOrderExportVO data
                        AfterSaleOrderExportVO saleOrderExportVO = new AfterSaleOrderExportVO();
                        // 序号
                        saleOrderExportVO.setNumber(num);
                        BeanUtils.copyProperties(record, saleOrderExportVO, "orderConfirmationDate");
                        if (ObjectUtils.isNotEmpty(record.getOrderConfirmationDate())) {
                            saleOrderExportVO.setOrderConfirmationDate(record.getOrderConfirmationDate().toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        }
                        BeanUtils.copyProperties(aftermarket, saleOrderExportVO, "supplierName", "lineItemNo", "purchaseOrderNo", "materialCode", "lineItemTotalPrice");
                        dataList.add(saleOrderExportVO);
                    }
                } else {
                    // 只有一行主数据
                    // 将 SeReconciliationOrder record 转换成 AfterSaleOrderExportVO data
                    AfterSaleOrderExportVO saleOrderExportVO = new AfterSaleOrderExportVO();
                    // 序号
                    saleOrderExportVO.setNumber(num);
                    BeanUtils.copyProperties(record, saleOrderExportVO, "orderConfirmationDate");
                    if (ObjectUtils.isNotEmpty(record.getOrderConfirmationDate())) {
                        saleOrderExportVO.setOrderConfirmationDate(record.getOrderConfirmationDate().toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                    }
                    dataList.add(saleOrderExportVO);
                }
                // 序号数新增
                num++;
            }
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("售后订单表", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 写入Excel并应用合并策略
        EasyExcel.write(response.getOutputStream(), AfterSaleOrderExportVO.class)
                .sheet("售后订单数据") // 工作表名称
                // 设置表头从第1行（索引1）开始（对应Excel的第2行）
                .relativeHeadRowIndex(1)
                .registerWriteHandler(new OrderAfterSaleTitleRowHandler(Arrays.asList("售后订单","匹配的云梦泽售后数据"))) // 处理标题行
                .registerWriteHandler(new OrderAfterSaleExcelMergeStrategyHandler()) // 注册合并策略
                .doWrite(dataList); // 写入数据
    }


    private void buildSuccessListByDisputedOrderSetAuditStatusImport(List<DisputedOrderImportSetAuditStatusVO> list) {
        //处理成功数据
        //定义接受List
        List<SeReconciliationOrder> updateReconciliationOrders = new ArrayList<>();
        //根据采购商 订单编号 行项目号查询列表
//        List<String> supplierNames = extractSupplierNames(list);
        List<String> purchaseOrderNos = extractPurchaseOrderNosByDisputedOrderSetAuditStatus(list);
        List<String> lineItemNos = extractLineItemNosByDisputedOrderSetAuditStatus(list);
        //根据对应信息查询批次表
        List<SeReconciliationOrder> existSeReconciliationOrders = baseMapper.selectList(Wrappers.<SeReconciliationOrder>lambdaQuery()
//                .in(ObjectUtils.isNotEmpty(supplierNames), SeReconciliationOrder::getSupplierName, supplierNames)
                        .in(ObjectUtils.isNotEmpty(purchaseOrderNos), SeReconciliationOrder::getPurchaseOrderNo, purchaseOrderNos)
                        .in(ObjectUtils.isNotEmpty(lineItemNos), SeReconciliationOrder::getLineItemNo, lineItemNos)
        );
        //根据采购商 订单编号 行项目号 组装 转Map
        Map<String, SeReconciliationOrder> stringSeReconciliationOrderMap;
        if (ObjectUtils.isNotEmpty(existSeReconciliationOrders)) {
            stringSeReconciliationOrderMap = convertToMap(existSeReconciliationOrders);
        } else {
            stringSeReconciliationOrderMap = null;
        }

        //循环处理
        for (DisputedOrderImportSetAuditStatusVO e : list) {
            SeReconciliationOrder seReconciliationOrder = new SeReconciliationOrder();
            //错误信息校验
            StringBuilder sbMsg = new StringBuilder();
            if (null == stringSeReconciliationOrderMap) {
                e.setErrorMsg("上传的不是导出的数据，请先导出再导入！");
                continue;
            }
            SeReconciliationOrder seReconciliationOrderExist = stringSeReconciliationOrderMap.get(e.getPurchaseOrderNo() + "-" + e.getLineItemNo());
            //数值类型
            if (CharSequenceUtil.isNotBlank(e.getPendingQuantity()) && !isBigDecimalByParse(e.getPendingQuantity())) {
                sbMsg.append("待处理数量不是数值类型格式；\n");
            }
            if (CharSequenceUtil.isNotBlank(e.getFirstRejectQuantity()) && !isBigDecimalByParse(e.getFirstRejectQuantity())) {
                sbMsg.append("初审驳回数量不是数值类型格式；\n");
            }
            if (CharSequenceUtil.isNotBlank(e.getSecondRejectQuantity()) && !isBigDecimalByParse(e.getSecondRejectQuantity())) {
                sbMsg.append("复审驳回数量不是数值类型格式；\n");
            }
            if (CharSequenceUtil.isNotBlank(e.getSubmittedQuantity()) && !isBigDecimalByParse(e.getSubmittedQuantity())) {
                sbMsg.append("待提交数量不是数值类型格式；\n");
            }
            if (CharSequenceUtil.isNotBlank(sbMsg.toString())) {
                e.setErrorMsg(sbMsg.toString());
                continue;
            }
            //设置对应值，判断是否存在
            if (ObjectUtils.isNotEmpty(stringSeReconciliationOrderMap) && ObjectUtils.isNotEmpty(stringSeReconciliationOrderMap.get(e.getPurchaseOrderNo() + "-" + e.getLineItemNo()))) {
                //处理在这里写
                //设置ID 用来更新
                seReconciliationOrder.setId(seReconciliationOrderExist.getId());
                // 校验状态是待处理、待提交、初审驳回、复审驳回才能修改
                if (!(OrderAuditStateEnum.PENDING.getCode().equals(seReconciliationOrderExist.getAuditStatus()) ||
                        OrderAuditStateEnum.UNSUBMITTED.getCode().equals(seReconciliationOrderExist.getAuditStatus()) ||
                        OrderAuditStateEnum.ONE_LEADER_AUDIT_REJECT.getCode().equals(seReconciliationOrderExist.getAuditStatus()) ||
                        OrderAuditStateEnum.TWO_LEADER_AUDIT_REJECT.getCode().equals(seReconciliationOrderExist.getAuditStatus()))
                ) {
                    sbMsg.append("当前订单处理状态不是待处理、初审驳回、复审驳回，不能修改；\n");
                }
                // 待处理数量与待提交数量不能同时存在
                if (CharSequenceUtil.isNotBlank(e.getSubmittedQuantity()) && isBigDecimalByParse(e.getSubmittedQuantity())
                        && BigDecimal.ZERO.compareTo(new BigDecimal(e.getSubmittedQuantity())) < 0 &&
                        CharSequenceUtil.isNotBlank(e.getPendingQuantity()) && isBigDecimalByParse(e.getPendingQuantity())
                        && BigDecimal.ZERO.compareTo(new BigDecimal(e.getPendingQuantity())) < 0
                ) {
                    sbMsg.append("待处理数量与待提交数量不能同时存在；\n");
                }
                // 如果待提交数量存在，则必须与数据库中的争议数量一致
                if (CharSequenceUtil.isNotBlank(e.getSubmittedQuantity()) && isBigDecimalByParse(e.getSubmittedQuantity()) && BigDecimal.ZERO.compareTo(new BigDecimal(e.getSubmittedQuantity())) < 0
                        && new BigDecimal(e.getSubmittedQuantity()).compareTo(seReconciliationOrderExist.getDisputeQuantity()) != 0) {
                    sbMsg.append("待提交数量必须等于争议数量；\n");
                }
                // 如果待处理数量存在，则必须与数据库中的争议数量一致
                if (CharSequenceUtil.isNotBlank(e.getPendingQuantity()) && isBigDecimalByParse(e.getPendingQuantity()) && BigDecimal.ZERO.compareTo(new BigDecimal(e.getPendingQuantity())) < 0
                        && new BigDecimal(e.getPendingQuantity()).compareTo(seReconciliationOrderExist.getDisputeQuantity()) != 0) {
                    sbMsg.append("待处理数量必须等于争议数量；\n");
                }
            } else {
                //采购商、订单编号、行项目号 必须能匹配上tb_se_reconciliation_order表数据
                sbMsg.append("依据采购商、订单编号、行项目号检索没有匹配的订单；\n");
            }
            e.setErrorMsg(sbMsg.toString());
            if (StringUtils.isNotBlank(e.getErrorMsg())) {
                continue;
            }
            if (CharSequenceUtil.isNotBlank(e.getSubmittedQuantity()) &&
                    isBigDecimalByParse(e.getSubmittedQuantity()) &&
                    BigDecimal.ZERO.compareTo(new BigDecimal(e.getSubmittedQuantity())) < 0
            ) {
                seReconciliationOrder.setAuditStatus(OrderAuditStateEnum.UNSUBMITTED.getCode());
                seReconciliationOrder.setReconciliationFilePath("");
                seReconciliationOrder.setReconciliationFilePathName("");
                updateReconciliationOrders.add(seReconciliationOrder);
            } else if (CharSequenceUtil.isNotBlank(e.getPendingQuantity()) &&
                    isBigDecimalByParse(e.getPendingQuantity()) &&
                    BigDecimal.ZERO.compareTo(new BigDecimal(e.getPendingQuantity())) < 0
            ) {
                seReconciliationOrder.setAuditStatus(OrderAuditStateEnum.PENDING.getCode());
                seReconciliationOrder.setReconciliationFilePath("");
                seReconciliationOrder.setReconciliationFilePathName("");
                updateReconciliationOrders.add(seReconciliationOrder);
            }
        }
        //更新操作
        if (!CollectionUtils.isEmpty(updateReconciliationOrders)) {
            //批量更新审核状态
            this.updateBatchById(updateReconciliationOrders);
        }
    }

    private List<String> extractLineItemNosByDisputedOrderSetAuditStatus(List<DisputedOrderImportSetAuditStatusVO> list) {
        if (list == null) {
            return new ArrayList<>();
        }
        return list.stream()
                .map(DisputedOrderImportSetAuditStatusVO::getLineItemNo)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private void buildSuccessListByDisputedOrderImport(List<DisputedOrderImportVO> list) {
        //处理成功数据
        //定义接受List
        List<SeReconciliationOrder> updateReconciliationOrders = new ArrayList<>();
        List<SeCommunicationEditLog> insertCommunicationEditLogs = new ArrayList<>();
        //根据采购商 订单编号 行项目号查询列表
//        List<String> supplierNames = extractSupplierNames(list);
        List<String> purchaseOrderNos = extractPurchaseOrderNosByDisputedOrder(list);
        List<String> lineItemNos = extractLineItemNosByDisputedOrder(list);
        //根据对应信息查询批次表
        List<SeReconciliationOrder> existSeReconciliationOrders = baseMapper.selectList(Wrappers.<SeReconciliationOrder>lambdaQuery()
//                .in(ObjectUtils.isNotEmpty(supplierNames), SeReconciliationOrder::getSupplierName, supplierNames)
                        .in(ObjectUtils.isNotEmpty(purchaseOrderNos), SeReconciliationOrder::getPurchaseOrderNo, purchaseOrderNos)
                        .in(ObjectUtils.isNotEmpty(lineItemNos), SeReconciliationOrder::getLineItemNo, lineItemNos)
        );
        //根据采购商 订单编号 行项目号 组装 转Map
        Map<String, SeReconciliationOrder> stringSeReconciliationOrderMap;
        if (ObjectUtils.isNotEmpty(existSeReconciliationOrders)) {
            stringSeReconciliationOrderMap = convertToMap(existSeReconciliationOrders);
        } else {
            stringSeReconciliationOrderMap = null;
        }

        //循环处理
        for (DisputedOrderImportVO e : list) {
            if (ObjectUtils.isEmpty(e.getDisputeQuantity())) {
                e.setDisputeQuantity("0");
            }
            if (ObjectUtils.isEmpty(e.getTransferredReceivableQuantity())) {
                e.setTransferredReceivableQuantity("0");
            }
            if (ObjectUtils.isEmpty(e.getRemainingDisputeQuantity())) {
                e.setRemainingDisputeQuantity("0");
            }
            SeReconciliationOrder seReconciliationOrder = new SeReconciliationOrder();
            List<SeCommunicationEditLog> editLogs = new ArrayList<>();
            //错误信息校验
            StringBuilder sbMsg = new StringBuilder();
            if (null == stringSeReconciliationOrderMap) {
                e.setErrorMsg("上传的不是导出的数据，请先导出再导入！");
                continue;
            }
            SeReconciliationOrder seReconciliationOrderExist = stringSeReconciliationOrderMap.get(e.getPurchaseOrderNo() + "-" + e.getLineItemNo());
            //数值类型
            if (CharSequenceUtil.isNotBlank(e.getDisputeQuantity()) && !isBigDecimalByParse(e.getDisputeQuantity())) {
                sbMsg.append("争议数量不是数值类型格式；\n");
            }
            if (CharSequenceUtil.isNotBlank(e.getTransferredReceivableQuantity()) && !isBigDecimalByParse(e.getTransferredReceivableQuantity())) {
                sbMsg.append("转入应收数量不是数值类型格式；\n");
            }
            if (CharSequenceUtil.isNotBlank(e.getRemainingDisputeQuantity()) && !isBigDecimalByParse(e.getRemainingDisputeQuantity())) {
                sbMsg.append("剩余争议数量不是数值类型格式；\n");
            }
            // 转入应收数量 + 剩余争议数量 = 争议数量
            if (new BigDecimal(e.getTransferredReceivableQuantity()).add(new BigDecimal(e.getRemainingDisputeQuantity())).compareTo(new BigDecimal(e.getDisputeQuantity())) != 0) {
                sbMsg.append("转入应收数量加剩余争议数量不等于争议数量；\n");
            }
            if (CharSequenceUtil.isNotBlank(sbMsg.toString())) {
                e.setErrorMsg(sbMsg.toString());
                continue;
            }
            //设置对应值，判断是否存在
            if (ObjectUtils.isNotEmpty(stringSeReconciliationOrderMap) && ObjectUtils.isNotEmpty(stringSeReconciliationOrderMap.get(e.getPurchaseOrderNo() + "-" + e.getLineItemNo()))) {
                //处理在这里写
                //设置ID 用来更新
                seReconciliationOrder.setId(seReconciliationOrderExist.getId());
//                // 校验状态是待处理、待提交、初审驳回、复审驳回才能修改
//                if (!(OrderAuditStateEnum.PENDING.getCode().equals(seReconciliationOrderExist.getAuditStatus()) ||
//                        OrderAuditStateEnum.UNSUBMITTED.getCode().equals(seReconciliationOrderExist.getAuditStatus()) ||
//                        OrderAuditStateEnum.ONE_LEADER_AUDIT_REJECT.getCode().equals(seReconciliationOrderExist.getAuditStatus()) ||
//                        OrderAuditStateEnum.TWO_LEADER_AUDIT_REJECT.getCode().equals(seReconciliationOrderExist.getAuditStatus()))
//                ) {
//                    sbMsg.append("当前订单处理状态不是待处理、待提交、初审驳回、复审驳回，不能修改；\n");
//                }
                // 争议数量必须与数据库中的数量一致
                if (CharSequenceUtil.isNotBlank(e.getDisputeQuantity()) && isBigDecimalByParse(e.getDisputeQuantity())
                        && new BigDecimal(e.getDisputeQuantity()).compareTo(seReconciliationOrderExist.getDisputeQuantity()) == 0) {
                    // 校验 剩余争议数量 + 转入应收数量 = 争议数量
                    BigDecimal add = new BigDecimal(e.getTransferredReceivableQuantity()).add(new BigDecimal(e.getRemainingDisputeQuantity()));
                    if (new BigDecimal(e.getDisputeQuantity()).compareTo(add) != 0) {
                        sbMsg.append("争议数量必须等于转入应收数量加剩余争议数量；\n");
                    }
                } else {
                    sbMsg.append("导入的争议数量与当前订单实际数量不一致；\n");
                }
            } else {
                //采购商、订单编号、行项目号 必须能匹配上tb_se_reconciliation_order表数据
                sbMsg.append("依据采购商、订单编号、行项目号检索没有匹配的订单；\n");
            }
            e.setErrorMsg(sbMsg.toString());
            if (StringUtils.isNotBlank(e.getErrorMsg())) {
                continue;
            }
            handlerDataOnDisputedOrder(e, seReconciliationOrderExist, seReconciliationOrder, editLogs);
            updateReconciliationOrders.add(seReconciliationOrder);
            insertCommunicationEditLogs.addAll(editLogs);
        }
        //更新操作
        if (!CollectionUtils.isEmpty(updateReconciliationOrders)) {
            //批量更新对应反馈结果，以及对应数量
            this.updateBatchById(updateReconciliationOrders);
        }
        // 更新操作记录
        if (!CollectionUtils.isEmpty(insertCommunicationEditLogs)) {
            seCommunicationEditLogService.saveBatch(insertCommunicationEditLogs);
        }
    }

    /**
     * 处理用户导入的数据
     *
     * @param importDate          导入的数据
     * @param databaseData        数据库中的数据
     * @param updateData          待更新的数据
     * @param insertEditLogs      待插入的操作记录表
     */
    private void handlerDataOnDisputedOrder(DisputedOrderImportVO importDate, SeReconciliationOrder databaseData, SeReconciliationOrder updateData, List<SeCommunicationEditLog> insertEditLogs) {
        // 转入应收数量
        BigDecimal transferredReceivableQuantity = StringUtils.isBlank(importDate.getTransferredReceivableQuantity()) ? BigDecimal.ZERO : new BigDecimal(importDate.getTransferredReceivableQuantity());
        // 剩余争议数量
        BigDecimal remainingDisputeQuantity = StringUtils.isBlank(importDate.getRemainingDisputeQuantity()) ? BigDecimal.ZERO : new BigDecimal(importDate.getRemainingDisputeQuantity());

        updateData.setDisputeQuantity(remainingDisputeQuantity);
        BigDecimal receivableQuantity = ObjectUtils.isNotEmpty(databaseData.getReceivableQuantity()) ? databaseData.getReceivableQuantity() : BigDecimal.ZERO;
        updateData.setReceivableQuantity(receivableQuantity.add(transferredReceivableQuantity));

        // 设置反馈结果和备注
        updateData.setRemark(importDate.getRemark());

        // 设置状态，如果剩余争议订单数为0，则修改成无需审核
        if (BigDecimal.ZERO.compareTo(remainingDisputeQuantity) == 0) {
            updateData.setAuditStatus(OrderAuditStateEnum.NO_NEED_AUDIT.getCode());
        }
        // 存储操作记录表
        // databaseData 原库中的数据
        // updateData 待更新的数据
        setEditLogsDateOnDisputedAndReceivable(databaseData, updateData, insertEditLogs);
    }

    /**
     * 插入修改操作记录
     *
     * @param databaseData   原数据库中的数据
     * @param updateData     待更新的数据
     * @param insertEditLogs 插入的操作记录
     */
    private void setEditLogsDateOnDisputedAndReceivable(SeReconciliationOrder databaseData, SeReconciliationOrder updateData, List<SeCommunicationEditLog> insertEditLogs) {
        ShopUser user = SecurityUtils.getUser();
        // 原应收数量
        BigDecimal orgReceivableQuantity = ObjectUtils.isEmpty(databaseData.getReceivableQuantity()) ? BigDecimal.ZERO : databaseData.getReceivableQuantity();
        // 原争议数量
        BigDecimal orgDisputeQuantity = ObjectUtils.isEmpty(databaseData.getDisputeQuantity()) ? BigDecimal.ZERO : databaseData.getDisputeQuantity();
        // 修改后应收数量
        BigDecimal newReceivableQuantity = ObjectUtils.isEmpty(updateData.getReceivableQuantity()) ? BigDecimal.ZERO : updateData.getReceivableQuantity();
        // 修改后争议数量
        BigDecimal newDisputeQuantity = ObjectUtils.isEmpty(updateData.getDisputeQuantity()) ? BigDecimal.ZERO : updateData.getDisputeQuantity();
        // 处理应收数量
        if (orgReceivableQuantity.compareTo(newReceivableQuantity) != 0) {
            SeCommunicationEditLog editLog = new SeCommunicationEditLog();
            editLog.setReconciliationStatus(OrderReconciliationStatusEnum.RECEIVABLE.getCode());
            editLog.setReconciliationUserName(user.getUsername());
            editLog.setReconciliationFullName(user.getFullname());
            editLog.setReconciliationTime(LocalDateTime.now());
            // 设置为供应商沟通
            editLog.setReconciliationCommunicationType("1");
            editLog.setReconciliationOrderId(databaseData.getId());
            editLog.setReconciliationBatchCode(databaseData.getReconciliationBatchCode());
            editLog.setPurchaseOrderNo(databaseData.getPurchaseOrderNo());
            editLog.setLineItemNo(databaseData.getLineItemNo());
            editLog.setReconciliationRemark(updateData.getRemark());
            // 初始数量
            editLog.setInitialQuantity(orgReceivableQuantity);
            // 变化数量 = 变更后数量 - 初始数量
            editLog.setChangeQuantity(newReceivableQuantity.subtract(orgReceivableQuantity));
            // 变更后数量
            editLog.setAfterChangeQuantity(newReceivableQuantity);
            editLog.setOperationType(EditLogOperationTypeEnum.IMPORT.getCode());
            insertEditLogs.add(editLog);
        }
        // 处理争议数量
        if (orgDisputeQuantity.compareTo(newDisputeQuantity) != 0) {
            SeCommunicationEditLog editLog = new SeCommunicationEditLog();
            editLog.setReconciliationStatus(OrderReconciliationStatusEnum.CONTROVERSY.getCode());
            editLog.setReconciliationUserName(user.getUsername());
            editLog.setReconciliationFullName(user.getFullname());
            editLog.setReconciliationTime(LocalDateTime.now());
            // 设置为供应商沟通
            editLog.setReconciliationCommunicationType("1");
            editLog.setReconciliationOrderId(databaseData.getId());
            editLog.setReconciliationBatchCode(databaseData.getReconciliationBatchCode());
            editLog.setPurchaseOrderNo(databaseData.getPurchaseOrderNo());
            editLog.setLineItemNo(databaseData.getLineItemNo());
            editLog.setReconciliationRemark(updateData.getRemark());
            // 初始数量
            editLog.setInitialQuantity(orgDisputeQuantity);
            // 变化数量 = 变更后数量 - 初始数量
            editLog.setChangeQuantity(newDisputeQuantity.subtract(orgDisputeQuantity));
            // 变更后数量
            editLog.setAfterChangeQuantity(newDisputeQuantity);
            editLog.setOperationType(EditLogOperationTypeEnum.IMPORT.getCode());
            insertEditLogs.add(editLog);
        }
    }

    private Map<String, Integer> buildSuccessList(List<SeReconciliationOrderImportVO> list) {
        Map<String, Integer> resultMap = new HashMap<String, Integer>(3){{
            // 应收条数
            put("receivableSize", 0);
            // 争议条数
            put("disputedSize", 0);
            // 售后条数
            put("afterSaleSize", 0);
        }};
        //处理成功数据
        //定义接受List
        List<SeReconciliationOrder> updateReconciliationOrders = new ArrayList<>();
        List<SeCommunicationEditLog> insertCommunicationEditLogs = new ArrayList<>();
        //根据采购商 订单编号 行项目号查询列表
//        List<String> supplierNames = extractSupplierNames(list);
        List<String> purchaseOrderNos = extractPurchaseOrderNos(list);
        List<String> lineItemNos = extractLineItemNos(list);
        //根据对应信息查询批次表
        List<SeReconciliationOrder> existSeReconciliationOrders = baseMapper.selectList(Wrappers.<SeReconciliationOrder>lambdaQuery()
//                .in(ObjectUtils.isNotEmpty(supplierNames), SeReconciliationOrder::getSupplierName, supplierNames)
                        .in(ObjectUtils.isNotEmpty(purchaseOrderNos), SeReconciliationOrder::getPurchaseOrderNo, purchaseOrderNos)
                        .in(ObjectUtils.isNotEmpty(lineItemNos), SeReconciliationOrder::getLineItemNo, lineItemNos)
        );
        //根据采购商 订单编号 行项目号 组装 转Map
        Map<String, SeReconciliationOrder> stringSeReconciliationOrderMap = null;
        if (ObjectUtils.isNotEmpty(existSeReconciliationOrders)) {
            stringSeReconciliationOrderMap = convertToMap(existSeReconciliationOrders);
        }
        // 获取导入的ymz售后数量
//        List<SeYmzAftermarketQuantityDTO> ymzAftermarketQuantityDTOS = seYmzAftermarketService.getSaleQuantityOnSupplierCode(existSeReconciliationOrders.get(0).getSupplierCode());
//        List<SeYmzAftermarketQuantityDTO> ymzAftermarketQuantityDTOS = seYmzAftermarketService.getSaleQuantityOnPurchaseOrderNos(purchaseOrderNos);
        // 获取包含订单号的售后数据 (2025/09/23调整：只取状态是未匹配的售后数据进行计算，已售后的数据不参与计算)
        List<SeYmzAftermarket> ymzAftermarkets = seYmzAftermarketService.list(Wrappers.<SeYmzAftermarket>lambdaQuery()
                .in(SeYmzAftermarket::getOrderNo, purchaseOrderNos)
                .eq(SeYmzAftermarket::getStatus, "0")
                .isNotNull(SeYmzAftermarket::getLineItemNo)
        );
        // key: 订单号-行项目号 value： 售后数量
        Map<String, BigDecimal> aftermarketQuantityMap = new HashMap<>();
        // key: 订单号-行项目号 value： 售后数据idList
        Map<String, List<Long>> aftermarketKeyIdMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(ymzAftermarkets)) {
            for (SeYmzAftermarket ymzAftermarket : ymzAftermarkets) {
                if (StringUtils.isNotBlank(ymzAftermarket.getLineItemNo())) {
                    String key = ymzAftermarket.getOrderNo() + "-" + ymzAftermarket.getLineItemNo();
                    BigDecimal returnQuantity = ObjectUtils.isNotEmpty(ymzAftermarket.getReturnQuantity()) ? ymzAftermarket.getReturnQuantity() : BigDecimal.ZERO;
                    if (aftermarketQuantityMap.containsKey(key)) {
                        aftermarketQuantityMap.put(key, aftermarketQuantityMap.get(key).add(returnQuantity));
                    } else {
                        aftermarketQuantityMap.put(key, returnQuantity);
                    }
                    if (aftermarketKeyIdMap.containsKey(key)) {
                        aftermarketKeyIdMap.get(key).add(ymzAftermarket.getId());
                    } else {
                        aftermarketKeyIdMap.put(key, new ArrayList<Long>(){{add(ymzAftermarket.getId());}});
                    }
                }
            }
        }
        List<String> updateAftermarketKeys = new ArrayList<>();
        //循环处理
        for (SeReconciliationOrderImportVO e : list) {
            SeReconciliationOrder seReconciliationOrder = new SeReconciliationOrder();
            List<SeCommunicationEditLog> editLogs = new ArrayList<>();
//            SeReconciliationOrder seReconciliationOrderExist = stringSeReconciliationOrderMap.get(e.getSupplierName() + "-" + e.getPurchaseOrderNo() + "-" + e.getLineItemNo());
            //错误信息校验
            StringBuilder sbMsg = new StringBuilder();
            if (null == stringSeReconciliationOrderMap) {
                e.setErrorMsg("上传的不是导出的数据，请先导出再导入！");
                continue;
            }
            SeReconciliationOrder seReconciliationOrderExist = stringSeReconciliationOrderMap.get(e.getPurchaseOrderNo() + "-" + e.getLineItemNo());
            //数值类型
            if (CharSequenceUtil.isNotBlank(e.getConfirmedQuantity()) && !isBigDecimalByParse(e.getConfirmedQuantity())) {
                sbMsg.append("已确认数量不是数值类型格式；\n");
            }
            if (CharSequenceUtil.isNotBlank(e.getCancelledQuantity()) && !isBigDecimalByParse(e.getCancelledQuantity())) {
                sbMsg.append("取消数量不是数值类型格式；\n");
            }
            // 校验反馈结果
            if (!("全部确认".equals(e.getFeedbackResult()) || "全部取消".equals(e.getFeedbackResult()) || "部分取消".equals(e.getFeedbackResult()))) {
                sbMsg.append("反馈结果的值必须是：【全部确认】或【全部取消】或【部分取消】；\n");
            }
            if ("全部确认".equals(e.getFeedbackResult()) &&
                    (ObjectUtils.isNotEmpty(e.getCancelledQuantity()) && new BigDecimal(e.getCancelledQuantity()).compareTo(BigDecimal.ZERO) != 0)
            ) {
                sbMsg.append("反馈结果是【全部确认】则取消数量必须为空或等于0；\n");
            }
            if ("全部取消".equals(e.getFeedbackResult()) &&
                    (ObjectUtils.isNotEmpty(e.getConfirmedQuantity()) && new BigDecimal(e.getConfirmedQuantity()).compareTo(BigDecimal.ZERO) != 0)
            ) {
                sbMsg.append("反馈结果是【全部取消】则已确认数量必须为空或等于0；\n");
            }
            if ("部分取消".equals(e.getFeedbackResult()) &&
                    (ObjectUtils.isEmpty(e.getCancelledQuantity()) || new BigDecimal(e.getCancelledQuantity()).compareTo(BigDecimal.ZERO) == 0) &&
                    (ObjectUtils.isEmpty(e.getConfirmedQuantity()) || new BigDecimal(e.getConfirmedQuantity()).compareTo(BigDecimal.ZERO) == 0)
            ) {
                sbMsg.append("反馈结果是【部分取消】则已确认数量和取消数量都不能为空或等于0；\n");
            }
            if (CharSequenceUtil.isNotBlank(sbMsg.toString())) {
                e.setErrorMsg(sbMsg.toString());
                continue;
            }
            //设置对应值，判断是否存在
            if (ObjectUtils.isNotEmpty(stringSeReconciliationOrderMap) && ObjectUtils.isNotEmpty(stringSeReconciliationOrderMap.get(e.getPurchaseOrderNo() + "-" + e.getLineItemNo()))) {
                //处理在这里写
                //设置ID 用来更新
                seReconciliationOrder.setId(seReconciliationOrderExist.getId());
                // 校验是否曾经导入过
                if ("1".equals(seReconciliationOrderExist.getUploadFlag())) {
                    sbMsg.append("已经导入设置过，不能再次导入设置；\n");
                }
                //导入的数量必须与数据库中的数量一致
                if (CharSequenceUtil.isNotBlank(e.getQuantity()) && isBigDecimalByParse(e.getQuantity())
                        && new BigDecimal(e.getQuantity()).compareTo(seReconciliationOrderExist.getQuantity()) == 0) {
                    BigDecimal quantitySum = BigDecimal.ZERO;
                    if (CharSequenceUtil.isNotBlank(e.getConfirmedQuantity())) {
                        quantitySum = new BigDecimal(e.getConfirmedQuantity());
                    }
                    if (CharSequenceUtil.isNotBlank(e.getCancelledQuantity())) {
                        quantitySum = quantitySum.add(new BigDecimal(e.getCancelledQuantity()));
                    }
                    if (quantitySum.compareTo(seReconciliationOrderExist.getQuantity()) != 0) {
                        sbMsg.append("已确认、取消数量之和要等于数量；\n");
                    }
                } else {
                    sbMsg.append("导入的数量与当前订单记录不一致；\n");
                }
            } else {
                //采购商、订单编号、行项目号 必须能匹配上tb_se_reconciliation_order表数据
                sbMsg.append("依据采购商、订单编号、行项目号检索没有匹配的订单；\n");
            }
            e.setErrorMsg(sbMsg.toString());
            if (StringUtils.isNotBlank(e.getErrorMsg())) {
                continue;
            }
            handlerData(e, seReconciliationOrderExist, seReconciliationOrder, editLogs, aftermarketQuantityMap, aftermarketKeyIdMap);
            String key = seReconciliationOrderExist.getPurchaseOrderNo() + "-" + seReconciliationOrderExist.getLineItemNo();
            if (aftermarketQuantityMap.containsKey(key)) {
                updateAftermarketKeys.add(key);
            }
            // 记录数量
            BigDecimal receivableQuantity = ObjectUtils.isNotEmpty(seReconciliationOrder.getReceivableQuantity()) ? seReconciliationOrder.getReceivableQuantity() : BigDecimal.ZERO;
            if (BigDecimal.ZERO.compareTo(receivableQuantity) < 0) {
                // 应收+1
                resultMap.put("receivableSize", resultMap.get("receivableSize") + 1);
            }
            BigDecimal afterSaleQuantity = ObjectUtils.isNotEmpty(seReconciliationOrder.getAfterSaleQuantity()) ? seReconciliationOrder.getAfterSaleQuantity() : BigDecimal.ZERO;
            if (BigDecimal.ZERO.compareTo(afterSaleQuantity) < 0) {
                // 售后+1
                resultMap.put("afterSaleSize", resultMap.get("afterSaleSize") + 1);
            }
            BigDecimal disputeQuantity = ObjectUtils.isNotEmpty(seReconciliationOrder.getDisputeQuantity()) ? seReconciliationOrder.getDisputeQuantity() : BigDecimal.ZERO;
            if (BigDecimal.ZERO.compareTo(disputeQuantity) < 0) {
                // 争议+1
                resultMap.put("disputedSize", resultMap.get("disputedSize") + 1);
            }
            updateReconciliationOrders.add(seReconciliationOrder);
            insertCommunicationEditLogs.addAll(editLogs);
        }
        //更新操作
        if (!CollectionUtils.isEmpty(updateReconciliationOrders)) {
            //批量更新对应反馈结果，以及对应数量
            this.updateBatchById(updateReconciliationOrders);
        }
        // 更新操作记录
        if (!CollectionUtils.isEmpty(insertCommunicationEditLogs)) {
            seCommunicationEditLogService.saveBatch(insertCommunicationEditLogs);
        }
        // 更新售后订单状态
        if (!CollectionUtils.isEmpty(updateAftermarketKeys)) {
            List<SeYmzAftermarket> aftermarkets = seYmzAftermarketService.queryYmzAfterListOnOrderNoLineNo(updateAftermarketKeys, null, null);
            if (!CollectionUtils.isEmpty(aftermarkets)) {
                List<Long> ids = aftermarkets.stream().filter(o->"0".equals(o.getStatus())).map(SeYmzAftermarket::getId).collect(Collectors.toList());
                seYmzAftermarketService.update(Wrappers.<SeYmzAftermarket>lambdaUpdate()
                        .in(SeYmzAftermarket::getId, ids)
                        .set(SeYmzAftermarket::getStatus, "1")
                );
            }
        }
        return resultMap;
    }

    private Map<String, Integer> buildSuccessListPrompt(List<SeReconciliationOrderImportVO> list, SereconciliationOrderResult sereconciliationOrderResult) {
        //初始化
        sereconciliationOrderResult.setReceivableAmount(BigDecimal.ZERO);
        sereconciliationOrderResult.setDisputedAmount(BigDecimal.ZERO);
        Map<String, Integer> resultMap = new HashMap<String, Integer>(5){{
            // 应收条数 (2025/09/23 修改成应收数量)
            put("receivableSize", 0);
            //应收金额
//            put("receivableAmount", 0);
            // 争议条数 (2025/09/23 修改成争议数量)
            put("disputedSize", 0);
            //争议金额
//            put("disputedAmount", 0);
            // 售后条数 (2025/09/23 修改成售后数量)
            put("afterSaleSize", 0);
        }};
        //处理成功数据
        //根据采购商 订单编号 行项目号查询列表
        List<String> purchaseOrderNos = extractPurchaseOrderNos(list);
        List<String> lineItemNos = extractLineItemNos(list);
        //根据对应信息查询批次表
        List<SeReconciliationOrder> existSeReconciliationOrders = baseMapper.selectList(Wrappers.<SeReconciliationOrder>lambdaQuery()
                        .in(ObjectUtils.isNotEmpty(purchaseOrderNos), SeReconciliationOrder::getPurchaseOrderNo, purchaseOrderNos)
                        .in(ObjectUtils.isNotEmpty(lineItemNos), SeReconciliationOrder::getLineItemNo, lineItemNos)
        );
        //根据采购商 订单编号 行项目号 组装 转Map
        Map<String, SeReconciliationOrder> stringSeReconciliationOrderMap = null;
        if (ObjectUtils.isNotEmpty(existSeReconciliationOrders)) {
            stringSeReconciliationOrderMap = convertToMap(existSeReconciliationOrders);
        }
//        // 获取导入的ymz售后数量
//        List<SeYmzAftermarketQuantityDTO> ymzAftermarketQuantityDTOS = seYmzAftermarketService.getSaleQuantityOnPurchaseOrderNos(purchaseOrderNos);
//        Map<String, BigDecimal> aftermarketQuantityMap = new HashMap<>();
//        if (!CollectionUtils.isEmpty(ymzAftermarketQuantityDTOS)) {
//            aftermarketQuantityMap = ymzAftermarketQuantityDTOS.stream().collect(Collectors.toMap(SeYmzAftermarketQuantityDTO::getOrderEsId, SeYmzAftermarketQuantityDTO::getReturnQuantity));
//        }
        // 获取包含订单号的售后数据 (2025/09/23调整：只取状态是未匹配的售后数据进行计算，已售后的数据不参与计算)
        List<SeYmzAftermarket> ymzAftermarkets = seYmzAftermarketService.list(Wrappers.<SeYmzAftermarket>lambdaQuery()
                .in(SeYmzAftermarket::getOrderNo, purchaseOrderNos)
                .eq(SeYmzAftermarket::getStatus, "0")
                .isNotNull(SeYmzAftermarket::getLineItemNo)
        );
        // key: 订单号-行项目号 value： 售后数量
        Map<String, BigDecimal> aftermarketQuantityMap = new HashMap<>();
        // key: 订单号-行项目号 value： 售后数据idList
        Map<String, List<Long>> aftermarketKeyIdMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(ymzAftermarkets)) {
            for (SeYmzAftermarket ymzAftermarket : ymzAftermarkets) {
                if (StringUtils.isNotBlank(ymzAftermarket.getLineItemNo())) {
                    String key = ymzAftermarket.getOrderNo() + "-" + ymzAftermarket.getLineItemNo();
                    BigDecimal returnQuantity = ObjectUtils.isNotEmpty(ymzAftermarket.getReturnQuantity()) ? ymzAftermarket.getReturnQuantity() : BigDecimal.ZERO;
                    if (aftermarketQuantityMap.containsKey(key)) {
                        aftermarketQuantityMap.put(key, aftermarketQuantityMap.get(key).add(returnQuantity));
                    } else {
                        aftermarketQuantityMap.put(key, returnQuantity);
                    }
                    if (aftermarketKeyIdMap.containsKey(key)) {
                        aftermarketKeyIdMap.get(key).add(ymzAftermarket.getId());
                    } else {
                        aftermarketKeyIdMap.put(key, new ArrayList<Long>(){{add(ymzAftermarket.getId());}});
                    }
                }
            }
        }

        //循环处理
        BigDecimal receivableAmount = BigDecimal.ZERO;
        BigDecimal receivableQuantitySum = BigDecimal.ZERO;
        BigDecimal disputedAmount = BigDecimal.ZERO;
        BigDecimal disputedQuantitySum = BigDecimal.ZERO;
        BigDecimal afterSaleAmount = BigDecimal.ZERO;
        BigDecimal afterSaleQuantitySum = BigDecimal.ZERO;
        BigDecimal importFailedAmount = BigDecimal.ZERO;
        BigDecimal importFailedQuantitySum = BigDecimal.ZERO;
        for (SeReconciliationOrderImportVO e : list) {
            BigDecimal quantity = ObjectUtils.isNotEmpty(e.getQuantity()) ? new BigDecimal(e.getQuantity()) : BigDecimal.ZERO;

            SeReconciliationOrder seReconciliationOrder = new SeReconciliationOrder();
            List<SeCommunicationEditLog> editLogs = new ArrayList<>();
            //错误信息校验
            StringBuilder sbMsg = new StringBuilder();
            if (null == stringSeReconciliationOrderMap) {
                e.setErrorMsg("上传的不是导出的数据，请先导出再导入！");
                importFailedQuantitySum = importFailedQuantitySum.add(quantity);
                importFailedAmount = importFailedAmount.add(quantity.multiply(new BigDecimal(e.getTaxIncludedUnitPrice())));
                continue;
            }
            SeReconciliationOrder seReconciliationOrderExist = stringSeReconciliationOrderMap.get(e.getPurchaseOrderNo() + "-" + e.getLineItemNo());
            //数值类型
            if (CharSequenceUtil.isNotBlank(e.getConfirmedQuantity()) && !isBigDecimalByParse(e.getConfirmedQuantity())) {
                sbMsg.append("已确认数量不是数值类型格式；\n");
            }
            if (CharSequenceUtil.isNotBlank(e.getCancelledQuantity()) && !isBigDecimalByParse(e.getCancelledQuantity())) {
                sbMsg.append("取消数量不是数值类型格式；\n");
            }
            // 校验反馈结果
            if (!("全部确认".equals(e.getFeedbackResult()) || "全部取消".equals(e.getFeedbackResult()) || "部分取消".equals(e.getFeedbackResult()))) {
                sbMsg.append("反馈结果的值必须是：【全部确认】或【全部取消】或【部分取消】；\n");
            }
            if ("全部确认".equals(e.getFeedbackResult()) &&
                    (ObjectUtils.isNotEmpty(e.getCancelledQuantity()) && new BigDecimal(e.getCancelledQuantity()).compareTo(BigDecimal.ZERO) != 0)
            ) {
                sbMsg.append("反馈结果是【全部确认】则取消数量必须为空或等于0；\n");
            }
            if ("全部取消".equals(e.getFeedbackResult()) &&
                    (ObjectUtils.isNotEmpty(e.getConfirmedQuantity()) && new BigDecimal(e.getConfirmedQuantity()).compareTo(BigDecimal.ZERO) != 0)
            ) {
                sbMsg.append("反馈结果是【全部取消】则已确认数量必须为空或等于0；\n");
            }
            if ("部分取消".equals(e.getFeedbackResult()) &&
                    (ObjectUtils.isEmpty(e.getCancelledQuantity()) || new BigDecimal(e.getCancelledQuantity()).compareTo(BigDecimal.ZERO) == 0) &&
                    (ObjectUtils.isEmpty(e.getConfirmedQuantity()) || new BigDecimal(e.getConfirmedQuantity()).compareTo(BigDecimal.ZERO) == 0)
            ) {
                sbMsg.append("反馈结果是【部分取消】则已确认数量和取消数量都不能为空或等于0；\n");
            }
            if (CharSequenceUtil.isNotBlank(sbMsg.toString())) {
                e.setErrorMsg(sbMsg.toString());
                importFailedQuantitySum = importFailedQuantitySum.add(quantity);
                importFailedAmount = importFailedAmount.add(quantity.multiply(new BigDecimal(e.getTaxIncludedUnitPrice())));
                continue;
            }
            //设置对应值，判断是否存在
            if (ObjectUtils.isNotEmpty(stringSeReconciliationOrderMap) && ObjectUtils.isNotEmpty(stringSeReconciliationOrderMap.get(e.getPurchaseOrderNo() + "-" + e.getLineItemNo()))) {
                //处理在这里写
                //设置ID 用来更新
                seReconciliationOrder.setId(seReconciliationOrderExist.getId());
                // 校验是否曾经导入过
                if ("1".equals(seReconciliationOrderExist.getUploadFlag())) {
                    sbMsg.append("已经导入设置过，不能再次导入设置；\n");
                }
                //导入的数量必须与数据库中的数量一致
                if (CharSequenceUtil.isNotBlank(e.getQuantity()) && isBigDecimalByParse(e.getQuantity())
                        && new BigDecimal(e.getQuantity()).compareTo(seReconciliationOrderExist.getQuantity()) == 0) {
                    BigDecimal quantitySum = BigDecimal.ZERO;
                    if (CharSequenceUtil.isNotBlank(e.getConfirmedQuantity())) {
                        quantitySum = new BigDecimal(e.getConfirmedQuantity());
                    }
                    if (CharSequenceUtil.isNotBlank(e.getCancelledQuantity())) {
                        quantitySum = quantitySum.add(new BigDecimal(e.getCancelledQuantity()));
                    }
                    if (quantitySum.compareTo(seReconciliationOrderExist.getQuantity()) != 0) {
                        sbMsg.append("已确认、取消数量之和要等于数量；\n");
                    }
                } else {
                    sbMsg.append("导入的数量与当前订单记录不一致；\n");
                }
            } else {
                //采购商、订单编号、行项目号 必须能匹配上tb_se_reconciliation_order表数据
                sbMsg.append("依据采购商、订单编号、行项目号检索没有匹配的订单；\n");
            }
            e.setErrorMsg(sbMsg.toString());
            if (StringUtils.isNotBlank(e.getErrorMsg())) {
                importFailedQuantitySum = importFailedQuantitySum.add(quantity);
                importFailedAmount = importFailedAmount.add(quantity.multiply(new BigDecimal(e.getTaxIncludedUnitPrice())));
                continue;
            }
            handlerData(e, seReconciliationOrderExist, seReconciliationOrder, editLogs, aftermarketQuantityMap, aftermarketKeyIdMap);
            // 记录数量
            BigDecimal receivableQuantity = ObjectUtils.isNotEmpty(seReconciliationOrder.getReceivableQuantity()) ? seReconciliationOrder.getReceivableQuantity() : BigDecimal.ZERO;
            if (BigDecimal.ZERO.compareTo(receivableQuantity) < 0) {
                //应收数量
                receivableQuantitySum = receivableQuantitySum.add(receivableQuantity);
                // 应收+1
                resultMap.put("receivableSize", resultMap.get("receivableSize") + 1);
                receivableAmount = receivableAmount.add(receivableQuantity.multiply(new BigDecimal(e.getTaxIncludedUnitPrice())));
            }
            BigDecimal afterSaleQuantity = ObjectUtils.isNotEmpty(seReconciliationOrder.getAfterSaleQuantity()) ? seReconciliationOrder.getAfterSaleQuantity() : BigDecimal.ZERO;
            if (BigDecimal.ZERO.compareTo(afterSaleQuantity) < 0) {
                // 售后+1
                resultMap.put("afterSaleSize", resultMap.get("afterSaleSize") + 1);
                afterSaleQuantitySum = afterSaleQuantitySum.add(afterSaleQuantity);
                afterSaleAmount = afterSaleAmount.add(afterSaleQuantity.multiply(new BigDecimal(e.getTaxIncludedUnitPrice())));
            }
            BigDecimal disputeQuantity = ObjectUtils.isNotEmpty(seReconciliationOrder.getDisputeQuantity()) ? seReconciliationOrder.getDisputeQuantity() : BigDecimal.ZERO;
            if (BigDecimal.ZERO.compareTo(disputeQuantity) < 0) {
                //争议数量
                disputedQuantitySum = disputedQuantitySum.add(disputeQuantity);
                // 争议+1
                resultMap.put("disputedSize", resultMap.get("disputedSize") + 1);
                disputedAmount = disputedAmount.add(disputeQuantity.multiply(new BigDecimal(e.getTaxIncludedUnitPrice())));
            }
        }
        //设置合计数量
        sereconciliationOrderResult.setReceivableAmount(receivableAmount);
        sereconciliationOrderResult.setReceivableQuantity(receivableQuantitySum);
        sereconciliationOrderResult.setDisputedAmount(disputedAmount);
        sereconciliationOrderResult.setDisputedQuantity(disputedQuantitySum);
        sereconciliationOrderResult.setAfterSaleAmount(afterSaleAmount);
        sereconciliationOrderResult.setAfterSaleQuantity(afterSaleQuantitySum);
        sereconciliationOrderResult.setImportFailedAmount(importFailedAmount);
        sereconciliationOrderResult.setImportFailedQuantity(importFailedQuantitySum);
        return resultMap;
    }

    /**
     * 处理用户导入的数据
     *
     * @param importDate          导入的数据
     * @param databaseData        数据库中的数据
     * @param updateData          待更新的数据
     * @param insertEditLogs      待插入的操作记录表
     * @param aftermarketQuantity ymz的售后数量
     * @param aftermarketKeyIdMap ymz的售后涉及的id
     */
    private void handlerData(SeReconciliationOrderImportVO importDate, SeReconciliationOrder databaseData, SeReconciliationOrder updateData, List<SeCommunicationEditLog> insertEditLogs, Map<String, BigDecimal> aftermarketQuantity, Map<String, List<Long>> aftermarketKeyIdMap) {
        // 应收设置为应收
        BigDecimal confirmedQuantity = StringUtils.isBlank(importDate.getConfirmedQuantity()) ? BigDecimal.ZERO : new BigDecimal(importDate.getConfirmedQuantity());
        updateData.setReceivableQuantity(confirmedQuantity);
        // 如果存在取消数量，则查询匹配的售后数量，取消减去售后数量
        BigDecimal cancelledQuantity = StringUtils.isBlank(importDate.getCancelledQuantity()) ? BigDecimal.ZERO : new BigDecimal(importDate.getCancelledQuantity());
        String key = databaseData.getPurchaseOrderNo() + "-" + databaseData.getLineItemNo();
        if (cancelledQuantity.compareTo(BigDecimal.ZERO) > 0) {
            // 处理取消数量
            if (aftermarketQuantity.containsKey(key)) {
                // 存在售后数量
                if (aftermarketQuantity.get(key).compareTo(cancelledQuantity) > 0) {
                    // 如果售后数量 > 取消数量 则 售后 = 取消数量
                    updateData.setAfterSaleQuantity(cancelledQuantity);
                } else {
                    // 售后 = 售后数量
                    updateData.setAfterSaleQuantity(aftermarketQuantity.get(key));
                    // 争议 = 取消数量 - 售后数量
                    BigDecimal disputeQuantity = cancelledQuantity.subtract(aftermarketQuantity.get(key));
                    updateData.setDisputeQuantity(disputeQuantity);
                }
            } else {
                // 不存在售后数量，都进入争议数量
                updateData.setDisputeQuantity(cancelledQuantity);
            }
        }
        // 设置反馈结果和备注
        updateData.setFeedback(importDate.getFeedbackResult());
        updateData.setRemark(importDate.getRemark());
        // 设置已经导入过了
        updateData.setUploadFlag("1");
        // 设置状态，如果存在争议则状态为待处理
        if (ObjectUtils.isNotEmpty(updateData.getDisputeQuantity()) && BigDecimal.ZERO.compareTo(updateData.getDisputeQuantity()) < 0) {
            updateData.setAuditStatus(OrderAuditStateEnum.PENDING.getCode());
        }
        // 存储操作记录表
        // databaseData 原库中的数据
        // updateData 待更新的数据
        setEditLogsDate(databaseData, updateData, insertEditLogs, aftermarketKeyIdMap.get(key));
    }

    /**
     * 插入修改操作记录
     *
     * @param databaseData        原数据库中的数据
     * @param updateData          待更新的数据
     * @param insertEditLogs      插入的操作记录
     * @param aftermarketKeyIds   ymz的售后涉及的idList
     */
    private void setEditLogsDate(SeReconciliationOrder databaseData, SeReconciliationOrder updateData, List<SeCommunicationEditLog> insertEditLogs, List<Long> aftermarketKeyIds) {
        ShopUser user = SecurityUtils.getUser();
        // 原应收数量
        BigDecimal orgReceivableQuantity = ObjectUtils.isEmpty(databaseData.getReceivableQuantity()) ? BigDecimal.ZERO : databaseData.getReceivableQuantity();
        // 原售后数量
        BigDecimal orgAfterSaleQuantity = ObjectUtils.isEmpty(databaseData.getAfterSaleQuantity()) ? BigDecimal.ZERO : databaseData.getAfterSaleQuantity();
        // 原争议数量
        BigDecimal orgDisputeQuantity = ObjectUtils.isEmpty(databaseData.getDisputeQuantity()) ? BigDecimal.ZERO : databaseData.getDisputeQuantity();
        // 原取消数量
        BigDecimal orgCancelQuantity = ObjectUtils.isEmpty(databaseData.getCancelQuantity()) ? BigDecimal.ZERO : databaseData.getCancelQuantity();
        // 修改后应收数量
        BigDecimal newReceivableQuantity = ObjectUtils.isEmpty(updateData.getReceivableQuantity()) ? BigDecimal.ZERO : updateData.getReceivableQuantity();
        // 修改后售后数量
        BigDecimal newAfterSaleQuantity = ObjectUtils.isEmpty(updateData.getAfterSaleQuantity()) ? BigDecimal.ZERO : updateData.getAfterSaleQuantity();
        // 修改后争议数量
        BigDecimal newDisputeQuantity = ObjectUtils.isEmpty(updateData.getDisputeQuantity()) ? BigDecimal.ZERO : updateData.getDisputeQuantity();
        // 修改后取消数量
        BigDecimal newCancelQuantity = ObjectUtils.isEmpty(updateData.getCancelQuantity()) ? BigDecimal.ZERO : updateData.getCancelQuantity();
        // 处理应收数量
        if (orgReceivableQuantity.compareTo(newReceivableQuantity) != 0) {
            SeCommunicationEditLog editLog = new SeCommunicationEditLog();
            editLog.setReconciliationStatus(OrderReconciliationStatusEnum.RECEIVABLE.getCode());
            editLog.setReconciliationUserName(user.getUsername());
            editLog.setReconciliationFullName(user.getFullname());
            editLog.setReconciliationTime(LocalDateTime.now());
            // 设置为供应商沟通
            editLog.setReconciliationCommunicationType("1");
            editLog.setReconciliationOrderId(databaseData.getId());
            editLog.setReconciliationBatchCode(databaseData.getReconciliationBatchCode());
            editLog.setPurchaseOrderNo(databaseData.getPurchaseOrderNo());
            editLog.setLineItemNo(databaseData.getLineItemNo());
            editLog.setReconciliationRemark(updateData.getRemark());
            // 初始数量
            editLog.setInitialQuantity(orgReceivableQuantity);
            // 变化数量 = 变更后数量 - 初始数量
            editLog.setChangeQuantity(newReceivableQuantity.subtract(orgReceivableQuantity));
            // 变更后数量
            editLog.setAfterChangeQuantity(newReceivableQuantity);
            editLog.setOperationType(EditLogOperationTypeEnum.IMPORT.getCode());
            insertEditLogs.add(editLog);
        }
        // 处理售后数量
        if (orgAfterSaleQuantity.compareTo(newAfterSaleQuantity) != 0) {
            SeCommunicationEditLog editLog = new SeCommunicationEditLog();
            editLog.setReconciliationStatus(OrderReconciliationStatusEnum.AFTER_SALES.getCode());
            editLog.setReconciliationUserName(user.getUsername());
            editLog.setReconciliationFullName(user.getFullname());
            editLog.setReconciliationTime(LocalDateTime.now());
            // 设置为供应商沟通
            editLog.setReconciliationCommunicationType("1");
            editLog.setReconciliationOrderId(databaseData.getId());
            editLog.setReconciliationBatchCode(databaseData.getReconciliationBatchCode());
            editLog.setPurchaseOrderNo(databaseData.getPurchaseOrderNo());
            editLog.setLineItemNo(databaseData.getLineItemNo());
            editLog.setReconciliationRemark(updateData.getRemark());
            // 初始数量
            editLog.setInitialQuantity(orgAfterSaleQuantity);
            // 变化数量 = 变更后数量 - 初始数量
            editLog.setChangeQuantity(newAfterSaleQuantity.subtract(orgAfterSaleQuantity));
            // 变更后数量
            editLog.setAfterChangeQuantity(newAfterSaleQuantity);
            editLog.setOperationType(EditLogOperationTypeEnum.IMPORT.getCode());
            // 匹配的云梦泽售后单ids
            if (!CollectionUtils.isEmpty(aftermarketKeyIds)) {
                editLog.setMatchYmzAftermarketIds(aftermarketKeyIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
            }
            insertEditLogs.add(editLog);
        }
        // 处理争议数量
        if (orgDisputeQuantity.compareTo(newDisputeQuantity) != 0) {
            SeCommunicationEditLog editLog = new SeCommunicationEditLog();
            editLog.setReconciliationStatus(OrderReconciliationStatusEnum.CONTROVERSY.getCode());
            editLog.setReconciliationUserName(user.getUsername());
            editLog.setReconciliationFullName(user.getFullname());
            editLog.setReconciliationTime(LocalDateTime.now());
            // 设置为供应商沟通
            editLog.setReconciliationCommunicationType("1");
            editLog.setReconciliationOrderId(databaseData.getId());
            editLog.setReconciliationBatchCode(databaseData.getReconciliationBatchCode());
            editLog.setPurchaseOrderNo(databaseData.getPurchaseOrderNo());
            editLog.setLineItemNo(databaseData.getLineItemNo());
            editLog.setReconciliationRemark(updateData.getRemark());
            // 初始数量
            editLog.setInitialQuantity(orgDisputeQuantity);
            // 变化数量 = 变更后数量 - 初始数量
            editLog.setChangeQuantity(newDisputeQuantity.subtract(orgDisputeQuantity));
            // 变更后数量
            editLog.setAfterChangeQuantity(newDisputeQuantity);
            editLog.setOperationType(EditLogOperationTypeEnum.IMPORT.getCode());
            insertEditLogs.add(editLog);
        }
        // 处理取消数量
        if (orgCancelQuantity.compareTo(newCancelQuantity) != 0) {
            SeCommunicationEditLog editLog = new SeCommunicationEditLog();
            editLog.setReconciliationStatus(OrderReconciliationStatusEnum.ARTIFICIAL_CANCEL.getCode());
            editLog.setReconciliationUserName(user.getUsername());
            editLog.setReconciliationFullName(user.getFullname());
            editLog.setReconciliationTime(LocalDateTime.now());
            // 设置为供应商沟通
            editLog.setReconciliationCommunicationType("1");
            editLog.setReconciliationOrderId(databaseData.getId());
            editLog.setReconciliationBatchCode(databaseData.getReconciliationBatchCode());
            editLog.setPurchaseOrderNo(databaseData.getPurchaseOrderNo());
            editLog.setLineItemNo(databaseData.getLineItemNo());
            editLog.setReconciliationRemark(updateData.getRemark());
            // 初始数量
            editLog.setInitialQuantity(orgCancelQuantity);
            // 变化数量 = 变更后数量 - 初始数量
            editLog.setChangeQuantity(newCancelQuantity.subtract(orgCancelQuantity));
            // 变更后数量
            editLog.setAfterChangeQuantity(newCancelQuantity);
            editLog.setOperationType(EditLogOperationTypeEnum.IMPORT.getCode());
            insertEditLogs.add(editLog);
        }
    }

    /**
     * 方法2：通过尝试构造BigDecimal对象校验（更准确）
     * 利用BigDecimal的构造函数特性，解析失败会抛出异常
     */
    private boolean isBigDecimalByParse(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        try {
            new BigDecimal(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 将SeReconciliationOrder列表转换为Map，key为supplierName-purchaseOrderNo-lineItemNo的拼接
     *
     * @param existSeReconciliationOrders 源列表
     * @return 转换后的Map，key重复时保留第一条数据
     */
    public Map<String, SeReconciliationOrder> convertToMap(List<SeReconciliationOrder> existSeReconciliationOrders) {
        // 处理源列表为null的情况
        if (existSeReconciliationOrders == null) {
            return new HashMap<>();
        }

        return existSeReconciliationOrders.stream()
                // 过滤null元素，避免后续操作NPE
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        // 生成key：supplierName-purchaseOrderNo-lineItemNo
                        order -> buildCompositeKey(order),
                        // value为对象本身
                        order -> order,
                        // 重复key时保留第一个值
                        (existing, replacement) -> existing
                ));
    }

    /**
     * 拼接三个字段为复合key，处理可能的null值
     */
    private String buildCompositeKey(SeReconciliationOrder order) {
        // 处理字段为null的情况（转为空字符串，避免拼接出"null-xxx"）
        String supplierName = Objects.toString(order.getSupplierName(), "");
        String purchaseOrderNo = Objects.toString(order.getPurchaseOrderNo(), "");
        String lineItemNo = Objects.toString(order.getLineItemNo(), "");
//        return supplierName + "-" + purchaseOrderNo + "-" + lineItemNo;
        return purchaseOrderNo + "-" + lineItemNo;
    }

    /**
     * 从SeReconciliationOrderImportVO列表中提取供应商名称列表
     *
     * @param list 源VO列表
     * @return 供应商名称列表（String类型）
     */
    public List<String> extractSupplierNames(List<SeReconciliationOrderImportVO> list) {
        if (list == null) {
            return new ArrayList<>(); // 避免null，返回空列表
        }
        // 提取supplierName，过滤null（可选，根据业务需求）
        return list.stream()
                .map(SeReconciliationOrderImportVO::getSupplierName)
                .filter(Objects::nonNull) // 如需保留null可移除此行
                .collect(Collectors.toList());
    }

    /**
     * 提取采购订单编号列表
     *
     * @param list 源VO列表
     * @return 采购订单编号列表
     */
    public List<String> extractPurchaseOrderNos(List<SeReconciliationOrderImportVO> list) {
        if (list == null) {
            return new ArrayList<>();
        }
        return list.stream()
                .map(SeReconciliationOrderImportVO::getPurchaseOrderNo)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 提取采购订单编号列表
     *
     * @param list 源VO列表
     * @return 采购订单编号列表
     */
    public List<String> extractPurchaseOrderNosByDisputedOrder(List<DisputedOrderImportVO> list) {
        if (list == null) {
            return new ArrayList<>();
        }
        return list.stream()
                .map(DisputedOrderImportVO::getPurchaseOrderNo)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 提取采购订单编号列表
     *
     * @param list 源VO列表
     * @return 采购订单编号列表
     */
    public List<String> extractPurchaseOrderNosByDisputedOrderSetAuditStatus(List<DisputedOrderImportSetAuditStatusVO> list) {
        if (list == null) {
            return new ArrayList<>();
        }
        return list.stream()
                .map(DisputedOrderImportSetAuditStatusVO::getPurchaseOrderNo)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 提取行项目号列表
     *
     * @param list 源VO列表
     * @return 行项目号列表
     */
    public List<String> extractLineItemNosByDisputedOrder(List<DisputedOrderImportVO> list) {
        if (list == null) {
            return new ArrayList<>();
        }
        return list.stream()
                .map(DisputedOrderImportVO::getLineItemNo)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 提取行项目号列表
     *
     * @param list 源VO列表
     * @return 行项目号列表
     */
    public List<String> extractLineItemNos(List<SeReconciliationOrderImportVO> list) {
        if (list == null) {
            return new ArrayList<>();
        }
        return list.stream()
                .map(SeReconciliationOrderImportVO::getLineItemNo)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}