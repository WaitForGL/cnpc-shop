package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequest;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequestEditLog;

import java.util.List;

/**
 * 需求填报员-需求填报表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
public interface AdjustNeedsRequestEditLogService extends IService<AdjustNeedsRequestEditLog> {

    void  insertRequestList(List<AdjustNeedsRequest> needsRequests, String userType);
}
