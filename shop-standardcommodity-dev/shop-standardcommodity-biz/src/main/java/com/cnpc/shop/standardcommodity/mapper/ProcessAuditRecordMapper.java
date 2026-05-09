package com.cnpc.shop.standardcommodity.mapper;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.dto.auditrecord.AuditRecordQueryDTO;
import com.cnpc.shop.standardcommodity.entity.ProcessAuditRecord;
import com.cnpc.shop.standardcommodity.query.ProcessRecordDistinctQuery;
import com.cnpc.shop.standardcommodity.query.operationstatistics.OperationStatisticsQuery;
import com.cnpc.shop.standardcommodity.query.operationstatistics.WorkloadStatisticsQuery;
import com.cnpc.shop.standardcommodity.query.processaudit.AuditRecordPageQuery;
import com.cnpc.shop.standardcommodity.query.workload.WorkloadListQuery;
import com.cnpc.shop.standardcommodity.vo.operationstatistics.WorkloadStatisticsListVO;
import com.cnpc.shop.standardcommodity.vo.processaudit.ProcessAuditRecordPageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.cnpc.shop.standardcommodity.vo.workload.AllProcessWorkloadListVO;

import java.util.List;

/**
 * 流程审核记录表
 *
 * @author yangmingquan
 * @date 2024-12-10 10:59:36
 */
@Mapper
public interface ProcessAuditRecordMapper extends ShopBaseMapper<ProcessAuditRecord> {

    List<ProcessAuditRecord> selectAuditInfo(AuditRecordQueryDTO auditRecordQuery);

    Page<ProcessAuditRecord> selectAuditBusinessIds(Page<ProcessAuditRecord>page, @Param("query") ProcessRecordDistinctQuery query);

    List<WorkloadStatisticsListVO> getWorkloadStatistics(@Param("query") WorkloadStatisticsQuery query);

    Integer cumulativeNum(@Param("query") OperationStatisticsQuery query);

    /**
     * 分页查询
     * @param page
     * @param query
     * @return
     */
    IPage<ProcessAuditRecordPageVO> getAuditRecordPage(Page<ProcessAuditRecordPageVO> page,@Param("query") AuditRecordPageQuery query);

    List<AllProcessWorkloadListVO> getAllWorkloadList(@Param("query") WorkloadListQuery query);
}
