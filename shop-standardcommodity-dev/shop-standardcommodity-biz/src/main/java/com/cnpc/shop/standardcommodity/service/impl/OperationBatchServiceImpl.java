package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.mdgcode.api.feign.mapping.RemoteUserMdmMapService;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCatVO;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.constant.OperationBatchConstant;
import com.cnpc.shop.standardcommodity.dto.OperationBatchDetailDTO;
import com.cnpc.shop.standardcommodity.dto.operationbatch.OperationBatchSuggestionDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.query.OperationBatchDetailQuery;
import com.cnpc.shop.standardcommodity.query.OperationBatchQuery;
import com.cnpc.shop.standardcommodity.query.StartPublicityExportQuery;
import com.cnpc.shop.standardcommodity.query.UnSecondBatchQuery;
import com.cnpc.shop.standardcommodity.service.EvaluationBatchMemberService;
import com.cnpc.shop.standardcommodity.service.OperationBatchService;
import com.cnpc.shop.standardcommodity.service.ProcessAuditRecordService;
import com.cnpc.shop.standardcommodity.util.ProdInfoUtils;
import com.cnpc.shop.standardcommodity.vo.*;
import com.cnpc.shop.standardcommodity.vo.needsrequest.BusinessDataVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 操作批次
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:35
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OperationBatchServiceImpl extends ServiceImpl<OperationBatchMapper, OperationBatch> implements OperationBatchService {

    private final NeedsRequestMapper needsRequestMapper;
    private final OperationBatchMapper operationBatchMapper;
    private final RemoteUserService remoteUserService;
    private final NeedsRequestMergeMapper needsRequestMergeMapper;
    private final OperationAuditMapper operationAuditMapper;
    private final RemoteUserMdmMapService remoteUserMdmMapService;
    private final ProcessAuditRecordService processAuditRecordService;
    private final EvaluationBatchMemberService evaluationBatchMemberService;
    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;
    private final EvaluationReviewRecordMapper evaluationReviewRecordMapper;
    private final OperationBatchAuditRecordMapper operationBatchAuditRecordMapper;


    @Override
    public IPage<OperationBatchVO> pageList(Page<OperationBatch> page, OperationBatchQuery operationBatchQuery) {
        IPage<OperationBatch> operationBatchPage = new Page<>(page.getCurrent(), page.getSize());
        switch (operationBatchQuery.getPageStatus()) {
            //运营机构业务员二次排重页面
            case OperationBatchConstant.OPERATION_INSTITUTION_BUSINESS_STAFF_SECONDARY_DEDUPLICATION:
//                // 查询当前品类专员负责的mdm分类
//                List<MdmCatVO> mdmCatVOList = remoteUserMdmMapService.getListByUserId(SecurityUtils.getUser().getId(), SecurityConstants.FROM_IN).getData();
//                if (CollectionUtils.isEmpty(mdmCatVOList)) {
//                    throw new ValidateCodeException("该用户没有配置mdm分类");
//                }
//                List<String> mdmCode = mdmCatVOList.stream().map(MdmCatVO::getCatCode).collect(Collectors.toList());
                //未开始的评审批次
                UnSecondBatchQuery unSecondBatchQuery = new UnSecondBatchQuery();
                //unSecondBatchQuery.setSubmitState(NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode());
//                unSecondBatchQuery.setMdmCodes(mdmCode);
                //unSecondBatchQuery.setDeduplicationCompleted(WhetherEnum.NO.getCode());
                //查询数据
                operationBatchPage = operationBatchMapper.batchPageOnBusinessStateAndMdmCode(page, unSecondBatchQuery, Wrappers.<OperationBatch>lambdaQuery()
                        .like(ObjectUtils.isNotNull(operationBatchQuery.getBatchCode()), OperationBatch::getBatchCode, operationBatchQuery.getBatchCode())
                        .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                        //.eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_MERGING.getCode())
                        .orderByDesc(OperationBatch::getUpdatedTime));
                // 批次数据概览
                if (CollectionUtils.isNotEmpty(operationBatchPage.getRecords())) {
                    // 批次总商品数
                    operationBatchPage.getRecords().forEach(batch -> {
                        batch.setOverview("批次总商品数:" + batch.getBusinessNum());
                    });
                }
                break;
//            //运营机构管理员提交基准定价页面
//            case OperationBatchConstant.OPERATION_INSTITUTION_ADMINISTRATOR_SUBMIT_BASE_PRICE:
//                operationBatchPage = operationBatchMapper.batchPageOnBusinessState(page, NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(), Wrappers.<OperationBatch>lambdaQuery()
//                        .like(ObjectUtils.isNotNull(operationBatchQuery.getBatchCode()), OperationBatch::getBatchCode, operationBatchQuery.getBatchCode())
//                        .eq(OperationBatch::getType, OperationBatchConstant.APPROVAL_INSTANCE)
//                        .orderByDesc(OperationBatch::getUpdatedTime));
//                // 批次数据概览
//                if (CollectionUtils.isNotEmpty(operationBatchPage.getRecords())) {
//                    List<String> batchCode = operationBatchPage.getRecords().stream().map(OperationBatch::getBatchCode).collect(Collectors.toList());
//                    // 批次总商品数、未创建评审数
//                    List<BatchDataCountDTO> batchDataCountDTOS = operationAuditMapper.queryBatchDataCount(batchCode);
//                    Map<String, Map<String, Integer>> batchMap = new HashMap<>();
//                    for (BatchDataCountDTO batchDataCountDTO : batchDataCountDTOS) {
//                        String code = batchDataCountDTO.getApprovalBatchCode();
//                        Map<String, Integer> map;
//                        if (!batchMap.containsKey(code)) {
//                            map = new HashMap<>();
//                            map.put("总商品数", 0);
//                            map.put("未确认数", 0);
//                            batchMap.put(code, map);
//                        }
//                        map = batchMap.get(code);
//                        map.put("总商品数", map.get("总商品数") + 1);
//                        if (NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode().equals(batchDataCountDTO.getSubmitState())) {
//                            map.put("未确认数", map.get("未确认数") + 1);
//                        }
//                    }
//                    // 批次总商品数、存疑数、驳回后再次提交的数量
//                    operationBatchPage.getRecords().forEach(batch -> {
//                        String overview = "批次总商品数" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("总商品数")) + "；\n" +
//                                "未确认数" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("未确认数"));
//                        batch.setOverview(overview);
//                    });
//                }
//                break;
//            //组长单位待审核
//            case OperationBatchConstant.TEAM_LEADER_UNIT_PENDING_REVIEW:
//                operationBatchPage = operationBatchMapper.queryLeaderUnitPendingPage(page, Wrappers.<OperationBatch>lambdaQuery()
//                        .like(ObjectUtils.isNotNull(operationBatchQuery.getBatchCode()), OperationBatch::getBatchCode, operationBatchQuery.getBatchCode())
//                        .eq(OperationBatch::getType, OperationBatchConstant.APPROVAL_INSTANCE)
//                        .eq(OperationBatch::getState, OperationBatchConstant.SUBMITTED)
//                        .orderByDesc(OperationBatch::getUpdatedTime));
//
//                // 批次数据概览
//                if (CollectionUtils.isNotEmpty(operationBatchPage.getRecords())) {
//                    List<String> batchCode = operationBatchPage.getRecords().stream().map(OperationBatch::getBatchCode).collect(Collectors.toList());
//                    // 批次总商品数、未创建评审数
//                    List<BatchDataCountDTO> batchDataCountDTOS = operationAuditMapper.queryBatchDataCount(batchCode);
//                    Map<String, Map<String, Integer>> batchMap = new HashMap<>();
//                    for (BatchDataCountDTO batchDataCountDTO : batchDataCountDTOS) {
//                        String code = batchDataCountDTO.getApprovalBatchCode();
//                        Map<String, Integer> map;
//                        if (!batchMap.containsKey(code)) {
//                            map = new HashMap<>();
//                            map.put("总商品数", 0);
//                            map.put("未创建评审批次数", 0);
//                            batchMap.put(code, map);
//                        }
//                        map = batchMap.get(code);
//                        map.put("总商品数", map.get("总商品数") + 1);
//                        if (!StringUtils.hasText(batchDataCountDTO.getEvaluationBatchCode())) {
//                            map.put("未创建评审批次数", map.get("未创建评审批次数") + 1);
//                        }
//                    }
//                    // 批次总商品数、存疑数、驳回后再次提交的数量
//                    operationBatchPage.getRecords().forEach(batch -> {
//                        String overview = "批次总商品数" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("总商品数")) + "；\n" +
//                                "未创建评审批次数" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("未创建评审批次数"));
//                        batch.setOverview(overview);
//                    });
//                }
//                break;
            //组长单位评审
            case OperationBatchConstant.TEAM_LEADER_UNIT_EVALUATION:
                // 组长单位列表：0.待提报 1.已提报 3.武装部驳回 4.全部评审批次
                List<String> strings = new ArrayList<>();
                if ("0".equals(operationBatchQuery.getListState())) {
                    strings.add(OperateBatchStateEnum.BATCH_STATE_MERGING.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_NOT_STARTED.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_TO_BE_SUBMITTED.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_SEND_EXPERT_COMPLETED.getCode());
                }
                if ("1".equals(operationBatchQuery.getListState())) {
                    strings.add(OperateBatchStateEnum.BATCH_STATE_SUBMITTED.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_COMPLETED.getCode());
                }
                if ("3".equals(operationBatchQuery.getListState())) {
                    strings.add(OperateBatchStateEnum.BATCH_STATE_SEND_BACK.getCode());
                }
                if ("4".equals(operationBatchQuery.getListState())) {
                    strings.add(OperateBatchStateEnum.BATCH_STATE_MERGING.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_NOT_STARTED.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_TO_BE_SUBMITTED.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_SEND_EXPERT_COMPLETED.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_SUBMITTED.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_COMPLETED.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_SEND_BACK.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_UNDER_PUBLIC_NOTICE.getCode());
                    strings.add(OperateBatchStateEnum.BATCH_STATE_PUBLIC_NOTICE_COMPLETED.getCode());
                }
                operationBatchPage = operationBatchMapper.selectPage(page, Wrappers.<OperationBatch>lambdaQuery()
                        .like(ObjectUtils.isNotNull(operationBatchQuery.getBatchCode()), OperationBatch::getBatchCode, operationBatchQuery.getBatchCode())
                        .like(ObjectUtils.isNotNull(operationBatchQuery.getBatchName()), OperationBatch::getBatchName, operationBatchQuery.getBatchName())
                        .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                        .in(OperationBatch::getState, strings)
                        .eq(StringUtils.isNotBlank(operationBatchQuery.getState()), OperationBatch::getState, operationBatchQuery.getState())
                        .orderByDesc(OperationBatch::getUpdatedTime));
                // 批次数据概览
                if (CollectionUtils.isNotEmpty(operationBatchPage.getRecords())) {
                    List<String> batchCode = operationBatchPage.getRecords().stream().map(OperationBatch::getBatchCode).collect(Collectors.toList());
                    // 批次总商品数、存疑数、已驳回数量、驳回后再次提交的
                    List<BusinessDataVO> businessDataVOS = operationAuditMapper.queryBusinessDataOnEvaluationBatchCodes(batchCode);
                    Map<String, Map<String, Integer>> batchMap = new HashMap<>();
                    for (BusinessDataVO businessDataVO : businessDataVOS) {
                        String code = businessDataVO.getEvaluationBatchCode();
                        Map<String, Integer> map;
                        if (!batchMap.containsKey(code)) {
                            map = new HashMap<>();
                            map.put("总商品数", 0);
                            map.put("存疑数", 0);
                            map.put("已驳回数量", 0);
                            map.put("驳回后再次提交数", 0);
                            batchMap.put(code, map);
                        }
                        map = batchMap.get(code);
                        map.put("总商品数", map.get("总商品数") + 1);
                        if (EvaluationStateEnum.QUESTION.getCode().equals(businessDataVO.getEvaluationState())) {
                            map.put("存疑数", map.get("存疑数") + 1);
                        }
                        if (NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode().equals(businessDataVO.getSubmitState()) ||
                                NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode().equals(businessDataVO.getSubmitState())) {
                            map.put("已驳回数量", map.get("已驳回数量") + 1);
                        }
                        if (EvaluationStateEnum.PENDING.getCode().equals(businessDataVO.getEvaluationState())) {
                            map.put("驳回后再次提交数", map.get("驳回后再次提交数") + 1);
                        }
                    }
                    //查询合并的数量
                    Map<String, Integer> mergeMap = new HashMap<>();
                    if (!operationBatchPage.getRecords().isEmpty()){
                        List<MergeSumVO> sum = needsRequestMergeMapper.selectBatchMergedCount(operationBatchPage.getRecords().stream().map(OperationBatch::getBatchCode).collect(Collectors.toList()));
                        mergeMap = sum.stream().collect(Collectors.toMap(MergeSumVO::getEvaluationBatchCode, MergeSumVO::getMergeNum));
                    }
                    // 批次总商品数、存疑数、驳回后再次提交的数量
                    Map<String, Integer> finalMergeMap = mergeMap;
                    // 批次总商品数、存疑数、驳回后再次提交的数量
                    operationBatchPage.getRecords().forEach(batch -> {
                        String overview = "合并后商品数" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("总商品数")) + "；\n" +
                                "合并前商品数" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("总商品数") + Optional.ofNullable(finalMergeMap.get(batch.getBatchCode())).orElse(0)) + "；\n" +
                                "存疑数" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("存疑数")) + "；\n" +
                                "已驳回数量" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("已驳回数量")) + "；\n" +
                                "驳回后再次提交的数量" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("驳回后再次提交数"));
                        batch.setOverview(overview);
                    });
                }
                break;
            //管理小组评审
            case OperationBatchConstant.MANAGEMENT_TEAM_REVIEW:
                // 只能看当前用户下的批次编号的批次
                String username = SecurityUtils.getUser().getUsername();
                operationBatchPage = operationBatchMapper.queryManagementGroupPage(page, username, operationBatchQuery);
