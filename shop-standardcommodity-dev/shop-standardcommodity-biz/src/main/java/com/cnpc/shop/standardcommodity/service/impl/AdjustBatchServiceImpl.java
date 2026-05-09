package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.admin.api.vo.SubmitDeptVO;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.api.feign.RemoteDepartmentMapService;
import com.cnpc.shop.purchaseorder.entity.DepartmentMap;
import com.cnpc.shop.standardcommodity.constant.OperationBatchConstant;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.adjustbatch.AddAdjustBatchDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.entity.es.CnpcMdmProduct;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustBatchStateEnum;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustNeedRequestEnum;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcMdmProductMapper;
import com.cnpc.shop.standardcommodity.query.adjustbatch.AdjustBatchQuery;
import com.cnpc.shop.standardcommodity.query.operationbatchpublish.OperationBatchPublishQuery;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.service.service.AdjustProductPriceLogService;
import com.cnpc.shop.standardcommodity.util.ProducerNumUtil;
import com.cnpc.shop.standardcommodity.vo.needsrequest.BusinessDataVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 调价-调价批次表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Service
@RequiredArgsConstructor
public class AdjustBatchServiceImpl extends ServiceImpl<AdjustBatchMapper, AdjustBatch> implements AdjustBatchService {

    private final AdjustBatchMapper adjustBatchMapper;
    private final AdjustNeedsRequestMapper adjustNeedsRequestMapper;
    private final AdjustNeedsRequestService adjustNeedsRequestService;
    private final OperationBatchMapper operationBatchMapper;
    private final OperationAuditMapper operationAuditMapper;
    private final Executor customThreadPool;
    private final EsCnpcMdmProductMapper esCnpcMdmProductMapper;
    private final AdjustPublishBatchMapper adjustPublishBatchMapper;
    private final OperationPublishBatchMapper operationPublishBatchMapper;
    private final AdjustNeedsRequestMdgAttrService adjustNeedsRequestMdgAttrService;
    private final NeedsRequestMapper needsRequestMapper;
    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;
    private final AdjustNeedsRequestThirdProductService adjustNeedsRequestThirdProductService;
    private final AdjustAuditReferencePriceService adjustAuditReferencePriceService;
    private final ProductBatchLogService productBatchLogService;
    private final AdjustProductPriceLogService adjustProductPriceLogService;
    private final RemoteUserService remoteUserService;
    private final AuditReferencePriceMapper auditReferencePriceMapper;
    private final ProductImportPublishBatchMapMapper productImportPublishBatchMapMapper;
    private final NeedsRequestMergeMapper needsRequestMergeMapper;
    private final RemoteDeptService remoteDeptService;
    private final RemoteDepartmentMapService remoteDepartmentMapService;

    @Override
    public Page<AdjustBatch> getBatchPage(Page<AdjustBatch> page, AdjustBatchQuery query) {
        return baseMapper.getBatchPage(page, query);
    }

    @Override
    public Page<AdjustBatch> canAddAdjustBatchPage(Page<AdjustBatch> page, AdjustBatchQuery query) {
        query.setState(AdjustBatchStateEnum.STATE_CONFIRMED.getCode());
        return baseMapper.getBatchPage(page, query);
    }

    @Override
    public Page<AdjustBatch> getBatchPageOnEvaluationNum(Page<AdjustBatch> page, AdjustBatchQuery query) {
        return baseMapper.getBatchPageOnEvaluationNum(page, query);
    }

