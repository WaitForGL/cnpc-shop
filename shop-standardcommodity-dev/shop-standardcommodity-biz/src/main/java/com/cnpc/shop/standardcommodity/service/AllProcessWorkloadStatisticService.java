package com.cnpc.shop.standardcommodity.service;


import com.cnpc.shop.standardcommodity.query.workload.WorkloadListQuery;
import com.cnpc.shop.standardcommodity.vo.workload.AllProcessWorkloadListVO;;

import java.util.List;

/**
 * 企业电商管理员-采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
public interface AllProcessWorkloadStatisticService {

    /**
     * 工作量统计
     * @param query
     * @return
     */
    List<AllProcessWorkloadListVO> getWorkloadList(WorkloadListQuery query);
}
