package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.entity.AuditReferencePrice;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestEditLog;
import com.cnpc.shop.standardcommodity.entity.ReferencePriceEditLog;
import com.cnpc.shop.standardcommodity.mapper.AuditReferencePriceMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestEditLogMapper;
import com.cnpc.shop.standardcommodity.mapper.ReferencePriceEditLogMapper;
import com.cnpc.shop.standardcommodity.service.NeedsRequestEditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 需求填报员-需求填报表
 *
 * @author yangmingquan
 * @date 2024-12-28 11:24:38
 */
@Service
@RequiredArgsConstructor
public class NeedsRequestEditLogServiceImpl extends ServiceImpl<NeedsRequestEditLogMapper, NeedsRequestEditLog> implements NeedsRequestEditLogService {

    private final AuditReferencePriceMapper auditReferencePriceMapper;
    private final ReferencePriceEditLogMapper referencePriceEditLogMapper;

    @Override
    public void insertRequestList(List<NeedsRequest> needsRequests, String userType) {
        List<NeedsRequestEditLog> logs = new ArrayList<>();
        for (NeedsRequest needsRequest : needsRequests) {
            //设置变更记录
            NeedsRequestEditLog log = new NeedsRequestEditLog();
            BeanUtil.copyProperties(needsRequest, log);
            log.setId(null);
            log.setCreatedTime(LocalDateTime.now());
            log.setUpdatedTime(LocalDateTime.now());
            //变更人
            log.setEditType(userType);
            log.setEditUserFullName(SecurityUtils.getUser().getFullname());
            log.setNeedsRequestId(needsRequest.getId());
            log.setEditDate(LocalDateTime.now());
            logs.add(log);
        }
        baseMapper.insertBatchSomeColumn(logs);
        //Map<需求提报id,修改记录id>
        Map<Long, Long> map = logs.stream().collect(Collectors.toMap(NeedsRequestEditLog::getNeedsRequestId, NeedsRequestEditLog::getId));
        dealPriceEditLogs(needsRequests, map);
    }

    private void dealPriceEditLogs(List<NeedsRequest> needsRequests, Map<Long, Long> map) {
        //查询当前定价链接
        List<AuditReferencePrice> referencePriceList = auditReferencePriceMapper.selectList(Wrappers.<AuditReferencePrice>lambdaQuery()
                .in(AuditReferencePrice::getNeedRequestId, needsRequests.stream().map(NeedsRequest::getId).collect(Collectors.toList())));
        if (CollUtil.isEmpty(referencePriceList)) {
            return;
        }
        List<ReferencePriceEditLog> editLogs = new ArrayList<>();
        //遍历组装
        referencePriceList.forEach(referencePrice -> {
            ReferencePriceEditLog editLog = new ReferencePriceEditLog();
            BeanUtil.copyProperties(referencePrice, editLog);
            editLog.setId(null);
            editLog.setCreatedTime(null);
            editLog.setUpdatedTime(null);
            editLog.setCreatedBy(null);
            editLog.setUpdatedBy(null);
            editLog.setReferencePriceId(referencePrice.getId());
            editLog.setRequestEditLogId(map.get(referencePrice.getNeedRequestId()));
            editLog.setDelFlag(0);
            editLog.setRevision(0);
            editLogs.add(editLog);
        });
        referencePriceEditLogMapper.insertBatchSomeColumn(editLogs);
    }

}
