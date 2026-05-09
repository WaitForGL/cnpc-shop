package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.entity.SysRole;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.AdjustNeedsRequestExportDTO;
import com.cnpc.shop.standardcommodity.dto.AdjustNeedsRequestUpdateDTO;
import com.cnpc.shop.standardcommodity.dto.CnpcMdmProductUpdateDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustEvaluationBatchStateEnum;
import com.cnpc.shop.standardcommodity.mapper.AdjustNeedsRequestMapper;
import com.cnpc.shop.standardcommodity.mapper.UserOperationLogMapper;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.vo.ImportAdjustNeedsRequestResultVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.axis.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdjustNeedsRequestUpdateServiceImpl extends ServiceImpl<AdjustNeedsRequestMapper, AdjustNeedsRequest> implements AdjustNeedsRequestUpdateService {


    private final UserOperationLogMapper userOperationLogMapper;

    private final RemoteRoleService remoteRoleService;

    private final AdjustEvaluationBatchMemberService adjustEvaluationBatchMemberService;

    private final AdjustEvaluationReviewRecordService adjustEvaluationReviewRecordService;

    private final AdjustNeedsRequestService adjustNeedsRequestService;
    private final AdjustEvaluationBatchService adjustEvaluationBatchService;

    private final RemoteDictService remoteDictService;

    @Override
    public Boolean batchAdjustNeedsRequest(AdjustNeedsRequestUpdateDTO adjustNeedsRequestUpdateDTO) {
        //定义更新对象
        List<AdjustNeedsRequest> adjustNeedsRequests = new ArrayList<>();
        //批量更新状态 下架0  上架1
        if (ObjectUtil.isNotEmpty(adjustNeedsRequestUpdateDTO) && ObjectUtil.isNotEmpty(adjustNeedsRequestUpdateDTO.getIds())) {
            //循环处理
            adjustNeedsRequestUpdateDTO.getIds().forEach(e -> {
                AdjustNeedsRequest adjustNeedsRequest = new AdjustNeedsRequest();
                //设置ID
                adjustNeedsRequest.setId(Long.valueOf(e));
                //设置状态 0 下架 1
                adjustNeedsRequest.setOperationShelfState(adjustNeedsRequestUpdateDTO.getShelfState());
                //设置下架原因
                adjustNeedsRequest.setRemoveRemark(adjustNeedsRequestUpdateDTO.getRemoveRemark());
                adjustNeedsRequests.add(adjustNeedsRequest);
            });
            this.updateBatchById(adjustNeedsRequests);
        }
        UserOperationLog userOperationLog = new UserOperationLog();
        //构建操作对象
        buildUserOperationLog(userOperationLog, adjustNeedsRequestUpdateDTO);
        //记录本次更新操作人
        userOperationLogMapper.insert(userOperationLog);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportAdjustNeedsRequestResultVO excelImport(ExcelImportResult<AdjustNeedsRequestExportDTO> result) {
        //创建返回值vo
        ImportAdjustNeedsRequestResultVO importIndicatorResultVO = new ImportAdjustNeedsRequestResultVO();
        //获得成功数
        List<AdjustNeedsRequestExportDTO> list = result.getList();
        //创建失败数据集合
        List<AdjustNeedsRequestExportDTO> failList = new ArrayList<>();
        //添加失败集合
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
            importIndicatorResultVO.setFailSize(failList.size());
            //设置失败数据
            importIndicatorResultVO.setErrorList(failList);
            //设置成功条数
            importIndicatorResultVO.setSuccessSize(0);
            //设置成功数据
            importIndicatorResultVO.setSuccessList(null);
            //返回
            return importIndicatorResultVO;
        }
        //开始处理数据
        buildSuccessList(list);
        //设置失败数据
        importIndicatorResultVO.setSuccessSize(result.getList().size());
        //设置失败数量
        importIndicatorResultVO.setSuccessList(result.getList());
        //设置失败数据
        importIndicatorResultVO.setErrorList(failList);
        //设置失败数量
        importIndicatorResultVO.setFailSize(failList.size());
        return importIndicatorResultVO;
    }


    private void buildSuccessList(List<AdjustNeedsRequestExportDTO> list) {
        ShopUser user = SecurityUtils.getUser();
        Set<String> roleCodes = getRoleCodes();
        List<AdjustNeedsRequest> updateAdjustNeedsRequests = new ArrayList<>();
        List<AdjustEvaluationReviewRecord> insertReviewRecords = new ArrayList<>();
        // 1.查询商品
        List<String> esIds = list.stream().map(AdjustNeedsRequestExportDTO::getMdmEsId).filter(mdmEsId -> !StringUtils.isEmpty(mdmEsId)).collect(Collectors.toList());
        Map<String, AdjustNeedsRequestExportDTO> importMap = list.stream().collect(Collectors.toMap(AdjustNeedsRequestExportDTO::getMdmEsId, o -> o));
        //校验评审批次信息
        List<String> evaluationCodes = list.stream().map(AdjustNeedsRequestExportDTO::getEvaluationBatchCode).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(evaluationCodes)) {
            throw new ValidateCodeException("评审批次号不能为空！");
        }
        if (evaluationCodes.size() > 1) {
            throw new ValidateCodeException("评审不一致！");
        }
        String evaluationCode = evaluationCodes.get(0);
        List<AdjustNeedsRequest> adjustNeedsRequests = adjustNeedsRequestService.list(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                .eq(AdjustNeedsRequest::getEvaluationBatchCode, evaluationCode)
                .in(AdjustNeedsRequest::getMdmEsId, esIds)
        );
        // 评审批次
        AdjustEvaluationBatch evaluationBatch = adjustEvaluationBatchService.getOne(Wrappers.<AdjustEvaluationBatch>lambdaQuery()
                .eq(AdjustEvaluationBatch::getEvaluationBatchCode, evaluationCode)
                .last("limit 1")
        );
        if (ObjectUtils.isEmpty(evaluationBatch)) {
            throw new ValidateCodeException("评审批次异常！");
        }
        //获取字典
        List<SysDictItem> dictItems = remoteDictService.getDictByTypeFromIn("delisting_remark", SecurityConstants.FROM_IN).getData();
        Map<String, String> dictMap = dictItems.stream().collect(Collectors.toMap(SysDictItem::getLabel, SysDictItem::getValue));
        for (AdjustNeedsRequestExportDTO d : list) {
            if (ObjectUtil.isNotEmpty(d.getEvaluationState())) {
                // 可根据实际需求设置默认值，这里暂设为-1表示未知状态
                // 根据字段值判断并返回对应数值
                switch (d.getEvaluationState()) {
                    case "上架":
                        d.setEvaluationState("1");
                        break;
                    case "下架":
                        d.setEvaluationState("0");
                        break;
                    default:
                        d.setEvaluationState("1");
                        break;
                }
            }
            if ("0".equals(d.getEvaluationState()) && StringUtils.isEmpty(d.getEvaluationDelistingRemark())) {
                throw new ValidateCodeException("下架必须填写下架原因！");
            }
            if (ObjectUtil.isNotEmpty(d.getEvaluationDelistingRemark())) {
                if(!dictMap.containsKey(d.getEvaluationDelistingRemark())){
                    throw new ValidateCodeException("下架原因需要在限定范围内");
                }
                d.setEvaluationDelistingRemark(dictMap.get(d.getEvaluationDelistingRemark()));
            }

            AdjustNeedsRequestExportDTO exportDTO;
            if (roleCodes.contains(StandardCommodityConstant.ROLE_MANAGEMENT_TEAM)) {
                // 管理小组
                if (!"1".equals(evaluationBatch.getState())) {
                    throw new ValidateCodeException("当前状态不是评审中，管理小组不能设置！");
                }
                // 查询管理小组成员列表
                List<AdjustEvaluationBatchMember> members = adjustEvaluationBatchMemberService.list(Wrappers.<AdjustEvaluationBatchMember>lambdaQuery()
                        .eq(AdjustEvaluationBatchMember::getEvaluationBatchCode, evaluationCode)
                );
                // 校验当前用户属于管理小组成员
                List<AdjustEvaluationBatchMember> memberList = members.stream().filter(o -> Objects.equals(user.getId(), o.getUserId())).collect(Collectors.toList());
                if (com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isEmpty(memberList)) {
                    throw new ValidateCodeException("您不属于当前评审批次的管理小组成员，无操作权限！");
                }
                AdjustEvaluationBatchMember member = memberList.get(0);
                if ("1".equals(member.getReviewStatus())) {
                    throw new ValidateCodeException("您已完成评审，不可进行操作！");
                }
                // 获取评审信息
                List<Long> needsIds = adjustNeedsRequests.stream().map(AdjustNeedsRequest::getId).collect(Collectors.toList());
                List<AdjustEvaluationReviewRecord> evaluationReviewRecords = adjustEvaluationReviewRecordService.list(Wrappers.<AdjustEvaluationReviewRecord>lambdaQuery()
                        .eq(AdjustEvaluationReviewRecord::getEvaluationBatchCode, evaluationCode)
                        .in(AdjustEvaluationReviewRecord::getNeedRequestId, needsIds)
                        .eq(AdjustEvaluationReviewRecord::getMemberType, "1")
                        .orderByAsc(AdjustEvaluationReviewRecord::getCreatedTime)
                );
                Map<Long, AdjustEvaluationReviewRecord> needrequestIdMap = evaluationReviewRecords.stream()
                        .collect(Collectors.toMap(
                                AdjustEvaluationReviewRecord::getNeedRequestId,
                                o -> o,
                                (existing, replacement) -> existing
                        ));
                for (AdjustNeedsRequest dataVO : adjustNeedsRequests) {
                    exportDTO = importMap.get(dataVO.getMdmEsId());
                    if (exportDTO == null) {
                        continue;
                    }
                    // 评审表，如果已评审就则修改，未评审就新增。
                    AdjustEvaluationReviewRecord evaluationReviewRecord = new AdjustEvaluationReviewRecord();
                    evaluationReviewRecord.setAuditState(exportDTO.getEvaluationState());
                    evaluationReviewRecord.setEvaluationRemark(exportDTO.getEvaluationRemark());
                    evaluationReviewRecord.setUserId(user.getId());
                    evaluationReviewRecord.setUserName(user.getUsername());
                    evaluationReviewRecord.setUserFullName(user.getFullname());
                    evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
                    evaluationReviewRecord.setMemberId(member.getId());
                    evaluationReviewRecord.setOperationTime(LocalDateTime.now());
                    //下架原因
                    evaluationReviewRecord.setEvaluationDelistingRemark(exportDTO.getEvaluationDelistingRemark());
                    if (needrequestIdMap.containsKey(dataVO.getId())) {
                        AdjustEvaluationReviewRecord reviewRecord = needrequestIdMap.get(dataVO.getId());
                        evaluationReviewRecord.setId(reviewRecord.getId());
                    } else {
                        evaluationReviewRecord.setEvaluationBatchCode(evaluationCode);
                        evaluationReviewRecord.setNeedRequestId(dataVO.getId());
                        evaluationReviewRecord.setMemberType("1");
                    }
                    insertReviewRecords.add(evaluationReviewRecord);
                }
            } else if (roleCodes.contains(StandardCommodityConstant.ROLE_LEADER_UNIT)) {
                // 组长单位
                if (!"2".equals(evaluationBatch.getState())) {
                    throw new ValidateCodeException("当前状态不是会审中，组长单位不能设置！");
                }
                // 获取评审信息
                List<Long> needsIds = adjustNeedsRequests.stream().map(AdjustNeedsRequest::getId).collect(Collectors.toList());
                List<AdjustEvaluationReviewRecord> evaluationReviewRecords = adjustEvaluationReviewRecordService.list(Wrappers.<AdjustEvaluationReviewRecord>lambdaQuery()
                        .eq(AdjustEvaluationReviewRecord::getEvaluationBatchCode, evaluationCode)
                        .in(AdjustEvaluationReviewRecord::getNeedRequestId, needsIds)
                        .eq(AdjustEvaluationReviewRecord::getMemberType, "0")
                        .orderByAsc(AdjustEvaluationReviewRecord::getCreatedTime)
                );
                Map<Long, AdjustEvaluationReviewRecord> needrequestIdMap = evaluationReviewRecords.stream()
                        .collect(Collectors.toMap(
                                AdjustEvaluationReviewRecord::getNeedRequestId,
                                o -> o,
                                (existing, replacement) -> existing
                        ));
                for (AdjustNeedsRequest dataVO : adjustNeedsRequests) {
                    exportDTO = importMap.get(dataVO.getMdmEsId());
                    if (exportDTO == null) {
                        continue;
                    }
                    AdjustNeedsRequest adjustNeedsRequest = new AdjustNeedsRequest();
                    adjustNeedsRequest.setId(dataVO.getId());
                    adjustNeedsRequest.setEvaluationState(exportDTO.getEvaluationState());
                    adjustNeedsRequest.setEvaluationRemark(exportDTO.getEvaluationRemark());
                    adjustNeedsRequest.setEvaluationTime(LocalDateTime.now());
                    updateAdjustNeedsRequests.add(adjustNeedsRequest);
                    // 评审表，如果已评审就则修改，未评审就新增。
                    AdjustEvaluationReviewRecord evaluationReviewRecord = new AdjustEvaluationReviewRecord();
                    evaluationReviewRecord.setAuditState(exportDTO.getEvaluationState());
                    evaluationReviewRecord.setEvaluationRemark(exportDTO.getEvaluationRemark());
                    evaluationReviewRecord.setUserId(user.getId());
                    evaluationReviewRecord.setUserName(user.getUsername());
                    evaluationReviewRecord.setUserFullName(user.getFullname());
                    evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
                    evaluationReviewRecord.setOperationTime(LocalDateTime.now());
                    //下架原因
                    evaluationReviewRecord.setEvaluationDelistingRemark(exportDTO.getEvaluationDelistingRemark());
                    if (needrequestIdMap.containsKey(dataVO.getId())) {
                        AdjustEvaluationReviewRecord reviewRecord = needrequestIdMap.get(dataVO.getId());
                        evaluationReviewRecord.setId(reviewRecord.getId());
                    } else {
                        evaluationReviewRecord.setEvaluationBatchCode(evaluationCode);
                        evaluationReviewRecord.setNeedRequestId(dataVO.getId());
                        evaluationReviewRecord.setMemberType("0");
                    }
                    insertReviewRecords.add(evaluationReviewRecord);
                }
            } else if (roleCodes.contains(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT)) {
                // 物装部
                if (!"3".equals(evaluationBatch.getState())) {
                    throw new ValidateCodeException("当前状态不是已完成评审，不能设置！");
                }
                // 获取评审信息
                List<Long> needsIds = adjustNeedsRequests.stream().map(AdjustNeedsRequest::getId).collect(Collectors.toList());
                List<AdjustEvaluationReviewRecord> evaluationReviewRecords = adjustEvaluationReviewRecordService.list(Wrappers.<AdjustEvaluationReviewRecord>lambdaQuery()
                        .eq(AdjustEvaluationReviewRecord::getEvaluationBatchCode, evaluationCode)
                        .in(AdjustEvaluationReviewRecord::getNeedRequestId, needsIds)
                        .eq(AdjustEvaluationReviewRecord::getMemberType, "2")
                        .orderByAsc(AdjustEvaluationReviewRecord::getCreatedTime)
                );
                Map<Long, AdjustEvaluationReviewRecord> needrequestIdMap = evaluationReviewRecords.stream()
                        .collect(Collectors.toMap(
                                AdjustEvaluationReviewRecord::getNeedRequestId,
                                o -> o,
                                (existing, replacement) -> existing
                        ));
                for (AdjustNeedsRequest dataVO : adjustNeedsRequests) {
                    exportDTO = importMap.get(dataVO.getMdmEsId());
                    if (exportDTO == null) {
                        continue;
                    }
                    AdjustNeedsRequest adjustNeedsRequest = new AdjustNeedsRequest();
                    adjustNeedsRequest.setId(dataVO.getId());
                    adjustNeedsRequest.setEvaluationState(exportDTO.getEvaluationState());
                    adjustNeedsRequest.setEvaluationRemark(exportDTO.getEvaluationRemark());
                    adjustNeedsRequest.setEvaluationTime(LocalDateTime.now());
                    updateAdjustNeedsRequests.add(adjustNeedsRequest);
                    // 评审表，如果已评审就则修改，未评审就新增。
                    AdjustEvaluationReviewRecord evaluationReviewRecord = new AdjustEvaluationReviewRecord();
                    evaluationReviewRecord.setAuditState(exportDTO.getEvaluationState());
                    evaluationReviewRecord.setEvaluationRemark(exportDTO.getEvaluationRemark());
                    evaluationReviewRecord.setUserId(user.getId());
                    evaluationReviewRecord.setUserName(user.getUsername());
                    evaluationReviewRecord.setUserFullName(user.getFullname());
                    evaluationReviewRecord.setMemberUserNumber(user.getUsernumber());
                    evaluationReviewRecord.setOperationTime(LocalDateTime.now());
                    //下架原因
                    evaluationReviewRecord.setEvaluationDelistingRemark(exportDTO.getEvaluationDelistingRemark());
                    if (needrequestIdMap.containsKey(dataVO.getId())) {
                        AdjustEvaluationReviewRecord reviewRecord = needrequestIdMap.get(dataVO.getId());
                        evaluationReviewRecord.setId(reviewRecord.getId());
                    } else {
                        evaluationReviewRecord.setEvaluationBatchCode(evaluationCode);
                        evaluationReviewRecord.setNeedRequestId(dataVO.getId());
                        evaluationReviewRecord.setMemberType("2");
                    }
                    insertReviewRecords.add(evaluationReviewRecord);
                }
            } else {
                throw new ValidateCodeException("当前角色无权限导入！");
            }

            if (!CollectionUtils.isEmpty(updateAdjustNeedsRequests)) {
                // 更新状态
                adjustNeedsRequestService.updateBatchById(updateAdjustNeedsRequests);
            }
            // 记录操作状态
            if (!CollectionUtils.isEmpty(insertReviewRecords)) {
                adjustEvaluationReviewRecordService.saveOrUpdateBatch(insertReviewRecords);
            }
        }
    }

    private Set<String> getRoleCodes() {
        //获取角色id列表
        List<Integer> roleIds = SecurityUtils.getRoles();
        //获取角色列表
        List<SysRole> roles = remoteRoleService.getRoleListByIds(roleIds, SecurityConstants.FROM_IN).getData();
        //角色编码集
        return roles.stream().map(SysRole::getRoleCode).collect(Collectors.toSet());
    }

    private void buildUserOperationLog(UserOperationLog userOperationLog, AdjustNeedsRequestUpdateDTO adjustNeedsRequestUpdateDTO) {
        //设置userID
        userOperationLog.setUserId(SecurityUtils.getUser().getId());
        //设置username
        userOperationLog.setUsername(SecurityUtils.getUser().getUsername());
        //设置状态
        userOperationLog.setStatus(adjustNeedsRequestUpdateDTO.getShelfState());
        //操作类型
        userOperationLog.setOperationType("更新");
        //操作表
        userOperationLog.setObjectType("调价-采购申请表");
        List<String> updateIds = adjustNeedsRequestUpdateDTO.getIds();
        String updateIdsJson = JSONArray.toJSONString(updateIds);
        //操作的对象
        userOperationLog.setAfterData(updateIdsJson);
        //设置操作时间
        userOperationLog.setOperationTime(LocalDateTime.now());
    }
}
