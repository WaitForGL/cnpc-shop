package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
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
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustEvaluationAuditDTO;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.CreateAdjustEvaluationDTO;
import com.cnpc.shop.standardcommodity.dto.evaluationreview.MemberReviewCompletedDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustBatchStateEnum;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustEvaluationBatchStateEnum;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustNeedRequestEnum;
import com.cnpc.shop.standardcommodity.mapper.AdjustEvaluationReviewRecordMapper;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.vo.evaluationreview.EvaluationMemberExportVO;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 调价评审Service
 *
 * @author zjw
 * @date 2025-02-19 08:45:34
 */
@Service
@RequiredArgsConstructor
public class AdjustEvaluationReviewServiceImpl implements AdjustEvaluationReviewService {

    private final AdjustBatchService adjustBatchService;
    private final AdjustEvaluationBatchService adjustEvaluationBatchService;
    private final AdjustNeedsRequestService adjustNeedsRequestService;
    private final AdjustEvaluationBatchMemberService adjustEvaluationBatchMemberService;
    private final AdjustEvaluationReviewRecordService adjustEvaluationReviewRecordService;
    private final AdjustProcessAuditRecordService adjustProcessAuditRecordService;
    private final RemoteRoleService remoteRoleService;
    private final AdjustEvaluationReviewRecordMapper adjustEvaluationReviewRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createEvaluation(CreateAdjustEvaluationDTO createAdjustEvaluationDTO) {
        // 1. 校验评审批次名称是否已存在
        int count = adjustEvaluationBatchService.count(Wrappers.<AdjustEvaluationBatch>lambdaQuery()
                .and(o -> o.eq(AdjustEvaluationBatch::getEvaluationBatchName, createAdjustEvaluationDTO.getEvaluationName()).or().eq(AdjustEvaluationBatch::getEvaluationBatchCode, createAdjustEvaluationDTO.getEvaluationBatchCode()))
        );
        if (count > 0) {
            throw new ValidateCodeException("评审名称或评审批次已存在！");
        }
        // 2. 业务流程状态校验
        int count2 = adjustNeedsRequestService.count(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                .in(AdjustNeedsRequest::getId, createAdjustEvaluationDTO.getAdjustNeedsRequestIds())
                .ne(AdjustNeedsRequest::getSubmitState, AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode())
        );
        if (count2 > 0) {
            throw new ValidateCodeException("存在组长单位未审核通过的商品，不能创建评审！");
        }

        // 3. 批次表新建评审批次
        AdjustEvaluationBatch adjustEvaluationBatch = new AdjustEvaluationBatch();
        adjustEvaluationBatch.setEvaluationBatchCode(createAdjustEvaluationDTO.getEvaluationBatchCode());
        adjustEvaluationBatch.setEvaluationBatchName(createAdjustEvaluationDTO.getEvaluationName());
        adjustEvaluationBatch.setEvaluationTime(createAdjustEvaluationDTO.getEvaluationTime());
        adjustEvaluationBatch.setState(AdjustEvaluationBatchStateEnum.STATE_NOT_STARTED.getCode());
        adjustEvaluationBatchService.save(adjustEvaluationBatch);
        // 4. 将评审组成员存储到评审批次成员表
        List<AdjustEvaluationBatchMember> insertMembers = new ArrayList<>(createAdjustEvaluationDTO.getEvaluationUsers().size());
        createAdjustEvaluationDTO.getEvaluationUsers().forEach(user -> {
            AdjustEvaluationBatchMember member = new AdjustEvaluationBatchMember();
            member.setEvaluationBatchCode(createAdjustEvaluationDTO.getEvaluationBatchCode());
            member.setUserId(user.getUserId());
            member.setUserName(user.getUsername());
            member.setUserFullName(user.getFullname());
            member.setMemberDeptId(user.getDeptId());
            member.setMemberDeptName(user.getDeptName());
            member.setMemberUserNumber(user.getUsernumber());
            member.setMemberPhone(user.getPhone());
            member.setMemberEmail(user.getEmail());
            member.setReviewStatus("0");
            insertMembers.add(member);
        });
        adjustEvaluationBatchMemberService.saveBatch(insertMembers);
        // 5. 业务表将评审业务数据赋默认值，并赋批次内编号
        List<AdjustNeedsRequest> adjustNeedsRequestList = adjustNeedsRequestService.list(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                .in(AdjustNeedsRequest::getId, createAdjustEvaluationDTO.getAdjustNeedsRequestIds())
                .orderByAsc(AdjustNeedsRequest::getId)
                .select(AdjustNeedsRequest::getId, AdjustNeedsRequest::getEvaluationState, AdjustNeedsRequest::getEvaluationBatchCode, AdjustNeedsRequest::getOperationShelfState)
        );
        for (AdjustNeedsRequest adjustNeedsRequest : adjustNeedsRequestList) {
            if (StringUtils.hasText(adjustNeedsRequest.getEvaluationBatchCode()) || StringUtils.hasText(adjustNeedsRequest.getEvaluationState())) {
                throw new ValidateCodeException("勾选的商品已存在评审批次中，不可创建评审！");
            }
            adjustNeedsRequest.setEvaluationBatchCode(createAdjustEvaluationDTO.getEvaluationBatchCode());
            adjustNeedsRequest.setEvaluationBatchName(createAdjustEvaluationDTO.getEvaluationName());
            // 默认上架
            adjustNeedsRequest.setEvaluationState("1");
        }
        adjustNeedsRequestService.updateBatchById(adjustNeedsRequestList);
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean startReview(String batchCode) {
        // tb_operation_batch 改状态 评审中
        AdjustEvaluationBatch adjustEvaluationBatch = adjustEvaluationBatchService.getOne(Wrappers.<AdjustEvaluationBatch>lambdaQuery()
                .eq(AdjustEvaluationBatch::getEvaluationBatchCode, batchCode)
                .select(AdjustEvaluationBatch::getId, AdjustEvaluationBatch::getState)
        );
        if (!AdjustEvaluationBatchStateEnum.STATE_NOT_STARTED.getCode().equals(adjustEvaluationBatch.getState())) {
            throw new ValidateCodeException("当前评审批次不是未开始状态！");
        }
        adjustEvaluationBatch.setState(AdjustEvaluationBatchStateEnum.STATE_UNDER_REVIEW.getCode());
        adjustEvaluationBatchService.updateById(adjustEvaluationBatch);
        // tb_operation_audit 设置编号
        List<AdjustNeedsRequest> adjustNeedsRequestList = adjustNeedsRequestService.list(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                .eq(AdjustNeedsRequest::getEvaluationBatchCode, batchCode)
                .select(AdjustNeedsRequest::getId)
        );
        if (CollectionUtils.isEmpty(adjustNeedsRequestList)) {
            throw new ValidateCodeException("该批次无商品数据！");
        }
        int num = 1;
        for (AdjustNeedsRequest adjustNeedsRequest : adjustNeedsRequestList) {
//            adjustNeedsRequest.setEvaluationState("0");
            adjustNeedsRequest.setEvaluationInBatchNo(num++);
        }
        adjustNeedsRequestService.updateBatchById(adjustNeedsRequestList);
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean productAudit(AdjustEvaluationAuditDTO adjustEvaluationAuditDTO) {
        List<AdjustNeedsRequest> businessDataVO = adjustNeedsRequestService.list(Wrappers.<AdjustNeedsRequest>lambdaQuery().in(AdjustNeedsRequest::getId, adjustEvaluationAuditDTO.getNeedsRequestIds()));
        if (CollectionUtils.isEmpty(businessDataVO)) {
            throw new ValidateCodeException("业务数据存在异常！");
        }
        // 统一校验
        auditVerification(adjustEvaluationAuditDTO, businessDataVO);
        // 获取当前用户角色列表
        Set<String> roleCodes = getRoleCodes();
        ShopUser user = SecurityUtils.getUser();
        // 审核状态：0.下架，1.上架
        String auditStatus = adjustEvaluationAuditDTO.getAuditStatus();
        // 评审批次状态
        AdjustEvaluationBatch one = adjustEvaluationBatchService.getOne(Wrappers.<AdjustEvaluationBatch>lambdaQuery()
                .eq(AdjustEvaluationBatch::getEvaluationBatchCode, adjustEvaluationAuditDTO.getEvaluationBatchCode())
                .select(AdjustEvaluationBatch::getState)
        );
        if (ObjectUtils.isEmpty(one)) {
            throw new ValidateCodeException("评审批次信息无法获取，请检查评审信息！");
        }
        // 状态 0.待评审 1评审中 2会审中 3完成
        String batchState = one.getState();
        List<AdjustNeedsRequest> updateAdjustNeedsRequests = new ArrayList<>();
        List<AdjustEvaluationReviewRecord> insertReviewRecords = new ArrayList<>();
        List<Long> adjustNeedsRequestIds;
        List<AdjustEvaluationReviewRecord> evaluationReviewRecords;
        Map<Long, AdjustEvaluationReviewRecord> needrequestIdMap;
        // 驳回和通过当前用户角色必须是组长单位；存疑当前用户必须是当前评审批次下的管理小组成员；驳回和存疑必须有审核意见；
        // 组长单位只有在会审环节才能操作；管理小组只有在评审环节才能操作；管理小组如果已确认对该评审批次进行评审完成则不能再次进行评审了
        switch (auditStatus) {
            case "1": // 审核状态：0.下架，1.上架
                // 上架 非组长单位角色，只能是成员组用户才能操作
                if (!roleCodes.contains(StandardCommodityConstant.ROLE_LEADER_UNIT)) {
                    if (!AdjustEvaluationBatchStateEnum.STATE_UNDER_REVIEW.getCode().equals(batchState)) {
                        throw new ValidateCodeException("当前评审批次状态不是评审中，不能操作！");
                    }
                    // 查询管理小组成员列表
                    List<AdjustEvaluationBatchMember> members = adjustEvaluationBatchMemberService.list(Wrappers.<AdjustEvaluationBatchMember>lambdaQuery()
                            .eq(AdjustEvaluationBatchMember::getEvaluationBatchCode, adjustEvaluationAuditDTO.getEvaluationBatchCode())
                    );
                    // 校验当前用户属于管理小组成员
                    List<AdjustEvaluationBatchMember> memberList = members.stream().filter(o -> Objects.equals(user.getId(), o.getUserId())).collect(Collectors.toList());
                    if (CollectionUtils.isEmpty(memberList)) {
                        throw new ValidateCodeException("您不属于当前评审批次的管理小组成员，无操作权限！");
                    }
                    AdjustEvaluationBatchMember member = memberList.get(0);
                    if ("1".equals(member.getReviewStatus())) {
                        throw new ValidateCodeException("您已完成评审，不可进行操作！");
                    }
                    // 获取评审信息
                    adjustNeedsRequestIds = businessDataVO.stream().map(AdjustNeedsRequest::getId).collect(Collectors.toList());
                    evaluationReviewRecords = adjustEvaluationReviewRecordService.list(Wrappers.<AdjustEvaluationReviewRecord>lambdaQuery()
                            .eq(AdjustEvaluationReviewRecord::getEvaluationBatchCode, adjustEvaluationAuditDTO.getEvaluationBatchCode())
                            .in(AdjustEvaluationReviewRecord::getNeedRequestId, adjustNeedsRequestIds)
                            .eq(AdjustEvaluationReviewRecord::getMemberType, "1")
                    );
                    Map<Long, AdjustEvaluationReviewRecord> needsKeyMap = evaluationReviewRecords.stream().filter(o -> member.getUserName().equals(o.getUserName()))
                            .collect(Collectors.toMap(
                                    AdjustEvaluationReviewRecord::getNeedRequestId,
                                    o -> o,
                                    (existing, replacement) -> existing)
                            );
                    // 下架
                    for (AdjustNeedsRequest dataVO : businessDataVO) {
                        // 校验是否存在下架信息，不存在则不能修改成上架
                        if (!needsKeyMap.containsKey(dataVO.getId()) || !"0".equals(needsKeyMap.get(dataVO.getId()).getAuditState())) {
                            throw new ValidateCodeException("您还未对该商品进行下架，不能设置上架！");
                        }
                        AdjustNeedsRequest adjustNeedsRequest = new AdjustNeedsRequest();
                        adjustNeedsRequest.setId(dataVO.getId());
                        // 如果除了当前用户，其他专家评价存在存疑，则标记为下架。否则标记为上架
                        adjustNeedsRequest.setEvaluationState("1");
                        adjustNeedsRequest.setEvaluationDelistingRemark(CharSequenceUtil.EMPTY);
                        updateAdjustNeedsRequests.add(adjustNeedsRequest);
                        // 删除记录下架的信息
                        adjustEvaluationReviewRecordService.removeById(needsKeyMap.get(dataVO.getId()).getId());
                    }
                } else { // 组长单位操作 设置上架
                    if (!AdjustEvaluationBatchStateEnum.STATE_JOINT_HEARING.getCode().equals(batchState)) {

                        throw new ValidateCodeException("当前评审批次未进入会审阶段，不能操作！");
                    }
                    // 获取评审信息
                    adjustNeedsRequestIds = businessDataVO.stream().map(AdjustNeedsRequest::getId).collect(Collectors.toList());
                    evaluationReviewRecords = adjustEvaluationReviewRecordService.list(Wrappers.<AdjustEvaluationReviewRecord>lambdaQuery()
                            .eq(AdjustEvaluationReviewRecord::getEvaluationBatchCode, adjustEvaluationAuditDTO.getEvaluationBatchCode())
                            .in(AdjustEvaluationReviewRecord::getNeedRequestId, adjustNeedsRequestIds)
                            .eq(AdjustEvaluationReviewRecord::getMemberType, "0")
                            .orderByAsc(AdjustEvaluationReviewRecord::getCreatedTime)
                    );
                    needrequestIdMap = evaluationReviewRecords.stream()
                            .collect(Collectors.toMap(
                                    AdjustEvaluationReviewRecord::getNeedRequestId,
                                    o -> o,
                                    (existing, replacement) -> existing
                            ));
                    for (AdjustNeedsRequest dataVO : businessDataVO) {
                        AdjustNeedsRequest adjustNeedsRequest = new AdjustNeedsRequest();
                        adjustNeedsRequest.setId(dataVO.getId());
                        adjustNeedsRequest.setEvaluationState("1");
                        updateAdjustNeedsRequests.add(adjustNeedsRequest);
                        // 评审表，如果已评审就则修改，未评审就新增。
                        AdjustEvaluationReviewRecord evaluationReviewRecord = new AdjustEvaluationReviewRecord();
                        evaluationReviewRecord.setAuditState(auditStatus);
                        //下架原因与备注
                        evaluationReviewRecord.setEvaluationRemark(adjustEvaluationAuditDTO.getAuditRemark());
                        evaluationReviewRecord.setEvaluationDelistingRemark(adjustEvaluationAuditDTO.getEvaluationDelistingRemark());
                        evaluationReviewRecord.setUserId(user.getId());
                        evaluationReviewRecord.setUserName(user.getUsername());
                        evaluationReviewRecord.setUserFullName(user.getFullname());
                        evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
                        evaluationReviewRecord.setOperationTime(LocalDateTime.now());
                        if (needrequestIdMap.containsKey(dataVO.getId())) {
                            AdjustEvaluationReviewRecord reviewRecord = needrequestIdMap.get(dataVO.getId());
                            evaluationReviewRecord.setId(reviewRecord.getId());
                        } else {
                            evaluationReviewRecord.setEvaluationBatchCode(adjustEvaluationAuditDTO.getEvaluationBatchCode());
                            evaluationReviewRecord.setNeedRequestId(dataVO.getId());
                            evaluationReviewRecord.setMemberType("0");
                        }
                        insertReviewRecords.add(evaluationReviewRecord);
                    }
                }
                break;
            case "0": // 审核状态：0.下架，1.上架
                // 下架
                // 非组长单位角色，只能是成员组用户才能操作
                if (!roleCodes.contains(StandardCommodityConstant.ROLE_LEADER_UNIT)) {
                    if (!AdjustEvaluationBatchStateEnum.STATE_UNDER_REVIEW.getCode().equals(batchState)) {
                        throw new ValidateCodeException("当前评审批次还未进行，不能操作！");
                    }
                    // 查询管理小组成员列表
                    List<AdjustEvaluationBatchMember> members = adjustEvaluationBatchMemberService.list(Wrappers.<AdjustEvaluationBatchMember>lambdaQuery()
                            .eq(AdjustEvaluationBatchMember::getEvaluationBatchCode, adjustEvaluationAuditDTO.getEvaluationBatchCode())
                    );
                    // 校验当前用户属于管理小组成员
                    List<AdjustEvaluationBatchMember> memberList = members.stream().filter(o -> Objects.equals(user.getId(), o.getUserId())).collect(Collectors.toList());
                    if (CollectionUtils.isEmpty(memberList)) {
                        throw new ValidateCodeException("您不属于当前评审批次的管理小组成员，无操作权限！");
                    }
                    AdjustEvaluationBatchMember member = memberList.get(0);
                    if ("1".equals(member.getReviewStatus())) {
                        throw new ValidateCodeException("您已完成评审，不可进行操作！");
                    }
                    // 获取评审信息
                    adjustNeedsRequestIds = businessDataVO.stream().map(AdjustNeedsRequest::getId).collect(Collectors.toList());
                    evaluationReviewRecords = adjustEvaluationReviewRecordService.list(Wrappers.<AdjustEvaluationReviewRecord>lambdaQuery()
                            .eq(AdjustEvaluationReviewRecord::getEvaluationBatchCode, adjustEvaluationAuditDTO.getEvaluationBatchCode())
                            .in(AdjustEvaluationReviewRecord::getNeedRequestId, adjustNeedsRequestIds)
                            .eq(AdjustEvaluationReviewRecord::getMemberType, "1")
                    );
                    Map<Long, Set<String>> map = evaluationReviewRecords.stream()
                            .collect(Collectors.groupingBy(
                                    AdjustEvaluationReviewRecord::getNeedRequestId,
                                    Collectors.mapping(AdjustEvaluationReviewRecord::getUserName, Collectors.toSet())
                            ));
                    // 设置下架
                    for (AdjustNeedsRequest dataVO : businessDataVO) {
                        AdjustNeedsRequest adjustNeedsRequest = new AdjustNeedsRequest();
                        adjustNeedsRequest.setId(dataVO.getId());
                        adjustNeedsRequest.setEvaluationState("0");
                        updateAdjustNeedsRequests.add(adjustNeedsRequest);
                        // 记录表
                        AdjustEvaluationReviewRecord evaluationReviewRecord = new AdjustEvaluationReviewRecord();
                        if (map.containsKey(dataVO.getId()) && map.get(dataVO.getId()).contains(member.getUserName())) {
                            throw new ValidateCodeException("您已设置过下架，不能再次设置！");
                        }
                        evaluationReviewRecord.setEvaluationBatchCode(adjustEvaluationAuditDTO.getEvaluationBatchCode());
                        evaluationReviewRecord.setNeedRequestId(dataVO.getId());
                        evaluationReviewRecord.setAuditState(auditStatus);
                        evaluationReviewRecord.setOperationTime(LocalDateTime.now());
                        //下架原因与备注
                        evaluationReviewRecord.setEvaluationRemark(adjustEvaluationAuditDTO.getAuditRemark());
                        evaluationReviewRecord.setEvaluationDelistingRemark(adjustEvaluationAuditDTO.getEvaluationDelistingRemark());
                        evaluationReviewRecord.setUserId(user.getId());
                        evaluationReviewRecord.setUserName(user.getUsername());
                        evaluationReviewRecord.setUserFullName(user.getFullname());
                        evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
                        evaluationReviewRecord.setMemberId(member.getId());
                        evaluationReviewRecord.setMemberType("1");
                        insertReviewRecords.add(evaluationReviewRecord);
                    }
                } else { // 组长单位设置下架
                    if (!AdjustEvaluationBatchStateEnum.STATE_JOINT_HEARING.getCode().equals(batchState)) {
                        throw new ValidateCodeException("当前评审批次未进入会审阶段，不能操作！");
                    }
                    // 获取评审信息
                    adjustNeedsRequestIds = businessDataVO.stream().map(AdjustNeedsRequest::getId).collect(Collectors.toList());
                    evaluationReviewRecords = adjustEvaluationReviewRecordService.list(Wrappers.<AdjustEvaluationReviewRecord>lambdaQuery()
                            .eq(AdjustEvaluationReviewRecord::getEvaluationBatchCode, adjustEvaluationAuditDTO.getEvaluationBatchCode())
                            .in(AdjustEvaluationReviewRecord::getNeedRequestId, adjustNeedsRequestIds)
                            .eq(AdjustEvaluationReviewRecord::getMemberType, "0")
                            .orderByAsc(AdjustEvaluationReviewRecord::getCreatedTime)
                    );
                    needrequestIdMap = evaluationReviewRecords.stream()
                            .collect(Collectors.toMap(
                                    AdjustEvaluationReviewRecord::getNeedRequestId,
                                    o -> o,
                                    (existing, replacement) -> existing
                            ));
                    // 设置下架
                    for (AdjustNeedsRequest dataVO : businessDataVO) {
                        AdjustNeedsRequest adjustNeedsRequest = new AdjustNeedsRequest();
                        adjustNeedsRequest.setId(dataVO.getId());
                        adjustNeedsRequest.setEvaluationState("0");
                        adjustNeedsRequest.setEvaluationRemark(adjustEvaluationAuditDTO.getAuditRemark());
                        adjustNeedsRequest.setEvaluationDelistingRemark(adjustEvaluationAuditDTO.getEvaluationDelistingRemark());
                        updateAdjustNeedsRequests.add(adjustNeedsRequest);
                        // 评审表，如果已评审就则修改，未评审就新增。
                        AdjustEvaluationReviewRecord evaluationReviewRecord = new AdjustEvaluationReviewRecord();
                        evaluationReviewRecord.setEvaluationBatchCode(adjustEvaluationAuditDTO.getEvaluationBatchCode());
                        evaluationReviewRecord.setAuditState(auditStatus);
                        //下架原因与备注
                        evaluationReviewRecord.setEvaluationRemark(adjustEvaluationAuditDTO.getAuditRemark());
                        evaluationReviewRecord.setEvaluationDelistingRemark(adjustEvaluationAuditDTO.getEvaluationDelistingRemark());
                        evaluationReviewRecord.setUserId(user.getId());
                        evaluationReviewRecord.setUserName(user.getUsername());
                        evaluationReviewRecord.setUserFullName(user.getFullname());
                        evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
                        evaluationReviewRecord.setOperationTime(LocalDateTime.now());
                        if (needrequestIdMap.containsKey(dataVO.getId())) {
                            AdjustEvaluationReviewRecord reviewRecord = needrequestIdMap.get(dataVO.getId());
                            evaluationReviewRecord.setId(reviewRecord.getId());
                        } else {
                            evaluationReviewRecord.setEvaluationBatchCode(adjustEvaluationAuditDTO.getEvaluationBatchCode());
                            evaluationReviewRecord.setNeedRequestId(dataVO.getId());
                            evaluationReviewRecord.setMemberType("0");
                        }
                        insertReviewRecords.add(evaluationReviewRecord);
                    }
                }
                break;
            default:
                throw new ValidateCodeException("审核状态有误！");
        }
        if (CollectionUtils.isNotEmpty(updateAdjustNeedsRequests)) {
            // 更新状态
            adjustNeedsRequestService.updateBatchById(updateAdjustNeedsRequests);
            // 记录操作状态
            adjustEvaluationReviewRecordService.saveOrUpdateBatch(insertReviewRecords);
        }
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean equipmentReview(AdjustEvaluationAuditDTO adjustEvaluationAuditDTO) {
        ShopUser user = SecurityUtils.getUser();
        //查看批次信息
        AdjustEvaluationBatch evaluationBatch = adjustEvaluationBatchService.getOne(Wrappers.<AdjustEvaluationBatch>lambdaQuery()
                .eq(AdjustEvaluationBatch::getEvaluationBatchCode, adjustEvaluationAuditDTO.getEvaluationBatchCode())
                .last("limit 1")
        );
        if (ObjectUtils.isEmpty(evaluationBatch)) {
            throw new ValidateCodeException("评审批次不存在！");
        }
        adjustNeedsRequestService.update(Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                .eq(AdjustNeedsRequest::getEvaluationBatchCode, adjustEvaluationAuditDTO.getEvaluationBatchCode())
                .in(AdjustNeedsRequest::getId, adjustEvaluationAuditDTO.getNeedsRequestIds())
                //下架原因与备注
                .set(AdjustNeedsRequest::getEvaluationRemark, adjustEvaluationAuditDTO.getAuditRemark())
                .set(AdjustNeedsRequest::getEvaluationDelistingRemark, adjustEvaluationAuditDTO.getEvaluationDelistingRemark())
                .set(AdjustNeedsRequest::getEvaluationState, adjustEvaluationAuditDTO.getAuditStatus())
                .set(AdjustNeedsRequest::getEvaluationUserName, user.getUsername())
                .set(AdjustNeedsRequest::getEvaluationUserFullName, user.getFullname())
                .set(AdjustNeedsRequest::getEvaluationTime, LocalDateTime.now())
        );
        ArrayList<AdjustEvaluationReviewRecord> insertRecords = new ArrayList<>();
        for (Long needsRequestId : adjustEvaluationAuditDTO.getNeedsRequestIds()) {
            //评审意见记录表
            AdjustEvaluationReviewRecord evaluationReviewRecord = new AdjustEvaluationReviewRecord();
            evaluationReviewRecord.setEvaluationBatchCode(adjustEvaluationAuditDTO.getEvaluationBatchCode());
            evaluationReviewRecord.setNeedRequestId(needsRequestId);
            evaluationReviewRecord.setAuditState(adjustEvaluationAuditDTO.getAuditStatus());
            //下架原因与备注
            evaluationReviewRecord.setEvaluationRemark(adjustEvaluationAuditDTO.getAuditRemark());
            evaluationReviewRecord.setEvaluationDelistingRemark(adjustEvaluationAuditDTO.getEvaluationDelistingRemark());
            evaluationReviewRecord.setMemberType("2");
            evaluationReviewRecord.setUserId(user.getId());
            evaluationReviewRecord.setUserName(user.getUsername());
            evaluationReviewRecord.setUserFullName(user.getFullname());
            evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
            evaluationReviewRecord.setUserFullName(user.getFullname());
            evaluationReviewRecord.setOperationTime(LocalDateTime.now());
            insertRecords.add(evaluationReviewRecord);
        }
        adjustEvaluationReviewRecordService.saveBatch(insertRecords);
        return Boolean.TRUE;
    }

    /**
     * 审核校验：业务流程状态是否是组长单位审核已通过；评审批次号与业务是否对应；评审批次状态必须是未提交。
     *
     * @param adjustEvaluationAuditDTO
     * @param businessDataVO
     */
    private void auditVerification(AdjustEvaluationAuditDTO adjustEvaluationAuditDTO, List<AdjustNeedsRequest> businessDataVO) {
        for (AdjustNeedsRequest dataVO : businessDataVO) {
            if (!AdjustNeedRequestEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode().equals(dataVO.getSubmitState())) {
                throw new ValidateCodeException("操作失败！所选审核的业务中存在业务当前状态不是组长单位初审通过状态。");
            }
            if (!adjustEvaluationAuditDTO.getEvaluationBatchCode().equals(dataVO.getEvaluationBatchCode())) {
                throw new ValidateCodeException("操作失败！评审批次号不匹配。");
            }
        }
        List<AdjustEvaluationBatch> list = adjustEvaluationBatchService.list(Wrappers.<AdjustEvaluationBatch>lambdaQuery()
                .eq(AdjustEvaluationBatch::getEvaluationBatchCode, adjustEvaluationAuditDTO.getEvaluationBatchCode())
        );
        if (list.size() > 1) {
            throw new ValidateCodeException("操作失败！评审批次号存在多个，请联系系统管理员处理！");
        }
        AdjustEvaluationBatch evaluationBatch = list.get(0);
        if (!AdjustEvaluationBatchStateEnum.STATE_UNDER_REVIEW.getCode().equals(evaluationBatch.getState()) && !AdjustEvaluationBatchStateEnum.STATE_JOINT_HEARING.getCode().equals(evaluationBatch.getState())) {
            throw new ValidateCodeException("当前评审批次状态不是进行中，不能操作！");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchSubmit(String batchCode) {
        List<AdjustNeedsRequest> adjustNeedsRequests = adjustNeedsRequestService.list(Wrappers.<AdjustNeedsRequest>lambdaQuery().eq(AdjustNeedsRequest::getAdjustBatchCode, batchCode));
        if (CollectionUtils.isEmpty(adjustNeedsRequests)) {
            throw new ValidateCodeException("当前调价批次下暂无商品数据！");
        }
        // 1. 校验当前调价批次下的商品都已经创建了评审批次了
        int count = adjustNeedsRequestService.count(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                .eq(AdjustNeedsRequest::getEvaluationBatchCode, batchCode)
                .and(o ->
                        o.isNull(AdjustNeedsRequest::getEvaluationBatchCode).or().eq(AdjustNeedsRequest::getEvaluationBatchCode, ""))
        );
        if (count > 0) {
            throw new ValidateCodeException("当前调价批次中还存在未创建评审批次的商品！");
        }
        // 2. 校验所有评审批次状态都是已完成
        List<String> evaluationBatchCodes = adjustNeedsRequests.stream().map(AdjustNeedsRequest::getEvaluationBatchCode).collect(Collectors.toList());
        int count1 = adjustEvaluationBatchService.count(Wrappers.<AdjustEvaluationBatch>lambdaQuery()
                .in(AdjustEvaluationBatch::getEvaluationBatchCode, evaluationBatchCodes)
                .ne(AdjustEvaluationBatch::getState, AdjustEvaluationBatchStateEnum.STATE_COMPLETE.getCode())
        );
        if (count1 > 0) {
            throw new ValidateCodeException("当前调价批次下还存在未完成的评审批次，不能提交！");
        }
        // 3. 将商品数据的流程状态更新为"44"("组长单位已提报总部")
        List<Long> needsRequestIds = adjustNeedsRequests.stream().map(AdjustNeedsRequest::getId).collect(Collectors.toList());
        // 将评审批次下的所有业务流程状态信息更新
        int totalSize = needsRequestIds.size();
        for (int i = 0; i < totalSize; i += 1000) {
            int endIndex = Math.min(i + 1000, totalSize);
            List<Long> batchIds = needsRequestIds.subList(i, endIndex);
            LambdaUpdateWrapper<AdjustNeedsRequest> wrapper = Wrappers.<AdjustNeedsRequest>lambdaUpdate()
                    .in(AdjustNeedsRequest::getId, batchIds)
                    .set(AdjustNeedsRequest::getUpdatedTime, LocalDateTime.now())
                    .set(AdjustNeedsRequest::getSubmitState, AdjustNeedRequestEnum.GROUP_LEADER_STATE_COMMITED.getCode());
            adjustNeedsRequestService.update(wrapper);
            adjustProcessAuditRecordService.insertAuditRecordList(batchIds, NeedsRequestEditUserType.LEADER_UNIT.getDesc(),
                    "", "",
                    NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getDesc());
        }

        // 4.更新调价批次状态已完成
        adjustBatchService.update(Wrappers.<AdjustBatch>lambdaUpdate()
                .eq(AdjustBatch::getBatchCode, batchCode)
                .set(AdjustBatch::getState, AdjustBatchStateEnum.STATE_PUBLICLY.getCode())
        );
        return Boolean.TRUE;
    }

    @Override
    public List<AdjustEvaluationBatchMember> queryMemberByCode(String code) {
        return adjustEvaluationBatchMemberService.list(Wrappers.<AdjustEvaluationBatchMember>lambdaQuery()
                .eq(AdjustEvaluationBatchMember::getEvaluationBatchCode, code)
        );
    }

    @Override
    public void exportMemberByCode(String batchCode, HttpServletRequest req, HttpServletResponse resp) {
        List<AdjustEvaluationBatchMember> members = adjustEvaluationBatchMemberService.list(Wrappers.<AdjustEvaluationBatchMember>lambdaQuery()
                .eq(AdjustEvaluationBatchMember::getEvaluationBatchCode, batchCode)
        );
        ArrayList<EvaluationMemberExportVO> exportVOS = new ArrayList<>(members.size());
        for (AdjustEvaluationBatchMember member : members) {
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
        int count1 = adjustEvaluationBatchMemberService.count(Wrappers.<AdjustEvaluationBatchMember>lambdaQuery()
                .eq(AdjustEvaluationBatchMember::getEvaluationBatchCode, memberReviewCompletedDTO.getEvaluationBatchCode())
                .eq(AdjustEvaluationBatchMember::getUserName, user.getUsername())
                .eq(AdjustEvaluationBatchMember::getReviewStatus, "1")
        );
        if (count1 > 0) {
            throw new ValidateCodeException("您已评审过，不能再次评审！");
        }
        adjustEvaluationBatchMemberService.update(Wrappers.<AdjustEvaluationBatchMember>lambdaUpdate()
                .eq(AdjustEvaluationBatchMember::getEvaluationBatchCode, memberReviewCompletedDTO.getEvaluationBatchCode())
                .eq(AdjustEvaluationBatchMember::getUserName, user.getUsername())
                .set(AdjustEvaluationBatchMember::getReviewStatus, "1")
                .set(AdjustEvaluationBatchMember::getSuggestionTime, LocalDateTime.now())
                .set(StringUtils.hasText(memberReviewCompletedDTO.getSuggestion()), AdjustEvaluationBatchMember::getSuggestion, memberReviewCompletedDTO.getSuggestion())
        );
        // 如果所有成员都完成了，则修改批次状态为会审中
        int count = adjustEvaluationBatchMemberService.count(Wrappers.<AdjustEvaluationBatchMember>lambdaQuery()
                .eq(AdjustEvaluationBatchMember::getEvaluationBatchCode, memberReviewCompletedDTO.getEvaluationBatchCode())
                .ne(AdjustEvaluationBatchMember::getReviewStatus, "1")
        );
        if (count == 0) {
            adjustEvaluationBatchService.update(Wrappers.<AdjustEvaluationBatch>lambdaUpdate()
                    .eq(AdjustEvaluationBatch::getEvaluationBatchCode, memberReviewCompletedDTO.getEvaluationBatchCode())
                    .set(AdjustEvaluationBatch::getState, AdjustEvaluationBatchStateEnum.STATE_JOINT_HEARING.getCode())
            );
        }
        return true;
    }

//    @Override
//    public Boolean addProductToBatch(AddProductToBatchDTO addProductToBatchDTO) {
//        // 1.校验业务状态必须为组长单位初审通过，且评审批次号为空；校验评审批次状态必须为未开始；校验当前时间早于评审时间
//        OperationBatch operationBatch = operationBatchService.getOne(Wrappers.<OperationBatch>lambdaQuery()
//                .eq(OperationBatch::getBatchCode, addProductToBatchDTO.getEvaluationBatchCode())
//                .eq(OperationBatch::getType, "20")
//        );
//        if (!"-1".equals(operationBatch.getState())) {
//            throw new ValidateCodeException("添加失败！评审批次状态只有未开始才允许添加商品！");
//        }
//        if (!operationBatch.getEvaluationTime().isAfter(LocalDateTime.now())) {
//            throw new ValidateCodeException("添加失败！当前时间必须早于评审时间才允许添加商品！");
//        }
//        List<BusinessDataVO> businessDataVOS = operationAuditService.queryBusinessDataOnNeedsIds(addProductToBatchDTO.getNeedsRequestIds());
//        for (BusinessDataVO businessDataVO : businessDataVOS) {
//            if (!NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode().equals(businessDataVO.getSubmitState())) {
//                throw new ValidateCodeException("添加失败！商品业务状态必须是组长单位初审通过才允许添加到批次！");
//            }
//            if (StringUtils.hasText(businessDataVO.getEvaluationBatchCode())) {
//                throw new ValidateCodeException("添加失败！商品已存在评审批次，不能添加！");
//            }
//        }
//        // 2.将operationAudit表中评审信息设置
//        operationAuditService.update(Wrappers.<OperationAudit>lambdaUpdate()
//                .in(OperationAudit::getNeedsRequestId, addProductToBatchDTO.getNeedsRequestIds())
//                .set(OperationAudit::getEvaluationBatchCode, addProductToBatchDTO.getEvaluationBatchCode())
//                .set(OperationAudit::getEvaluationBatchName, addProductToBatchDTO.getEvaluationBatchName())
//        );
//        return Boolean.TRUE;
//    }

    @Override
    public Boolean confirmFinish(String evaluationBatchCode) {
        AdjustEvaluationBatch batch = adjustEvaluationBatchService.getOne(Wrappers.<AdjustEvaluationBatch>lambdaQuery()
                .eq(AdjustEvaluationBatch::getEvaluationBatchCode, evaluationBatchCode)
                .last("limit 1")
        );
        if (ObjectUtils.isEmpty(batch)) {
            throw new ValidateCodeException("查不到该评审批次！");
        }
        if (!"2".equals(batch.getState())) {
            throw new ValidateCodeException("当前评审阶段不是会审阶段，不能确认完成！");
        }
        AdjustEvaluationBatch updateBatch = new AdjustEvaluationBatch();
        updateBatch.setId(batch.getId());
        updateBatch.setState("3");
        return adjustEvaluationBatchService.updateById(updateBatch);
    }

    private Set<String> getRoleCodes() {
        //获取角色id列表
        List<Integer> roleIds = SecurityUtils.getRoles();
        //获取角色列表
        List<SysRole> roles = remoteRoleService.getRoleListByIds(roleIds, SecurityConstants.FROM_IN).getData();
        //角色编码集
        return roles.stream().map(SysRole::getRoleCode).collect(Collectors.toSet());
    }
}
