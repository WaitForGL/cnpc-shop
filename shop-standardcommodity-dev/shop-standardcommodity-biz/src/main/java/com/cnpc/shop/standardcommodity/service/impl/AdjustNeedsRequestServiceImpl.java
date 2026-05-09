package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.admin.api.vo.SubmitDeptVO;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.mdgcode.api.feign.RemoteCategoryService;
import com.cnpc.shop.mdgcode.api.feign.RemoteMdmCategoryService;
import com.cnpc.shop.mdgcode.api.feign.mapping.RemoteUserMdmMapService;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCatVO;
import com.cnpc.shop.purchaseorder.api.feign.RemoteDepartmentMapService;
import com.cnpc.shop.purchaseorder.entity.DepartmentMap;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.InitialReviewRejectedDTO;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustManagemenGoodsDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustNeedsRequestAddDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustOperationApproveDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustOperationReviewDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustRequestMakeUpCodeDTO;
import com.cnpc.shop.standardcommodity.dto.productoperationaudit.OperationApproveDTO;
import com.cnpc.shop.standardcommodity.dto.productoperationaudit.OperationSendBackDTO;
import com.cnpc.shop.standardcommodity.dto.teamleader.TeamLeaderUnitAuditDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.entity.es.CnpcMdmProduct;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustBatchStateEnum;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustNeedRequestEnum;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustProcessAuditRecordTableEnum;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcMdmProductMapper;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.query.adjust.AdjustOperationProductQuery;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.util.CompareAdjustObjUtil;
import com.cnpc.shop.standardcommodity.util.CompareEdit;
import com.cnpc.shop.standardcommodity.util.FillRequestDTOUtil;
import com.cnpc.shop.standardcommodity.util.ProdInfoUtils;
import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustNeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustNeedsRequestVO;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustTeamUnitAuditVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequestlog.RequestEditInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 采购申请表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdjustNeedsRequestServiceImpl extends ServiceImpl<AdjustNeedsRequestMapper, AdjustNeedsRequest> implements AdjustNeedsRequestService {

    private final AdjustBatchMapper adjustBatchMapper;
    private final NeedsRequestMapper needsRequestMapper;
    private final AdjustNeedsRequestMapper adjustNeedsRequestMapper;
    private final UserRoleService userRoleService;
    private final NeedsRequestSummaryConfigMapper needsRequestSummaryConfigMapper;
    private final RemoteUserMdmMapService remoteUserMdmMapService;
    private final AdjustNeedsRequestMdgAttrMapper adjustNeedsRequestMdgAttrMapper;
    private final AdjustAuditReferencePriceMapper adjustAuditReferencePriceMapper;
    private final RemoteCategoryService remoteCategoryService;
    private final RemoteMdmCategoryService remoteMdmCategoryService;
    private final PricingFormulaTemplateService pricingFormulaTemplateService;
    private final AdjustNeedsRequestThirdProductMapper adjustNeedsRequestThirdProductMapper;
    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;
    private final AdjustNeedsRequestEditLogService adjustNeedsRequestEditLogService;
    private final AdjustProcessAuditRecordService adjustProcessAuditRecordService;
    private static final String MSG_DATA_EXPIRE = "数据不是最新，请刷新后重试!";
    private final AdjustEvaluationReviewRecordService adjustEvaluationReviewRecordService;
    private final AdjustNeedsRequestEditLogService adjustNeedsEditLogService;
    private final EsCnpcMdmProductMapper esCnpcMdmProductMapper;
    private final ProductBatchLogService productBatchLogService;
    private final OperationAuditMapper operationAuditMapper;
    private final AuditReferencePriceMapper auditReferencePriceMapper;
    private final OperationBatchMapper operationBatchMapper;
    private final NeedsRequestMergeMapper needsRequestMergeMapper;
    private final RemoteDeptService remoteDeptService;
    private final RemoteDepartmentMapService remoteDepartmentMapService;

    @Override
    public AdjustNeedsRequestVO getAdjustNeedsRequestById(Long id) {
        AdjustNeedsRequest current = adjustNeedsRequestMapper.selectById(id);
        if (current == null) {
            return null;
        }
        AdjustNeedsRequestVO requestVO = new AdjustNeedsRequestVO();
        BeanUtil.copyProperties(current, requestVO);
        List<AdjustNeedsRequestMdgAttr> attrs = adjustNeedsRequestMdgAttrMapper.selectList(Wrappers.<AdjustNeedsRequestMdgAttr>lambdaQuery()
                .eq(AdjustNeedsRequestMdgAttr::getNeedsRequestId, id)
                .orderByAsc(AdjustNeedsRequestMdgAttr::getAttrLevel)
        );
        requestVO.setMdgAttributiveValueMemberList(attrs);
        //参考价格列表
        List<AdjustAuditReferencePrice> auditReferencePrices = adjustAuditReferencePriceMapper.selectList(Wrappers.<AdjustAuditReferencePrice>lambdaQuery()
                .eq(AdjustAuditReferencePrice::getNeedRequestId, id)
                .orderByAsc(AdjustAuditReferencePrice::getSort)
        );
        requestVO.setAuditReferencePrices(auditReferencePrices);
        return requestVO;
    }

    @Override
    public IPage<AdjustNeedsRequestListVO> getNeedsRequestPage(Page<AdjustNeedsRequest> page, AdjustOperationProductQuery query) {
        IPage<AdjustNeedsRequestListVO> requestPage = getNeedsRequest(page, query);
        //查询商品信息
        List<Long> reqIds = requestPage.getRecords().stream().map(AdjustNeedsRequestListVO::getId).collect(Collectors.toList());
        Map<Long, AdjustNeedsRequestThirdProduct> map = new HashMap<>(32);
        Map<Long, NeedsRequestThirdProduct> mapN = new HashMap<>(32);
        if (!reqIds.isEmpty()) {
            if("5".equals(query.getPageType())){
                List<NeedsRequestThirdProduct> productNs = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                        .in(NeedsRequestThirdProduct::getNeedsRequestId, reqIds));
                if (!productNs.isEmpty()) {
                    mapN = productNs.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
                }
            }else {
                List<AdjustNeedsRequestThirdProduct> products = adjustNeedsRequestThirdProductMapper.selectList(Wrappers.<AdjustNeedsRequestThirdProduct>lambdaQuery()
                        .in(AdjustNeedsRequestThirdProduct::getNeedsRequestId, reqIds));
                if (!products.isEmpty()) {
                    map = products.stream().collect(Collectors.toMap(AdjustNeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
                }
            }
        }
        //查询批次信息
        List<String> adjustBatchCodes = requestPage.getRecords().stream().map(AdjustNeedsRequestListVO::getAdjustBatchCode).filter(CharSequenceUtil::isNotBlank).collect(Collectors.toList());
        Map<String, AdjustBatch> batchMap = new HashMap<>(16);
        if (!adjustBatchCodes.isEmpty()) {
            List<AdjustBatch> adjustBatchList = adjustBatchMapper.selectList(Wrappers.<AdjustBatch>lambdaQuery()
                    .in(AdjustBatch::getBatchCode, adjustBatchCodes)
            );
            if (!adjustBatchList.isEmpty()) {
                batchMap = adjustBatchList.stream().collect(Collectors.toMap(AdjustBatch::getBatchCode, Function.identity()));
            }
        }
        //查询商品信息
        Map<Long, List<AdjustEvaluationReviewRecord>> reviewRecordMap = new HashMap<>(64);
        // 下架数据单独处理
        if (!reqIds.isEmpty() && "evaluationBatchProduct".equals(query.getPageType())) {
            List<AdjustEvaluationReviewRecord> evaluationReviewRecords = adjustEvaluationReviewRecordService.list(Wrappers.<AdjustEvaluationReviewRecord>lambdaQuery()
                            .eq(AdjustEvaluationReviewRecord::getEvaluationBatchCode, query.getEvaluationBatchCode())
                            //暂不过滤存疑类型
//                    .eq(EvaluationReviewRecord::getAuditState,ReviewRecordStateEnum.STATE_DOUBT.getCode())
                            .in(AdjustEvaluationReviewRecord::getNeedRequestId, reqIds)
            );
            if (!evaluationReviewRecords.isEmpty()) {
                reviewRecordMap = evaluationReviewRecords.stream().collect(Collectors.groupingBy(AdjustEvaluationReviewRecord::getNeedRequestId));
            }
        }
        Map<Long, AdjustNeedsRequestThirdProduct> productMap = map;
        Map<Long, NeedsRequestThirdProduct> productMapN = mapN;
        Map<Long, List<AdjustEvaluationReviewRecord>> reviewRecordMapFinal = reviewRecordMap;
        Map<String, AdjustBatch> finalBatchMap = batchMap;
        //处理
        return requestPage.convert(e -> {
            //判断是否为需求提报的三方商品
            if("5".equals(query.getPageType())){
                if (productMapN.get(e.getId()) != null) {
                    //设置商品属性
                    NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                    BeanUtil.copyProperties(productMapN.get(e.getId()), productListVO);
                    e.setNeedsRequestThirdProductListVO(productListVO);
                }
            }else {
                if (productMap.get(e.getId()) != null) {
                    //设置商品属性
                    NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                    BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                    e.setNeedsRequestThirdProductListVO(productListVO);
                }
            }
            if (reviewRecordMapFinal.get(e.getId()) != null) {
                //存疑记录
                e.setEvaluationReviewRecords(reviewRecordMapFinal.get(e.getId()));
            }
            AdjustBatch adjustBatch = finalBatchMap.get(e.getAdjustBatchCode());
            if (ObjectUtil.isNotNull(adjustBatch)) {
                e.setAdjustBatch(adjustBatch);
            }
            return e;
        });
    }

    @Override
    public AdjustTeamUnitAuditVO getAdjustTeamUnitAuditStatistic(AdjustOperationProductQuery query) {
        //初始化查询条件
        LambdaQueryWrapper<AdjustNeedsRequest> queryWrapper = initNeedsRequestWrapper(query);
        LambdaQueryWrapper<AdjustNeedsRequest> queryWrapperF = queryWrapper.clone();
        LambdaQueryWrapper<AdjustNeedsRequest> queryWrapperS = queryWrapper.clone();
        String[] auditStates = null;
        //待审核
        auditStates = new String[]{AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode()};
        int pendingReviewCount = adjustNeedsRequestMapper.selectCount(queryWrapper
                .in(AdjustNeedsRequest::getSubmitState, auditStates)
                .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
        //已审核
        //设置审核状态
        auditStates = new String[]{
                AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                AdjustNeedRequestEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                AdjustNeedRequestEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                AdjustNeedRequestEnum.HEADQUARTERS_STATE_CONFIRM.getCode(),
        };
        int reviewedCount = adjustNeedsRequestMapper.selectCount(queryWrapperF
                .in(AdjustNeedsRequest::getSubmitState, auditStates)
                .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
        //未提交
        auditStates = new String[]{
                AdjustNeedRequestEnum.STATE_UNCOMMITTED.getCode(),
                AdjustNeedRequestEnum.STATE_PENDING.getCode(),
                AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(),
                AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),
        };
        int unSubmittedCount = adjustNeedsRequestMapper.selectCount(queryWrapperS
                .in(AdjustNeedsRequest::getSubmitState, auditStates)
                .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));

        AdjustTeamUnitAuditVO auditVo = new AdjustTeamUnitAuditVO();
        auditVo.setPendingReviewCount(pendingReviewCount);
        auditVo.setReviewedCount(reviewedCount);
        auditVo.setUnSubmittedCount(unSubmittedCount);
        return auditVo;
    }

    public IPage<AdjustNeedsRequestListVO> getNeedsRequest(Page<AdjustNeedsRequest> page, AdjustOperationProductQuery query) {
        Page<AdjustNeedsRequest> requestPage = null;
        String[] auditStates = null;
        //初始化查询条件
        LambdaQueryWrapper<AdjustNeedsRequest> queryWrapper = initNeedsRequestWrapper(query);
        //需求提报待补充 A码 26码
        if("5".equals(query.getPageType())) {
            return adjustNeedsRequestMapper.getNeedsRequestEncodingPage(page, query);
        }
        switch (query.getPageType()) {
            case "0":
                // 待审核
                userCheckMdmCodes(query);
                //设置审核状态
                auditStates = new String[]{AdjustNeedRequestEnum.STATE_UNCOMMITTED.getCode()};
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .in(AdjustNeedsRequest::getSubmitState, auditStates)
                        .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                        .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
                break;
            case "1":
                // 审核通过(电商运营专员已通过)
                userCheckMdmCodes(query);
                //设置审核状态
                auditStates = new String[]{
                        AdjustNeedRequestEnum.STATE_PENDING.getCode(),
                        AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                        AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
                        AdjustNeedRequestEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                        AdjustNeedRequestEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                        AdjustNeedRequestEnum.HEADQUARTERS_STATE_CONFIRM.getCode(),
                };
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .in(AdjustNeedsRequest::getSubmitState, auditStates)
                        .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                        .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
                break;
            case "3":
                // 驳回
                userCheckMdmCodes(query);
                //设置审核状态
                auditStates = new String[]{
                        AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(),
                        AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),
                };
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .in(AdjustNeedsRequest::getSubmitState, auditStates)
                        .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                        .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
                break;
            case "4":
                // 发布待确认 需要补充A码 26码
                userCheckMdmCodes(query);
                //设置审核状态
                auditStates = new String[]{AdjustNeedRequestEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode()};
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .in(AdjustNeedsRequest::getSubmitState, auditStates)
                        .and(wq -> wq.eq(AdjustNeedsRequest::getMdmAdjustFlag, StandardCommodityConstant.CODE_ADJUST_FLAG_YES)
                                .or().eq(AdjustNeedsRequest::getAlphaAdjustFlag, StandardCommodityConstant.CODE_ADJUST_FLAG_YES))
                        .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                        .eq(AdjustNeedsRequest::getEvaluationState, "1")
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode())
                );
                if (CollUtil.isNotEmpty(requestPage.getRecords())) {
                    requestPage.getRecords().forEach(r -> r.setOperationShelfState(r.getEvaluationState()));
                }
                break;
            case "20":
                // 待复审
                //设置审核状态
                auditStates = new String[]{AdjustNeedRequestEnum.STATE_PENDING.getCode()};
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .in(AdjustNeedsRequest::getSubmitState, auditStates)
                        .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                        .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
                break;
            case "21":
                // 复审通过
                //设置审核状态
                auditStates = new String[]{
                        AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                        AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
//                        AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(),
                        AdjustNeedRequestEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                        AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),
                        AdjustNeedRequestEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                        AdjustNeedRequestEnum.HEADQUARTERS_STATE_CONFIRM.getCode(),
                        AdjustNeedRequestEnum.HEADQUARTERS_STATE_RETURN.getCode(),
                };
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .in(AdjustNeedsRequest::getSubmitState, auditStates)
                        .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                        .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
                break;
            case "22":
                // 复审驳回
                //设置审核状态
                auditStates = new String[]{AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode()};
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .in(AdjustNeedsRequest::getSubmitState, auditStates)
                        .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                        .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
                break;
            case "36":
                // 组长单位待审核（运营复审通过）
                //设置审核状态
                auditStates = new String[]{AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode()};
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .in(AdjustNeedsRequest::getSubmitState, auditStates)
                        .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                        .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
                break;
            case "33":
                // 组长单位审核通过
                //设置审核状态
                auditStates = new String[]{
                        AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                        AdjustNeedRequestEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                        AdjustNeedRequestEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                        AdjustNeedRequestEnum.HEADQUARTERS_STATE_CONFIRM.getCode(),
                };
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .in(AdjustNeedsRequest::getSubmitState, auditStates)
                        .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                        .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
                break;
            case "35":
                // 组长单位审核驳回
                //设置审核状态
                auditStates = new String[]{
                        AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),
                };
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .in(AdjustNeedsRequest::getSubmitState, auditStates)
                        .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                        .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
                break;
            case "100":
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode()));
                break;
            // 组长单位创建评审选择商品
            case "pendingEvaluation":
                // 待审核
                userCheckMdmCodes(query);
                //设置审核状态
                auditStates = new String[]{AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode()};
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                        .in(AdjustNeedsRequest::getSubmitState, auditStates)
                        .in(CollUtil.isNotEmpty(query.getOwnMdmCodes()), AdjustNeedsRequest::getMdmCatCode, query.getOwnMdmCodes())
                        .in(CollectionUtils.isNotEmpty(query.getRequestIds()), AdjustNeedsRequest::getId, query.getRequestIds())
                        .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                        .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode())
                        .and(o ->
                                o.isNull(AdjustNeedsRequest::getEvaluationBatchCode).or().eq(AdjustNeedsRequest::getEvaluationBatchCode, "")
                        )
                        .and(o ->
                                o.isNull(AdjustNeedsRequest::getEvaluationBatchName).or().eq(AdjustNeedsRequest::getEvaluationBatchName, "")
                        )
                );
                break;
            // 查看评审批次下的商品
            case "evaluationBatchProduct":
                if (StringUtils.isBlank(query.getEvaluationBatchCode())) {
                    throw new ValidateCodeException("评审批次号不能为空！");
                }
                if (StringUtils.isBlank(query.getEvaluationState())) {
                    throw new ValidateCodeException("评审上下架状态参数不能为空！");
                }
                List<String> roleCodes = userRoleService.getRoleCodes();
                // 如果是管理小组，则显示当前用户的评审信息
                if (roleCodes.contains(StandardCommodityConstant.ROLE_MANAGEMENT_TEAM)) {
                    List<AdjustManagemenGoodsDTO> adjustEvaluationAuditDtos = adjustEvaluationReviewRecordService.queryManagemenGoods(query.getEvaluationBatchCode(), query.getEvaluationState(), SecurityUtils.getUser().getUsername());
                    if (CollectionUtils.isNotEmpty(adjustEvaluationAuditDtos)) {
                        List<Long> ids = adjustEvaluationAuditDtos.stream().filter(o -> query.getEvaluationState().equals(o.getEvaluationState())).map(AdjustManagemenGoodsDTO::getId).distinct().collect(Collectors.toList());
                        if (CollectionUtils.isNotEmpty(ids)) {
                            Map<Long, AdjustManagemenGoodsDTO> managemenGoodsDtoMap = adjustEvaluationAuditDtos.stream().collect(Collectors.toMap(AdjustManagemenGoodsDTO::getId, o -> o));
                            requestPage = adjustNeedsRequestMapper.selectPage(page, Wrappers.<AdjustNeedsRequest>lambdaQuery()
                                    .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                                    .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode())
                                    .in(AdjustNeedsRequest::getId, ids)
                                    .eq(AdjustNeedsRequest::getEvaluationBatchCode, query.getEvaluationBatchCode())
                            );
                            requestPage.getRecords().forEach(r -> {
                                if (managemenGoodsDtoMap.containsKey(r.getId())) {
                                    AdjustManagemenGoodsDTO dto = managemenGoodsDtoMap.get(r.getId());
                                    r.setEvaluationState(dto.getEvaluationState());
                                    r.setEvaluationRemark(dto.getEvaluationRemark());
                                    r.setEvaluationDelistingRemark(dto.getEvaluationDelistingRemark());
                                    r.setEvaluationTime(dto.getEvaluationTime());
                                }
                            });
                        }
                    }
                } else {
                    requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                            .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                            .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode())
                            .eq(AdjustNeedsRequest::getEvaluationBatchCode, query.getEvaluationBatchCode())
                            .eq(AdjustNeedsRequest::getEvaluationState, query.getEvaluationState())
                    );
                }
                if (null == requestPage) {
                    requestPage = new Page<>();
                }
                break;
            // 查看调价批次下的商品
            case "adjustBatch":
                if (StringUtils.isBlank(query.getAdjustBatchCode())) {
                    throw new ValidateCodeException("调价批次不能为空！");
                }
                requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                                .in(CollectionUtils.isNotEmpty(query.getRequestIds()), AdjustNeedsRequest::getId, query.getRequestIds())
                                .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                                .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode())
                                .eq(AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode())
                );
                break;
            default:
                throw new ValidateCodeException("分页类型参数不能为空！");
        }
        return requestPage.convert(r -> {
            AdjustNeedsRequestListVO needsRequestListVO = new AdjustNeedsRequestListVO();
            BeanUtil.copyProperties(r, needsRequestListVO);
            return needsRequestListVO;
        });
    }

    private LambdaQueryWrapper<AdjustNeedsRequest> initNeedsRequestWrapper(AdjustOperationProductQuery query) {
        LambdaQueryWrapper<AdjustNeedsRequest> wrapper = new LambdaQueryWrapper<>();
        //品类编码
        List<String> mdgCodes = new ArrayList<>();
        if (CharSequenceUtil.isNotBlank(query.getMdmCodes())) {
            mdgCodes = new ArrayList<>(Arrays.asList(query.getMdmCodes().split(StrUtil.COMMA)));
        }
        //发布批次
        List<String> batchCodes = new ArrayList<>();
        if(CharSequenceUtil.isNotBlank(query.getPublishBatchCode())){
            List<AdjustBatch> batchList = adjustBatchMapper.selectList(Wrappers.<AdjustBatch>lambdaQuery()
                    .eq(AdjustBatch::getPublishBatchCode, query.getPublishBatchCode())
            );
            if(CollectionUtils.isNotEmpty(batchList)){
                batchCodes = batchList.stream().map(AdjustBatch::getBatchCode).distinct().collect(Collectors.toList());
            }
        }
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseRecord()), AdjustNeedsRequest::getPurchaseRecord, query.getPurchaseRecord())
                .eq(ObjectUtil.isNotNull(query.getDeptId()), AdjustNeedsRequest::getDeptId, query.getDeptId())
                .ge(ObjectUtil.isNotNull(query.getReporterSubmitDateStart()), AdjustNeedsRequest::getReporterSubmitDate, query.getReporterSubmitDateStart())
                .le(ObjectUtil.isNotNull(query.getReporterSubmitDateEnd()), AdjustNeedsRequest::getReporterSubmitDate, query.getReporterSubmitDateEnd())
                .ge(ObjectUtil.isNotNull(query.getUndertakerTimeStart()), AdjustNeedsRequest::getUndertakerTime, query.getUndertakerTimeStart())
                .le(ObjectUtil.isNotNull(query.getUndertakerTimeEnd()), AdjustNeedsRequest::getUndertakerTime, query.getUndertakerTimeEnd())
                .eq(CharSequenceUtil.isNotBlank(query.getAuditState()), AdjustNeedsRequest::getSubmitState, query.getAuditState())
                .eq(ObjectUtil.isNotNull(query.getUndertakerId()), AdjustNeedsRequest::getUndertakerId, query.getUndertakerId())
                .in(CollUtil.isNotEmpty(query.getRequestIds()), AdjustNeedsRequest::getId, query.getRequestIds())
                .eq(CharSequenceUtil.isNotBlank(query.getEvaluationState()), AdjustNeedsRequest::getEvaluationState, query.getEvaluationState())
                //品类
                .in(CollUtil.isNotEmpty(mdgCodes), AdjustNeedsRequest::getMdgCatCode, mdgCodes)
                //批次号
                .in(CollUtil.isNotEmpty(batchCodes), AdjustNeedsRequest::getAdjustBatchCode, batchCodes)
                //基本属性
                .like(CharSequenceUtil.isNotBlank(query.getThirdPartyProductBrand()), AdjustNeedsRequest::getThirdPartyProductBrand, query.getThirdPartyProductBrand())
                .eq(CharSequenceUtil.isNotBlank(query.getThirdPartyProductSource()), AdjustNeedsRequest::getThirdPartyProductSource, query.getThirdPartyProductSource())
                .eq(CharSequenceUtil.isNotBlank(query.getReferenceGoodsPlatform()), AdjustNeedsRequest::getReferenceGoodsPlatform, query.getReferenceGoodsPlatform())
                .eq(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsType()), AdjustNeedsRequest::getProdInfoGoodsType, query.getProdInfoGoodsType())
                .eq(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsTypeCode()), AdjustNeedsRequest::getProdInfoGoodsTypeCode, query.getProdInfoGoodsTypeCode())
                .eq(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsTypeName()), AdjustNeedsRequest::getProdInfoGoodsTypeName, query.getProdInfoGoodsTypeName())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoBarCode()), AdjustNeedsRequest::getProdInfoBarCode, query.getProdInfoBarCode())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoName()), AdjustNeedsRequest::getProdInfoName, query.getProdInfoName())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoBrand()), AdjustNeedsRequest::getProdInfoBrand, query.getProdInfoBrand())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoModel()), AdjustNeedsRequest::getProdInfoModel, query.getProdInfoModel())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoSpecifications()), AdjustNeedsRequest::getProdInfoSpecifications, query.getProdInfoSpecifications())
                .eq(CharSequenceUtil.isNotBlank(query.getProdInfoUnit()), AdjustNeedsRequest::getProdInfoUnit, query.getProdInfoUnit())
                //商品属性
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoPackingSize()), AdjustNeedsRequest::getProdInfoPackingSize, query.getProdInfoPackingSize())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoColor()), AdjustNeedsRequest::getProdInfoColor, query.getProdInfoColor())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoWeight()), AdjustNeedsRequest::getProdInfoWeight, query.getProdInfoWeight())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoMaterial()), AdjustNeedsRequest::getProdInfoMaterial, query.getProdInfoMaterial())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoPower()), AdjustNeedsRequest::getProdInfoPower, query.getProdInfoPower())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoVoltage()), AdjustNeedsRequest::getProdInfoVoltage, query.getProdInfoVoltage())
                .like(CharSequenceUtil.isNotBlank(query.getMdgCategoryAttributiveJson()), AdjustNeedsRequest::getMdgCategoryAttributiveJson, query.getMdgCategoryAttributiveJson())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoCapacity()), AdjustNeedsRequest::getProdInfoCapacity, query.getProdInfoCapacity())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoOtherRequirements()), AdjustNeedsRequest::getProdInfoOtherRequirements, query.getProdInfoOtherRequirements())
                .in(CollUtil.isNotEmpty(query.getRequestIds()), AdjustNeedsRequest::getId, query.getRequestIds())
                .orderByDesc(AdjustNeedsRequest::getCreatedTime)

        ;
        return wrapper;
    }

    /**
     * 校验用户权限
     *
     * @param query
     */
    public void userCheck(OperationProductQuery query) {
        List<String> roleCodes = userRoleService.getRoleCodes();
        //电商运营管理员  组长单位 管理小组 物装管理部
        if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_MANAGER)
                || roleCodes.contains(StandardCommodityConstant.ROLE_LEADER_UNIT)
                || roleCodes.contains(StandardCommodityConstant.ROLE_MANAGEMENT_TEAM)
                || roleCodes.contains(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT)
        ) {
            log.info("高级角色人员访问。{}", roleCodes);
        } else if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_CLERK)) {
            //电商运营专员
            query.setUndertakerId(SecurityUtils.getUser().getId());
        } else {
            throw new ValidateCodeException("权限不足!");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateNeedsRequestById(AdjustNeedsRequestAddDTO dto) {
        // 修改商品信息后 需要重新申请26码 ，将字段置空
        //比较A码与26码相关是否有变更
        setJson(dto);
        AdjustNeedsRequest current = this.baseMapper.selectById(dto.getId());
        String mdmAdjustFlag = CompareAdjustObjUtil.compareMdmObj(dto, current);
        String alphaAdjustFlag = CompareAdjustObjUtil.compareAlphaObj(dto, current);
        //当前状态已经是待调整时维持当前状态
        if("1".equals(current.getMdmAdjustFlag())){
            mdmAdjustFlag = "1";
        }
        if("1".equals(current.getAlphaAdjustFlag())){
            alphaAdjustFlag = "1";
        }
        dto.setMdmAdjustFlag(mdmAdjustFlag);
        dto.setAlphaAdjustFlag(alphaAdjustFlag);
        return updateRequest(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean approveRequest(AdjustOperationApproveDTO operationApproveDTO) {
        //采购管理员提交、复审驳回、组长单位驳回
        List<AdjustNeedsRequest> requestsUnAudit = adjustNeedsRequestMapper.selectList(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                .in(AdjustNeedsRequest::getId, operationApproveDTO.getNeedsRequestIds())
                .in(AdjustNeedsRequest::getSubmitState, AdjustNeedRequestEnum.STATE_UNCOMMITTED.getCode(),
                        AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(), AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode())
        );
        if (requestsUnAudit.isEmpty() || operationApproveDTO.getNeedsRequestIds().size() != requestsUnAudit.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        if (requestsUnAudit.stream().map(AdjustNeedsRequest::getSubmitState).collect(Collectors.toSet()).size() > 1) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //处理更新信息
        if(ObjectUtil.isNotEmpty(operationApproveDTO.getAdjustNeedsRequestAddDto())){
            updateRequest(operationApproveDTO.getAdjustNeedsRequestAddDto());
        }
        //校验商品在商品库、限制库存在
//        R<List<ProductInMdmInfoVO>> result = cnpcProductService.checkNeedsRequestHaveAudit(requestsUnAudit);
//        if (CommonConstants.SUCCESS != result.getCode()) {
//            return result;
//        }
//        needsRequestService.checkDataIntegrity(requestsUnAudit);
//        needsRequestService.checkDataMoney(requestsUnAudit);
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        List<AdjustProcessAuditRecord> recordList = new ArrayList<>();
        AdjustNeedRequestEnum defaultPassStatus = AdjustNeedRequestEnum.STATE_PENDING;
        for (AdjustNeedsRequest needsRequest : requestsUnAudit) {
            //保存审核记录
            AdjustProcessAuditRecord auditRecord = adjustProcessAuditRecordService.buildAuditRecord(needsRequest.getId(), NeedsRequestEditUserType.ROLE_OPERATION_CLERK.getDesc(),
                    AdjustProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), operationApproveDTO.getAuditRemark(),
                    defaultPassStatus.getCode(), defaultPassStatus.getDesc());
            recordList.add(auditRecord);
        }
        List<Long> updateIds = new ArrayList<>(operationApproveDTO.getNeedsRequestIds());
        //通过
        int num = adjustNeedsRequestMapper.update(null, Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                .set(AdjustNeedsRequest::getSubmitState, defaultPassStatus.getCode())
                .set(AdjustNeedsRequest::getUpdatedTime, LocalDateTime.now())
                .set(AdjustNeedsRequest::getOperationRemark, operationApproveDTO.getAuditRemark())
                .set(AdjustNeedsRequest::getAuditTime, LocalDateTime.now())
                .set(AdjustNeedsRequest::getUndertakerId, shopUser.getId())
                .set(AdjustNeedsRequest::getUndertakerName, shopUser.getUsername())
                .set(AdjustNeedsRequest::getUndertakerFullName, shopUser.getFullname())
                .set(AdjustNeedsRequest::getUndertakerTime, LocalDateTime.now())
                .in(AdjustNeedsRequest::getSubmitState, AdjustNeedRequestEnum.STATE_UNCOMMITTED.getCode(),
                        AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(), AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode())
                .in(AdjustNeedsRequest::getId, updateIds)
        );
        if (num != updateIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //插入待申请特性值记录
//        needsRequestPendingMdgRecordService.addBatchByRequest(requestsUnAudit);
        //插入审核记录
        adjustProcessAuditRecordService.saveBatch(recordList);
        return true;
    }

    @Override
    public Boolean sendBackRequest(OperationSendBackDTO operationApproveDTO) {
        //组装所有被更新数据
        List<Long> allRequestIds = new ArrayList<>(operationApproveDTO.getNeedsRequestIds());
        //校验商品是否进入评审批次
        getIntoEvaluation(operationApproveDTO.getNeedsRequestIds(), "驳回");
        //驳回（【电商采购管理员已提交】、【运营复审驳回】、【组长单位初审已驳回】）
        int num = adjustNeedsRequestMapper.update(null, Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                .set(AdjustNeedsRequest::getSubmitState, NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode())
                .set(AdjustNeedsRequest::getUpdatedTime, LocalDateTime.now())
                .in(AdjustNeedsRequest::getId, allRequestIds)
                .in(AdjustNeedsRequest::getSubmitState, AdjustNeedRequestEnum.STATE_UNCOMMITTED.getCode(), AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode()
                        , AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode()
                )
        );
        if (num < allRequestIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        //更新拓展表
        adjustNeedsRequestMapper.update(null, Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                .set(AdjustNeedsRequest::getOperationRemark, operationApproveDTO.getAuditRemark())
                .set(AdjustNeedsRequest::getAuditTime, LocalDateTime.now())
                .set(AdjustNeedsRequest::getUndertakerId, shopUser.getId())
                .set(AdjustNeedsRequest::getUndertakerName, shopUser.getUsername())
                .set(AdjustNeedsRequest::getUndertakerFullName, shopUser.getFullname())
                .set(AdjustNeedsRequest::getUndertakerTime, LocalDateTime.now())
                //匹配条件
                .in(AdjustNeedsRequest::getId, allRequestIds)
        );
        //设置审核记录
        adjustProcessAuditRecordService.insertAuditRecordList(allRequestIds, NeedsRequestEditUserType.ROLE_OPERATION_CLERK.getDesc(),
                AdjustProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), operationApproveDTO.getAuditRemark(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getDesc());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reviewPassRequest(AdjustOperationReviewDTO dto) {
        AdjustNeedRequestEnum requestAuditEnum = AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS;
        int count = adjustNeedsRequestMapper.selectCount(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                .in(AdjustNeedsRequest::getId, dto.getNeedsRequestIds())
        );
        if (count == 0) {
            throw new ValidateCodeException("商品不存在！");
        }
        //组装所有被更新数据
        List<Long> allRequestIds = new ArrayList<>(dto.getNeedsRequestIds());
        //更新状态
        int num = adjustNeedsRequestMapper.update(null, Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                //运营专员复审通过
                .set(AdjustNeedsRequest::getSubmitState, requestAuditEnum.getCode())
                .set(AdjustNeedsRequest::getUpdatedTime, LocalDateTime.now())
                .set(AdjustNeedsRequest::getUpdatedBy, SecurityUtils.getUser().getUsername())
                .in(AdjustNeedsRequest::getId, allRequestIds)
                //审核状态【运营专员已通过】
                .eq(AdjustNeedsRequest::getSubmitState, AdjustNeedRequestEnum.STATE_PENDING.getCode())
        );
        if (num < allRequestIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        //更新复审人员信息
        baseMapper.update(null, Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                .set(AdjustNeedsRequest::getAuditTime, LocalDateTime.now())
                .set(AdjustNeedsRequest::getReviewTime, LocalDateTime.now())
                .set(AdjustNeedsRequest::getReviewUserName, shopUser.getUsername())
                .set(AdjustNeedsRequest::getReviewUserFullName, shopUser.getFullname())
                .in(AdjustNeedsRequest::getId, allRequestIds)
        );
        //设置审核记录
        adjustProcessAuditRecordService.insertAuditRecordList(allRequestIds, NeedsRequestEditUserType.ROLE_OPERATION_CLERK_REVIEW.getDesc(),
                AdjustProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                requestAuditEnum.getCode(), requestAuditEnum.getDesc());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reviewBackRequest(AdjustOperationReviewDTO dto) {
        AdjustNeedRequestEnum requestAuditEnum = AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK;
        //组装所有被更新数据
        List<Long> allRequestIds = new ArrayList<>(dto.getNeedsRequestIds());
        //更新状态
        int num = adjustNeedsRequestMapper.update(null, Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                //运营专员复审驳回
                .set(AdjustNeedsRequest::getSubmitState, requestAuditEnum.getCode())
                .set(AdjustNeedsRequest::getUpdatedTime, LocalDateTime.now())
                .in(AdjustNeedsRequest::getId, allRequestIds)
                //审核状态【运营专员已通过】
                .eq(AdjustNeedsRequest::getSubmitState, AdjustNeedRequestEnum.STATE_PENDING.getCode())
        );

        if (num < allRequestIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        //更新拓展表(复审人员相关)
        //更新复审人员信息
        baseMapper.update(null, Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                .set(AdjustNeedsRequest::getAuditTime, LocalDateTime.now())
                .set(AdjustNeedsRequest::getReviewTime, LocalDateTime.now())
                .set(AdjustNeedsRequest::getReviewUserName, shopUser.getUsername())
                .set(AdjustNeedsRequest::getReviewUserFullName, shopUser.getFullname())
                .in(AdjustNeedsRequest::getId, allRequestIds)
        );
        //设置审核记录
        adjustProcessAuditRecordService.insertAuditRecordList(allRequestIds, NeedsRequestEditUserType.ROLE_OPERATION_CLERK_REVIEW.getDesc(),
                AdjustProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                requestAuditEnum.getCode(), requestAuditEnum.getDesc());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean initialReviewRejected(InitialReviewRejectedDTO initialReviewRejectedDTO) {
        //获取当前登录人
        ShopUser user = SecurityUtils.getUser();
        //获取最终提报id集
        List<Long> finallyNeedRequestIds = initialReviewRejectedDTO.getMainNeedRequestIds();
        // 根据所有id修改商品基础信息状态
        AdjustNeedRequestEnum auditEnum = AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_RETURN;
        LambdaUpdateWrapper<AdjustNeedsRequest> updateNeedsRequestWrapper = Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                //审批时间
                .set(AdjustNeedsRequest::getAuditTime, LocalDateTime.now())
                //驳回意见
                .set(AdjustNeedsRequest::getFinalRejection, initialReviewRejectedDTO.getFinalRejection())
                //组长单位初审驳回人
                .set(AdjustNeedsRequest::getFirstInstanceRejection, user.getUsername())
                // 设置要更新的状态值(组长单位初审驳回)
                .set(AdjustNeedsRequest::getSubmitState, auditEnum.getCode())
                // 根据 ID 列表进行更新
                .in(AdjustNeedsRequest::getId, finallyNeedRequestIds)
                //前置状态(运营专员报审已确认)
                .eq(AdjustNeedsRequest::getSubmitState, AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode());
        adjustNeedsRequestMapper.update(null, updateNeedsRequestWrapper);
        //设置审核记录
        adjustProcessAuditRecordService.insertAuditRecordList(finallyNeedRequestIds, NeedsRequestEditUserType.LEADER_UNIT.getDesc(),
                AdjustProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), initialReviewRejectedDTO.getFinalRejection(),
                auditEnum.getCode(), auditEnum.getDesc());
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean initialReviewPassed(TeamLeaderUnitAuditDTO dto) {
        // 组长单位初审通过
        //获取最终提报id集
        //根据最终提报id查询所有商品id(包含合并前)
        List<Long> finallyNeedRequestIds = new ArrayList<>(dto.getNeedsRequestIds());
        //去除重复的商品id
        finallyNeedRequestIds = finallyNeedRequestIds.stream().distinct().collect(Collectors.toList());
        // 根据所有id修改商品基础信息状态
        AdjustNeedRequestEnum auditEnum = AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_PASS;
        LambdaUpdateWrapper<AdjustNeedsRequest> updateNeedsRequestWrapper = Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                //审核时间
                .set(AdjustNeedsRequest::getAuditTime, LocalDateTime.now())
                // 设置要更新的状态值(组长单位初审驳回)
                .set(AdjustNeedsRequest::getSubmitState, auditEnum.getCode())
                // 根据 ID 列表进行更新
                .in(AdjustNeedsRequest::getId, finallyNeedRequestIds)
                //前置状态(运营专员报审已确认)
                .eq(AdjustNeedsRequest::getSubmitState, AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode());
        adjustNeedsRequestMapper.update(null, updateNeedsRequestWrapper);
        //设置审核记录
        adjustProcessAuditRecordService.insertAuditRecordList(dto.getNeedsRequestIds(), NeedsRequestEditUserType.LEADER_UNIT.getDesc(),
                AdjustProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                auditEnum.getCode(), auditEnum.getDesc());
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean makeUpRequest(AdjustRequestMakeUpCodeDTO makeUpCodeDto) {
        //查询当前状态
        AdjustNeedsRequest adjustNeedsRequest = baseMapper.selectById(makeUpCodeDto.getId());
        if (ObjectUtil.isNull(adjustNeedsRequest)) {
            throw new ValidateCodeException("当前商品数据或已被清除");
        }
        if (AdjustNeedRequestEnum.HEADQUARTERS_STATE_CONFIRM.getCode().equals(adjustNeedsRequest.getSubmitState())) {
            throw new ValidateCodeException("当前商品已发布确认");
        }
        if (CharSequenceUtil.isNotBlank(makeUpCodeDto.getAdjustFlag()) && StandardCommodityConstant.CODE_ADJUST_FLAG_NO.equals(makeUpCodeDto.getAdjustFlag()) && (CharSequenceUtil.isBlank(makeUpCodeDto.getMdmCode()) || CharSequenceUtil.isBlank(makeUpCodeDto.getAlphaCode()))) {
            throw new ValidateCodeException("提交时A码与26码不能为空");
        }
        adjustNeedsRequest.setAlphaCode(makeUpCodeDto.getAlphaCode());
        adjustNeedsRequest.setMdmCode(makeUpCodeDto.getMdmCode());
        if (CharSequenceUtil.isNotBlank(makeUpCodeDto.getAdjustFlag()) && StandardCommodityConstant.CODE_ADJUST_FLAG_NO.equals(makeUpCodeDto.getAdjustFlag())) {
            adjustNeedsRequest.setAlphaAdjustFlag(StandardCommodityConstant.CODE_ADJUST_FLAG_NO);
            adjustNeedsRequest.setMdmAdjustFlag(StandardCommodityConstant.CODE_ADJUST_FLAG_NO);
        }
        baseMapper.updateById(adjustNeedsRequest);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean makeUpRequestSubmission(AdjustRequestMakeUpCodeDTO makeUpCodeDto) {
        //查询当前状态
        NeedsRequest needsRequest = needsRequestMapper.selectById(makeUpCodeDto.getId());
        if (ObjectUtil.isNull(needsRequest)) {
            throw new ValidateCodeException("当前商品数据或已被清除");
        }
        if (AdjustNeedRequestEnum.HEADQUARTERS_STATE_CONFIRM.getCode().equals(needsRequest.getSubmitState())) {
            throw new ValidateCodeException("当前商品已发布确认");
        }
        if (CharSequenceUtil.isNotBlank(makeUpCodeDto.getAdjustFlag()) && StandardCommodityConstant.CODE_ADJUST_FLAG_NO.equals(makeUpCodeDto.getAdjustFlag()) && (CharSequenceUtil.isBlank(makeUpCodeDto.getCnpcProductCode()) || CharSequenceUtil.isBlank(makeUpCodeDto.getAlphaCode()))) {
            throw new ValidateCodeException("提交时A码与商品编码不能为空");
        }
        //校验商品编码重复
        if(CharSequenceUtil.isNotBlank(makeUpCodeDto.getCnpcProductCode())){
            Long count = esCnpcMdmProductMapper.selectCount(EsWrappers.lambdaQuery(CnpcMdmProduct.class)
                    .eq(CnpcMdmProduct::getCnpcProductCode, makeUpCodeDto.getCnpcProductCode())
            );
            int countRequest = needsRequestMapper.selectCount(Wrappers.<NeedsRequest>lambdaQuery()
                    .eq(NeedsRequest::getCnpcProductCode, makeUpCodeDto.getCnpcProductCode())
                    .ne(NeedsRequest::getId, makeUpCodeDto.getId())
            );
            if(countRequest>0||count>0){
                throw new ValidateCodeException("商品编码（CNPC）不能与需求提报或标准商品库数据重复!");
            }
        }
        //设置A码、mdm编码、cnpc编码、暂不上架标识
        needsRequest.setAlphaCode(makeUpCodeDto.getAlphaCode());
        needsRequest.setMdmCode(makeUpCodeDto.getMdmCode());
        needsRequest.setCnpcProductCode(makeUpCodeDto.getCnpcProductCode());
        needsRequest.setTemporarilyNotShelf(makeUpCodeDto.getTemporarilyNotShelf());
        if (CharSequenceUtil.isNotBlank(makeUpCodeDto.getAdjustFlag()) && StandardCommodityConstant.CODE_ADJUST_FLAG_NO.equals(makeUpCodeDto.getAdjustFlag())) {
            needsRequest.setEncodingFlag(StandardCommodityConstant.CODE_MAKE_UP_COMPLETE);
        }
        needsRequestMapper.updateById(needsRequest);
        //处理暂不上架需求提报商品 入标准库
        if(StandardCommodityConstant.CODE_MAKE_UP_COMPLETE.equals(needsRequest.getEncodingFlag())){
            NeedsRequest needsRequestNow = needsRequestMapper.selectById(needsRequest.getId());
            dealPendingOnShelfMark(Collections.singletonList(needsRequestNow));
        }
        return true;
    }

    /**
     * 处理暂不上架需求提报商品 入标准库
     * @param needsRequestList
     */
    private void dealPendingOnShelfMark(List<NeedsRequest> needsRequestList) {
        if(CollUtil.isEmpty(needsRequestList)){
            throw new ValidateCodeException("请选择提报商品！");
        }
        List<CnpcMdmProduct> insertProductList = new ArrayList<>();
        List<ProductBatchLog> insertBatchLogList = new ArrayList<>();
        List<Long> needsIdList = needsRequestList.stream().map(NeedsRequest::getId).collect(Collectors.toList());
        //关联审批信息
        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.<OperationAudit>lambdaQuery()
                .in(OperationAudit::getNeedsRequestId, needsIdList)
        );
        if(CollUtil.isEmpty(auditList)){
            throw new ValidateCodeException("提报商品缺少关联审批信息！");
        }
        Map<Long, OperationAudit> auditMap = auditList.stream().collect(Collectors.toMap(OperationAudit::getNeedsRequestId, Function.identity(),(e,r)-> e));
        //价格信息
        List<AuditReferencePrice> auditReferencePrices = auditReferencePriceMapper.selectList(Wrappers.<AuditReferencePrice>lambdaQuery()
                .in(AuditReferencePrice::getNeedRequestId, needsIdList)
        );
        Map<Long, List<AuditReferencePrice>> auditReferencePriceMap = auditReferencePrices.stream().collect(Collectors.groupingBy(AuditReferencePrice::getNeedRequestId));
        //查询关联发布批次
        List<String> evalutionBatchCodes = auditList.stream().map(OperationAudit::getEvaluationBatchCode).collect(Collectors.toList());
        List<OperationBatch> operationBatchList = operationBatchMapper.selectList(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getType, "20")
                .in(OperationBatch::getBatchCode, evalutionBatchCodes)
        );
        //Map<需求提报id,评审批次号>
        Map<Long, String> batchNeedsIdMap = auditList.stream().collect(Collectors.toMap(OperationAudit::getNeedsRequestId, OperationAudit::getEvaluationBatchCode));
        //Map<评审批次号，发布批次号>
        Map<String, String> batchCodeMap = operationBatchList.stream().collect(Collectors.toMap(OperationBatch::getBatchCode, OperationBatch::getPublishBatchCode));
        Map<String, String> batchNameMap = operationBatchList.stream().collect(Collectors.toMap(OperationBatch::getBatchCode, OperationBatch::getPublishBatchName));

        for (NeedsRequest needsRequest : needsRequestList) {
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
            String publishBatchCode = batchCodeMap.get(batchNeedsIdMap.get(needsRequest.getId()));
            String publishBatchName = batchNameMap.get(batchNeedsIdMap.get(needsRequest.getId()));
            product.setPublishBatchCode(publishBatchCode);
            product.setPublishBatchName(publishBatchName);
            //增加单位编码 单位名称
            setSubmitUnitInfo(product, needsRequest.getId());
            List<AuditReferencePrice> simpleAuditReferencePrices = auditReferencePriceMap.get(needsRequest.getId());
            if (null != simpleAuditReferencePrices) {
                product.setAuditReferencePriceJson(JSON.toJSONString(simpleAuditReferencePrices));
            }
            //暂不上架的判断
            if(CharSequenceUtil.isNotBlank(needsRequest.getTemporarilyNotShelf())&&"1".equals(needsRequest.getTemporarilyNotShelf())){
                product.setState(StandardCommodityConstant.PENDING_ON_SHELF);
            }
            insertProductList.add(product);
        }
        if (CollUtil.isNotEmpty(insertProductList)) {
            int batchSize = 5000;
            for (int i = 0; i < insertProductList.size(); i += 5000) {
                List<CnpcMdmProduct> subList = insertProductList.subList(i, Math.min(i + batchSize, insertProductList.size()));
                esCnpcMdmProductMapper.insertBatch(subList);
            }
            for (CnpcMdmProduct product : insertProductList) {
                insertBatchLogList.add(batchLogs(product, BatchLogtypeEnum.REQUEST));
            }
        }
        if (!insertBatchLogList.isEmpty()) {
            productBatchLogService.saveBatch(insertBatchLogList);
        }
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean makeUpRequestSubmissionBatch(List<Long> needsRequestIds) {
        if(CollUtil.isEmpty(needsRequestIds)) {
            return Boolean.FALSE;
        }
        //查询关联数据
        List<NeedsRequest> needsRequests = needsRequestMapper.selectBatchIds(needsRequestIds);
        if(CollUtil.isEmpty(needsRequests)) {
            throw new ValidateCodeException("所选提报商品或已被删除");
        }
        //编码是否都补充完成
        List<NeedsRequest> unMakeUpedList = needsRequests.stream().filter(n -> CharSequenceUtil.isBlank(n.getCnpcProductCode()) || CharSequenceUtil.isBlank(n.getAlphaCode())).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(unMakeUpedList)) {
            //获取提报单号集合
            String purchaseRecordOrder = unMakeUpedList.stream().map(NeedsRequest::getPurchaseRecord).collect(Collectors.joining(StrUtil.SPACE));
            throw new ValidateCodeException(String.format("以下提报商品存在编码未补充完整的情况：%s", purchaseRecordOrder));
        }
        //批量更新
        needsRequestMapper.update(null,Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getEncodingFlag, StandardCommodityConstant.CODE_MAKE_UP_COMPLETE)
                .in(NeedsRequest::getId, needsRequestIds)
        );
        List<NeedsRequest> needsRequestList = needsRequestMapper.selectBatchIds(needsRequestIds);
        //处理暂不上架需求提报商品 入标准库
        dealPendingOnShelfMark(needsRequestList);
        return true;
    }

    @Override
    public Boolean makeUpRequestBatch(List<Long> needsRequestIds) {
        if(CollUtil.isEmpty(needsRequestIds)) {
            return Boolean.FALSE;
        }
        //查询关联数据
        List<AdjustNeedsRequest> needsRequests = adjustNeedsRequestMapper.selectBatchIds(needsRequestIds);
        if(CollUtil.isEmpty(needsRequests)) {
            throw new ValidateCodeException("所选提报商品或已被删除");
        }
        //编码是否都补充完成
        List<AdjustNeedsRequest> unMakeUpedList = needsRequests.stream().filter(n -> CharSequenceUtil.isBlank(n.getMdmCode()) || CharSequenceUtil.isBlank(n.getAlphaCode())).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(unMakeUpedList)) {
            //获取提报单号集合
            throw new ValidateCodeException("勾选商品存在编码未补充完整的情况");
        }
        //批量更新
        adjustNeedsRequestMapper.update(null,Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                .set(AdjustNeedsRequest::getMdmAdjustFlag, StandardCommodityConstant.CODE_ADJUST_FLAG_NO)
                .set(AdjustNeedsRequest::getAlphaAdjustFlag, StandardCommodityConstant.CODE_ADJUST_FLAG_NO)
                .in(AdjustNeedsRequest::getId, needsRequestIds)
        );
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean equipmentPubliclyDisplayed(AdjustBatch batch) {
        AdjustBatch adjustBatch = adjustBatchMapper.selectOne(Wrappers.<AdjustBatch>lambdaQuery()
                .eq(AdjustBatch::getBatchCode, batch.getBatchCode())
                .last("limit 1")
        );
        if (ObjectUtils.isEmpty(adjustBatch)) {
            throw new ValidateCodeException("查不到调价批次！");
        }
        if (!AdjustBatchStateEnum.STATE_PUBLICLY.getCode().equals(adjustBatch.getState())) {
            throw new ValidateCodeException("当前调价批次状态不是待公示，不能进行公示！");
        }
        //查询该批次包含所有商品数据
        List<AdjustNeedsRequest> needsRequests = adjustNeedsRequestMapper.selectList(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                .eq(AdjustNeedsRequest::getAdjustBatchCode, batch.getBatchCode())
        );
        //提交，将 下架商品修改为 未通过， 其他修改为通过
        if (CollectionUtils.isEmpty(needsRequests)) {
            throw new ValidateCodeException("当前调价批次下无商品！");
        }
        List<AdjustNeedsRequest> doubtRequest = needsRequests.stream().filter(o -> CharSequenceUtil.equals(o.getEvaluationState(), "0")).collect(Collectors.toList());
        List<AdjustNeedsRequest> successRequest = needsRequests.stream().filter(o -> CharSequenceUtil.equals(o.getEvaluationState(), "1")).collect(Collectors.toList());
        //所有下架商品 查询是否包含合并数据
        List<Long> doubt = doubtRequest.stream().map(AdjustNeedsRequest::getId).distinct().collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(doubt)) {
            adjustNeedsRequestMapper.updateRequestState(AdjustNeedRequestEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(), SecurityUtils.getUser().getUsername(), doubt, AdjustNeedRequestEnum.GROUP_LEADER_STATE_COMMITED.getCode());
            //设置审核状态
            adjustProcessAuditRecordService.insertAuditRecordList(doubt, NeedsRequestEditUserType.GROUP_ENGINEERING_MATERIALS_EQUIPMENT.getDesc(),
                    AdjustProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), null,
                    AdjustNeedRequestEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(), AdjustNeedRequestEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getDesc());
        }
        //所有通过数据， 查询是否包含合并数据
        List<Long> success = successRequest.stream().map(AdjustNeedsRequest::getId).distinct().collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(success)) {
            adjustNeedsRequestMapper.updateRequestState(AdjustNeedRequestEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(), SecurityUtils.getUser().getUsername(), success, AdjustNeedRequestEnum.GROUP_LEADER_STATE_COMMITED.getCode());
            //设置修改记录
            adjustProcessAuditRecordService.insertAuditRecordList(success, NeedsRequestEditUserType.GROUP_ENGINEERING_MATERIALS_EQUIPMENT.getDesc(),
                    AdjustProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), null,
                    AdjustNeedRequestEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(), AdjustNeedRequestEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getDesc());
        }
        //修改批次状态，已完成
        AdjustBatch updateBatch = new AdjustBatch();
        updateBatch.setId(adjustBatch.getId());
        updateBatch.setState(AdjustBatchStateEnum.STATE_RELEASED.getCode());
        adjustBatchMapper.updateById(updateBatch);
        return Boolean.TRUE;
    }

    /**
     * 获取进入评审批次的商品
     *
     * @param ids
     */
    public void getIntoEvaluation(List<Long> ids, String mark) {
        List<AdjustNeedsRequest> needsRequests = adjustNeedsRequestMapper.selectBatchIds(ids);
        if (needsRequests.isEmpty() || needsRequests.size() != ids.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        List<String> noCanBack = new ArrayList<>();
        for (AdjustNeedsRequest needsRequest : needsRequests) {
            if (NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode().equals(needsRequest.getSubmitState())) {
                noCanBack.add(needsRequest.getPurchaseRecord());
            }
        }
        if (!noCanBack.isEmpty()) {
            throw new ValidateCodeException("进入评审批次的商品不可" + mark + "，提报单号为:" + String.join(",", noCanBack));
        }
    }

    public Boolean updateRequest(AdjustNeedsRequestAddDTO dto) {
        AdjustNeedsRequest current = this.baseMapper.selectById(dto.getId());
        if (ObjectUtil.isEmpty(current)) {
            throw new ValidateCodeException("数据不存在！");
        }
        List<String> roleCodes = userRoleService.getRoleCodes();
        //是否是电商运营人员
        boolean isOperationClerk = roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_CLERK);
        //电商运营人员 能否修改
        //电商运营人员 + 【电商采购管理员提交\运营专员待确认\运营复审驳回\组长单位初审已驳回\组长单位会审驳回】
        boolean flag = isOperationClerk && (
                AdjustNeedRequestEnum.STATE_UNCOMMITTED.getCode().equals(current.getSubmitState()) ||
                        AdjustNeedRequestEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode().equals(current.getSubmitState()) ||
                        AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode().equals(current.getSubmitState()));
        //采购人员+【采购人员未提交\采购管理员驳回】    采购管理员+【采购人员已提交\电商运营专员驳回】   以上组合才可修改
        if (!((roleCodes.contains(StandardCommodityConstant.ROLE_DEMAND_REPORTER)
                && (NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode().equals(current.getSubmitState())
                || NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getCode().equals(current.getSubmitState())))
                || (roleCodes.contains(StandardCommodityConstant.ROLE_ENTERPRISE_EC_ADMIN) &&
                (NeedRequestAuditEnum.STATE_PENDING.getCode().equals(current.getSubmitState())) || (NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode().equals(current.getSubmitState())))
                || flag
        )) {//校验不通过不允许修改
            throw new ValidateCodeException("当前商品采购无法修改");
        }
        AdjustNeedsRequest update = new AdjustNeedsRequest();
        setJson(dto);
        FillRequestDTOUtil.convertNullToEmptyString(dto);
        BeanUtil.copyProperties(dto, update);
        //设置短描述
        update.setProdInfoDescription(getProdInfoDescription(update));
        //设置更新人
        update.setUpdatedBy(SecurityUtils.getUser().getUsername());
        update.setRevision(current.getRevision());
        //设置mdm编码
        update.setMdmCatCode(update.getProdInfoGoodsTypeCode());
        //设置mdm名称
        update.setMdmCatName(update.getProdInfoGoodsTypeName());
        update.setModelBasePrice(dto.getModelBasePrice());
        update.setBasePrice(dto.getBasePrice());
        getMdmAndMdgInfo(update);
        int num = baseMapper.updateUncheckBusinessFields(update);
        if (num == 0) {
            throw new ValidateCodeException("数据已过期，请刷新后重试!");
        }
        // 保存定价链接
        if (!CollectionUtils.isEmpty(dto.getAuditReferencePrices())) {
            pricingFormulaTemplateService.saveAdjustAuditReferencePriceList(update.getId(), dto.getAuditReferencePrices());
        }
        //修改运营人员审核备注
        if (isOperationClerk) {
            adjustNeedsRequestMapper.update(null, Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                    .set(AdjustNeedsRequest::getOperationRemark, dto.getOperationRemark())
                    .eq(AdjustNeedsRequest::getId, dto.getId()));
        }
        //更新mdg特性信息
        updateNeedsRequestMdgAttr(dto, update.getId());
        //如果没有历史记录，先把初始数据记录下来
        insertOldLog(current);
        //记录当前数据记录
        editLog(roleCodes, dto.getId());
        return Boolean.TRUE;
    }

    /**
     * 记录初始数据记录
     * @param current
     */
    public void insertOldLog(AdjustNeedsRequest current) {
        List<AdjustNeedsRequestEditLog> logs = adjustNeedsRequestEditLogService.list(Wrappers.lambdaQuery(AdjustNeedsRequestEditLog.class)
                .eq(AdjustNeedsRequestEditLog::getNeedsRequestId,current.getId())
        );
        if (CollectionUtils.isEmpty(logs)) {
            List<AdjustNeedsRequest> needsRequests = new ArrayList<>();
            needsRequests.add(current);
            adjustNeedsRequestEditLogService.insertRequestList(needsRequests, NeedsRequestEditUserType.ROLE_OPERATION_CLERK.getCode());
        }

    }

    public void editLog(List<String> roleCodes, Long id) {
        AdjustNeedsRequest current = this.baseMapper.selectById(id);
        List<AdjustNeedsRequest> needsRequests = new ArrayList<>();
        needsRequests.add(current);
        //审批记录
        if (roleCodes.contains(StandardCommodityConstant.ROLE_ENTERPRISE_EC_ADMIN)) {
            adjustNeedsRequestEditLogService.insertRequestList(needsRequests, NeedsRequestEditUserType.ENTERPRISE_EC_ADMIN.getCode());
        } else if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_CLERK)) {
            adjustNeedsRequestEditLogService.insertRequestList(needsRequests, NeedsRequestEditUserType.ROLE_OPERATION_CLERK.getCode());
        } else if (roleCodes.contains(StandardCommodityConstant.ROLE_LEADER_UNIT)) {
            adjustNeedsRequestEditLogService.insertRequestList(needsRequests, NeedsRequestEditUserType.LEADER_UNIT.getCode());
        }
    }

    public void updateNeedsRequestMdgAttr(AdjustNeedsRequestAddDTO dto, Long needsRequestId) {
        //删除已经保存mdg信息
        adjustNeedsRequestMdgAttrMapper.delete(Wrappers.<AdjustNeedsRequestMdgAttr>lambdaQuery()
                .eq(AdjustNeedsRequestMdgAttr::getNeedsRequestId, needsRequestId)
        );
        //保存mdg信息到新表
        if (ObjectUtil.isNotEmpty(dto.getMdgAttributiveValueMemberList())) {
            List<AdjustNeedsRequestMdgAttr> attrs = new ArrayList<>();
            for (AttributiveValueMember member : dto.getMdgAttributiveValueMemberList()) {
                AdjustNeedsRequestMdgAttr attr = new AdjustNeedsRequestMdgAttr();
                BeanUtil.copyProperties(member, attr);
                attr.setRevision(0);
                attr.setDelFlag(0);
                attr.setEnable(needsRequestId);
                attr.setNeedsRequestId(needsRequestId);
                attr.setCatCode(dto.getMdgCatCode());
                attrs.add(attr);
            }
            adjustNeedsRequestMdgAttrMapper.insertBatchSomeColumn(attrs);
        }
    }

    public void setJson(AdjustNeedsRequestAddDTO dto) {
        //拼装MDG属性json与MDM属性json
        if (ObjectUtil.isNotEmpty(dto.getMdgAttributiveValueMemberList())) {
            List<AttributiveValueMember> mdgAttributiveValueMemberList = dto.getMdgAttributiveValueMemberList();
            //保留数据完整的json
            mdgAttributiveValueMemberList = mdgAttributiveValueMemberList.stream().filter(member ->
                    !(StringUtils.isBlank(member.getAttrCode()) || null == member.getAttrLevel() || StringUtils.isBlank(member.getAttrValue()))
            ).collect(Collectors.toList());
            dto.setMdgAttributiveValueMemberList(mdgAttributiveValueMemberList);
            com.alibaba.fastjson.JSONArray jsonArrayMdg = (com.alibaba.fastjson.JSONArray) JSON.toJSON(mdgAttributiveValueMemberList);
            dto.setMdgCategoryAttributiveJson(jsonArrayMdg.toJSONString());
        }
    }

    /**
     * 描述: 商品名称+品牌+型号+产品规格+计量单位+颜色+包装规格
     *
     * @param adjustNeedsRequest
     * @return
     */
    public String getProdInfoDescription(AdjustNeedsRequest adjustNeedsRequest) {
        NeedsRequest needsRequest = new NeedsRequest();
        BeanUtil.copyProperties(adjustNeedsRequest, needsRequest);
        return ProdInfoUtils.getProdInfoDescription(needsRequest);
    }

    public void getMdmAndMdgInfo(AdjustNeedsRequest needsRequest) {
        if (StringUtils.isNotBlank(needsRequest.getMdgCatCode())) {
            String mdgInfo = remoteCategoryService.getCompleteDescription(needsRequest.getMdgCatCode(), SecurityConstants.FROM_IN).getData();
            //mdg全路径信息
            needsRequest.setMdgInfo(mdgInfo);
        }
        if (StringUtils.isNotBlank(needsRequest.getMdmCatCode())) {
            String mdmInfo = remoteMdmCategoryService.getCompleteDescription(needsRequest.getMdmCatCode(), SecurityConstants.FROM_IN).getData();
            //mdm全路径信息
            needsRequest.setMdmInfo(mdmInfo);
        }
    }

    /**
     * 校验用户权限
     *
     * @param query
     */
    public void userCheckMdmCodes(AdjustOperationProductQuery query) {
        List<String> roleCodes = userRoleService.getRoleCodes();
        //电商运营管理员  组长单位 管理小组 物装管理部
        if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_MANAGER)
                || roleCodes.contains(StandardCommodityConstant.ROLE_LEADER_UNIT)
                || roleCodes.contains(StandardCommodityConstant.ROLE_MANAGEMENT_TEAM)
                || roleCodes.contains(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT)
        ) {
            log.info("高级角色人员访问。{}", roleCodes);
        } else if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_CLERK)) {
            //电商运营专员
            query.setOwnMdmCodes(getUserMdmCode());
        } else {
            throw new ValidateCodeException("权限不足!");
        }
    }

    public List<String> getUserMdmCode() {
        return getUserMdmCode(SecurityUtils.getUser().getId());
    }

    /**
     * 设置全局配置项
     *
     * @param query
     */
    public void setSummaryConfig(AdjustOperationProductQuery query) {
        LambdaQueryWrapper<NeedsRequestSummaryConfig> querySummaryConfig = Wrappers.lambdaQuery();
        querySummaryConfig.eq(NeedsRequestSummaryConfig::getStatus, WhetherEnum.YES.getCode())
                .orderByAsc(NeedsRequestSummaryConfig::getId);
        List<NeedsRequestSummaryConfig> configs = needsRequestSummaryConfigMapper.selectList(querySummaryConfig);
        if (configs.isEmpty()) {
            throw new ValidateCodeException("请管理员配置商品汇总信息！");
        }
        //设置汇总项
        query.setFieldList(configs.stream().map(NeedsRequestSummaryConfig::getField).collect(Collectors.toList()));
    }

    public List<String> getUserMdmCode(Integer userId) {
        List<MdmCatVO> mdmCatVOList = remoteUserMdmMapService.getListByUserId(userId, SecurityConstants.FROM_IN).getData();
        if (null == mdmCatVOList || mdmCatVOList.isEmpty()) {
            throw new ValidateCodeException("该用户没有配置mdm分类");
        }
        return mdmCatVOList.stream().map(MdmCatVO::getCatCode).collect(Collectors.toList());
    }

    @Override
    public List<RequestEditInfoVO> queryBusinessChangeInfoById(Long id) {
        LambdaQueryWrapper<AdjustNeedsRequestEditLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AdjustNeedsRequestEditLog::getNeedsRequestId, id)
                .orderByDesc(AdjustNeedsRequestEditLog::getEditDate)
                .orderByDesc(AdjustNeedsRequestEditLog::getId);
        List<AdjustNeedsRequestEditLog> logs = adjustNeedsEditLogService.list(queryWrapper);
        try {
            List<NeedsRequestEditLog> editLogs = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(logs)) {
                logs.forEach(log -> {
                    NeedsRequestEditLog editLog = new NeedsRequestEditLog();
                    BeanUtil.copyProperties(log, editLog);
                    editLogs.add(editLog);
                });
            }
            return CompareEdit.compareMultipleChangeRecords(editLogs);
        } catch (IllegalAccessException e) {
            log.error("系统异常: {}", e);
            throw new ValidateCodeException("系统异常,请联系管理员");
        }
    }
}
