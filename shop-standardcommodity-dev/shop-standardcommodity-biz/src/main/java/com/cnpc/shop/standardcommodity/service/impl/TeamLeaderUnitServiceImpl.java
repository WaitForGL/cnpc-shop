package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.dto.InitialReviewRejectedDTO;
import com.cnpc.shop.standardcommodity.dto.teamleader.ImportTeamLeaderAudit;
import com.cnpc.shop.standardcommodity.dto.teamleader.ImportTeamLeaderAuditResult;
import com.cnpc.shop.standardcommodity.dto.teamleader.TeamLeaderUnitAuditDTO;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestMerge;
import com.cnpc.shop.standardcommodity.entity.OperationAudit;
import com.cnpc.shop.standardcommodity.entity.ProcessAuditRecord;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.listener.ExcelBatchReadListener;
import com.cnpc.shop.standardcommodity.mapper.AuditReferencePriceMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMergeMapper;
import com.cnpc.shop.standardcommodity.mapper.OperationAuditMapper;
import com.cnpc.shop.standardcommodity.mapper.es.EsRejectedProductMapper;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.service.OperationAuditService;
import com.cnpc.shop.standardcommodity.service.ProcessAuditRecordService;
import com.cnpc.shop.standardcommodity.service.TeamLeaderUnitService;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedRequestMergedVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestExportVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @title: TeamLeaderUnitServiceImpl
 * @Author: wangyangyang
 * @Data: 2025/2/20 9:20
 * @Version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeamLeaderUnitServiceImpl implements TeamLeaderUnitService {

    /**
     * 商品合并mapper
     */
    private final NeedsRequestMergeMapper needsRequestMergeMapper;

    /**
     * 商品基础信息mapper
     */
    private final NeedsRequestMapper needsRequestMapper;

    /**
     * 商品基础信息mapper
     */
    private final OperationAuditMapper operationAuditMapper;

    /**
     * 拒绝商品池mapper
     */
    private final EsRejectedProductMapper esRejectedProductMapper;

    /**
     * 流程审核记录
     */
    private final ProcessAuditRecordService processAuditRecordService;
    private final NeedsRequestService needsRequestService;
    private final OperationAuditService operationAuditService;
    private final AuditReferencePriceMapper auditReferencePriceMapper;


    /**
     * 组长单位初审驳回
     *
     * @param initialReviewRejectedDTO 初审驳回参数
     * @return Boolean
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean initialReviewRejected(InitialReviewRejectedDTO initialReviewRejectedDTO) {
        //获取当前登录人
        ShopUser user = SecurityUtils.getUser();
        //获取最终提报id集
        List<Long> mainNeedRequestIds = initialReviewRejectedDTO.getMainNeedRequestIds();
        //根据最终提报id查询所有商品id(包含合并前)
        List<Long> finallyNeedRequestIds = getMainNeedRequestIds(mainNeedRequestIds);
        //去除重复的商品id
        finallyNeedRequestIds = finallyNeedRequestIds.stream().distinct().collect(Collectors.toList());
        // 根据所有id修改商品基础信息状态
        NeedRequestAuditEnum auditEnum = NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN;
        LambdaUpdateWrapper<NeedsRequest> updateNeedsRequestWrapper = Wrappers.<NeedsRequest>lambdaUpdate()
                // 设置要更新的状态值(组长单位初审驳回)
                .set(NeedsRequest::getSubmitState, auditEnum.getCode())
                // 根据 ID 列表进行更新
                .in(NeedsRequest::getId, finallyNeedRequestIds)
                //前置状态(运营专员报审已确认)
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode());
        needsRequestMapper.update(null, updateNeedsRequestWrapper);
        //记录驳回意见
        LambdaUpdateWrapper<OperationAudit> updateOperationAuditWrapper = Wrappers.<OperationAudit>lambdaUpdate()
                // 设置驳回意见
                .set(OperationAudit::getFinalRejection, initialReviewRejectedDTO.getFinalRejection())
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                //设置组长单位驳回人
                .set(OperationAudit::getFirstInstanceRejection, user.getUsername())
                // 根据 ID 列表进行更新
                .in(OperationAudit::getNeedsRequestId, mainNeedRequestIds);
        operationAuditMapper.update(null, updateOperationAuditWrapper);
        //设置审核记录
        processAuditRecordService.insertAuditRecordList(mainNeedRequestIds, NeedsRequestEditUserType.LEADER_UNIT.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), initialReviewRejectedDTO.getFinalRejection(),
                auditEnum.getCode(), auditEnum.getDesc());
        return Boolean.TRUE;
    }

    /**
     * 根据最终提报id查询所有商品id(包含合并前)
     *
     * @param mainNeedRequestIds 最终提报id集
     * @return 合并前商品集
     */
    @Override
    public List<Long> getMainNeedRequestIds(List<Long> mainNeedRequestIds) {
        List<NeedRequestMergedVO> needRequestMergedList = needsRequestMergeMapper.selectNeedRequestId(mainNeedRequestIds);
        //创建集合存储最终修改的商品id
        List<Long> finallyNeedRequestIds = new ArrayList<>(mainNeedRequestIds);
        //判断是否存在被合并id
        if (ObjectUtil.isNotEmpty(needRequestMergedList)) {
            //遍历获取被合并id
            needRequestMergedList.forEach(n ->
                    finallyNeedRequestIds.addAll(Arrays.stream(n.getAllChainsAreMerged().split(","))
                            .map(Long::parseLong)
                            .collect(Collectors.toList()))
            );
        }
        return finallyNeedRequestIds;
    }

    @Override
    public Boolean initialReviewPassed(TeamLeaderUnitAuditDTO dto) {
        // 组长单位初审通过
        //获取最终提报id集
        //根据最终提报id查询所有商品id(包含合并前)
        List<Long> finallyNeedRequestIds = this.getMainNeedRequestIds(dto.getNeedsRequestIds());
        //去除重复的商品id
        finallyNeedRequestIds = finallyNeedRequestIds.stream().distinct().collect(Collectors.toList());
        // 根据所有id修改商品基础信息状态
        NeedRequestAuditEnum auditEnum = NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS;
        LambdaUpdateWrapper<NeedsRequest> updateNeedsRequestWrapper = Wrappers.<NeedsRequest>lambdaUpdate()
                // 设置要更新的状态值(组长单位初审驳回)
                .set(NeedsRequest::getSubmitState, auditEnum.getCode())
                // 根据 ID 列表进行更新
                .in(NeedsRequest::getId, finallyNeedRequestIds)
                //前置状态(运营专员报审已确认)
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode());
        needsRequestMapper.update(null, updateNeedsRequestWrapper);
        //记录审核时间
        LambdaUpdateWrapper<OperationAudit> updateOperationAuditWrapper = Wrappers.<OperationAudit>lambdaUpdate()
                // 设置驳回意见
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                // 根据 ID 列表进行更新
                .in(OperationAudit::getNeedsRequestId, finallyNeedRequestIds);
        operationAuditMapper.update(null, updateOperationAuditWrapper);
        //设置审核记录
        processAuditRecordService.insertAuditRecordList(dto.getNeedsRequestIds(), NeedsRequestEditUserType.LEADER_UNIT.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                auditEnum.getCode(), auditEnum.getDesc());
        return Boolean.TRUE;
    }

    /**
     * 获取导出列表
     *
     * @param initialReviewRejectedDTO 导出报审批次商品数据
     * @return 商品数据信息
     */
    @Override
    public List<NeedsRequestExportVO> exportApplyBatchGoods(InitialReviewRejectedDTO initialReviewRejectedDTO) {
        return Collections.emptyList();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ImportTeamLeaderAuditResult importTeamLeaderAudit(MultipartFile file) throws Exception {
        ImportTeamLeaderAuditResult importResult = new ImportTeamLeaderAuditResult();
        List<ImportTeamLeaderAudit> failList = new ArrayList<>();
        //处理数据
        List<ProcessAuditRecord> logs = new ArrayList<>();
        //处理超时数据
        List<NeedsRequest> updateNeedsRequests = new ArrayList<>();
        List<OperationAudit> updateOperations = new ArrayList<>();
        // 使用EasyExcel进行读取，注册分页读取监听器
        List<Integer> successList = new ArrayList<>();
        try (InputStream inputStream = file.getInputStream()) {
            EasyExcelFactory.read(inputStream, ImportTeamLeaderAudit.class, new ExcelBatchReadListener<ImportTeamLeaderAudit>(dataList -> {
                successList.add(dataList.size());
                for (int i = dataList.size() - 1; i >= 0; i--) {
                    ImportTeamLeaderAudit overdueOrderImport = dataList.get(i);
                    //校验必填项
                    String errorMsg = checkRequireColumn(overdueOrderImport);
                    if (StringUtils.isNotBlank(errorMsg)) {
                        overdueOrderImport.setErrorMsg(errorMsg);
                        failList.add(overdueOrderImport);
                        dataList.remove(i);
                    }
                }
                if (dataList.isEmpty()) {
                    return;
                }
                processData(dataList, updateNeedsRequests, updateOperations, failList, logs);
            })).sheet().doRead();
            if (ObjectUtil.isEmpty(failList)) {
                //更新数据
                if (!updateNeedsRequests.isEmpty()) {
                    needsRequestService.updateBatchById(updateNeedsRequests);
                }
                //更新数据
                if (!updateOperations.isEmpty()) {
                    operationAuditService.updateBatchById(updateOperations);
                }
                //更新数据
                if (!logs.isEmpty()) {
                    //设置审核记录
                    processAuditRecordService.saveBatch(logs);
                }
                importResult.setSuccessSize(successList.isEmpty() ? 0 : successList.stream().mapToInt(Integer::intValue).sum());
            } else {
                importResult.setSuccessSize(0);
            }
            importResult.setFailSize(failList.size());
            importResult.setErrorList(failList);
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            throw e;
        }
        return importResult;
    }

    public String checkRequireColumn(ImportTeamLeaderAudit importTeamLeaderAudit) {
        String errorMsg = "";
        if (StringUtils.isBlank(importTeamLeaderAudit.getPurchaseRecord())) {
            errorMsg += "提报单号不能为空!";
        }
        String resultCode = TeamLeaderAuditResultEnum.getCodeByDesc(importTeamLeaderAudit.getTeamLeaderAuditResult());
        //审核结果必须是枚举中规定的审核结果
        if (StringUtils.isBlank(resultCode)) {
            errorMsg += "审核结果不能为空!";
        }
        //当审核结果是驳回时，必须填写审核意见
        else if (!TeamLeaderAuditResultEnum.PASS.getDesc().equals(importTeamLeaderAudit.getTeamLeaderAuditResult()) && StringUtils.isBlank(importTeamLeaderAudit.getTeamLeaderAuditRemark())) {
            errorMsg += "审核结果是驳回时，审核意见不能为空!";
        }
        return errorMsg;
    }

    public void processData(List<ImportTeamLeaderAudit> dataList, List<NeedsRequest> updateNeedsRequests, List<OperationAudit> updateOperations,
                            List<ImportTeamLeaderAudit> failList, List<ProcessAuditRecord> logs) {
        //1.查询所有的需求提报主表
        List<String> purchaseRecords = dataList.stream().map(ImportTeamLeaderAudit::getPurchaseRecord).collect(Collectors.toList());
        List<NeedsRequest> needsRequests = needsRequestMapper.selectList(Wrappers.lambdaQuery(NeedsRequest.class)
                .in(NeedsRequest::getPurchaseRecord, purchaseRecords));
        Map<String, NeedsRequest> needRequestMap = needsRequests.stream().collect(Collectors.toMap(NeedsRequest::getPurchaseRecord, Function.identity()));
        //2.根据提报id查询合并前的商品id
        List<Long> needRequestIds = needsRequests.stream().map(NeedsRequest::getId).collect(Collectors.toList());
        List<NeedRequestMergedVO> needRequestMergedList = needsRequestMergeMapper.selectNeedRequestId(needRequestIds);
        Map<Long, NeedRequestMergedVO> mergedMap = needRequestMergedList.stream().collect(Collectors.toMap(a -> Long.parseLong(a.getAinNeedRequestId()), Function.identity(),
                (exist, replace) -> exist));
        //创建集合存储最终修改的商品id
        List<Long> finallyNeedRequestIds = new ArrayList<>(needRequestIds);
        //判断是否存在被合并id
        if (ObjectUtil.isNotEmpty(needRequestMergedList)) {
            //遍历获取被合并id
            needRequestMergedList.forEach(n ->
                    finallyNeedRequestIds.addAll(Arrays.stream(n.getAllChainsAreMerged().split(","))
                            .map(Long::parseLong)
                            .collect(Collectors.toList()))
            );
        }
        //3.查询所有的审核主表信息
        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
                .in(OperationAudit::getNeedsRequestId, finallyNeedRequestIds));
        Map<Long, OperationAudit> auditMap = auditList.stream().collect(Collectors.toMap(OperationAudit::getNeedsRequestId, Function.identity(),
                (exist, replace) -> exist));
        Map<String, ImportTeamLeaderAudit> importAuditMap = dataList.stream().collect(Collectors.toMap(ImportTeamLeaderAudit::getPurchaseRecord, Function.identity()
                , (exist, replace) -> exist));
        importAuditMap.forEach((purchaseRecord, importTeamLeaderAudit) -> {
            NeedsRequest needsRequest = needRequestMap.get(purchaseRecord);
            if (needsRequest == null) {
                importTeamLeaderAudit.setErrorMsg("采购需求不存在");
                failList.add(importTeamLeaderAudit);
                return;
            }
            if (!NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode().equals(needsRequest.getSubmitState())) {
                importTeamLeaderAudit.setErrorMsg("采购需求处于【" + NeedRequestAuditEnum.getDescByCode(needsRequest.getSubmitState()) + "】，无法由组长单位审核");
                failList.add(importTeamLeaderAudit);
                return;
            }

            NeedRequestAuditEnum statusEnum;
            if (TeamLeaderAuditResultEnum.PASS.getDesc().equals(importTeamLeaderAudit.getTeamLeaderAuditResult())) {
                statusEnum = NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS;
            } else {
                statusEnum = NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN;
            }
            NeedRequestMergedVO mergedVO = mergedMap.get(needsRequest.getId());
            List<Long> simpleRequestAndMergeIds = new ArrayList<>();
            simpleRequestAndMergeIds.add(needsRequest.getId());
            if (mergedVO != null) {
                simpleRequestAndMergeIds.addAll(Arrays.stream(mergedVO.getAllChainsAreMerged().split(","))
                        .map(Long::parseLong).collect(Collectors.toList()));
            }
            for (Long requestId : simpleRequestAndMergeIds) {
                //设置需求提报信息
                NeedsRequest updateNeedRequest = new NeedsRequest();
                updateNeedRequest.setId(requestId);
                updateNeedRequest.setSubmitState(statusEnum.getCode());
                updateNeedsRequests.add(updateNeedRequest);

                //设置审核信息
                OperationAudit operationAudit = auditMap.get(requestId);
                if (operationAudit != null) {
                    OperationAudit updateAudit = new OperationAudit();
                    updateAudit.setId(operationAudit.getId());
                    updateAudit.setAuditTime(LocalDateTime.now());
                    updateAudit.setFinalRejection(importTeamLeaderAudit.getTeamLeaderAuditRemark());
                    updateAudit.setFirstInstanceRejection(SecurityUtils.getUser().getUsername());
                    updateOperations.add(updateAudit);
                }
                //审核记录信息
                ProcessAuditRecord processAuditRecord = processAuditRecordService.buildAuditRecord(
                        requestId,
                        NeedsRequestEditUserType.LEADER_UNIT.getDesc(),
                        ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(),
                        importTeamLeaderAudit.getTeamLeaderAuditRemark(),
                        statusEnum.getCode(),
                        statusEnum.getDesc()
                );
                logs.add(processAuditRecord);
            }
        });
    }


}
