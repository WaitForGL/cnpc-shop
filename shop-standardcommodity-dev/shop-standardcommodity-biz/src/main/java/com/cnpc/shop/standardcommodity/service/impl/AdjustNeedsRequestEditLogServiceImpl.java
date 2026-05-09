package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequest;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequestEditLog;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestEditLog;
import com.cnpc.shop.standardcommodity.mapper.AdjustNeedsRequestEditLogMapper;
import com.cnpc.shop.standardcommodity.service.AdjustNeedsRequestEditLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 需求填报员-需求填报表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@Service
public class AdjustNeedsRequestEditLogServiceImpl extends ServiceImpl<AdjustNeedsRequestEditLogMapper, AdjustNeedsRequestEditLog> implements AdjustNeedsRequestEditLogService {

    @Override
    public void insertRequestList(List<AdjustNeedsRequest> needsRequests, String userType) {
        List<AdjustNeedsRequestEditLog> logs = new ArrayList<>();
        for (AdjustNeedsRequest needsRequest : needsRequests) {
            //设置变更记录
            AdjustNeedsRequestEditLog log = new AdjustNeedsRequestEditLog();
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
    }
}
