package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestEditLog;

import java.util.List;

/**
 * 需求填报员-需求填报表
 *
 * @author yangmingquan
 * @date 2024-12-28 11:24:38
 */
public interface NeedsRequestEditLogService extends IService<NeedsRequestEditLog> {



    void  insertRequestList(List<NeedsRequest> needsRequests,String userType);

}
