package com.cnpc.shop.standardcommodity.service;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.NeedsArmedUnitRequestBatchInExportDTO;
import com.cnpc.shop.standardcommodity.dto.NeedsRequestBatchInExportDTO;
import com.cnpc.shop.standardcommodity.dto.productoperationaudit.*;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.OperationAudit;
import com.cnpc.shop.standardcommodity.query.OperationBatchDetailQuery;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.vo.*;
import com.cnpc.shop.standardcommodity.vo.needsrequest.BusinessDataVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import org.apache.ibatis.annotations.Param;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 运营机构审核业务表-待办
 *
 * @author yangmingquan
 * @date 2024-12-27 18:34:39
 */
public interface OperationAuditService extends IService<OperationAudit> {


    /**
     * 运营机构业务员分页查询
     * @param page 页面参数
     * @param query 自定义参数
     * @return page
     */
    Page<OperationProductGroupVO> getOperationProductGroupPage(Page<OperationProductGroupVO>page, OperationProductQuery query);

    /**
     * 商品需求汇总页面分页查询
     * @param page 页面参数
     * @param query 自定义参数
     * @return page
     */
    IPage<NeedsRequestListVO> getNeedsRequestPage(Page<NeedsRequestListVO>page, OperationProductQuery query);

    /**
     * 评审批次内-存疑与未标记存疑商品分页查询
     * @param page 页面参数
     * @param query 自定义参数
     * @return page
     */
    IPage<NeedsRequestListVO> getDoubtfulNeedsRequestPage(Page<NeedsRequestListVO> page, OperationProductQuery query);

    /**
     * 商品需求汇总页面分页查询（只有分页数据，没有补充数据）
     * @param page 页面参数
     * @param query 自定义参数
     * @return page
     */
    Page<NeedsRequestListVO> getNeedsRequest(Page<NeedsRequestListVO>page, OperationProductQuery query);

    /**
     * 运营专员批量审核-通过
     * @param operationApproveDTO 批量审核数据
     * @return boolean
     */
    R<List<ProductInMdmInfoVO>> approveRequest(OperationApproveDTO operationApproveDTO);

    /**
     * 运营专员批量审核-拒绝
     * @param operationApproveDTO 批量审核数据
     * @return boolean
     */
    Boolean rejectRequest(OperationApproveDTO operationApproveDTO);

    /**
     * 运营专员批量审核-驳回
     * @param operationApproveDTO 批量审核数据
     * @return boolean
     */
    Boolean sendBackRequest(OperationSendBackDTO operationApproveDTO);

    /**
     * 复审通过
     * @param dto
     * @return
     */
    Boolean reviewPassRequest( OperationReviewDTO dto);

    /**
     * 复审驳回
     * @param dto
     * @return
     */
    Boolean reviewBackRequest( OperationReviewDTO dto);

    /**
     * 复审驳回
     * @param dto
     * @return
     */
    Boolean reviewBackRequestPre( OperationReviewDTO dto);

    /**
     * 导出
     * @param query
     * @param req
     * @param resp
     */
    void export(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp);

    /**
     * 无A码商品导出
     * @param query
     * @param req
     * @param resp
     */
    void noAlphaCodeExport(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException;

    /**
     * 管理小组批次内商品-导出
     * @param query
     * @param req
     * @param resp
     */
    void exportDoubtful(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp);

    /**
     * 合并通过
     * @param dto
     * @return
     */
    R<List<ProductInMdmInfoVO>> toMergeApprove(MergeAuditDTO dto);

    List<BusinessDataVO> queryBusinessDataOnNeedsIds(List<Long> needsRequestIds);

    List<BusinessDataVO> queryBusinessDataOnPurchaseRecords(List<String> purchaseRecords);

//    /**
//     * 被驳回通过
//     * @param dto
//     * @return
//     */
//    R<List<ProductInMdmInfoVO>> toReturnApprove(OperationApproveDTO dto);

    /**
     * 获取登陆人角色code
     * @return 角色code列表
     */
    List<String> getCurrentRoleCodes();

    /**
     * 分页查询公告商品
     * @param page 页面参数
     * @param query 自定义参数
     * @return
     */
    IPage<OperationBatchDetailVO> getAnnouncementProduct(Page<NeedsRequest> page, @Param("query") OperationBatchDetailQuery query);

    /**
     * 商品信息导出
     * @param query 查询条件
     * @param req
     * @param resp
     */
    void announcementProductExport(OperationBatchDetailQuery query, HttpServletRequest req, HttpServletResponse resp) throws Exception;


    /**
     * 按照MDG分类情况导出特性值-待确认商品
     *
     * @param query 导出查询条件
     * @param req Request
     * @param resp Response
     */
    void exportMdgNotConfirmed(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp);

    /**
     * 按照MDG分类情况导出特性值-已公示商品
     * @param query 查询条件
     * @param req Request
     * @param resp Response
     */
    void exportMdgAnnouncement(OperationBatchDetailQuery query, HttpServletRequest req, HttpServletResponse resp);

    /**
     * 特性值导出前校验-待确认商品
     *
     * @param query 导出查询条件
     * @return 是否能导出
     */
    Boolean preExportMdgNotConfirmed(OperationProductQuery query);

    /**
     * 特性值导出前校验-已公示商品
     * @param query 查询条件
     * @return 是否能导出
     */
    Boolean preExportMdgAnnouncement(OperationBatchDetailQuery query);

    /**
     * 查询所有业务id
     * @param query
     * @return
     */
    List<Long> queryAllRequestId(OperationProductQuery query);

    ImportNeedsRequestResultVO excelImport(ExcelImportResult<NeedsRequestBatchInExportDTO> result);

    List<OperationAudit> queryEvaluationData(String batchCode, String submitState);

    /**
     * 武装部商品导出
     * @param query
     * @param req
     * @param resp
     */
    void exportArmedForcesDoubtful(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp);

    ImportArmedUnitNeedsRequestResultVO needsArmedForcesImportExcel(ExcelImportResult<NeedsArmedUnitRequestBatchInExportDTO> result);

//    /**
//     * 委托审核
//     * @param mandateAuditDTO
//     * @return
//     */
//    R<List<ProductInMdmInfoVO>> mandateAudit(MandateAuditDTO mandateAuditDTO);
//
//    R<List<ProductInMdmInfoVO>> toPageApprove(PageApproveDTO dto);
//
//    R<List<ProductInMdmInfoVO>> toPageReturnApprove(PageApproveDTO dto);
}
