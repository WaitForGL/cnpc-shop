package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeam;
import com.cnpc.shop.standardcommodity.entity.ProcessAuditRecord;
import com.cnpc.shop.standardcommodity.query.processaudit.AuditRecordPageQuery;
import com.cnpc.shop.standardcommodity.vo.processaudit.ProcessAuditRecordPageVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 流程审核记录表
 *
 * @author yangmingquan
 * @date 2024-12-10 10:59:36
 */
public interface ProcessAuditRecordService extends IService<ProcessAuditRecord> {

    /**
     * 插入审核记录表
     *
     * @param businessId    业务id
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    void insertAuditRecord(Long businessId,String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName);

    /**
     * 插入审核记录表集合
     *
     * @param businessIds    业务id集合
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    void insertAuditRecordList(List<Long> businessIds,String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName);


    /**
     * 插入审核记录表集合带审核组名称
     *
     * @param businessIds    业务id集合
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    void insertAuditRecordListByGroup(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName, CategoryReviewTeam currentUserReviewTeam);


    void insertAuditRecordList(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName, Map<Long, Integer> businessIdTypeMap);

    void insertAuditRecordListByGroup(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName, Map<Long, Integer> businessIdTypeMap, CategoryReviewTeam currentUserReviewTeam);

    ProcessAuditRecord buildAuditRecord(Long businessId, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName);

    ProcessAuditRecord buildAuditRecordByGroup(Long businessId, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName,CategoryReviewTeam currentUserReviewTeam);


    /**
     * 查询审核记录
     * @param query
     * @return
     */
    IPage<ProcessAuditRecordPageVO> getAuditRecordPage(Page<ProcessAuditRecordPageVO> page,AuditRecordPageQuery query);

    /**
     * 导出excel
     * @param query
     * @param req
     * @param resp
     */
    void export(AuditRecordPageQuery query, HttpServletRequest req, HttpServletResponse resp);
}
