package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.entity.SysRole;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.constant.OperationBatchConstant;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.evaluationreview.*;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.vo.EquipmentApprovedVO;
import com.cnpc.shop.standardcommodity.vo.evaluationreview.EvaluationMemberExportVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.BusinessDataVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedRequestMergedVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 评审Service
 *
 * @author zjw
 * @date 2025-02-19 08:45:34
 */
@Service
@RequiredArgsConstructor
public class EvaluationReviewServiceImpl implements EvaluationReviewService {

    private final OperationBatchService operationBatchService;
    private final EvaluationBatchMemberService evaluationBatchMemberService;
    private final NeedsRequestService needsRequestService;
    private final OperationAuditService operationAuditService;
    private final EvaluationReviewRecordService evaluationReviewRecordService;
    private final RemoteRoleService remoteRoleService;
    private final ProcessAuditRecordService processAuditRecordService;
    private final TeamLeaderUnitService teamLeaderUnitService;
    private final NeedsRequestMergeMapper needsRequestMergeMapper;
    private final OperationAuditMapper operationAuditMapper;

    /**
     * 商品基础信息mapper
     */
    private final NeedsRequestMapper needsRequestMapper;
    private final NeedsRequestSummaryConfigMapper needsRequestSummaryConfigMapper;
    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createEvaluation(CreateEvaluationDTO createEvaluationDTO) {
        // 1. 校验评审批次名称是否已存在
        int count = operationBatchService.count(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getType, "20")
                .and(o -> o.eq(OperationBatch::getBatchName, createEvaluationDTO.getEvaluationName()).or().eq(OperationBatch::getBatchCode, createEvaluationDTO.getEvaluationBatchCode()))
        );
        if (count > 0) {
            throw new ValidateCodeException("评审名称或评审批次已存在！");
        }
        // 2. 业务流程状态校验
        int count2 = needsRequestService.count(Wrappers.<NeedsRequest>lambdaQuery()
                .in(NeedsRequest::getId, createEvaluationDTO.getNeedsRequestIds())
                .ne(NeedsRequest::getSubmitState, NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode())
        );
        if (count2 > 0) {
            throw new ValidateCodeException("存在业务状态不是组长单位初审通过的商品！");
        }
        // 3. 批次表新建评审批次
        OperationBatch operationBatch = new OperationBatch();
        operationBatch.setEvaluationTime(createEvaluationDTO.getEvaluationTime());
        operationBatch.setBatchCode(createEvaluationDTO.getEvaluationBatchCode());
        operationBatch.setBatchName(createEvaluationDTO.getEvaluationName());
        operationBatch.setType("20");
        // 创建评审批次时批次状态为排重中
        operationBatch.setState(OperateBatchStateEnum.BATCH_STATE_MERGING.getCode());
        operationBatchService.save(operationBatch);
//        // 4. 将评审组成员存储到评审批次成员表
//        insertEvaluationBatchMember(createEvaluationDTO);
        // 5. 业务扩展表将评审业务数据赋默认值，并赋批次内编号
        List<OperationAudit> operationAuditList = operationAuditService.list(Wrappers.<OperationAudit>lambdaQuery()
                .in(OperationAudit::getNeedsRequestId, createEvaluationDTO.getNeedsRequestIds())
                .orderByAsc(OperationAudit::getId)
                .select(OperationAudit::getId, OperationAudit::getEvaluationBatchCode, OperationAudit::getEvaluationState)
        );
//        int num = 1;
        for (OperationAudit operationAudit : operationAuditList) {
            if (StringUtils.hasText(operationAudit.getEvaluationBatchCode()) || StringUtils.hasText(operationAudit.getEvaluationState())) {
                throw new ValidateCodeException("勾选的业务已存在评审批次中，不可创建评审！");
            }
            operationAudit.setEvaluationBatchCode(createEvaluationDTO.getEvaluationBatchCode());
            operationAudit.setEvaluationBatchName(createEvaluationDTO.getEvaluationName());
            // 再评审开始的时候设置状态为0
//            operationAudit.setEvaluationState(EvaluationStateEnum.UNDERWAY.getCode());
            // 再评审开始的时候设置批次内编号
//            operationAudit.setEvaluationInBatchNo(num);
//            num++;
        }
        operationAuditService.updateBatchById(operationAuditList);
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean rejectionBeforeReview(EvaluationAuditDTO evaluationAuditDTO) {
        if (!EvaluationAuditOperateEnum.BEFORE_REVIEW.getCode().equals(evaluationAuditDTO.getAuditStatus())) {
            throw new ValidateCodeException("审核状态有误！");
        }
        List<BusinessDataVO> businessDataVO = operationAuditService.queryBusinessDataOnNeedsIds(evaluationAuditDTO.getNeedsRequestIds());
        if (CollectionUtils.isEmpty(businessDataVO)) {
            throw new ValidateCodeException("业务数据存在异常！");
        }
        // 校验
        beforeReviewVerification(evaluationAuditDTO, businessDataVO);
        // 获取当前用户角色列表
        Set<String> roleCodes = getRoleCodes();
        // 获取当前操作人
        ShopUser sysUser = SecurityUtils.getUser();

        // 评审批次状态
        OperationBatch one = operationBatchService.getOne(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getType, "20")
                .eq(OperationBatch::getBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                .select(OperationBatch::getState)
        );
        if (ObjectUtils.isEmpty(one)) {
            throw new ValidateCodeException("评审批次信息无法获取，请检查评审信息！");
        }
        // 评审驳回 只有物装部才能操作
        if (!roleCodes.contains(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT)) {
            throw new ValidateCodeException("无操作权限！");
        }
        //根据最终提报id查询所有商品id(包含合并前)
        List<Long> mainNeedRequestIds = businessDataVO.stream().map(BusinessDataVO::getNeedsRequestId).distinct().collect(Collectors.toList());
        List<Long> finallyNeedRequestIds = getMainNeedRequestIds(mainNeedRequestIds);
        //去除重复的商品id
        finallyNeedRequestIds = finallyNeedRequestIds.stream().distinct().collect(Collectors.toList());
        // 根据所有id修改商品基础信息状态
        NeedRequestAuditEnum auditEnum = NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN;
        LambdaUpdateWrapper<NeedsRequest> updateNeedsRequestWrapper = Wrappers.<NeedsRequest>lambdaUpdate()
                // 设置要更新的状态值(组长单位初审驳回)
                .set(NeedsRequest::getSubmitState, auditEnum.getCode())
                // 根据 ID 列表进行更新
                .in(NeedsRequest::getId, finallyNeedRequestIds)
                //前置状态(运营专员报审已确认)
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode());
        needsRequestMapper.update(null, updateNeedsRequestWrapper);
        //记录驳回意见
        LambdaUpdateWrapper<OperationAudit> updateOperationAuditWrapper = Wrappers.<OperationAudit>lambdaUpdate()
                // 设置驳回意见
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getEquipmentApproved, "2")
                .set(OperationAudit::getEquipmentApprovedUserName, sysUser.getUsername())
                .set(OperationAudit::getEquipmentApprovedFullName, sysUser.getFullname())
                .set(OperationAudit::getEquipmentApprovedTime, LocalDateTime.now())
                // 根据 ID 列表进行更新
                .in(OperationAudit::getNeedsRequestId, mainNeedRequestIds);
        operationAuditMapper.update(null, updateOperationAuditWrapper);
        //设置审核记录
        processAuditRecordService.insertAuditRecordList(finallyNeedRequestIds, NeedsRequestEditUserType.GROUP_ENGINEERING_MATERIALS_EQUIPMENT.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), evaluationAuditDTO.getAuditRemark(),
                auditEnum.getCode(), auditEnum.getDesc());
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean rejectionEquipment(List<EquipmentApprovedVO> equipmentApprovedVOList) {
        List<Long> needsRequestIds = equipmentApprovedVOList.stream().map(EquipmentApprovedVO::getId).distinct().collect(Collectors.toList());
        List<BusinessDataVO> businessDataVO = operationAuditService.queryBusinessDataOnNeedsIds(needsRequestIds);
        if (CollectionUtils.isEmpty(businessDataVO)) {
            throw new ValidateCodeException("业务数据存在异常！");
        }
        // 校验
        EvaluationAuditDTO evaluationAuditDTO = new EvaluationAuditDTO();
        evaluationAuditDTO.setEvaluationBatchCode(equipmentApprovedVOList.get(0).getEvaluationBatchCode());
        beforeReviewVerification(evaluationAuditDTO, businessDataVO);
        // 获取当前用户角色列表
        Set<String> roleCodes = getRoleCodes();
        // 获取当前操作人
        ShopUser sysUser = SecurityUtils.getUser();

        // 评审批次状态
        OperationBatch one = operationBatchService.getOne(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getType, "20")
                .eq(OperationBatch::getBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                .select(OperationBatch::getState)
        );
        if (ObjectUtils.isEmpty(one)) {
            throw new ValidateCodeException("评审批次信息无法获取，请检查评审信息！");
        }
        // 评审驳回 只有物装部才能操作
        if (!roleCodes.contains(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT)) {
            throw new ValidateCodeException("无操作权限！");
        }
        //根据最终提报id查询所有商品id(包含合并前)
        List<Long> mainNeedRequestIds = businessDataVO.stream().map(BusinessDataVO::getNeedsRequestId).distinct().collect(Collectors.toList());
        List<Long> finallyNeedRequestIds = getMainNeedRequestIds(mainNeedRequestIds);
        List<NeedRequestMergedVO> needRequestMergedList = needsRequestMergeMapper.selectNeedRequestId(mainNeedRequestIds);
        Map<String, NeedRequestMergedVO> mergeMap = needRequestMergedList.stream().collect(Collectors.toMap(NeedRequestMergedVO::getAinNeedRequestId, needRequestMerged -> needRequestMerged));

        //去除重复的商品id
        finallyNeedRequestIds = finallyNeedRequestIds.stream().distinct().collect(Collectors.toList());
        // 根据所有id修改商品基础信息状态
        NeedRequestAuditEnum auditEnum = NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN;
        LambdaUpdateWrapper<NeedsRequest> updateNeedsRequestWrapper = Wrappers.<NeedsRequest>lambdaUpdate()
                // 设置要更新的状态值(组长单位初审驳回)
                .set(NeedsRequest::getSubmitState, auditEnum.getCode())
                // 根据 ID 列表进行更新
                .in(NeedsRequest::getId, finallyNeedRequestIds)
                //前置状态(运营专员报审已确认)
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode());
        needsRequestMapper.update(null, updateNeedsRequestWrapper);
        //记录驳回意见
        LambdaUpdateWrapper<OperationAudit> updateOperationAuditWrapper = Wrappers.<OperationAudit>lambdaUpdate()
                // 设置驳回意见
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getEquipmentApproved, "2")
                .set(OperationAudit::getEquipmentApprovedUserName, sysUser.getUsername())
                .set(OperationAudit::getEquipmentApprovedFullName, sysUser.getFullname())
                .set(OperationAudit::getEquipmentApprovedTime, LocalDateTime.now())
                // 根据 ID 列表进行更新
                .in(OperationAudit::getNeedsRequestId, mainNeedRequestIds);
        operationAuditMapper.update(null, updateOperationAuditWrapper);
        //设置审核记录

        for (EquipmentApprovedVO equipmentApprovedVO : equipmentApprovedVOList) {
            NeedRequestMergedVO mergedVO = mergeMap.get(equipmentApprovedVO.getId().toString());
            List<Long> mergeAllIdList = new ArrayList<>();
            mergeAllIdList.add(equipmentApprovedVO.getId());
            if (!ObjectUtils.isEmpty(mergedVO)) {
                mergeAllIdList = Arrays.stream(mergedVO.getAllChainsAreMerged().split(",")).map(Long::parseLong).collect(Collectors.toList());
            }
            mergeAllIdList =  mergeAllIdList.stream().distinct().collect(Collectors.toList());
            processAuditRecordService.insertAuditRecordList(mergeAllIdList, NeedsRequestEditUserType.GROUP_ENGINEERING_MATERIALS_EQUIPMENT.getDesc(),
                    ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), equipmentApprovedVO.getAuditRemark(),
                    auditEnum.getCode(), auditEnum.getDesc());
        }
        return Boolean.TRUE;
    }

    /**
     * 根据最终提报id查询所有商品id(包含合并前)
     *
     * @param mainNeedRequestIds 最终提报id集
     * @return 合并前商品集
     */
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

    private void beforeReviewVerification(EvaluationAuditDTO evaluationAuditDTO, List<BusinessDataVO> businessDataVO) {
        for (BusinessDataVO dataVO : businessDataVO) {
            if (!NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode().equals(dataVO.getSubmitState())) {
                throw new ValidateCodeException("操作失败！所选审核的业务中存在业务当前状态不是组长单位初审通过状态。");
            }
            if (!evaluationAuditDTO.getEvaluationBatchCode().equals(dataVO.getEvaluationBatchCode())) {
                throw new ValidateCodeException("操作失败！评审批次号不匹配。");
            }
        }
        List<OperationBatch> list = operationBatchService.list(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                .eq(OperationBatch::getType, "20")
        );
        if (list.size() > 1) {
            throw new ValidateCodeException("操作失败！评审批次号存在多个，请联系系统管理员处理！");
        }
        OperationBatch operationBatch = list.get(0);
        // 二次排重完成且评审还未开始的才能驳回
        if (!"-1".equals(operationBatch.getState())) {
            throw new ValidateCodeException("二次排重完成且评审还未开始的才能驳回！");
        }
    }

    /**
     * 保存评审组成员
     *
     * @param createEvaluationDTO
     */
    public void insertEvaluationBatchMember(CreateEvaluationDTO createEvaluationDTO) {
        insertEvaluationBatchMember(createEvaluationDTO.getEvaluationBatchCode(), createEvaluationDTO.getEvaluationUsers());
    }

    /**
     * 保存评审组成员
     */
    public void insertEvaluationBatchMember(String evaluationBatchCode, List<EvaluationBatchMember> evaluationUsers) {
        if (evaluationUsers != null && !evaluationUsers.isEmpty()) {
            List<EvaluationBatchMember> insertMembers = new ArrayList<>(evaluationUsers.size());
            evaluationUsers.forEach(user -> {
                EvaluationBatchMember member = new EvaluationBatchMember();
                BeanUtil.copyProperties(user, member);
                member.setId(null);
                member.setEvaluationBatchCode(evaluationBatchCode);
                member.setReviewStatus("0");
                insertMembers.add(member);
            });
            evaluationBatchMemberService.saveBatch(insertMembers);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean productAudit(EvaluationAuditDTO evaluationAuditDTO) {
        List<BusinessDataVO> businessDataVO = operationAuditService.queryBusinessDataOnNeedsIds(evaluationAuditDTO.getNeedsRequestIds());
        if (CollectionUtils.isEmpty(businessDataVO)) {
            throw new ValidateCodeException("业务数据存在异常！");
        }
        // 统一校验
        auditVerification(evaluationAuditDTO, businessDataVO);
        // 获取当前用户角色列表
        Set<String> roleCodes = getRoleCodes();
        ShopUser user = SecurityUtils.getUser();
        EvaluationAuditOperateEnum operateEnum = EvaluationAuditOperateEnum.fromCode(evaluationAuditDTO.getAuditStatus());
        // 评审批次状态
        OperationBatch one = operationBatchService.getOne(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getType, "20")
                .eq(OperationBatch::getBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                .select(OperationBatch::getState)
        );
        if (ObjectUtils.isEmpty(one)) {
            throw new ValidateCodeException("评审批次信息无法获取，请检查评审信息！");
        }
        String batchState = one.getState();
        List<OperationAudit> updateOperationAudit = new ArrayList<>();
        List<EvaluationReviewRecord> insertReviewRecords = new ArrayList<>();
        List<Long> needsRequests;
        List<EvaluationReviewRecord> evaluationReviewRecords;
        Map<Long, EvaluationReviewRecord> needrequestIdMap;
        // 驳回和通过当前用户角色必须是工装部；存疑当前用户必须是当前评审批次下的管理小组成员；驳回和存疑必须有审核意见；
        switch (operateEnum) {
            case REJECT:
                // 会审驳回 只有工装部才能操作，直接移出评审批次
                if (!roleCodes.contains(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT)) {
                    throw new ValidateCodeException("无操作权限！");
                }
                if (!"4".equals(batchState)) {
                    throw new ValidateCodeException("当前评审批次未进入会审阶段，不能操作！");
                }
                List<Long> updateOperationIds = new ArrayList<>();
                // 获取评审信息
                needsRequests = businessDataVO.stream().map(BusinessDataVO::getNeedsRequestId).collect(Collectors.toList());
                evaluationReviewRecords = evaluationReviewRecordService.list(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                        .eq(EvaluationReviewRecord::getEvaluationBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                        .in(EvaluationReviewRecord::getNeedRequestId, needsRequests)
                        .eq(EvaluationReviewRecord::getMemberType, "0")
                        .orderByAsc(EvaluationReviewRecord::getCreatedTime)
                );
                needrequestIdMap = evaluationReviewRecords.stream()
                        .collect(Collectors.toMap(
                                EvaluationReviewRecord::getNeedRequestId,
                                o -> o,
                                (existing, replacement) -> existing
                        ));
                for (BusinessDataVO dataVO : businessDataVO) {
                    updateOperationIds.add(dataVO.getId());
                    // 评审表，如果已评审就则修改，未评审就新增。
                    EvaluationReviewRecord evaluationReviewRecord = new EvaluationReviewRecord();
                    evaluationReviewRecord.setAuditState(operateEnum.getCode());
                    evaluationReviewRecord.setEvaluationRemark(evaluationAuditDTO.getAuditRemark());
                    evaluationReviewRecord.setUserId(user.getId());
                    evaluationReviewRecord.setUserName(user.getUsername());
                    evaluationReviewRecord.setUserFullName(user.getFullname());
                    evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
                    evaluationReviewRecord.setOperationTime(LocalDateTime.now());
                    if (needrequestIdMap.containsKey(dataVO.getNeedsRequestId())) {
                        EvaluationReviewRecord reviewRecord = needrequestIdMap.get(dataVO.getNeedsRequestId());
                        evaluationReviewRecord.setId(reviewRecord.getId());
                        insertReviewRecords.add(evaluationReviewRecord);
                    } else {
                        evaluationReviewRecord.setEvaluationBatchCode(evaluationAuditDTO.getEvaluationBatchCode());
                        evaluationReviewRecord.setNeedRequestId(dataVO.getNeedsRequestId());
                        evaluationReviewRecord.setMemberType("0");
                        insertReviewRecords.add(evaluationReviewRecord);
                    }
                }
                List<Long> needsRequestIds = businessDataVO.stream().map(BusinessDataVO::getNeedsRequestId).collect(Collectors.toList());
                //查询被合并的数据
                List<NeedsRequestMerge> list = getMergeRequest(needsRequestIds, MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY);
                needsRequestIds.addAll(list.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList()));
                // 修改业务流程状态
                needsRequestService.update(Wrappers.<NeedsRequest>lambdaUpdate()
                        .in(NeedsRequest::getId, needsRequestIds)
                        .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                        .set(NeedsRequest::getSubmitState, NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode())
                );
                //设置审核记录
                processAuditRecordService.insertAuditRecordList(needsRequestIds, NeedsRequestEditUserType.GROUP_ENGINEERING_MATERIALS_EQUIPMENT.getDesc(),
                        "", evaluationAuditDTO.getAuditRemark(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getDesc());

                // 更新数据
                if (CollectionUtils.isNotEmpty(updateOperationIds)) {
                    // 更新状态
                    operationAuditService.update(Wrappers.<OperationAudit>lambdaUpdate()
                            .in(OperationAudit::getId, updateOperationIds)
                            .set(OperationAudit::getEvaluationBatchName, null)
                            .set(OperationAudit::getEvaluationBatchCode, null)
                            .set(OperationAudit::getEvaluationInBatchNo, null)
                            .set(OperationAudit::getEvaluationState, null)
                    );
                    // 记录操作状态
                    evaluationReviewRecordService.saveOrUpdateBatch(insertReviewRecords);
                }
                return Boolean.TRUE;
            case CANCEL_QUESTION:
                // 取消存疑 非工装部角色，只能是成员组用户才能操作
                if (!roleCodes.contains(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT)) {
                    if (!"0".equals(batchState)) {
                        throw new ValidateCodeException("当前评审批次状态不是进行中，不能操作！");
                    }
                    // 查询管理小组成员列表
                    List<EvaluationBatchMember> members = evaluationBatchMemberService.list(Wrappers.<EvaluationBatchMember>lambdaQuery()
                            .eq(EvaluationBatchMember::getEvaluationBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                    );
                    // 校验当前用户属于管理小组成员
                    List<EvaluationBatchMember> memberList = members.stream().filter(o -> Objects.equals(user.getId(), o.getUserId())).collect(Collectors.toList());
                    if (CollectionUtils.isEmpty(memberList)) {
                        throw new ValidateCodeException("您不属于当前评审批次的管理小组成员，无操作权限！");
                    }
                    EvaluationBatchMember member = memberList.get(0);
                    if ("1".equals(member.getReviewStatus())) {
                        throw new ValidateCodeException("您已完成评审，不可进行操作！");
                    }
                    // 获取评审信息
                    needsRequests = businessDataVO.stream().map(BusinessDataVO::getNeedsRequestId).collect(Collectors.toList());
                    evaluationReviewRecords = evaluationReviewRecordService.list(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                            .eq(EvaluationReviewRecord::getEvaluationBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                            .in(EvaluationReviewRecord::getNeedRequestId, needsRequests)
                            .eq(EvaluationReviewRecord::getMemberId,member.getId())
                            .eq(EvaluationReviewRecord::getUserName,SecurityUtils.getUser().getUsername())
                            .eq(EvaluationReviewRecord::getMemberType, "1")
                    );
                    Map<Long, EvaluationReviewRecord> needsKeyMap = evaluationReviewRecords.stream().filter(o -> member.getUserName().equals(o.getUserName()))
                            .collect(Collectors.toMap(
                                    EvaluationReviewRecord::getNeedRequestId,
                                    o -> o,
                                    (existing, replacement) -> existing)
                            );
                    // 查询批次下排除当前用户，其他人是否都是不存疑的，如果是，则setEvaluationState修改为EvaluationStateEnum.UNDERWAY处理中，否则修改成存疑
                    Map<Long, Set<String>> stateMap = evaluationReviewRecords.stream().filter(o -> !member.getUserName().equals(o.getUserName()))
                            .collect(Collectors.groupingBy(
                                    EvaluationReviewRecord::getNeedRequestId,
                                    Collectors.mapping(EvaluationReviewRecord::getAuditState, Collectors.toSet())
                            ));
                    // 设置取消存疑
                    for (BusinessDataVO dataVO : businessDataVO) {
                        // 校验是否存在存疑信息，不存在则不能取消存疑
                        if (ObjectUtil.isNotEmpty(needsKeyMap) && !needsKeyMap.containsKey(dataVO.getNeedsRequestId()) || !"2".equals(needsKeyMap.get(dataVO.getNeedsRequestId()).getAuditState())) {
                            throw new ValidateCodeException("您还未对该商品进行存疑，不能取消存疑！");
                        }
                        OperationAudit operationAudit = new OperationAudit();
                        operationAudit.setId(dataVO.getId());
                        // 如果除了当前用户，其他专家评价存在存疑，则标记为存疑。否则标记为处理中
                        if (stateMap.containsKey(dataVO.getNeedsRequestId()) && stateMap.get(dataVO.getNeedsRequestId()).contains("2")) {
                            operationAudit.setEvaluationState(EvaluationStateEnum.QUESTION.getCode());
                        } else {
                            operationAudit.setEvaluationState(EvaluationStateEnum.UNDERWAY.getCode());
                        }
                        updateOperationAudit.add(operationAudit);
                        //
                        Long id = needsKeyMap.get(dataVO.getNeedsRequestId()).getId();
                        LambdaUpdateWrapper<EvaluationReviewRecord> updateEvaluationReviewRecordWrapper = Wrappers.<EvaluationReviewRecord>lambdaUpdate()
                                // 设置要更新的状态值(组长单位初审驳回)
                                .set(EvaluationReviewRecord::getAuditState, "1")
                                // 根据 ID 列表进行更新
                                .eq(EvaluationReviewRecord::getId, id);
                        //更新为已通过
                        evaluationReviewRecordService.update(null,updateEvaluationReviewRecordWrapper);
                        // 删除记录存疑的信息
                        //evaluationReviewRecordService.removeById(needsKeyMap.get(dataVO.getNeedsRequestId()).getId());
                    }
                } else { // 工装部操作,修改为处理中
                    if (!"4".equals(batchState)) {
                        throw new ValidateCodeException("当前评审批次未进入会审阶段，不能操作！");
                    }
                    // 获取评审信息
                    needsRequests = businessDataVO.stream().map(BusinessDataVO::getNeedsRequestId).collect(Collectors.toList());
                    evaluationReviewRecords = evaluationReviewRecordService.list(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                            .eq(EvaluationReviewRecord::getEvaluationBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                            .in(EvaluationReviewRecord::getNeedRequestId, needsRequests)
                            .eq(EvaluationReviewRecord::getMemberType, "0")
                            .orderByAsc(EvaluationReviewRecord::getCreatedTime)
                    );
                    needrequestIdMap = evaluationReviewRecords.stream()
                            .collect(Collectors.toMap(
                                    EvaluationReviewRecord::getNeedRequestId,
                                    o -> o,
                                    (existing, replacement) -> existing
                            ));
                    for (BusinessDataVO dataVO : businessDataVO) {
                        OperationAudit operationAudit = new OperationAudit();
                        operationAudit.setId(dataVO.getId());
                        operationAudit.setEvaluationState(EvaluationStateEnum.UNDERWAY.getCode());
                        updateOperationAudit.add(operationAudit);
                        // 评审表，如果已评审就则修改，未评审就新增。
                        EvaluationReviewRecord evaluationReviewRecord = new EvaluationReviewRecord();
                        evaluationReviewRecord.setAuditState(operateEnum.getCode());
                        evaluationReviewRecord.setEvaluationRemark(evaluationAuditDTO.getAuditRemark());
                        evaluationReviewRecord.setUserId(user.getId());
                        evaluationReviewRecord.setUserName(user.getUsername());
                        evaluationReviewRecord.setUserFullName(user.getFullname());
                        evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
                        evaluationReviewRecord.setOperationTime(LocalDateTime.now());
                        if (needrequestIdMap.containsKey(dataVO.getNeedsRequestId())) {
                            EvaluationReviewRecord reviewRecord = needrequestIdMap.get(dataVO.getNeedsRequestId());
                            evaluationReviewRecord.setId(reviewRecord.getId());
                        } else {
                            evaluationReviewRecord.setEvaluationBatchCode(evaluationAuditDTO.getEvaluationBatchCode());
                            evaluationReviewRecord.setNeedRequestId(dataVO.getNeedsRequestId());
                            evaluationReviewRecord.setMemberType("0");
                        }
                        insertReviewRecords.add(evaluationReviewRecord);
                    }
                }
                break;
            case QUESTION:
                // 存疑
                // 非工装部角色，只能是成员组用户才能操作
                if (!roleCodes.contains(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT)) {
                    if (!"0".equals(batchState)) {
                        throw new ValidateCodeException("当前评审批次还未进行，不能操作！");
                    }
                    // 查询管理小组成员列表
                    List<EvaluationBatchMember> members = evaluationBatchMemberService.list(Wrappers.<EvaluationBatchMember>lambdaQuery()
                            .eq(EvaluationBatchMember::getEvaluationBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                    );
                    // 校验当前用户属于管理小组成员
                    List<EvaluationBatchMember> memberList = members.stream().filter(o -> Objects.equals(user.getId(), o.getUserId())).collect(Collectors.toList());
                    if (CollectionUtils.isEmpty(memberList)) {
                        throw new ValidateCodeException("您不属于当前评审批次的管理小组成员，无操作权限！");
                    }
                    EvaluationBatchMember member = memberList.get(0);
                    if ("1".equals(member.getReviewStatus())) {
                        throw new ValidateCodeException("您已完成评审，不可进行操作！");
                    }
                    Map<Long, Set<String>> map = null;
                    Map<Long, EvaluationReviewRecord> evaluationReviewRecordMap = null;
                    // 获取评审信息
                    needsRequests = businessDataVO.stream().map(BusinessDataVO::getNeedsRequestId).collect(Collectors.toList());
                    evaluationReviewRecords = evaluationReviewRecordService.list(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                            .eq(EvaluationReviewRecord::getEvaluationBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                            .in(EvaluationReviewRecord::getNeedRequestId, needsRequests)
                            .eq(EvaluationReviewRecord::getMemberId,member.getId())
                            .eq(EvaluationReviewRecord::getUserName,SecurityUtils.getUser().getUsername())
                            .eq(EvaluationReviewRecord::getMemberType, "1")
                    );
                    if(ObjectUtil.isNotEmpty(evaluationReviewRecords)){
                        map = evaluationReviewRecords.stream().filter(e -> ObjectUtil.isNotEmpty(e.getAuditState()) && !"1".equals(e.getAuditState()))
                                .collect(Collectors.groupingBy(
                                        EvaluationReviewRecord::getNeedRequestId,
                                        Collectors.mapping(EvaluationReviewRecord::getUserName, Collectors.toSet())
                                ));

                        // 2. 转换为Map（key为NeedRequestId，重复时保留第一条）
                        evaluationReviewRecordMap = evaluationReviewRecords.stream()
                                // 第一个参数：key（这里用needRequestId作为Map的key，可根据实际需求替换）
                                // 第二个参数：value（当前对象）
                                // 第三个参数：合并规则（(existing, replacement) -> existing 表示保留已存在的第一条）
                                .collect(Collectors.toMap(
                                        EvaluationReviewRecord::getNeedRequestId,  // Map的Key（根据你的业务选唯一标识字段）
                                        record -> record,                          // Map的Value
                                        (existing, replacement) -> existing        // 重复时保留第一条（已存在的）
                                ));
                    }



                    // 设置存疑
                    for (BusinessDataVO dataVO : businessDataVO) {
                        OperationAudit operationAudit = new OperationAudit();
                        operationAudit.setId(dataVO.getId());
                        operationAudit.setEvaluationState(EvaluationStateEnum.QUESTION.getCode());
                        updateOperationAudit.add(operationAudit);
                        // 记录表
                        EvaluationReviewRecord evaluationReviewRecord = new EvaluationReviewRecord();
                        if (ObjectUtil.isNotEmpty(map) && map.containsKey(dataVO.getNeedsRequestId()) && map.get(dataVO.getNeedsRequestId()).contains(member.getUserName())) {
                            throw new ValidateCodeException("您已设置过存疑，不能再次设置！");
                        }
                        //设置对应id
                        if(ObjectUtil.isNotEmpty(evaluationReviewRecords) && ObjectUtil.isNotEmpty(evaluationReviewRecordMap) && ObjectUtil.isNotEmpty(evaluationReviewRecordMap.get(dataVO.getNeedsRequestId()))){
                            EvaluationReviewRecord evaluationReview = evaluationReviewRecordMap.get(dataVO.getNeedsRequestId());
                            evaluationReviewRecord.setId(evaluationReview.getId());
                        }
                        evaluationReviewRecord.setEvaluationBatchCode(evaluationAuditDTO.getEvaluationBatchCode());
                        evaluationReviewRecord.setNeedRequestId(dataVO.getNeedsRequestId());
                        evaluationReviewRecord.setAuditState(operateEnum.getCode());
                        evaluationReviewRecord.setOperationTime(LocalDateTime.now());
                        evaluationReviewRecord.setEvaluationRemark(evaluationAuditDTO.getAuditRemark());
                        evaluationReviewRecord.setUserId(user.getId());
                        evaluationReviewRecord.setUserName(user.getUsername());
                        evaluationReviewRecord.setUserFullName(user.getFullname());
                        evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
                        evaluationReviewRecord.setMemberId(member.getId());
                        evaluationReviewRecord.setMemberType("1");
                        insertReviewRecords.add(evaluationReviewRecord);
                    }
                } else { // 工装部设置存疑
                    if (!"4".equals(batchState)) {
                        throw new ValidateCodeException("当前评审批次未进入会审阶段，不能操作！");
                    }
                    // 获取评审信息
                    needsRequests = businessDataVO.stream().map(BusinessDataVO::getNeedsRequestId).collect(Collectors.toList());
                    evaluationReviewRecords = evaluationReviewRecordService.list(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                            .eq(EvaluationReviewRecord::getEvaluationBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                            .in(EvaluationReviewRecord::getNeedRequestId, needsRequests)
                            .eq(EvaluationReviewRecord::getMemberType, "0")
                            .orderByAsc(EvaluationReviewRecord::getCreatedTime)
                    );
                    needrequestIdMap = evaluationReviewRecords.stream()
                            .collect(Collectors.toMap(
                                    EvaluationReviewRecord::getNeedRequestId,
                                    o -> o,
                                    (existing, replacement) -> existing
                            ));
                    // 设置存疑
                    for (BusinessDataVO dataVO : businessDataVO) {
                        OperationAudit operationAudit = new OperationAudit();
                        operationAudit.setId(dataVO.getId());
                        operationAudit.setEvaluationState(EvaluationStateEnum.QUESTION.getCode());
                        updateOperationAudit.add(operationAudit);
                        // 评审表，如果已评审就则修改，未评审就新增。
                        EvaluationReviewRecord evaluationReviewRecord = new EvaluationReviewRecord();
                        evaluationReviewRecord.setEvaluationBatchCode(evaluationAuditDTO.getEvaluationBatchCode());
                        evaluationReviewRecord.setAuditState(operateEnum.getCode());
                        evaluationReviewRecord.setEvaluationRemark(evaluationAuditDTO.getAuditRemark());
                        evaluationReviewRecord.setUserId(user.getId());
                        evaluationReviewRecord.setUserName(user.getUsername());
                        evaluationReviewRecord.setUserFullName(user.getFullname());
                        evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
                        evaluationReviewRecord.setOperationTime(LocalDateTime.now());
                        if (needrequestIdMap.containsKey(dataVO.getNeedsRequestId())) {
                            EvaluationReviewRecord reviewRecord = needrequestIdMap.get(dataVO.getNeedsRequestId());
                            evaluationReviewRecord.setId(reviewRecord.getId());
                        } else {
                            evaluationReviewRecord.setEvaluationBatchCode(evaluationAuditDTO.getEvaluationBatchCode());
                            evaluationReviewRecord.setNeedRequestId(dataVO.getNeedsRequestId());
                            evaluationReviewRecord.setMemberType("0");
                        }
                        insertReviewRecords.add(evaluationReviewRecord);
                    }
                }
                break;
            case BEFORE_REVIEW:
                break;
            default:
                throw new ValidateCodeException("审核状态有误！");
        }
        if (CollectionUtils.isNotEmpty(updateOperationAudit)) {
            // 更新状态
            operationAuditService.updateBatchById(updateOperationAudit);
            // 记录操作状态
            evaluationReviewRecordService.saveOrUpdateBatch(insertReviewRecords);
        }
        return Boolean.TRUE;
    }

    /**
     * 审核校验：业务流程状态是否是41(组长单位初审已通过)；评审批次号与业务是否对应；评审批次状态必须是未提交。
     *
     * @param evaluationAuditDTO
     * @param businessDataVO
     */
    private void auditVerification(EvaluationAuditDTO evaluationAuditDTO, List<BusinessDataVO> businessDataVO) {
        for (BusinessDataVO dataVO : businessDataVO) {
            if (!NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode().equals(dataVO.getSubmitState()) &&
                    !NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode().equals(dataVO.getSubmitState())) {
                throw new ValidateCodeException("操作失败！所选审核的业务中存在业务当前状态不是组长单位初审通过状态。");
            }
            if (!evaluationAuditDTO.getEvaluationBatchCode().equals(dataVO.getEvaluationBatchCode())) {
                throw new ValidateCodeException("操作失败！评审批次号不匹配。");
            }
        }
        List<OperationBatch> list = operationBatchService.list(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getBatchCode, evaluationAuditDTO.getEvaluationBatchCode())
                .eq(OperationBatch::getType, "20")
        );
        if (list.size() > 1) {
            throw new ValidateCodeException("操作失败！评审批次号存在多个，请联系系统管理员处理！");
        }
        OperationBatch operationBatch = list.get(0);
        if (!"0".equals(operationBatch.getState()) && !"4".equals(operationBatch.getState())) {
            throw new ValidateCodeException("当前评审批次状态不是进行中，不能操作！");
        }
    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public Boolean batchSubmit(String batchCode) {
//        // 校验当前评审批次状态
//        OperationBatch operationBatch = operationBatchService.getOne(Wrappers.<OperationBatch>lambdaQuery().eq(OperationBatch::getBatchCode, batchCode).eq(OperationBatch::getType, "20"));
//        if (ObjectUtils.isEmpty(operationBatch)) {
//            throw new ValidateCodeException("评审批次不能为空！");
//        }
//        if ("1".equals(operationBatch.getState())) {
//            throw new ValidateCodeException("当前评审批次已提交，无需再次提交！");
//        }
//        List<OperationAudit> operationAuditList = operationAuditService.list(Wrappers.<OperationAudit>lambdaQuery()
//                .eq(OperationAudit::getEvaluationBatchCode, batchCode)
//                .in(OperationAudit::getEvaluationState, EvaluationStateEnum.UNDERWAY.getCode(), EvaluationStateEnum.PASS.getCode(), EvaluationStateEnum.QUESTION.getCode(), EvaluationStateEnum.PENDING.getCode())
//                .select(OperationAudit::getNeedsRequestId, OperationAudit::getEvaluationState)
//        );
//        if (CollectionUtils.isEmpty(operationAuditList)) {
//            throw new ValidateCodeException("当前评审批次下无需要提交的商品数据！");
//        }
//        // 1. 将评审状态为 0("处理中")， 3("驳回后再次提交待处理") 的状态更新成 1("通过")
//        operationAuditService.update(Wrappers.<OperationAudit>lambdaUpdate()
//                .eq(OperationAudit::getEvaluationBatchCode, batchCode)
//                .in(OperationAudit::getEvaluationState, EvaluationStateEnum.UNDERWAY.getCode(), EvaluationStateEnum.PENDING.getCode())
//                .set(OperationAudit::getAuditTime, LocalDateTime.now())
//                .set(OperationAudit::getEvaluationState, EvaluationStateEnum.PASS.getCode())
//        );
//        // 2. 将operationAuditList的业务数据的流程状态更新为"44"("组长单位已提报总部")
//        List<Long> needsRequestIds = operationAuditList.stream().map(OperationAudit::getNeedsRequestId).collect(Collectors.toList());
//
//        // 将评审批次下的所有业务流程状态信息更新
//        int totalSize = needsRequestIds.size();
//        for (int i = 0; i < totalSize; i += 1000) {
//            int endIndex = Math.min(i + 1000, totalSize);
//            List<Long> batchIds = needsRequestIds.subList(i, endIndex);
//            List<NeedsRequestMerge> mergeList = needsRequestMergeMapper.selectAllMergedId(batchIds, Arrays.asList(MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),
//                    MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
//                    MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()));
//            if (!CollectionUtils.isEmpty(mergeList)) {
//                List<Long> ids = mergeList.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
//                ids.addAll(batchIds);
//                batchIds = ids.stream().distinct().collect(Collectors.toList());
//            }
//            LambdaUpdateWrapper<NeedsRequest> wrapper = Wrappers.<NeedsRequest>lambdaUpdate()
//                    .in(NeedsRequest::getId, batchIds)
//                    .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
//                    .set(NeedsRequest::getSubmitState, NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode());
//            needsRequestService.update(wrapper);
//            processAuditRecordService.insertAuditRecordList(batchIds, NeedsRequestEditUserType.LEADER_UNIT.getDesc(),
//                    "", "",
//                    NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getDesc());
//        }
//
//        // 更新评审批次状态为 1
//        operationBatchService.update(Wrappers.<OperationBatch>lambdaUpdate()
//                .eq(OperationBatch::getId, operationBatch.getId())
//                .set(OperationBatch::getState, "1")
//        );
//        return Boolean.TRUE;
//    }

    @Override
    public List<EvaluationBatchMember> queryMemberByCode(String code) {
        return evaluationBatchMemberService.list(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .eq(EvaluationBatchMember::getEvaluationBatchCode, code)
        );
    }

    @Override
    public void exportMemberByCode(String batchCode, HttpServletRequest req, HttpServletResponse resp) {
        List<EvaluationBatchMember> members = evaluationBatchMemberService.list(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .eq(EvaluationBatchMember::getEvaluationBatchCode, batchCode)
        );
        ArrayList<EvaluationMemberExportVO> exportVOS = new ArrayList<>(members.size());
        for (EvaluationBatchMember member : members) {
            EvaluationMemberExportVO exportVO = new EvaluationMemberExportVO();
            BeanUtils.copyProperties(member, exportVO);
            exportVOS.add(exportVO);
        }
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, "管理小组成员" + ".xlsx")) {
            //导出到excel
            Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("管理小组成员", "信息"),
                    EvaluationMemberExportVO.class, exportVOS);
            //写入信息
            workbook.write(outputStream);
        } catch (IOException e) {
            throw new ValidateCodeException("导出失败！");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean memberReviewCompleted(MemberReviewCompletedDTO memberReviewCompletedDTO) {
        ShopUser user = SecurityUtils.getUser();
        // 校验已经评审完的不可再次评审
        int count1 = evaluationBatchMemberService.count(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .eq(EvaluationBatchMember::getEvaluationBatchCode, memberReviewCompletedDTO.getEvaluationBatchCode())
                .eq(EvaluationBatchMember::getUserName, user.getUsername())
                .eq(EvaluationBatchMember::getReviewStatus, "1")
        );
        if (count1 > 0) {
            throw new ValidateCodeException("您已评审过，不能再次评审！");
        }
        evaluationBatchMemberService.update(Wrappers.<EvaluationBatchMember>lambdaUpdate()
                .eq(EvaluationBatchMember::getEvaluationBatchCode, memberReviewCompletedDTO.getEvaluationBatchCode())
                .eq(EvaluationBatchMember::getUserName, user.getUsername())
                .set(EvaluationBatchMember::getReviewStatus, "1")
                .set(EvaluationBatchMember::getSuggestionTime, LocalDateTime.now())
                .set(StringUtils.hasText(memberReviewCompletedDTO.getSuggestion()), EvaluationBatchMember::getSuggestion, memberReviewCompletedDTO.getSuggestion())
        );
        // 如果所有成员都完成了，则修改批次状态为评审完成
        int count = evaluationBatchMemberService.count(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .eq(EvaluationBatchMember::getEvaluationBatchCode, memberReviewCompletedDTO.getEvaluationBatchCode())
                .ne(EvaluationBatchMember::getReviewStatus, "1")
        );
        if (count == 0) {
            operationBatchService.update(Wrappers.<OperationBatch>lambdaUpdate()
                    .eq(OperationBatch::getBatchCode, memberReviewCompletedDTO.getEvaluationBatchCode())
                    .eq(OperationBatch::getType, "20")
                    .eq(OperationBatch::getState, "0")
                    .set(OperationBatch::getState, "4")
            );
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean startReview(String batchCode) {
        // tb_operation_batch 改状态进行中
        OperationBatch operationBatch = operationBatchService.getOne(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getBatchCode, batchCode)
                .eq(OperationBatch::getType, "20")
                .select(OperationBatch::getState, OperationBatch::getId)
        );
        if (!"-1".equals(operationBatch.getState())) {
            throw new ValidateCodeException("当前批次不是未开始状态！");
        }
        int memberCount = evaluationBatchMemberService.count(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .eq(EvaluationBatchMember::getEvaluationBatchCode, batchCode)
        );
        if (memberCount == 0) {
            throw new ValidateCodeException("未添加评审人员");
        }

        List<OperationAudit> operationAuditList = operationAuditService.list(Wrappers.<OperationAudit>lambdaQuery()
                .eq(OperationAudit::getEvaluationBatchCode, batchCode)
        );
        if (CollectionUtils.isEmpty(operationAuditList)) {
            throw new ValidateCodeException("该批次无商品数据！");
        }
        for (OperationAudit operationAudit : operationAuditList) {
            if (!"1".equals(operationAudit.getEquipmentApproved()) && !"2".equals(operationAudit.getEquipmentApproved())) {
                throw new ValidateCodeException("存在待审核的商品，请先审核后再进行开始评审！");
            }
        }
        List<Long> needsRequestIds = operationAuditList.stream().map(OperationAudit::getNeedsRequestId).distinct().collect(Collectors.toList());
        List<BusinessDataVO> businessDataVO = operationAuditService.queryBusinessDataOnNeedsIds(needsRequestIds);
        if (CollectionUtils.isEmpty(businessDataVO)) {
            throw new ValidateCodeException("该批次无商品数据！");
        }
        long count = businessDataVO.stream().filter(o -> !NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode().equals(o.getSubmitState()) && !NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode().equals(o.getSubmitState())).count();
        if (count <= 0) {
            throw new ValidateCodeException("该批次无商品数据！");
        }

        //校验批次内是否有重复项目
        checkBatchDuplicate(batchCode);
        operationBatch.setState("0");
        operationBatchService.updateById(operationBatch);
        // tb_operation_audit 设置编号，状态改处理中
        int num = 1;
        for (OperationAudit operationAudit : operationAuditList) {
            operationAudit.setEvaluationState("0");
            operationAudit.setEvaluationInBatchNo(num++);
        }
        operationAuditService.updateBatchById(operationAuditList);
        return Boolean.TRUE;
    }

    public void checkBatchDuplicate(String evaluationBatchCode) {
        int count = operationAuditMapper.selectCount(Wrappers.<OperationAudit>lambdaQuery()
                .eq(OperationAudit::getEvaluationBatchCode, evaluationBatchCode)
                .eq(OperationAudit::getDeduplicationCompleted, WhetherEnum.NO.getCode())
        );
        if (count > 0) {
            throw new ValidateCodeException("请排重结束后再开始！");
        }
    }

    @Override
    public Boolean addProductToBatch(AddProductToBatchDTO addProductToBatchDTO) {
        // 1.校验业务状态必须为组长单位初审通过，且评审批次号为空；校验评审批次状态必须为未开始；校验当前时间早于评审时间
        OperationBatch operationBatch = operationBatchService.getOne(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getBatchCode, addProductToBatchDTO.getEvaluationBatchCode())
                .eq(OperationBatch::getType, "20")
        );
        if (!"-1".equals(operationBatch.getState())) {
            throw new ValidateCodeException("添加失败！评审批次状态只有未开始才允许添加商品！");
        }
        if (!operationBatch.getEvaluationTime().isAfter(LocalDateTime.now())) {
            throw new ValidateCodeException("添加失败！当前时间必须早于评审时间才允许添加商品！");
        }
        List<BusinessDataVO> businessDataVOS = operationAuditService.queryBusinessDataOnNeedsIds(addProductToBatchDTO.getNeedsRequestIds());
        for (BusinessDataVO businessDataVO : businessDataVOS) {
            if (!NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode().equals(businessDataVO.getSubmitState())) {
                throw new ValidateCodeException("添加失败！商品业务状态必须是组长单位初审通过才允许添加到批次！");
            }
            if (StringUtils.hasText(businessDataVO.getEvaluationBatchCode())) {
                throw new ValidateCodeException("添加失败！商品已存在评审批次，不能添加！");
            }
        }
        // 2.将operationAudit表中评审信息设置
        operationAuditService.update(Wrappers.<OperationAudit>lambdaUpdate()
                .in(OperationAudit::getNeedsRequestId, addProductToBatchDTO.getNeedsRequestIds())
                .set(OperationAudit::getEvaluationBatchCode, addProductToBatchDTO.getEvaluationBatchCode())
                .set(OperationAudit::getEvaluationBatchName, addProductToBatchDTO.getEvaluationBatchName())
        );
        return Boolean.TRUE;
    }

    private Set<String> getRoleCodes() {
        //获取角色id列表
        List<Integer> roleIds = SecurityUtils.getRoles();
        //获取角色列表
        List<SysRole> roles = remoteRoleService.getRoleListByIds(roleIds, SecurityConstants.FROM_IN).getData();
        //角色编码集
        return roles.stream().map(SysRole::getRoleCode).collect(Collectors.toSet());
    }

    public List<NeedsRequestMerge> getMergeRequest(List<Long> requestIds, MergeLevelEnum mergeLevelEnum) {
        //查询以前局级单位合并的所有数据
        Integer[] mergerLevel = null;
        switch (mergeLevelEnum) {
            case PURCHASE_MANAGER_MERGE_STATE:
                mergerLevel = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode()};
                break;
            case ONLINE_RETAILERS_MERGE_STATE_FIRST:
                mergerLevel = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()
                };
                break;
            case ONLINE_RETAILERS_MERGE_STATE_APPLY:
                mergerLevel = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()};
                break;
            default:
                throw new ValidateCodeException("未设置要查询的合并级别");
        }

        return needsRequestMergeMapper.selectAllMergedId(requestIds, Arrays.asList(mergerLevel));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addEvaluationBatchMember(EditEvaluationMemberDTO editEvaluationMemberDTO) {
        OperationBatch operationBatch = operationBatchService.getOne(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getBatchCode, editEvaluationMemberDTO.getEvaluationBatchCode())
                .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                .last("limit 1")
        );
        if (null == operationBatch) {
            throw new ValidateCodeException("评审批次不存在！");
        }
        if (!(OperateBatchStateEnum.BATCH_STATE_MERGING.getCode().equals(operationBatch.getState()) ||
                OperateBatchStateEnum.BATCH_STATE_NOT_STARTED.getCode().equals(operationBatch.getState()))) {
            throw new ValidateCodeException("评审批次已开始，无法修改评审人员");
        }
        //删除现有人员列表
        evaluationBatchMemberService.remove(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .eq(EvaluationBatchMember::getEvaluationBatchCode, editEvaluationMemberDTO.getEvaluationBatchCode())
        );
        //插入评审人员列表
        insertEvaluationBatchMember(editEvaluationMemberDTO.getEvaluationBatchCode(), editEvaluationMemberDTO.getEvaluationUsers());
        return Boolean.TRUE;
    }

    @Override
    public List<BusinessDataVO> queryRejectedGoods(String batchCode) {
        List<OperationAudit> operationAuditList = operationAuditService.list(Wrappers.<OperationAudit>lambdaQuery()
                .eq(OperationAudit::getEvaluationBatchCode, batchCode)
                .select(OperationAudit::getId, OperationAudit::getNeedsRequestId,  OperationAudit::getEquipmentApproved)
        );
        if (CollectionUtils.isEmpty(operationAuditList)) {
            throw new ValidateCodeException("该批次无商品数据！");
        }
        // 校验是否全部都通过或驳回
        long count = operationAuditList.stream()
                .filter(item ->
                        item.getEquipmentApproved() == null || "0".equals(item.getEquipmentApproved())
                ).count();
        if (count > 0L) {
            throw new ValidateCodeException("有商品未通过，请检查");
        }


        List<Long> needsRequestIds = operationAuditList.stream().map(OperationAudit::getNeedsRequestId).distinct().collect(Collectors.toList());
        List<BusinessDataVO> businessDataVO = operationAuditService.queryBusinessDataOnNeedsIds(needsRequestIds);
        if (CollectionUtils.isEmpty(businessDataVO)) {
            throw new ValidateCodeException("该批次无商品数据！");
        }
        List<BusinessDataVO> businessDataVOS = businessDataVO.stream().filter(o -> NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode().equals(o.getSubmitState())).collect(Collectors.toList());

        //查询商品信息
        Map<Long, NeedsRequestThirdProduct> productMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(businessDataVOS)) {
            List<Long> reqIds = businessDataVOS.stream().map(BusinessDataVO::getNeedsRequestId).distinct().collect(Collectors.toList());
            List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                    .in(NeedsRequestThirdProduct::getNeedsRequestId, reqIds));
            if (CollectionUtils.isNotEmpty(products)) {
                productMap = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
            }
        }

        for (BusinessDataVO dataVO : businessDataVOS) {
            if (productMap.get(dataVO.getNeedsRequestId()) != null) {
                //设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(dataVO.getNeedsRequestId()), productListVO);
                dataVO.setNeedsRequestThirdProductListVO(productListVO);
            }
        }
        return businessDataVOS;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reviewCompleted(String batchCode) {
        // 校验当前评审批次状态
        OperationBatch operationBatch = operationBatchService.getOne(Wrappers.<OperationBatch>lambdaQuery().eq(OperationBatch::getBatchCode, batchCode).eq(OperationBatch::getType, "20"));
        if (ObjectUtils.isEmpty(operationBatch)) {
            throw new ValidateCodeException("评审批次不能为空！");
        }
        if (!OperateBatchStateEnum.BATCH_STATE_SEND_EXPERT_COMPLETED.getCode().equals(operationBatch.getState())) {
            throw new ValidateCodeException("当前评审未结束！");
        }
//        List<OperationAudit> operationAuditList = operationAuditService.list(Wrappers.<OperationAudit>lambdaQuery()
//                .eq(OperationAudit::getEvaluationBatchCode, batchCode)
//                .in(OperationAudit::getEvaluationState, EvaluationStateEnum.UNDERWAY.getCode(), EvaluationStateEnum.PASS.getCode(), EvaluationStateEnum.QUESTION.getCode())
//        );
        List<OperationAudit> operationAuditList = operationAuditService.queryEvaluationData(batchCode, NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode());
        if (CollectionUtils.isEmpty(operationAuditList)) {
            throw new ValidateCodeException("当前评审批次下无需要提交的商品数据！");
        }

        List<OperationAudit> doubtRequest = operationAuditList.stream().filter(o -> CharSequenceUtil.equals(o.getEvaluationState(), EvaluationStateEnum.QUESTION.getCode())).collect(Collectors.toList());
        List<OperationAudit> successRequest = operationAuditList.stream().filter(o -> CharSequenceUtil.equals(o.getEvaluationState(), EvaluationStateEnum.PASS.getCode()) || CharSequenceUtil.equals(o.getEvaluationState(), EvaluationStateEnum.UNDERWAY.getCode())).collect(Collectors.toList());

        // 处理通过数据
        if (CollectionUtils.isNotEmpty(successRequest)) {
            List<Long> oaIds = successRequest.stream().map(OperationAudit::getId).collect(Collectors.toList());
            operationAuditService.update(Wrappers.<OperationAudit>lambdaUpdate()
                    .in(OperationAudit::getId, oaIds)
                    .eq(OperationAudit::getEvaluationBatchCode, batchCode)
                    .set(OperationAudit::getAuditTime, LocalDateTime.now())
                    .set(OperationAudit::getEvaluationState, EvaluationStateEnum.PASS.getCode())
            );
            List<Long> successNeedsRequestIds = successRequest.stream().map(OperationAudit::getNeedsRequestId).distinct().collect(Collectors.toList());
            int totalSize = successNeedsRequestIds.size();
            for (int i = 0; i < totalSize; i += 1000) {
                int endIndex = Math.min(i + 1000, totalSize);
                List<Long> successBatchIds = new ArrayList<>(successNeedsRequestIds.subList(i, endIndex));
                List<Long> ids = needsRequestMergeMapper.selectMerageReuqestId(successBatchIds);
                if (!CollectionUtils.isEmpty(ids)) {
                    ids.addAll(successBatchIds);
                    successBatchIds = ids.stream().distinct().collect(Collectors.toList());
                }
                LambdaUpdateWrapper<NeedsRequest> wrapper = Wrappers.<NeedsRequest>lambdaUpdate()
                        .in(NeedsRequest::getId, successBatchIds)
                        .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                        .set(NeedsRequest::getSubmitState, NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode());
                needsRequestService.update(wrapper);
                processAuditRecordService.insertAuditRecordList(successBatchIds, NeedsRequestEditUserType.GROUP_ENGINEERING_MATERIALS_EQUIPMENT.getDesc(),
                        "", "",
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getDesc());
            }
        }

        // 处理不通过数据
        if (CollectionUtils.isNotEmpty(doubtRequest)) {
            List<Long> doubtNeedsRequestIds = doubtRequest.stream().map(OperationAudit::getNeedsRequestId).distinct().collect(Collectors.toList());
            int totalSize = doubtNeedsRequestIds.size();
            for (int i = 0; i < totalSize; i += 1000) {
                int endIndex = Math.min(i + 1000, totalSize);
                List<Long> doubtBatchIds = new ArrayList<>(doubtNeedsRequestIds.subList(i, endIndex));
                List<Long> ids = needsRequestMergeMapper.selectMerageReuqestId(doubtBatchIds);
                if (!CollectionUtils.isEmpty(ids)) {
                    ids.addAll(doubtBatchIds);
                    doubtBatchIds = ids.stream().distinct().collect(Collectors.toList());
                }
                LambdaUpdateWrapper<NeedsRequest> wrapper = Wrappers.<NeedsRequest>lambdaUpdate()
                        .in(NeedsRequest::getId, doubtBatchIds)
                        .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                        .set(NeedsRequest::getSubmitState, NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_FAILED.getCode());
                needsRequestService.update(wrapper);
                processAuditRecordService.insertAuditRecordList(doubtBatchIds, NeedsRequestEditUserType.GROUP_ENGINEERING_MATERIALS_EQUIPMENT.getDesc(),
                        "", "",
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_FAILED.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_FAILED.getDesc());
            }
        }

        // 更新评审批次状态为 2 已完成
        operationBatchService.update(Wrappers.<OperationBatch>lambdaUpdate()
                .eq(OperationBatch::getId, operationBatch.getId())
                .set(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_COMPLETED.getCode())
        );
        return Boolean.TRUE;
    }
}