    @Override
    public Page<AdjustBatch> getBatchPageOnEvaluationNumByEquipment(Page<AdjustBatch> page, AdjustBatchQuery query) {
        return baseMapper.getBatchPageOnEvaluationNumByEquipment(page, query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addBatch(AddAdjustBatchDTO dto) {
        //校验批次名称是否存在
        checkBatchCodeName(dto);
        //新增批次
        AdjustBatch insertBatch = new AdjustBatch();
        BeanUtil.copyProperties(dto, insertBatch);
        insertBatch.setBatchCode(dto.getBatchCode());
        insertBatch.setCreatedByFullName(SecurityUtils.getUser().getFullname());
        insertBatch.setState(AdjustBatchStateEnum.STATE_CREATING.getCode());
        int num = adjustBatchMapper.insert(insertBatch);
        if (num > 0) {
            insertNeedRequest(dto, insertBatch);
        }
        return Boolean.TRUE;
    }

    public void checkBatchCodeName(AddAdjustBatchDTO dto) {
        //查询批次名称是否存在
        int invoiceCount = baseMapper.selectCount(Wrappers.<AdjustBatch>lambdaQuery()
                .and(w -> {
                    w.eq(AdjustBatch::getBatchName, dto.getBatchName())
                            .or()
                            .eq(AdjustBatch::getBatchCode, dto.getBatchCode())
                    ;
                })
        );
        if (invoiceCount > 0) {
            throw new ValidateCodeException("批次编码或名称已存在！");
        }
    }

    public String generateAdjustBatchCode() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        String pre = StandardCommodityConstant.ADJUST_BATCH_PRE + dateStr;
        Integer maxRecord = baseMapper.selectMaxCodeNum(pre);
        if (null == maxRecord) {
            maxRecord = 0;
        }
        return pre + ProducerNumUtil.getIntCode(4, maxRecord + 1);
    }

    /**
     * 获取es中的商品信息
     *
     * @param dto
     * @return
     */
    public List<CnpcMdmProduct> getCnpcMdmProduct(AddAdjustBatchDTO dto) {
        //批次列表
        List<String> publishBatchCodes = dto.getPublishCodes();
        List<String> purchaseRecordList = new ArrayList<>();
        List<String> esIds = new ArrayList<>();
        if (null != publishBatchCodes && !publishBatchCodes.isEmpty()) {
            //需求评审批次列表数据
            List<OperationBatch> operationBatchList = operationBatchMapper.selectList(Wrappers.<OperationBatch>lambdaQuery()
                    .in(OperationBatch::getPublishBatchCode, publishBatchCodes)
            );
            if (!operationBatchList.isEmpty()) {
                List<String> operationBatchCodeList = operationBatchList.stream().map(OperationBatch::getBatchCode).collect(Collectors.toList());
                purchaseRecordList = operationAuditMapper.selectPurchaseRecordByEvaluationBatchCode(operationBatchCodeList);
            }
            //调价批次列表数据
            List<AdjustBatch> adjustBatchList = baseMapper.selectList(Wrappers.<AdjustBatch>lambdaQuery()
                    .in(AdjustBatch::getPublishBatchCode, publishBatchCodes)
            );
            if (!adjustBatchList.isEmpty()) {
                List<String> adjustBatchCodeList = adjustBatchList.stream().map(AdjustBatch::getBatchCode).collect(Collectors.toList());
                List<AdjustNeedsRequest> adjustNeedsRequestList = adjustNeedsRequestMapper.selectList(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                        .select(AdjustNeedsRequest::getMdmEsId)
                        .in(AdjustNeedsRequest::getAdjustBatchCode, adjustBatchCodeList)
                );
                esIds = adjustNeedsRequestList.stream().map(AdjustNeedsRequest::getMdmEsId).collect(Collectors.toList());
            }
        }
        if (null != dto.getImportPublishCodes() && !dto.getImportPublishCodes().isEmpty()) {
            List<ProductImportPublishBatchMap> mapList = productImportPublishBatchMapMapper.selectList(Wrappers.<ProductImportPublishBatchMap>lambdaQuery()
                    .in(ProductImportPublishBatchMap::getImportPublishBatchCode, dto.getImportPublishCodes())
            );
            Set<String> mdmEsIds = mapList.stream().map(ProductImportPublishBatchMap::getMdmEsId).collect(Collectors.toSet());
            esIds.addAll(mdmEsIds);
        }
        //如果没有商品数据，直接返回
        if (esIds.isEmpty() && purchaseRecordList.isEmpty()) {
            return Collections.emptyList();
        }
        int batchSize = 5000;
        List<CnpcMdmProduct> allProduct = new ArrayList<>(purchaseRecordList.size() + esIds.size());
        for (int i = 0; i < esIds.size(); i += batchSize) {
            List<String> subList = esIds.subList(i, Math.min(i + batchSize, esIds.size()));
            List<CnpcMdmProduct> esProductList = esCnpcMdmProductMapper.selectBatchIds(subList);
            allProduct.addAll(esProductList);
        }
        for (int i = 0; i < purchaseRecordList.size(); i += batchSize) {
            List<String> subList = purchaseRecordList.subList(i, Math.min(i + batchSize, purchaseRecordList.size()));
            List<CnpcMdmProduct> esProductList = esCnpcMdmProductMapper.selectList(EsWrappers.lambdaQuery(CnpcMdmProduct.class)
                    .in(CnpcMdmProduct::getPurchaseRecordCode, subList)
            );
            allProduct.addAll(esProductList);
        }
        //过滤重复数据
        allProduct = new ArrayList<>(allProduct.stream()
                // 以id为键，对象为值，如果键重复则保留第一个
                .collect(Collectors.toMap(
                        // 键：id
                        CnpcMdmProduct::getId,
                        // 值：对象本身
                        p -> p,
                        // 重复时保留第一个
                        (existing, replacement) -> existing
                ))
                .values());
        return allProduct;
    }

    public void insertNeedRequest(AddAdjustBatchDTO dto, AdjustBatch insertBath) {
        CompletableFuture.runAsync(() -> {
            try {
                List<CnpcMdmProduct> cnpcMdmProducts = getCnpcMdmProduct(dto);
                int batchSize = 2000;
                //插入商品信息
                for (int i = 0; i < cnpcMdmProducts.size(); i += batchSize) {
                    List<CnpcMdmProduct> subList = cnpcMdmProducts.subList(i, Math.min(i + batchSize, cnpcMdmProducts.size()));
                    Set<String> mdmEsIdSet = adjustNeedsRequestService.list(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                            .select(AdjustNeedsRequest::getMdmEsId)
                            .in(AdjustNeedsRequest::getMdmEsId, subList.stream().map(CnpcMdmProduct::getId).collect(Collectors.toList()))
                            .ne(AdjustNeedsRequest::getSubmitState, AdjustNeedRequestEnum.HEADQUARTERS_STATE_CONFIRM.getCode())
                    ).stream().map(AdjustNeedsRequest::getMdmEsId).collect(Collectors.toSet());

                    List<AdjustNeedsRequest> list = new ArrayList<>();
                    for (CnpcMdmProduct product : subList) {
                        if (mdmEsIdSet.contains(product.getId())) {
                            continue;
                        }
                        AdjustNeedsRequest adjustNeedsRequest = new AdjustNeedsRequest();
                        BeanUtil.copyProperties(product, adjustNeedsRequest, "id", "createdTime", "updatedTime");
                        //如果商品提报类型字段为null,设置为：无商品提报
                        if (StringUtils.isBlank(adjustNeedsRequest.getSubmissionType())) {
                            adjustNeedsRequest.setSubmissionType(SubmissionTypeEnum.NO_GOODS_SUBMISSION.getCode());
                        }
                        adjustNeedsRequest.setProdInfoGoodsType(product.getMaterialClass());
                        if (StringUtils.isBlank(adjustNeedsRequest.getProdInfoGoodsTypeCode())) {
                            adjustNeedsRequest.setProdInfoGoodsTypeCode(adjustNeedsRequest.getMdmCatCode());
                        }
                        if (StringUtils.isBlank(adjustNeedsRequest.getProdInfoGoodsTypeName())) {
                            adjustNeedsRequest.setProdInfoGoodsTypeName(adjustNeedsRequest.getMdmCatName());
                        }
                        adjustNeedsRequest.setBasePrice(product.getStandardPrice());
                        adjustNeedsRequest.setAlphaCode(product.getMdgSku());
                        adjustNeedsRequest.setOperationShelfState(product.getState());
                        adjustNeedsRequest.setSubmitState(AdjustNeedRequestEnum.STATE_UNCOMMITTED.getCode());
                        adjustNeedsRequest.setAdjustBatchCode(insertBath.getBatchCode());
                        adjustNeedsRequest.setEvaluationBatchCode(null);
                        adjustNeedsRequest.setEvaluationBatchName(null);
                        adjustNeedsRequest.setPurchaseRecord(product.getPurchaseRecordCode());
                        adjustNeedsRequest.setMdmEsId(product.getId());
                        adjustNeedsRequest.setDeptId(1);
                        adjustNeedsRequest.setTenantId(1);
                        list.add(adjustNeedsRequest);
                    }
                    adjustNeedsRequestService.saveBatch(list);
                }
                //查询所有已插入的数据
                List<AdjustNeedsRequest> adjustNeedsRequests = adjustNeedsRequestMapper.selectList(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                        .eq(AdjustNeedsRequest::getAdjustBatchCode, insertBath.getBatchCode())
                );
                //保存mdgAttr
                saveAdjustNeedsRequestMdgAttr(adjustNeedsRequests);
                //保存三方商品信息
                saveAdjustNeedsRequestThirdProduct(adjustNeedsRequests);
                //基准价商品信息
                saveAdjustNeedsPrice(adjustNeedsRequests, cnpcMdmProducts);
                //更新批次状态
                AdjustBatch adjustBatch = new AdjustBatch();
                adjustBatch.setId(insertBath.getId());
                adjustBatch.setState(AdjustBatchStateEnum.STATE_ADJUSTING.getCode());
                baseMapper.updateById(adjustBatch);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                adjustNeedsRequestService.remove(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                        .eq(AdjustNeedsRequest::getAdjustBatchCode, insertBath.getBatchCode())
                );
                AdjustBatch adjustBatch = new AdjustBatch();
                adjustBatch.setId(insertBath.getId());
                adjustBatch.setState(AdjustBatchStateEnum.STATE_CREATING_FAIL.getCode());
                baseMapper.updateById(adjustBatch);
            }
        }, customThreadPool);
    }

    public void addAdjustNeedsRequestMdgAttr(List<AdjustNeedsRequestMdgAttr> adjustNeedsRequestMdgAttrs, AdjustNeedsRequest adjustNeedsRequest) {
        String mdgCategoryAttributiveJson = adjustNeedsRequest.getMdgCategoryAttributiveJson();
        if (StringUtils.isNotBlank(mdgCategoryAttributiveJson)) {
            //JSON转对象
            List<NeedsRequestMdgAttr> members = JSON.parseArray(mdgCategoryAttributiveJson, NeedsRequestMdgAttr.class);
            try {
                //保留数据完整的json
                members = members.stream().filter(member ->
                        !(StringUtils.isBlank(member.getAttrCode()) || null == member.getAttrLevel() || StringUtils.isBlank(member.getAttrValue()))
                ).collect(Collectors.toList());
                for (NeedsRequestMdgAttr member : members) {
                    AdjustNeedsRequestMdgAttr attr = new AdjustNeedsRequestMdgAttr();
                    BeanUtil.copyProperties(member, attr, "id", "created_by", "updated_by", "created_time", "updated_time");
                    attr.setRevision(0);
                    attr.setDelFlag(0);
                    adjustNeedsRequest.setDeptId(1);
                    adjustNeedsRequest.setTenantId(1);
                    attr.setEnable(adjustNeedsRequest.getId());
                    attr.setNeedsRequestId(adjustNeedsRequest.getId());
                    attr.setCatCode(adjustNeedsRequest.getMdgCatCode());
                    adjustNeedsRequestMdgAttrs.add(attr);
                }
            } catch (Exception e) {
                log.error("", e);
            }
        }
    }

    /**
     * 保存mdgAttr
     *
     * @param adjustNeedsRequests
     */
    public void saveAdjustNeedsRequestMdgAttr(List<AdjustNeedsRequest> adjustNeedsRequests) {
        //处理所有的mdgAttr
        List<AdjustNeedsRequestMdgAttr> adjustNeedsRequestMdgAttrs = new ArrayList<>();
        for (AdjustNeedsRequest adjustNeedsRequest : adjustNeedsRequests) {
            addAdjustNeedsRequestMdgAttr(adjustNeedsRequestMdgAttrs, adjustNeedsRequest);
        }
        if (!adjustNeedsRequestMdgAttrs.isEmpty()) {
            adjustNeedsRequestMdgAttrService.saveBatch(adjustNeedsRequestMdgAttrs);
        }
    }

    /**
     * 保存三方商品信息
     *
     * @param adjustNeedsRequests
     */
    public void saveAdjustNeedsRequestThirdProduct(List<AdjustNeedsRequest> adjustNeedsRequests) {
        //找出所有需求提报的数据
        Map<String, AdjustNeedsRequest> purchaseMap = adjustNeedsRequests.stream().filter(adjustNeedsRequest -> StringUtils.isNotBlank(adjustNeedsRequest.getPurchaseRecord()))
                .collect(Collectors.toMap(AdjustNeedsRequest::getPurchaseRecord, Function.identity(), (exist, replace) -> exist));
        if (!purchaseMap.isEmpty()) {
            //提报商品数据
            List<NeedsRequestThirdProduct> thirdProducts = needsRequestThirdProductMapper.getThirdProductByPurchaseRecord(new ArrayList<>(purchaseMap.keySet()));
            List<AdjustNeedsRequestThirdProduct> adjustNeedsRequestThirdProducts = new ArrayList<>();
            if (!thirdProducts.isEmpty()) {
                for (NeedsRequestThirdProduct thirdProduct : thirdProducts) {
                    AdjustNeedsRequest adjustNeedsRequest = purchaseMap.get(thirdProduct.getPurchaseRecord());
                    if (adjustNeedsRequest == null) {
                        continue;
                    }
                    AdjustNeedsRequestThirdProduct adjustNeedsRequestThirdProduct = new AdjustNeedsRequestThirdProduct();
                    BeanUtil.copyProperties(thirdProduct, adjustNeedsRequestThirdProduct, "id");
                    adjustNeedsRequestThirdProduct.setNeedsRequestId(adjustNeedsRequest.getId());
                    adjustNeedsRequestThirdProducts.add(adjustNeedsRequestThirdProduct);
                }
                if (!adjustNeedsRequestThirdProducts.isEmpty()) {
                    adjustNeedsRequestThirdProductService.saveBatch(adjustNeedsRequestThirdProducts);
                }
            }
        }
    }

    /**
     * 保存基准价商品
     *
     * @param adjustNeedsRequests
     */
    public void saveAdjustNeedsPrice(List<AdjustNeedsRequest> adjustNeedsRequests, List<CnpcMdmProduct> cnpcMdmProducts) {
        Map<String, CnpcMdmProduct> map = cnpcMdmProducts.stream().collect(Collectors.toMap(CnpcMdmProduct::getId, Function.identity()));
        List<AdjustAuditReferencePrice> auditReferencePrices = new ArrayList<>();
        for (AdjustNeedsRequest adjustNeedsRequest : adjustNeedsRequests) {
            CnpcMdmProduct cnpcMdmProduct = map.get(adjustNeedsRequest.getMdmEsId());
            String auditReferencePriceJson = cnpcMdmProduct.getAuditReferencePriceJson();
            if (StringUtils.isNotBlank(auditReferencePriceJson)) {
                //JSON转对象
                List<AuditReferencePrice> members = JSON.parseArray(auditReferencePriceJson, AuditReferencePrice.class);
                try {
                    for (AuditReferencePrice member : members) {
                        AdjustAuditReferencePrice attr = new AdjustAuditReferencePrice();
                        BeanUtil.copyProperties(member, attr, "id", "created_by", "updated_by", "created_time", "updated_time");
                        attr.setRevision(0);
                        attr.setDelFlag(0);
                        attr.setNeedRequestId(adjustNeedsRequest.getId());
                        auditReferencePrices.add(attr);
                    }
                } catch (Exception e) {
                    log.error("", e);
                }
            }
        }
        if (!auditReferencePrices.isEmpty()) {
            adjustAuditReferencePriceService.saveBatch(auditReferencePrices);
        }
    }

    @Override
    public IPage<OperationPublishBatch> publishPage(Page<OperationPublishBatch> page, OperationBatchPublishQuery query) {
        query.setPublishState(PulishBatchStateEnum.YES.getCode());
        return operationPublishBatchMapper.getBatchPage(page, query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean confirmPublishBatch(Long publishBatchId) {
        OperationPublishBatch operationPublishBatch = operationPublishBatchMapper.selectById(publishBatchId);
        if (operationPublishBatch == null) {
            throw new ValidateCodeException("发布批次不存在");
        }
        List<CnpcMdmProduct> insertProductList = new ArrayList<>();
        List<CnpcMdmProduct> updateProductList = new ArrayList<>();
        List<ProductBatchLog> insertBatchLogList = new ArrayList<>();

        //评审批次
        List<OperationBatch> operationBatchList = operationBatchMapper.selectList(Wrappers.<OperationBatch>lambdaUpdate()
                .eq(OperationBatch::getPublishBatchCode, operationPublishBatch.getBatchCode())
                .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
        );
        if (!operationBatchList.isEmpty()) {
            confirmEvaluationBath(operationPublishBatch, operationBatchList, insertProductList);
        }

        List<AdjustBatch> adjustBatchList = baseMapper.selectList(Wrappers.lambdaQuery(AdjustBatch.class).eq(AdjustBatch::getPublishBatchCode, operationPublishBatch.getBatchCode()));
        if (!adjustBatchList.isEmpty()) {
            confirmAdjustBatch(operationPublishBatch, adjustBatchList, updateProductList, insertBatchLogList);
            //更新批次信息
            baseMapper.update(null, Wrappers.lambdaUpdate(AdjustBatch.class)
                    //更新批次状态为完成
                    .set(AdjustBatch::getState, AdjustBatchStateEnum.STATE_FINISH.getCode())
                    .in(AdjustBatch::getId, adjustBatchList.stream().map(AdjustBatch::getId).collect(Collectors.toList()))
            );
            //更新批次信息
            adjustNeedsRequestMapper.update(null, Wrappers.lambdaUpdate(AdjustNeedsRequest.class)
                    //更新批次状态为完成
                    .set(AdjustNeedsRequest::getSubmitState, AdjustNeedRequestEnum.HEADQUARTERS_STATE_CONFIRM.getCode())
                    .in(AdjustNeedsRequest::getAdjustBatchCode, adjustBatchList.stream().map(AdjustBatch::getBatchCode).collect(Collectors.toList()))
            );
        }
        //更新发布状态
        OperationPublishBatch updatePublishBatch = new OperationPublishBatch();
        updatePublishBatch.setId(operationPublishBatch.getId());
        updatePublishBatch.setPublishState(PulishBatchStateEnum.YES.getCode());
        operationPublishBatchMapper.updateById(updatePublishBatch);
        if (!insertProductList.isEmpty()) {
//            //删除批次之前的数据
//            esCnpcMdmProductMapper.delete(EsWrappers.lambdaQuery(CnpcMdmProduct.class).eq(CnpcMdmProduct::getPublishBatchCode, operationPublishBatch.getBatchCode()));
//            //删除以前新增的数据
//            productBatchLogService.remove(Wrappers.<ProductBatchLog>lambdaQuery().eq(ProductBatchLog::getBatchCode, operationPublishBatch.getBatchCode()));
            int batchSize = 5000;
            for (int i = 0; i < insertProductList.size(); i += 5000) {
                List<CnpcMdmProduct> subList = insertProductList.subList(i, Math.min(i + batchSize, insertProductList.size()));
                esCnpcMdmProductMapper.insertBatch(subList);
            }
            for (CnpcMdmProduct product : insertProductList) {
                insertBatchLogList.add(batchLogs(product, BatchLogtypeEnum.REQUEST));
            }
        }
        if (!updateProductList.isEmpty()) {
            int updateBatchSize = 4000;
            for (int i = 0; i < updateProductList.size(); i += updateBatchSize) {
                List<CnpcMdmProduct> subList = updateProductList.subList(i, Math.min(i + updateBatchSize, updateProductList.size()));
                esCnpcMdmProductMapper.updateBatchByIds(subList);
            }
        }
        if (!insertBatchLogList.isEmpty()) {
            productBatchLogService.saveBatch(insertBatchLogList);
        }
        return Boolean.TRUE;
    }

    public void confirmEvaluationBath(OperationPublishBatch operationPublishBatch, List<OperationBatch> operationBatchList, List<CnpcMdmProduct> insertProductList) {
        //评审批次code集合
        List<String> evaluationBathCodes = operationBatchList.stream().map(OperationBatch::getBatchCode).collect(Collectors.toList());
        //查询所有评审批次下的需求提报
        List<BusinessDataVO> businessDataList = operationAuditMapper.queryBusinessDataOnEvaluationBatchCodes(evaluationBathCodes);
        List<BusinessDataVO> publiclyApprovedData = businessDataList.stream().filter(d -> {
                    //过滤公示通过，并且需要上架的商品
                    return NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode().equals(d.getSubmitState())
                            && WhetherEnum.NO.getCode().equals(d.getTemporarilyNotShelf());
                }
        ).collect(Collectors.toList());
        if (publiclyApprovedData.isEmpty()) {
            return;
        }
        List<Long> needsRequestIds = publiclyApprovedData.stream().map(OperationAudit::getNeedsRequestId).collect(Collectors.toList());
        List<AuditReferencePrice> auditReferencePrices = auditReferencePriceMapper.selectList(Wrappers.<AuditReferencePrice>lambdaQuery()
                .in(AuditReferencePrice::getNeedRequestId, needsRequestIds)
        );
        Map<Long, List<AuditReferencePrice>> auditReferencePriceMap = auditReferencePrices.stream().collect(Collectors.groupingBy(AuditReferencePrice::getNeedRequestId));
        List<NeedsRequest> list = needsRequestMapper.selectList(Wrappers.lambdaQuery(NeedsRequest.class)
                .in(NeedsRequest::getId, needsRequestIds)
                .eq(NeedsRequest::getEncodingFlag, WhetherEnum.YES.getCode())
        );
        if (list.size() < needsRequestIds.size()) {
            throw new ValidateCodeException("提报需求还有待补充的CNPC码或A码");
        }
        Map<Long, BusinessDataVO> auditMap = publiclyApprovedData.stream().collect(Collectors.toMap(BusinessDataVO::getNeedsRequestId, Function.identity()
                , (exist, replace) -> exist
        ));
        for (NeedsRequest needsRequest : list) {
            CnpcMdmProduct product = new CnpcMdmProduct();
            BeanUtil.copyProperties(needsRequest, product, "id", "createdTime", "updatedTime");
            product.setCreatedTime(LocalDateTime.now());
            product.setUpdatedTime(LocalDateTime.now());
            product.setMaterialClass(needsRequest.getProdInfoGoodsType());
            product.setStandardPrice(needsRequest.getBasePrice());
            product.setMdgSku(needsRequest.getAlphaCode());
            product.setState(StandardCommodityConstant.PUT_ON_SHELF);
            product.setPurchaseRecordCode(needsRequest.getPurchaseRecord());
            //评审批次号
            product.setEvaluationBatchCode(auditMap.get(needsRequest.getId()).getEvaluationBatchCode());
            //发布批次号
            product.setPublishBatchCode(operationPublishBatch.getBatchCode());
            product.setPublishBatchName(operationPublishBatch.getBatchName());
            //增加单位编码 单位名称
            setSubmitUnitInfo(product, needsRequest.getId());
            List<AuditReferencePrice> simpleAuditReferencePrices = auditReferencePriceMap.get(needsRequest.getId());
            if (null != simpleAuditReferencePrices) {
                product.setAuditReferencePriceJson(JSON.toJSONString(simpleAuditReferencePrices));
            }
            insertProductList.add(product);
        }
    }


    public void confirmAdjustBatch(OperationPublishBatch operationPublishBatch, List<AdjustBatch> adjustBatchList, List<CnpcMdmProduct> updateProductList, List<ProductBatchLog> insertBatchLogList) {
        //校验数据完整性
        checkData(adjustBatchList);
        //查询调价批次下的数据
        List<String> adjustBatchCodes = adjustBatchList.stream().map(AdjustBatch::getBatchCode).collect(Collectors.toList());
        List<AdjustNeedsRequest> needsRequests = adjustNeedsRequestMapper.selectList(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                .in(AdjustNeedsRequest::getAdjustBatchCode, adjustBatchCodes)
        );
        if (needsRequests.isEmpty()) {
            return;
        }
        //查询基准价商品列表
        List<Long> needsRequestIds = needsRequests.stream().map(AdjustNeedsRequest::getId).collect(Collectors.toList());
        List<AdjustAuditReferencePrice> auditReferencePrices = adjustAuditReferencePriceService.list(Wrappers.<AdjustAuditReferencePrice>lambdaQuery()
                .in(AdjustAuditReferencePrice::getNeedRequestId, needsRequestIds)
        );
        Map<Long, List<AdjustAuditReferencePrice>> auditReferencePriceMap = auditReferencePrices.stream().collect(Collectors.groupingBy(AdjustAuditReferencePrice::getNeedRequestId));
        List<String> esIdList = needsRequests.stream().map(AdjustNeedsRequest::getMdmEsId).collect(Collectors.toList());
        //查询当前批次在es库的数据
        List<CnpcMdmProduct> queryAllProduct = queryAllProduct(esIdList);
        Map<String, CnpcMdmProduct> queryMap = queryAllProduct.stream().collect(Collectors.toMap(CnpcMdmProduct::getId, Function.identity(),
                (exist, replace) -> exist
        ));
        for (AdjustNeedsRequest needsRequest : needsRequests) {
            CnpcMdmProduct mdmProduct = new CnpcMdmProduct();
            //调价批次号、发布批次号、评审批次号、上下架状态(评审结果)
            mdmProduct.setAdjustBatchCode(needsRequest.getAdjustBatchCode());
            mdmProduct.setPublishBatchCode(operationPublishBatch.getBatchCode());
            mdmProduct.setPublishBatchName(operationPublishBatch.getBatchName());
            mdmProduct.setEvaluationBatchCode(needsRequest.getEvaluationBatchCode());
            mdmProduct.setState(needsRequest.getEvaluationState());
            mdmProduct.setId(needsRequest.getMdmEsId());
            //上架
            if (WhetherEnum.YES.getCode().equals(needsRequest.getEvaluationState())) {
                BeanUtil.copyProperties(needsRequest, mdmProduct, "id", "created_by", "updated_by", "created_time", "updated_time");
                //es主键
                mdmProduct.setMaterialClass(needsRequest.getProdInfoGoodsType());
                mdmProduct.setStandardPrice(needsRequest.getBasePrice());
                //26码、A码
                mdmProduct.setMdmCode(needsRequest.getMdmCode());
                mdmProduct.setMdgSku(needsRequest.getAlphaCode());
                //基准价格商品列表
                List<AdjustAuditReferencePrice> simpleAuditReferencePrices = auditReferencePriceMap.get(needsRequest.getId());
                if (null != simpleAuditReferencePrices) {
                    mdmProduct.setAuditReferencePriceJson(JSON.toJSONString(simpleAuditReferencePrices));
                }
                mdmProduct.setRemoveRemark("");
                mdmProduct.setShelfStatusNotes("");
            }
            //下架
            else {
                mdmProduct.setRemoveRemark(needsRequest.getEvaluationDelistingRemark());
                mdmProduct.setShelfStatusNotes(needsRequest.getEvaluationRemark());
            }
            updateProductList.add(mdmProduct);
            //插入商品调价记录
            adjustAuditPriceLog(queryMap, mdmProduct, insertBatchLogList);
        }
    }

    public void checkData(List<AdjustBatch> adjustBatchList) {
        List<String> adjustBatchCodes = adjustBatchList.stream().map(AdjustBatch::getBatchCode).collect(Collectors.toList());
        int errDataNum = adjustNeedsRequestMapper.selectCount(Wrappers.lambdaQuery(AdjustNeedsRequest.class)
                //调价批次号
                .in(AdjustNeedsRequest::getAdjustBatchCode, adjustBatchCodes)
                //上架
                .eq(AdjustNeedsRequest::getEvaluationState, StandardCommodityConstant.PUT_ON_SHELF)
                .and(w -> {
                    w.eq(AdjustNeedsRequest::getMdmAdjustFlag, WhetherEnum.YES.getCode())
                            .or()
                            .eq(AdjustNeedsRequest::getAlphaAdjustFlag, WhetherEnum.YES.getCode());
                })
        );
        if (errDataNum > 0) {
            throw new ValidateCodeException("调价商品还有待补充的26码或A码");
        }
    }

    public ProductBatchLog batchLogs(CnpcMdmProduct product, BatchLogtypeEnum type) {
        ProductBatchLog log = new ProductBatchLog();
        log.setMdmEsId(product.getId());
        //发布批次Code
        log.setPublishBatchCode(product.getPublishBatchCode());
        //评审批次code
        log.setEvaluationBatchCode(product.getEvaluationBatchCode());
        //调价批次Code
        log.setBatchCode(product.getAdjustBatchCode());
        log.setType(type.getCode());
        log.setPurchaseRecord(product.getPurchaseRecordCode());
        log.setAfterPrice(product.getStandardPrice());
        return log;
    }

    public List<CnpcMdmProduct> queryAllProduct(List<String> esIdList) {
        //获取es中商品信息
        int queryBatchSize = 5000;
        List<CnpcMdmProduct> queryAllProduct = new ArrayList<>(esIdList.size());
        for (int i = 0; i < esIdList.size(); i += queryBatchSize) {
            List<String> subList = esIdList.subList(i, Math.min(i + queryBatchSize, esIdList.size()));
            List<CnpcMdmProduct> esProductList = esCnpcMdmProductMapper.selectBatchIds(subList);
            queryAllProduct.addAll(esProductList);
        }
        return queryAllProduct;
    }

    public void adjustAuditPriceLog(Map<String, CnpcMdmProduct> queryMap, CnpcMdmProduct afterProduct, List<ProductBatchLog> insertBatchLogList) {
        CnpcMdmProduct beforeProduct = queryMap.get(afterProduct.getId());
        ProductBatchLog log = new ProductBatchLog();
        log.setMdmEsId(afterProduct.getId());
        //发布批次Code
        log.setPublishBatchCode(afterProduct.getPublishBatchCode());
        //评审批次code
        log.setEvaluationBatchCode(afterProduct.getEvaluationBatchCode());
        //调价批次Code
        log.setBatchCode(afterProduct.getAdjustBatchCode());
        log.setType(BatchLogtypeEnum.ADJUST.getCode());
        if (null != beforeProduct) {
            log.setPurchaseRecord(beforeProduct.getPurchaseRecordCode());
            log.setBeforePrice(beforeProduct.getStandardPrice());
        }
        //设置调价后价格
        log.setAfterPrice(afterProduct.getStandardPrice());
        insertBatchLogList.add(log);
    }

    public void setSubmitUnitInfo(CnpcMdmProduct product, Long requestId) {
        List<Long> queryIds = new ArrayList<>();
        queryIds.add(requestId);
        List<NeedsRequestMerge> list = needsRequestMergeMapper.selectAllMergedId(queryIds, Arrays.asList(MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),
                MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()));
        List<Long> requestIds = list.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
        requestIds.add(requestId);
        requestIds = requestIds.stream().distinct().collect(Collectors.toList());
        List<NeedsRequest> requestList = needsRequestMapper.selectList(Wrappers.lambdaQuery(NeedsRequest.class).in(NeedsRequest::getId, requestIds));
        List<Integer> deptIds = requestList.stream().map(NeedsRequest::getDeptId).distinct().collect(Collectors.toList());
        List<SubmitDeptVO> submitDeptList = remoteDeptService.getSubmittingUnit(deptIds, SecurityConstants.FROM_IN).getData();
        List<Integer> submitDeptIds = submitDeptList.stream().map(SubmitDeptVO::getDeptId).collect(Collectors.toList());
        List<DepartmentMap> departmentMapList = remoteDepartmentMapService.getDepartmentMapList(submitDeptIds, SecurityConstants.FROM_IN).getData();
        if (CollectionUtil.isNotEmpty(departmentMapList)) {
            product.setSubmitUnitCode(departmentMapList.stream()
                    .filter(Objects::nonNull)
                    .map(DepartmentMap::getRelatedCode)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("|")));
            product.setSubmitUnitName(departmentMapList.stream()
                    .filter(Objects::nonNull)
                    .map(DepartmentMap::getDeptAbbreviationName)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("|")));
        }
    }
}
