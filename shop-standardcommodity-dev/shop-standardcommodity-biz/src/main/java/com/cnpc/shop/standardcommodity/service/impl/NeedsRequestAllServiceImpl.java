package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.constant.OperationBatchConstant;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestQueryDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequestall.NeedsRequestAllMergeQuery;
import com.cnpc.shop.standardcommodity.dto.needsrequestall.NeedsRequestAllQuery;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.service.NeedsRequestAllService;
import com.cnpc.shop.standardcommodity.util.ProdInfoUtils;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequestall.NeedsRequestAllExportVO;
import com.cnpc.shop.standardcommodity.vo.operationpre.PreAuditExportVO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 获取用户角色
 *
 * @author yangmingquan
 * @date 2025-06-10 16:27:50
 */
@Service
@AllArgsConstructor
@Slf4j
public class NeedsRequestAllServiceImpl implements NeedsRequestAllService {

    private final NeedsRequestMapper needsRequestMapper;
    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;
    private final NeedsRequestMergeMapper needsRequestMergeMapper;
    private final OperationBatchMapper operationBatchMapper;
    private final AuditReferencePriceMapper auditReferencePriceMapper;

    @Override
    public IPage<NeedsRequestListVO> getNeedsRequestPage(Page<NeedsRequestListVO> page, NeedsRequestAllQuery query) {
        //查询
        if (StringUtils.isNotBlank(query.getPurchaseRecord())) {
            NeedsRequest needsRequest = needsRequestMapper.selectOne(Wrappers.<NeedsRequest>lambdaQuery()
                    .eq(NeedsRequest::getPurchaseRecord, query.getPurchaseRecord())
            );
            if (needsRequest == null) {
                return page;
            }
            List<NeedsRequestMerge> merges = needsRequestMergeMapper.getFinalMainById(needsRequest.getId());
            if (!merges.isEmpty()) {
                query.setRequestIds(merges.stream().map(NeedsRequestMerge::getMainNeedRequestId).collect(Collectors.toList()));
                query.setPurchaseRecord(null);
            }
        }
        String[] eqRecordAuditStateArr = new String[]{};
        String[] eqStatuses = new String[]{};
        //如果要查询的审核状态不为空
        if (StringUtils.isNotBlank(query.getPhaseType())) {
            switch (query.getPhaseType()) {
                //品类组主审阶段
                case "0":
                    if (ObjectUtil.isEmpty(query.getEqRecordAuditStates())) {
                        eqRecordAuditStateArr = new String[]{NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode(),
                                //品类组初审
                                NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(),
                                NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_REJECT.getCode(),
                                NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN.getCode(),
                                //品类组复核
                                NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_PASS.getCode(),
                                NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode(),
                                //品类组备审
                                NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT.getCode(),
                                //运营
                                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode(),
                                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode(),
                                //组长单位
                                NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),
                                //物装部
                                NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode(),
                                NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(),
                        };
                        query.setEqRecordAuditStates(Arrays.asList(eqRecordAuditStateArr));
                    }
                    //局级单位审核通过
                    query.setRegulationsReviewState(NeedRequestLevelAuditEnum.PASSED.getCode());
                    break;
                //品类组备审阶段
                case "1":
                    eqStatuses = new String[]{
                            //品类组复核
                            NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(),
                            NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT.getCode(),
                            NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_UN_PASS.getCode(),
                    };
                    query.setEqStatuses(Arrays.asList(eqStatuses));
                    query.setUndertakerPreReviewLevel(3);
                    break;
                //商品标准化阶段
                case "2":
                    //当前审批记录状态
                    eqStatuses = new String[]{
                            //品类组
                            NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(),
                            //运营初审
                            NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(),
                            NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REJECT.getCode(),
                            NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode(),
                            //运营复核
                            NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
                            NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(),
                            NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode(),
                    };
                    //审核状态
                    query.setEqStatuses(Arrays.asList(eqStatuses));
                    query.setUndertakerPreReviewState(NeedRequestLevelAuditEnum.PASSED.getCode());
                    break;
                //组长单位审核阶段
                case "3":
                    eqStatuses = new String[]{
                            //组长单位
                            NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                            NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),
                    };
                    query.setEqStatuses(Arrays.asList(eqStatuses));
                    break;
                //工程和物装管理部审核阶段
                case "4":
                    //查询所有待开始的评审
                    List<OperationBatch> batchList = operationBatchMapper.selectList(Wrappers.<OperationBatch>lambdaQuery()
                            .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                            .eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_NOT_STARTED.getCode())
                    );
                    if (batchList.isEmpty()) {
                        return page;
                    } else {
                        //设置评审批次号
                        query.setEvaluationBatchCodeList(batchList.stream().map(OperationBatch::getBatchCode).collect(Collectors.toList()));
                    }
                    if (ObjectUtil.isEmpty(query.getEqRecordAuditStates())) {
                        String[] equipmentApprovedArr = new String[]{
                                EquipmentApprovedStatusEnum.APPROVE.getCode(),
                                EquipmentApprovedStatusEnum.REJECT.getCode(),
                                EquipmentApprovedStatusEnum.NOT_REVIEW.getCode(),
                        };
                        //设置物装部状态列表
                        query.setEquipmentApprovedList(Arrays.asList(equipmentApprovedArr));
                    } else {
                        query.setEquipmentApprovedList(query.getEqRecordAuditStates());
                        query.setEqRecordAuditStates(null);
                    }
                    break;
                //管理小组评审阶段
                case "5":
                    //查询所有待开始的评审
                    List<OperationBatch> completeBatchList = operationBatchMapper.selectList(Wrappers.<OperationBatch>lambdaQuery()
                            .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                            .eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_COMPLETED.getCode())
                    );
                    if (completeBatchList.isEmpty()) {
                        return page;
                    } else {
                        //设置评审批次号
                        query.setEvaluationBatchCodeList(completeBatchList.stream().map(OperationBatch::getBatchCode).collect(Collectors.toList()));
                    }
                    if (ObjectUtil.isEmpty(query.getEqRecordAuditStates())) {
                        String[] evaluationStateArr = new String[]{
                                EvaluationStateEnum.UNDERWAY.getCode(),
                                EvaluationStateEnum.PASS.getCode(),
                                EvaluationStateEnum.QUESTION.getCode(),
                        };
                        query.setEvaluationStateList(Arrays.asList(evaluationStateArr));
                    } else {
                        query.setEvaluationStateList(query.getEqRecordAuditStates());
                        query.setEqRecordAuditStates(null);
                    }

                    break;
                //商品公示阶段
                case "6":
                    if (ObjectUtil.isEmpty(query.getEqRecordAuditStates())) {
                        eqRecordAuditStateArr = new String[]{
                                NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode(),
                                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),
                                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                        };
                        query.setEqRecordAuditStates(Arrays.asList(eqRecordAuditStateArr));
                    }
                    break;
                default:
                    break;
            }
        }
        IPage<NeedsRequestListVO> needsRequestPage = needsRequestMapper.getNeedsRequestAllPage(page, query);
        addProduct(needsRequestPage);
        updateState(needsRequestPage.getRecords());
        return needsRequestPage;
    }

    public void updateState(List<NeedsRequestListVO> needsRequests) {
        for (NeedsRequestListVO needsRequest : needsRequests) {
            String nextAuditMsg = "";
            //用户最新一条审核记录是【采购品类初审通过】，需要判断
            if (NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode().equals(needsRequest.getRecordAuditState())) {
                //待组长单位审核
                if (NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode().equals(needsRequest.getSubmitState())) {
                    nextAuditMsg = "待组长单位处理";
                }
                //待工装部处理
                else if (NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode().equals(needsRequest.getSubmitState())) {
                    nextAuditMsg = "待工装部处理";
                }
                //待品类组复核
                else if (2 == needsRequest.getUndertakerPreReviewLevel()) {
                    nextAuditMsg = "待品类组复核";
                }
                //待品类组备审
                else if (3 == needsRequest.getUndertakerPreReviewLevel() && NeedRequestLevelAuditEnum.UNAUDITED.getCode().equals(needsRequest.getUndertakerPreReviewState())) {
                    nextAuditMsg = "待品类组备审";
                }
                //待品类组备审
                else if (3 == needsRequest.getUndertakerPreReviewLevel() && NeedRequestLevelAuditEnum.PASSED.getCode().equals(needsRequest.getUndertakerPreReviewState())) {
                    nextAuditMsg = "待运营初审处理";
                }
                //待运营复核处理
                else if (NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode().equals(needsRequest.getSubmitState())) {
                    nextAuditMsg = "待运营复核处理";
                }
            }
            needsRequest.setNextAuditMsg(nextAuditMsg);
            if (StringUtils.isBlank(needsRequest.getRecordAuditState())) {
                needsRequest.setRecordAuditState(needsRequest.getSubmitState());
            }
        }
    }

    @Override
    public R<Page<NeedsRequestListVO>> mergeList(Page<NeedsRequestListVO> page, NeedsRequestAllMergeQuery query) {
        List<NeedsRequestMerge> mergeList = needsRequestMergeMapper.selectAllMergedId(Collections.singletonList(query.getNeedsRequestId()), null);
        if (mergeList.isEmpty()) {
            return R.ok();
        }
        //查询被合并数据
        NeedsRequestQueryDTO mergeQuery = new NeedsRequestQueryDTO();
        List<Long> ids = mergeList.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
        mergeQuery.setIds(ids);
        Page<NeedsRequestListVO> needsRequestPage = needsRequestMapper.getUnGroupPage(page, mergeQuery);
        addProduct(needsRequestPage);
        return R.ok(needsRequestPage);
    }

    public void addProduct(IPage<NeedsRequestListVO> needsRequestPage) {
        //查询商品信息
        List<Long> preIds = needsRequestPage.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>();
        if (!preIds.isEmpty()) {
            List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                    .in(NeedsRequestThirdProduct::getNeedsRequestId, preIds));
            if (!products.isEmpty()) {
                map = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
            }
        }
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        //处理
        needsRequestPage.convert(e -> {
            if (productMap.get(e.getId()) != null) {//设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            return e;
        });
    }


    @Override
    public void export(NeedsRequestAllQuery query, HttpServletRequest req, HttpServletResponse resp) {
        IPage<NeedsRequestListVO> page = getNeedsRequestPage(new Page<>(-1, -1), query);
        List<NeedsRequestAllExportVO> result = new ArrayList<>();
        List<Long> needRequestIdList = page.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());
        Map<Long, AuditReferencePrice> priceMap = getpriceMap(needRequestIdList);
        for (NeedsRequestListVO needsRequestVO : page.getRecords()) {
            NeedsRequestAllExportVO exportVO = new NeedsRequestAllExportVO();
            BeanUtil.copyProperties(needsRequestVO, exportVO);
            //物料描述为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
            String materialDescription = getDescription(needsRequestVO);
            exportVO.setProdInfoDescription(materialDescription);
            exportVO.setReferenceGoodsLink(needsRequestVO.getLink());
            exportVO.setRecordAuditState(NeedRequestAuditEnum.getDescByCode(needsRequestVO.getRecordAuditState()));
            AuditReferencePrice referencePrice = priceMap.get(needsRequestVO.getId());
            //如果组长单位选择基准价商品，则在导出时加上
            if (referencePrice != null) {
                exportVO.setPricingUrl(referencePrice.getPricingUrl());
                exportVO.setSuggestBasePrice(ObjectUtil.isNotNull(referencePrice.getProductPrice()) ? referencePrice.getProductPrice().setScale(2, RoundingMode.HALF_UP) : null);
            }
            exportVO.setBasePrice(ObjectUtil.isNotNull(needsRequestVO.getBasePrice()) ? needsRequestVO.getBasePrice().setScale(2, RoundingMode.HALF_UP) : null);
            result.add(exportVO);
        }
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, "提报信息.xlsx")) {
            EasyExcelFactory.write(outputStream, NeedsRequestAllExportVO.class)
                    .excelType(ExcelTypeEnum.XLSX).sheet("sheet")
                    .doWrite(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    public String getDescription(NeedsRequestListVO needsRequestVO) {
        NeedsRequest needsRequest = new NeedsRequest();
        BeanUtil.copyProperties(needsRequestVO, needsRequest);
        return ProdInfoUtils.getProdInfoDescription(needsRequest);
    }


    public Map<Long, AuditReferencePrice> getpriceMap(List<Long> needRequestIdList) {
        //查询关联价格链接
        List<AuditReferencePrice> priceList = auditReferencePriceMapper.selectList(Wrappers.<AuditReferencePrice>lambdaQuery()
                .eq(AuditReferencePrice::getTeamLeaderSelected, StandardCommodityConstant.TEAM_LEADER_SELECTED_YES)
                .in(AuditReferencePrice::getNeedRequestId, needRequestIdList)
        );
        Map<Long, AuditReferencePrice> priceMap = new HashMap<>(priceList.size());
        if (CollUtil.isNotEmpty(priceList)) {
            priceMap = priceList.stream().collect(Collectors.toMap(AuditReferencePrice::getNeedRequestId, Function.identity(), (o1, o2) -> o1));
        }
        return priceMap;
    }
}