//                    // 批次数据概览
//                    List<OperationAudit> operationAudits = operationAuditMapper.selectList(Wrappers.<OperationAudit>lambdaQuery()
//                            .in(OperationAudit::getEvaluationBatchCode, batchCode)
//                            .select(OperationAudit::getEvaluationBatchCode, OperationAudit::getEvaluationState)
//                    );
//                    Map<String, Map<String, Integer>> batchMap = new HashMap<>();
//                    for (OperationAudit operationAudit : operationAudits) {
//                        String code = operationAudit.getEvaluationBatchCode();
//                        Map<String, Integer> map;
//                        if (!batchMap.containsKey(code)) {
//                            map = new HashMap<>();
//                            map.put("总商品数", 0);
//                            map.put("存疑数", 0);
//                            batchMap.put(code, map);
//                        }
//                        map = batchMap.get(code);
//                        map.put("总商品数", map.get("总商品数") + 1);
//                        if (EvaluationStateEnum.QUESTION.getCode().equals(operationAudit.getEvaluationState())) {
//                            map.put("存疑数", map.get("存疑数") + 1);
//                        }
//                    }
//                    //查询合并的数量
//                    Map<String, Integer> mergeMap = new HashMap<>();
//                    if (!operationBatchPage.getRecords().isEmpty()){
//                        List<MergeSumVO> sum = needsRequestMergeMapper.selectBatchMergedCount(operationBatchPage.getRecords().stream().map(OperationBatch::getBatchCode).collect(Collectors.toList()));
//                        mergeMap = sum.stream().collect(Collectors.toMap(MergeSumVO::getEvaluationBatchCode, MergeSumVO::getMergeNum));
//                    }
//                    // 批次总商品数、存疑数、驳回后再次提交的数量
//                    Map<String, Integer> finalMergeMap = mergeMap;
//                    operationBatchPage.getRecords().forEach(batch -> {
//                        String overview = "批次总商品数" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("总商品数")) + "；\n" +
//                                "局级单位提交商品数" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("总商品数") + Optional.ofNullable(finalMergeMap.get(batch.getBatchCode())).orElse(0)) + "；\n" +
//                                "存疑数" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("存疑数")) + "；\n" +
//                                "驳回后再次提交的数量" + (null == batchMap.get(batch.getBatchCode()) ? 0 : batchMap.get(batch.getBatchCode()).get("驳回后再次提交数"));
//                        batch.setOverview(overview);
//                    });

                break;
            //物装部
            case OperationBatchConstant.MATERIAL_EQUIPMENT_DEPARTMENT:
                operationBatchPage = operationBatchMapper.selectPage(page, Wrappers.<OperationBatch>lambdaQuery()
                        .like(ObjectUtils.isNotNull(operationBatchQuery.getBatchCode()), OperationBatch::getBatchCode, operationBatchQuery.getBatchCode())
                        .like(ObjectUtils.isNotNull(operationBatchQuery.getBatchName()), OperationBatch::getBatchName, operationBatchQuery.getBatchName())
                        .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                        .in(CharSequenceUtil.isBlank(operationBatchQuery.getState()), OperationBatch::getState, OperationBatchConstant.SUBMITTED, OperationBatchConstant.FINSH)
                        .eq(CharSequenceUtil.isNotBlank(operationBatchQuery.getState()),OperationBatch::getState, operationBatchQuery.getState())
                        .orderByDesc(OperationBatch::getCreatedTime));
                //构建批次说明
                buildOverview(operationBatchPage.getRecords());
                break;
            //组长单位查询开始公示批次
            case OperationBatchConstant.LEADER_UNIT_START_PUBLICATION:
                operationBatchPage = operationBatchMapper.selectPage(page, Wrappers.<OperationBatch>lambdaQuery()
                        .like(ObjectUtils.isNotNull(operationBatchQuery.getBatchCode()), OperationBatch::getBatchCode, operationBatchQuery.getBatchCode())
                        .like(ObjectUtils.isNotNull(operationBatchQuery.getBatchName()), OperationBatch::getBatchName, operationBatchQuery.getBatchName())
                        .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                        .eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_UNDER_PUBLIC_NOTICE.getCode())
                        .orderByDesc(OperationBatch::getCreatedTime));
                //构建批次说明
                buildOverview(operationBatchPage.getRecords());
                break;
            //组长单位查询公示完成批次
            case OperationBatchConstant.LEADER_UNIT_FINISH_PUBLICATION:
                operationBatchPage = operationBatchMapper.selectPage(page, Wrappers.<OperationBatch>lambdaQuery()
                        .like(ObjectUtils.isNotNull(operationBatchQuery.getBatchCode()), OperationBatch::getBatchCode, operationBatchQuery.getBatchCode())
                        .like(ObjectUtils.isNotNull(operationBatchQuery.getBatchName()), OperationBatch::getBatchName, operationBatchQuery.getBatchName())
                        .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                        .eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_PUBLIC_NOTICE_COMPLETED.getCode())
                        .orderByDesc(OperationBatch::getCreatedTime));
                //构建批次说明
                buildOverview(operationBatchPage.getRecords());
                break;
            default:
                break;
        }


        if (ObjectUtils.isEmpty(operationBatchPage.getRecords())) {
            return new Page<>();
        }

        //获取创建人姓名
        String userNames = operationBatchPage.getRecords().stream().map(OperationBatch::getCreatedBy).distinct().collect(Collectors.joining(StrUtil.COMMA));
        Map<String, SysUser> sysUserMap = remoteUserService.getUserByUsernames(userNames, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();

        //批次驳回信息
        List<OperationBatchAuditRecord> recordList = operationBatchAuditRecordMapper.selectList(Wrappers.<OperationBatchAuditRecord>lambdaQuery()
                .eq(OperationBatchAuditRecord::getState, "2")
                .in(OperationBatchAuditRecord::getBatchCode, operationBatchPage.getRecords().stream().map(OperationBatch::getBatchCode).collect(Collectors.toList()))
                .orderByDesc(OperationBatchAuditRecord::getCreatedTime)
        );
        return operationBatchPage.convert(operationBatch -> {
            OperationBatchVO operationBatchVO = new OperationBatchVO();
            BeanUtil.copyProperties(operationBatch, operationBatchVO);
            operationBatchVO.setCreatedByName(sysUserMap.get(operationBatch.getCreatedBy()).getFullname());

            List<OperationBatchAuditRecord> arList = recordList.stream().filter(r -> r.getBatchCode().equals(operationBatch.getBatchCode())).collect(Collectors.toList());
            //驳回信息
            if(CollUtil.isNotEmpty(arList)) {
                operationBatchVO.setRejectionRecordList(arList);
                OperationBatchAuditRecord ar = arList.get(0);
                operationBatchVO.setRejectionReason(ar.getRejectionReason());
                operationBatchVO.setRejectionTime(ar.getCreatedTime());
            }
            //处理证明材料
            if(StrUtil.isNotBlank(operationBatch.getPublicityProveUrl()) && StrUtil.isNotBlank(operationBatch.getPublicityProveName())){
                String[] urls = StrUtil.split(operationBatch.getPublicityProveUrl(), StrUtil.COMMA);
                String[] names = StrUtil.split(operationBatch.getPublicityProveName(), StrUtil.COMMA);
                if (urls.length == names.length) {
                    List<PublicityProveVO> proveList = new ArrayList<>();
                    for (int i = 0; i < urls.length; i++) {
                        PublicityProveVO vo = new PublicityProveVO();
                        vo.setPublicityProveUrl(urls[i]);
                        vo.setPublicityProveName(names[i]);
                        proveList.add(vo);
                    }
                    operationBatchVO.setPublicityProveList(proveList);
                }
            }
            return operationBatchVO;
        });
    }

    /**
     * 分页查询批次详情
     *
     * @param page                      分页信息
     * @param operationBatchDetailQuery 查询条件
     * @return
     */
    @Override
    public IPage<OperationBatchDetailVO> operationBatchDetailPage(Page<OperationBatchDetailVO> page, OperationBatchDetailQuery operationBatchDetailQuery) {
        //默认查询报审列表
        if (CharSequenceUtil.isEmpty(operationBatchDetailQuery.getSubmitState())) {
            operationBatchDetailQuery.setSubmitState(NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode());
        }
        IPage<OperationBatchDetailVO> result = operationBatchMapper.operationBatchDetail(page, operationBatchDetailQuery);
        //查询商品信息
        List<Long> reqIds = result.getRecords().stream().map(OperationBatchDetailVO::getId).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>();
        List<OperationBatchDetailVO> depNames;
        //存疑记录map
        Map<Long, List<EvaluationReviewRecord>> recordMap = new HashMap<>();
        if (CollectionUtils.isEmpty(reqIds)) {
            return new Page<>();
        }
        List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                .in(NeedsRequestThirdProduct::getNeedsRequestId, reqIds));
        if (!products.isEmpty()) {
            map = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
        }
        depNames = needsRequestMergeMapper.selectMergaeRequestDeptName(reqIds);
        //查询存疑原因
        List<EvaluationReviewRecord> reviewRecords = evaluationReviewRecordMapper.selectList(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                .in(EvaluationReviewRecord::getNeedRequestId, reqIds)
                .eq(EvaluationReviewRecord::getAuditState, ReviewRecordStateEnum.STATE_DOUBT.getCode())
        );
        if(CollUtil.isNotEmpty(reviewRecords)){
            //查询员工编号
            String s = reviewRecords.stream().map(EvaluationReviewRecord::getUserName).collect(Collectors.joining(StrUtil.COMMA));
            Map<String, SysUser> userMap = remoteUserService.getUserByUsernames(s, "1",SecurityConstants.FROM_IN).getData();
            if(CollUtil.isNotEmpty(userMap)){
                reviewRecords.forEach(r -> {
                    SysUser user = userMap.get(r.getUserName());
                    if(ObjectUtil.isNotNull(user)){
                        r.setMemberUserNumber(user.getUsernumber());
                    }
                });
            }
            recordMap = reviewRecords.stream().collect(Collectors.groupingBy(EvaluationReviewRecord::getNeedRequestId));
        }
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        //处理
        List<OperationBatchDetailVO> finalDepNames = depNames;
        Map<Long, List<EvaluationReviewRecord>> finalRecordMap = recordMap;
        return buildDetailPage(result, productMap, finalDepNames, finalRecordMap);
    }

    public IPage<OperationBatchDetailVO> buildDetailPage(IPage<OperationBatchDetailVO> result,  Map<Long, NeedsRequestThirdProduct> productMap, List<OperationBatchDetailVO> finalDepNames, Map<Long, List<EvaluationReviewRecord>> finalRecordMap) {
        return result.convert(e -> {
            if (productMap.get(e.getId()) != null) {//设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            Optional<OperationBatchDetailVO> deptName = finalDepNames.stream().filter(d -> d.getId().equals(e.getId())).findFirst();
            e.setQueryMerge(WhetherEnum.NO.getCode());
            if (CharSequenceUtil.isEmpty(e.getEvaluationUserFullName())) {
                e.setEvaluationUserFullName(e.getUndertakerFullName());
            }
            if (ObjectUtil.isNull(e.getEvaluationTime())) {
                e.setEvaluationTime(e.getUndertakerTime());
            }
            deptName.ifPresent(d -> {
                String sb = e.getCreateUserDeptName() +
                        "," +
                        d.getCreateUserDeptName();
                e.setCreateUserDeptName(sb);
                e.setQueryMerge(WhetherEnum.YES.getCode()
                );
            });
            //设置存疑原因
            e.setDoubtfulReviewRecordList(finalRecordMap.get(e.getId()));
            return e;
        });
    }

    /**
     * 商品存疑
     *
     * @param operationBatchDetailDTO 请求数据
     */
    @Override
    public void review(OperationBatchDetailDTO operationBatchDetailDTO) {
        requestDoubt(operationBatchDetailDTO);
    }

    /**
     * 最终提交
     *
     * @param operationBatchDetailDTO 请求数据
     */
    @Override
    public void confirm(OperationBatchDetailDTO operationBatchDetailDTO) {
        updateAllNeedRequestData(operationBatchDetailDTO, NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode());
    }

//    /**
//     * 提交组长单位
//     *
//     * @param approvalBatchCode 报审批次号
//     * @return R<Boolean>
//     */
//    @Override
//    public Boolean submissionLeaderUnit(String approvalBatchCode) {
//        //校验报审批次号
//        if (ObjectUtil.isEmpty(approvalBatchCode)) {
//            throw new ValidateCodeException("报审批次号不能为空");
//        }
//        //查询根据批次
//        OperationBatch operationBatch = operationBatchMapper.selectOne(Wrappers.<OperationBatch>lambdaQuery()
//                .eq(OperationBatch::getBatchCode, approvalBatchCode)
//        );
//        //判断批次是否存在
//        if (ObjectUtil.isEmpty(operationBatch)) {
//            throw new ValidateCodeException("批次不存在请刷新后重试");
//        }
//        //判断批次是否已提交
//        if (ObjectUtil.isNotEmpty(operationBatch) && OperationBatchConstant.SUBMITTED.equals(operationBatch.getState())) {
//            throw new ValidateCodeException("不可重复提交");
//        }
//        //根据报审批次号查询商品状态
//        List<Long> needRequestList = operationAuditMapper.checkProductStatusByCode(approvalBatchCode);
//        //校验
//        if (ObjectUtil.isEmpty(needRequestList)) {
//            throw new ValidateCodeException("提交商品数据有误请联系管理员");
//        }
//        //根据商品id查询商品
//        List<NeedsRequest> needsRequests = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery()
//                .in(NeedsRequest::getId, needRequestList)
//        );
//        //判断校验商品状态
//        Stream.of(needsRequests)
//                .filter(Objects::nonNull)
//                .flatMap(List::stream)
//                .forEach(n -> {
//                    // 校验提交状态
//                    boolean stateInvalid = !n.getSubmitState().equals(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode());
//                    // 校验 base_price 是否为空
//                    boolean basePriceNull = n.getBasePrice() == null;
//
//                    if (stateInvalid) {
//                        throw new ValidateCodeException("存在未确认商品");
//                    }
//                    if (basePriceNull) {
//                        throw new ValidateCodeException("当前批次还存在未制定基准价的商品");
//                    }
//                });
//        //修改批次状态
//        LambdaUpdateWrapper<OperationBatch> lambdaUpdateWrapper = Wrappers.<OperationBatch>lambdaUpdate()
//                // 设置提交状态(状态 :0.待提交，1.已提交)
//                .set(OperationBatch::getState, "1")
//                //报审批次号
//                .eq(OperationBatch::getBatchCode, approvalBatchCode)
//                //添加类型(类型 10.报审，20.评审)
//                .eq(OperationBatch::getType, "10");
//        operationBatchMapper.update(null, lambdaUpdateWrapper);
//        return Boolean.TRUE;
//    }

    /**
     * 工装部审核结果导出
     *
     * @param operationBatchDetailQuery
     * @param req
     * @param resp
     */
    @Override
    public void export(OperationBatchDetailQuery operationBatchDetailQuery, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Assert.notNull(operationBatchDetailQuery.getBatchCode(), "批次信息为空");
        Page<OperationBatchDetailVO> page = new Page<>(1, 3000);
        IPage<OperationBatchDetailVO> detail = operationBatchMapper.operationBatchDetail(page, operationBatchDetailQuery);
        Assert.isTrue(CollectionUtils.isNotEmpty(detail.getRecords()), "批次下没有商品信息");
        List<EngineeringAndEquipmentExportVO> list = new ArrayList<>();
        List<EvaluationBatchMember> members = evaluationBatchMemberService.list(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .eq(EvaluationBatchMember::getEvaluationBatchCode, operationBatchDetailQuery.getBatchCode()));
        StringBuilder sb = new StringBuilder();
        for (EvaluationBatchMember member : members) {
            if (StringUtils.isNotBlank(member.getSuggestion())){
                sb.append(member.getUserFullName()).append(":").append(member.getSuggestion()).append("；");
            }
        }
        if (detail.getPages() > 0) {
            for (int i = 0; i < detail.getPages(); i++) {
                page = new Page<>(Long.parseLong(String.valueOf(i + 1)), 3000);
                detail = operationBatchMapper.operationBatchDetail(page, operationBatchDetailQuery);
                detail.getRecords().forEach(d -> {
                    EngineeringAndEquipmentExportVO vo = new EngineeringAndEquipmentExportVO();
                    BeanUtil.copyProperties(d, vo);
                    buildShortDescription(vo);
                    vo.setReviewRemark(sb.toString());
                    list.add(vo);
                });
            }
        }
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "工装部审核结果" + ".xlsx");
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("审核结果表", "数据"),
                EngineeringAndEquipmentExportVO.class, list);
        //写入信息
        workbook.write(outputStream);
    }

    public void buildShortDescription(EngineeringAndEquipmentExportVO engineeringAndEquipmentExport){
        //物料描述为商品名称+品牌+型号+产品规格+计量单位+颜色+包装规格
        //构建物料短描述，使用 String.join 方法拼接字符串，并处理空值
        NeedsRequest needsRequest = new NeedsRequest();
        BeanUtil.copyProperties(engineeringAndEquipmentExport, needsRequest);
        engineeringAndEquipmentExport.setProdInfoDescription(ProdInfoUtils.getProdInfoDescription(needsRequest));
    }

    @Override
    public Boolean setBatchSuggestion(OperationBatchSuggestionDTO dto) {
        evaluationBatchMemberService.update(null, Wrappers.<EvaluationBatchMember>lambdaUpdate()
                .set(EvaluationBatchMember::getSuggestion, dto.getSuggestion())
                .eq(EvaluationBatchMember::getEvaluationBatchCode, dto.getEvaluationBatchCode())
                .eq(EvaluationBatchMember::getUserName, dto.getUserName())
        );
        return Boolean.TRUE;
    }


    /**
     * 商品存疑
     *
     * @param operationBatchDetailDTO 商品信息
     */
    public void requestDoubt(OperationBatchDetailDTO operationBatchDetailDTO) {
//        int count = evaluationReviewRecordMapper.selectCount(Wrappers.<EvaluationReviewRecord>lambdaQuery()
//                .eq()
//
//
//        )
//        if (count > 0){
//            throw new ValidateCodeException("你已对当前商品操作过，请勿重复操作！");
//        }


        //查看批次信息
        Assert.notNull(operationBatchDetailDTO.getId(), "批次信息不能为空");
        OperationBatch operationBatch = this.baseMapper.selectById(operationBatchDetailDTO.getId());
        Assert.notNull(operationBatch, "批次信息不存在");
        //查看商品是否存在
        OperationAudit operationAudit = operationAuditMapper.selectOne(Wrappers.<OperationAudit>lambdaQuery()
                .eq(OperationAudit::getEvaluationBatchCode, operationBatch.getBatchCode())
                .eq(OperationAudit::getNeedsRequestId, operationBatchDetailDTO.getRequestId()));
        Assert.notNull(operationAudit, "批次商品信息不存在");
        //修改状态
//        operationAudit.setEvaluationRemark(operationBatchDetailDTO.getEvaluationRemark());
        operationAudit.setEvaluationState(operationBatchDetailDTO.getEvaluationState());
//        operationAudit.setEvaluationUserName(SecurityUtils.getUser().getUsername());
//        operationAudit.setEvaluationUserFullName(SecurityUtils.getUser().getFullname());
//        operationAudit.setEvaluationTime(LocalDateTime.now());
        operationAuditMapper.updateById(operationAudit);
        //评审意见记录表
        ShopUser user = SecurityUtils.getUser();
        EvaluationReviewRecord evaluationReviewRecord = new EvaluationReviewRecord();
        evaluationReviewRecord.setEvaluationBatchCode(operationBatch.getBatchCode());
        evaluationReviewRecord.setNeedRequestId(operationBatchDetailDTO.getRequestId());
        evaluationReviewRecord.setAuditState(operationBatchDetailDTO.getEvaluationState());
        evaluationReviewRecord.setEvaluationRemark(operationBatchDetailDTO.getEvaluationRemark());
        evaluationReviewRecord.setMemberType("2");
        evaluationReviewRecord.setUserId(user.getId());
        evaluationReviewRecord.setUserName(user.getUsername());
        evaluationReviewRecord.setUserFullName(user.getFullname());
        evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
        evaluationReviewRecord.setUserFullName(user.getFullname());
        evaluationReviewRecord.setOperationTime(LocalDateTime.now());
        evaluationReviewRecordMapper.insert(evaluationReviewRecord);
    }

    /**
     * 更细商品状态
     *
     * @param operationBatchDetailDTO 请求数据
     * @param state                   勾选状态
     * @param submitState             提交数据状态
     * @param stateNow                条件状态
     */
    public void updateAllNeedRequestData(OperationBatchDetailDTO operationBatchDetailDTO, String state, String submitState, String stateNow) {
        Assert.notNull(operationBatchDetailDTO.getId(), "批次信息不能为空");
        OperationBatch operationBatch = this.baseMapper.selectById(operationBatchDetailDTO.getId());
        Assert.notNull(operationBatch, "批次信息不存在");
        //查询该批次包含所有商品数据
        List<OperationAudit> operationAudits = operationAuditMapper.selectList(Wrappers.<OperationAudit>lambdaQuery().eq(OperationAudit::getEvaluationBatchCode, operationBatch.getBatchCode()));
        //提交，将 存疑商品修改为 未通过， 其他修改为通过
        if (CollectionUtils.isNotEmpty(operationAudits)) {
            List<OperationAudit> doubtRequest = operationAudits.stream().filter(o -> CharSequenceUtil.equals(o.getEvaluationState(), EvaluationStateEnum.QUESTION.getCode())).collect(Collectors.toList());
            List<OperationAudit> successRequest = operationAudits.stream().filter(o -> CharSequenceUtil.equals(o.getEvaluationState(), EvaluationStateEnum.PASS.getCode())).collect(Collectors.toList());
            //所有疑义商品 查询是否包含合并数据
            List<Long> doubt = doubtRequest.stream().map(OperationAudit::getNeedsRequestId).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(doubt)) {
                List<Long> allDoubut = needsRequestMergeMapper.selectMerageReuqestId(doubt);
                allDoubut.addAll(doubt);
                needsRequestMapper.updateRequestState(NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(), SecurityUtils.getUser().getUsername(), allDoubut.stream().distinct().collect(Collectors.toList()), NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode());
                //设置审核状态
                processAuditRecordService.insertAuditRecordList(allDoubut.stream().distinct().collect(Collectors.toList()), NeedsRequestEditUserType.GROUP_ENGINEERING_MATERIALS_EQUIPMENT.getDesc(),
                        ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), null,
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getDesc());
            }
            //所有通过数据， 查询是否包含合并数据
            List<Long> success = successRequest.stream().map(OperationAudit::getNeedsRequestId).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(success)) {
                List<Long> allSuccess = needsRequestMergeMapper.selectMerageReuqestId(success);
                allSuccess.addAll(success);
                needsRequestMapper.updateRequestState(NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(), SecurityUtils.getUser().getUsername(), allSuccess.stream().distinct().collect(Collectors.toList()), NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode());
                //设置修改记录
                processAuditRecordService.insertAuditRecordList(allSuccess.stream().distinct().collect(Collectors.toList()), NeedsRequestEditUserType.GROUP_ENGINEERING_MATERIALS_EQUIPMENT.getDesc(),
                        ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), null,
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getDesc());
            }
            //修改批次状态，已完成
            operationBatch.setState(OperationBatchConstant.FINSH);
            operationBatchMapper.updateById(operationBatch);
        }
    }

    /**
     * 构建报审批次说明
     *
     * @param operationBatchList 批次列表
     */
    public void buildOverview(List<OperationBatch> operationBatchList) {
        if (CollectionUtils.isEmpty(operationBatchList)) {
            return;
        }
        //查询合并的数量
        List<MergeSumVO> sum = needsRequestMergeMapper.selectBatchMergedCount(operationBatchList.stream().map(OperationBatch::getBatchCode).collect(Collectors.toList()));
        Map<String, Integer> mergeMap = sum.stream().collect(Collectors.toMap(MergeSumVO::getEvaluationBatchCode, MergeSumVO::getMergeNum));
        //统计商品总数
        List<TotalCountOperationBatchVO> totalCountRequest = operationBatchMapper.totalCountRequest(operationBatchList);
        //统计商品状态数量
        List<TotalCountOperationBatchVO> totalCountRequestState = operationBatchMapper.totalCountRequestState(operationBatchList);
        //统计疑义数量
        List<TotalCountOperationBatchVO> totalCountBatchEvaluationState = operationBatchMapper.totalCountBatchEvaluationState(operationBatchList);
        operationBatchList.forEach(operationBatch -> {
            StringBuilder sb = new StringBuilder();
            //批次总商品数
            Optional<TotalCountOperationBatchVO> totalRequest = totalCountRequest.stream().filter(t -> t.getEvaluationBatchCode().equals(operationBatch.getBatchCode())).findFirst();
            sb.append("合并后商品数:").append(totalRequest.map(TotalCountOperationBatchVO::getNum).orElse(0)).append(";\n");
            sb.append("合并前商品数:").append(totalRequest.map(TotalCountOperationBatchVO::getNum).orElse(0)+Optional.ofNullable(mergeMap.get(operationBatch.getBatchCode())).orElse(0)).append(";\n");
            //存疑数
            Optional<TotalCountOperationBatchVO> totalBatchEvaluationState = totalCountBatchEvaluationState.stream().filter(t -> t.getEvaluationBatchCode().equals(operationBatch.getBatchCode())
                    && t.getEvaluationState().equals(EvaluationStateEnum.QUESTION.getCode())).findFirst();
            sb.append("存疑数:").append(totalBatchEvaluationState.map(TotalCountOperationBatchVO::getNum).orElse(0)).append(";\n");
            List<TotalCountOperationBatchVO> totalCountRequestStateOneBatch = totalCountRequestState.stream().filter(t -> t.getEvaluationBatchCode().equals(operationBatch.getBatchCode())).collect(Collectors.toList());
            //公示不通过数量
            Optional<TotalCountOperationBatchVO> fail = totalCountRequestStateOneBatch.stream().filter(t -> t.getSubmitState().equals(NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode())).findFirst();
            sb.append("评审未通过数量:").append(fail.map(TotalCountOperationBatchVO::getNum).orElse(0)).append(";\n");
            //公示中数量
            Optional<TotalCountOperationBatchVO> announced = totalCountRequestStateOneBatch.stream().filter(t -> t.getSubmitState().equals(NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode())).findFirst();
            sb.append("公示中数量:").append(announced.map(TotalCountOperationBatchVO::getNum).orElse(0)).append(";\n");
            //公示通过数量
            Optional<TotalCountOperationBatchVO> success = totalCountRequestStateOneBatch.stream().filter(t -> t.getSubmitState().equals(NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode())).findFirst();
            sb.append("公示通过数量:").append(success.map(TotalCountOperationBatchVO::getNum).orElse(0)).append(";\n");
            //公示未通过数量
            Optional<TotalCountOperationBatchVO> pass = totalCountRequestStateOneBatch.stream().filter(t -> t.getSubmitState().equals(NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode())).findFirst();
            sb.append("公示未通过数量:").append(pass.map(TotalCountOperationBatchVO::getNum).orElse(0)).append(";");
            operationBatch.setOverview(sb.toString());
        });
    }

    /**
     * 开始公示
     *
     * @param operationBatchDetailDTO 请求数据
     */
    @Override
    public void startPublicity(OperationBatchDetailDTO operationBatchDetailDTO) {
        this.updateAllNeedRequestData(operationBatchDetailDTO);
    }

    /**
     * 开始公示导出
     *
     * @param startPublicityExportQuery 查询请求数据
     * @param req                       请求对象
     * @param resp                      响应对象
     * @throws IOException
     */
    @Override
    public void exportStartPublicity(StartPublicityExportQuery startPublicityExportQuery, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Assert.isTrue(CollectionUtil.isNotEmpty(startPublicityExportQuery.getBatchCodes()), "请选择批次");
        //校验是否上传证明材料
        Integer count = operationBatchMapper.selectCount(Wrappers.<OperationBatch>lambdaQuery()
                .in(OperationBatch :: getBatchCode, startPublicityExportQuery.getBatchCodes())
                .eq(OperationBatch :: getState, OperateBatchStateEnum.BATCH_STATE_UNDER_PUBLIC_NOTICE.getCode())
                .eq(OperationBatch :: getType, OperationBatchConstant.EVALUATION_INSTANCE)
                .eq(OperationBatch :: getPublicityProveState, OperationBatchConstant.SUBMITTED));
        Assert.isTrue(count == startPublicityExportQuery.getBatchCodes().size(), "请先补全批次公示证明材料");
        Page<OperationBatchDetailVO> page = new Page<>(1, 5000);
        startPublicityExportQuery.setSubmitState(NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode());
        IPage<OperationBatchDetailVO> detail = operationBatchMapper.selectStartPublicityData(page, startPublicityExportQuery);
        Assert.isTrue(CollectionUtils.isNotEmpty(detail.getRecords()), "批次下没有商品信息");
        List<StartPublicityExportVO> list = new ArrayList<>();
        if (detail.getPages() > 0) {
            for (int i = 0; i < detail.getPages(); i++) {
                page = new Page<>(Long.parseLong(String.valueOf(i + 1)), 3000);
                detail = operationBatchMapper.selectStartPublicityData(page, startPublicityExportQuery);
                detail.getRecords().forEach(d -> {
                    StartPublicityExportVO vo = new StartPublicityExportVO();
                    BeanUtil.copyProperties(d, vo);
                    if(d.getSubmitState().equals(NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode())){
                        vo.setPublicityState("");
                    }
                    buildShortDescription(vo);
                    list.add(vo);
                });
            }
        }
        int row = list.size();
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "开始公示数据" + ".xlsx");
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("开始公示数据", "开始公示数据"),
                StartPublicityExportVO.class, list);
        Sheet sheet = workbook.getSheetAt(0);
        String[] genderOptions = {"通过", "不通过"};
        // 5. 创建数据验证规则
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = helper.createExplicitListConstraint(genderOptions);

        // 6. 设置下拉框的应用范围（比如第 2 行到第 100 行的第 2 列）
        CellRangeAddressList addressList = new CellRangeAddressList(2, row+2, 30, 30);
        DataValidation validation = helper.createValidation(constraint, addressList);
        // 7. 添加下拉框到 Sheet
        sheet.addValidationData(validation);
        //写入信息
        workbook.write(outputStream);
    }

    /**
     * 开始公示导入
     *
     * @param file 上传文件
     * @throws IOException
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportStartPublicityResultVO importStartPublicity(MultipartFile file) throws Exception {
        //导入参数
        ImportParams importParams = new ImportParams();
        //设置必需校验
        // 设置表头行数为2行（前两行作为表头或需要跳过的行），数据从第三行开始读取
        importParams.setHeadRows(2);
        //从excel表格中提取数据
        ExcelImportResult<StartPublicityExportVO> importList = ExcelImportUtil.importExcelMore(file.getInputStream(), StartPublicityExportVO.class, importParams);
        //创建返回值vo
        ImportStartPublicityResultVO result = new ImportStartPublicityResultVO();
        //获得成功数
        List<StartPublicityExportVO> list = importList.getList();
        //添加失败集合
        if (!org.springframework.util.CollectionUtils.isEmpty(importList.getFailList())) {
            //设置失败数据
            result.setErrorList(importList.getFailList());
            return result;
        }
        //空excel
        if (CollectionUtils.isEmpty(list) && CollectionUtils.isEmpty(importList.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //判断成功数据为空
        if (CollectionUtils.isEmpty(list)) {
            result.setFailSize(importList.getFailList().size());
            //设置失败数据
            result.setErrorList(importList.getFailList());
            //设置成功条数
            result.setSuccessSize(0);
            //设置成功数据
            result.setSuccessList(null);
            //返回
            return result;
        }
        //处理数据
        //1.按批次号分组
        Map<String, List<StartPublicityExportVO>> importMap = list.stream().collect(Collectors.groupingBy(StartPublicityExportVO::getEvaluationBatchCode));
        //2.根据批次号查询数据，并校验导入数据是否一致
        //3.校验导入数据是否一致
        for (Map.Entry<String, List<StartPublicityExportVO>> entry : importMap.entrySet()) {
            String batchCode = entry.getKey();
            //根据批次号查询数据库商品数据
            List<OperationAudit> operationAudits = operationAuditMapper.selectList(Wrappers.<OperationAudit>lambdaQuery()
                    .eq(OperationAudit::getEvaluationBatchCode, batchCode)
                    .eq(OperationAudit::getEvaluationState,ReviewRecordStateEnum.STATE_PASS.getCode()));
            //获取导入数据
            List<StartPublicityExportVO> importBatchCodeList = entry.getValue();

            //过滤出导入与数据库存在的相同数据
            List<String> batchIdsList = importBatchCodeList.stream()
                    .map(StartPublicityExportVO::getEvaluationBatchCode)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            List<OperationAudit> filteredDbList = operationAudits.stream()
                    .filter(dbItem -> {
                        return dbItem.getEvaluationBatchCode() != null && batchIdsList.contains(dbItem.getEvaluationBatchCode());
                    })
                    .collect(Collectors.toList());
            Assert.isTrue(filteredDbList.size() == batchIdsList.size(), "批次:"+batchCode+"导入数据有缺失，请补齐后重新上传");
        }
        //批次数据一致，再处理数据
        for (Map.Entry<String, List<StartPublicityExportVO>> entry : importMap.entrySet()) {
            //处理完更新批次状态
            OperationBatch operationBatchDb = operationBatchMapper.selectOne(Wrappers.<OperationBatch>lambdaUpdate().eq(OperationBatch::getBatchCode, entry.getKey()));
            Assert.notNull(operationBatchDb, entry.getKey() + "操作批次不存在");
            //处理数据
            Assert.isTrue(CollectionUtil.isNotEmpty(entry.getValue()), "批次:"+entry.getKey()+"数据为空");
            handleImportData(entry.getValue());
            operationBatchDb.setState(OperateBatchStateEnum.BATCH_STATE_PUBLIC_NOTICE_COMPLETED.getCode());
            operationBatchMapper.updateById(operationBatchDb);
        }
        return new ImportStartPublicityResultVO();
    }

    /**
     * 上传公示证明材料
     *
     * @param operationBatch
     */
    @Override
    public void uploadPublicityProve(OperationBatch operationBatch) {
        OperationBatch operationBatchDb = operationBatchMapper.selectById(operationBatch.getId());
        Assert.notNull(operationBatchDb, "操作批次不存在");
        Assert.isTrue(operationBatchDb.getPublicityProveState().equals("0"), "公示证明材料已上传，不能重复上传");
        //更新数据库
        if(CollectionUtils.isNotEmpty(operationBatch.getPublicityProveList())){
            operationBatchDb.setPublicityProveUrl(operationBatch.getPublicityProveList().stream()
                    .filter(Objects::nonNull)
                    .map(PublicityProveVO::getPublicityProveUrl)
                    .collect(Collectors.joining(",")));
            operationBatchDb.setPublicityProveName(operationBatch.getPublicityProveList().stream()
                    .filter(Objects::nonNull)
                    .map(PublicityProveVO::getPublicityProveName)
                    .collect(Collectors.joining(",")));
        }
        operationBatchDb.setPublicityProveState(operationBatch.getPublicityProveState());
        operationBatchMapper.updateById(operationBatchDb);
    }

    public void handleImportData(List<StartPublicityExportVO> importBatchCodeList){
        //获取该批次通过数据与不通过数据
        List<StartPublicityExportVO> failBatchCodeList = importBatchCodeList.stream().filter(o -> CharSequenceUtil.equals(o.getPublicityState(), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(failBatchCodeList)){
            //根据提报单号查询商品数据
            List<NeedsRequest> doubtRequest = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery().in(NeedsRequest::getPurchaseRecord, failBatchCodeList.stream().map(StartPublicityExportVO::getPurchaseRecord).collect(Collectors.toList())));
            //按提报单号分组
            Map<String, List<NeedsRequest>> doubtMap = doubtRequest.stream().collect(Collectors.groupingBy(NeedsRequest::getPurchaseRecord));
            for (Map.Entry<String, List<NeedsRequest>> entry : doubtMap.entrySet()) {
                //所有疑义商品 查询是否包含合并数据
                List<Long> doubt = entry.getValue().stream().map(NeedsRequest::getId).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(doubt)) {
                    List<Long> allDoubut = needsRequestMergeMapper.selectMerageReuqestId(doubt);
                    allDoubut.addAll(doubt);
                    //获取不通过意见
                    StartPublicityExportVO startPublicityExportVO = failBatchCodeList.stream().filter(o -> CharSequenceUtil.equals(o.getPurchaseRecord(), entry.getKey())).findFirst().orElse(null);

                    needsRequestMapper.updatePublicityRequestState(NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(), SecurityUtils.getUser().getUsername(),
                            allDoubut.stream().distinct().collect(Collectors.toList()), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(), ObjectUtil.isNotEmpty(startPublicityExportVO) && StrUtil.isNotBlank(startPublicityExportVO.getPublicityOpinion()) ? startPublicityExportVO.getPublicityOpinion() : null);

                    processAuditRecordService.insertAuditRecordList(allDoubut.stream().distinct().collect(Collectors.toList()), NeedsRequestEditUserType.LEADER_UNIT.getDesc(),
                            ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), ObjectUtil.isNotEmpty(startPublicityExportVO) && StrUtil.isNotBlank(startPublicityExportVO.getPublicityOpinion()) ? startPublicityExportVO.getPublicityOpinion() : null,
                            NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getDesc());
                }
            }
        }
        //所有通过数据，查询是否包含合并数据
        List<StartPublicityExportVO> successBatchCodeList = importBatchCodeList.stream().filter(o -> CharSequenceUtil.equals(o.getPublicityState(), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(successBatchCodeList)){
            //根据提报单号查询商品数据
            List<NeedsRequest> successRequest = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery().in(NeedsRequest::getPurchaseRecord, successBatchCodeList.stream().map(StartPublicityExportVO::getPurchaseRecord).collect(Collectors.toList())));
            List<Long> success = successRequest.stream().map(NeedsRequest::getId).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(success)) {
                List<Long> allSuccess = needsRequestMergeMapper.selectMerageReuqestId(success);
                allSuccess.addAll(success);
                needsRequestMapper.updateRequestState(NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(), SecurityUtils.getUser().getUsername(), allSuccess.stream().distinct().collect(Collectors.toList()), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode());
                processAuditRecordService.insertAuditRecordList(allSuccess.stream().distinct().collect(Collectors.toList()), NeedsRequestEditUserType.LEADER_UNIT.getDesc(),
                        ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), null,
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getDesc());
            }
        }
    }
    public void buildShortDescription(StartPublicityExportVO startPublicityExportVO){
        //物料描述为商品名称+品牌+型号+产品规格+计量单位+颜色+包装规格
        //构建物料短描述，使用 String.join 方法拼接字符串，并处理空值
        NeedsRequest needsRequest = new NeedsRequest();
        BeanUtil.copyProperties(startPublicityExportVO, needsRequest);
        startPublicityExportVO.setProdInfoDescription(ProdInfoUtils.getProdInfoDescription(needsRequest));
    }

    /**
     * 更细商品状态
     *
     * @param operationBatchDetailDTO 请求数据
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAllNeedRequestData(OperationBatchDetailDTO operationBatchDetailDTO) {
        Assert.isTrue(CollectionUtil.isNotEmpty(operationBatchDetailDTO.getIds()), "请勾选批次");
        List<OperationBatch> operationBatchs = this.baseMapper.selectList(Wrappers.<OperationBatch>lambdaQuery()
                .in(OperationBatch::getId, operationBatchDetailDTO.getIds()));
        Assert.notNull(CollectionUtil.isNotEmpty(operationBatchs), "批次信息不存在");
        for (OperationBatch operationBatch : operationBatchs) {
            if (!OperateBatchStateEnum.BATCH_STATE_COMPLETED.getCode().equals(operationBatch.getState())) {
                throw new ValidateCodeException("选择的批次没有完成会审，不能开始公示！");
            }
        }
        //获取批次号
        List<String> batchCodes = operationBatchs.stream().map(OperationBatch::getBatchCode).collect(Collectors.toList());
        //查询该批次包含所有商品数据
        List<BusinessDataVO> businessDataVOS = operationAuditMapper.queryBusinessDataOnEvaluationBatchCodes(batchCodes);
        if (CollectionUtil.isNotEmpty(businessDataVOS)) {
            List<Long> needsRequestIds = businessDataVOS.stream().filter(o->NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode().equals(o.getSubmitState())).map(BusinessDataVO::getNeedsRequestId).distinct().collect(Collectors.toList());
            //提交，将 会审通过的变成 公示中
            if (CollectionUtils.isNotEmpty(needsRequestIds)) {
                int totalSize = needsRequestIds.size();
                for (int i = 0; i < totalSize; i += 1000) {
                    int endIndex = Math.min(i + 1000, totalSize);
                    List<Long> successBatchIds = new ArrayList<>(needsRequestIds.subList(i, endIndex));
                    List<Long> ids = needsRequestMergeMapper.selectMerageReuqestId(successBatchIds);
                    if (!CollectionUtils.isEmpty(ids)) {
                        ids.addAll(successBatchIds);
                        successBatchIds = ids.stream().distinct().collect(Collectors.toList());
                    }
                    LambdaUpdateWrapper<NeedsRequest> wrapper = Wrappers.<NeedsRequest>lambdaUpdate()
                            .in(NeedsRequest::getId, successBatchIds)
                            .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                            .set(NeedsRequest::getSubmitState, NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode());
                    needsRequestMapper.update(null, wrapper);
                    processAuditRecordService.insertAuditRecordList(successBatchIds, NeedsRequestEditUserType.GROUP_ENGINEERING_MATERIALS_EQUIPMENT.getDesc(),
                            "", "",
                            NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getDesc());
                }
            }
        }
        operationBatchMapper.update(null, Wrappers.<OperationBatch>lambdaUpdate()
                .in(OperationBatch::getId, operationBatchDetailDTO.getIds())
                .set(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_UNDER_PUBLIC_NOTICE.getCode())
        );
    }
}
