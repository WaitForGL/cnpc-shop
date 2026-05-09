package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.dto.operationbatch.SendBackBatchDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.service.OperationBatchAuditRecordService;
import com.cnpc.shop.standardcommodity.service.ProcessAuditRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 批次审批记录表
 *
 * @author yangmingquan
 * @date 2025-03-04 16:17:07
 */
@Service
@RequiredArgsConstructor
public class OperationBatchAuditRecordServiceImpl extends ServiceImpl<OperationBatchAuditRecordMapper, OperationBatchAuditRecord> implements OperationBatchAuditRecordService {

    private final OperationBatchAuditRecordMapper operationBatchAuditRecordMapper;
    private final OperationBatchMapper operationBatchMapper;
    private final NeedsRequestMergeMapper needsRequestMergeMapper;
    private final NeedsRequestMapper needsRequestMapper;
    private final OperationAuditMapper operationAuditMapper;
    private final ProcessAuditRecordService processAuditRecordService;

    @Override
    public Boolean sendBackBatch(SendBackBatchDTO sendBackBatchDto) {
//        //查询批次
//        OperationBatch operationBatch = operationBatchMapper.selectById(sendBackBatchDto.getBatchId());
//        if (ObjectUtil.isNull(operationBatch)) {
//            throw new ValidateCodeException("评审批次已经不存在！");
//        }
//        if (OperateBatchStateEnum.BATCH_STATE_SEND_BACK.getCode().equals(operationBatch.getState())) {
//            throw new ValidateCodeException("当前评审批次已被驳回");
//        }
//        //驳回记录
//        OperationBatchAuditRecord batchAuditRecord = getOperationBatchAuditRecord(sendBackBatchDto, operationBatch);
//        //新增记录
//        operationBatchAuditRecordMapper.insert(batchAuditRecord);
//        //变更批次状态
//        operationBatchMapper.update(null, Wrappers.<OperationBatch>lambdaUpdate()
//                .set(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_SEND_BACK.getCode())
//                .eq(OperationBatch::getId, sendBackBatchDto.getBatchId())
//        );
//        //涉及的业务数据
//        List<OperationAudit> operationAuditList = operationAuditMapper.selectList(Wrappers.<OperationAudit>lambdaQuery()
//                .eq(OperationAudit::getEvaluationBatchCode, operationBatch.getBatchCode())
//        );
//        if (ObjectUtil.isEmpty(operationAuditList)) {
//            return false;
//        }
//        List<Long> needRequestIds = operationAuditList.stream().map(OperationAudit::getNeedsRequestId).collect(Collectors.toList());
//        //组装所有被更新数据
//        List<Long> allRequestIds = new ArrayList<>(needRequestIds);
//        allRequestIds.addAll(getMergeRequestIds(needRequestIds, MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY));
//        //更新所有的数据（包括被合并的） //审核状态【电商管理员已提交、组长单位初审已驳回、组长单位会审驳回】
//        needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
//                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
//                .set(NeedsRequest::getSubmitState, NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode())
//                .in(NeedsRequest::getId, allRequestIds)
//        );
//        //生成流程审批记录表
//        processAuditRecordService.insertAuditRecordList(allRequestIds, NeedsRequestEditUserType.GROUP_ENGINEERING_MATERIALS_EQUIPMENT.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(),
//                sendBackBatchDto.getRejectionReason(), NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getDesc());
//        return true;
        return true;
    }

    /**
     * 组装批次审批记录
     *
     * @param sendBackBatchDto dto
     * @param operationBatch   操作批次
     * @return OperationBatchAuditRecord
     */
    private OperationBatchAuditRecord getOperationBatchAuditRecord(SendBackBatchDTO sendBackBatchDto, OperationBatch operationBatch) {
        ShopUser shopUser = SecurityUtils.getUser();
        OperationBatchAuditRecord batchAuditRecord = new OperationBatchAuditRecord();
        batchAuditRecord.setBatchId(sendBackBatchDto.getBatchId());
        batchAuditRecord.setBatchCode(operationBatch.getBatchCode());
        batchAuditRecord.setBatchName(operationBatch.getBatchName());
//        batchAuditRecord.setState(OperateBatchStateEnum.BATCH_AUDIT_RECORD_BACK.getCode());
        batchAuditRecord.setUserId(shopUser.getId());
        batchAuditRecord.setUserName(shopUser.getUsername());
        batchAuditRecord.setUserFullName(shopUser.getFullname());
        batchAuditRecord.setRejectionReason(sendBackBatchDto.getRejectionReason());
        return batchAuditRecord;
    }

    /**
     * 获取关联被合并id列表
     *
     * @param requestIds     业务id列表
     * @param mergeLevelEnum 合并级别
     * @return list
     */
    private List<Long> getMergeRequestIds(List<Long> requestIds, MergeLevelEnum mergeLevelEnum) {
        List<NeedsRequestMerge> mergeList = getMergeRequest(requestIds, mergeLevelEnum);
        List<Long> mergeRequestIds = new ArrayList<>();
        if (!mergeList.isEmpty()) {
            mergeRequestIds = mergeList.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
        }
        return mergeRequestIds;
    }

    /**
     * 获取关联被合并业务列表
     *
     * @param requestIds     业务id列表
     * @param mergeLevelEnum 合并级别
     * @return list
     */
    private List<NeedsRequestMerge> getMergeRequest(List<Long> requestIds, MergeLevelEnum mergeLevelEnum) {
        //查询以前局级单位合并的所有数据
        Integer[] mergerLevel = null;
        switch (mergeLevelEnum) {
            case PURCHASE_MANAGER_MERGE_STATE:
                mergerLevel = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode()};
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

}
