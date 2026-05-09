package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.dto.InitialReviewRejectedDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustNeedsRequestAddDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustOperationApproveDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustOperationReviewDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustRequestMakeUpCodeDTO;
import com.cnpc.shop.standardcommodity.dto.productoperationaudit.OperationApproveDTO;
import com.cnpc.shop.standardcommodity.dto.productoperationaudit.OperationReviewDTO;
import com.cnpc.shop.standardcommodity.dto.productoperationaudit.OperationSendBackDTO;
import com.cnpc.shop.standardcommodity.dto.teamleader.TeamLeaderUnitAuditDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustBatch;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequest;
import com.cnpc.shop.standardcommodity.query.adjust.AdjustOperationProductQuery;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustNeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustNeedsRequestVO;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustTeamUnitAuditVO;
import com.cnpc.shop.standardcommodity.vo.needsrequestlog.RequestEditInfoVO;

import java.util.List;

/**
 * 采购申请表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
public interface AdjustNeedsRequestService extends IService<AdjustNeedsRequest> {

    /**
     * 调价-【电商采购专员】查询采购信息详情
     * @param id
     * @return 详情
     */
    AdjustNeedsRequestVO getAdjustNeedsRequestById(Long id);

    /**
     * 商品需求汇总页面分页查询
     * @param page 页面参数
     * @param query 自定义参数
     * @return page
     */
    IPage<AdjustNeedsRequestListVO> getNeedsRequestPage(Page<AdjustNeedsRequest>page, AdjustOperationProductQuery query);

    /**
     * 获取调价组长单位审核统计信息
     * @param query 自定义参数
     * @return vo 统计vo
     */
    AdjustTeamUnitAuditVO getAdjustTeamUnitAuditStatistic(AdjustOperationProductQuery query);

    /**
     * 更新
     * @param dto
     * @return boolean
     */
    Boolean updateNeedsRequestById(AdjustNeedsRequestAddDTO dto);

    /**
     * 调价-运营专员-批量审核通过
     * @param operationApproveDTO d
     * @return b
     */
    Boolean approveRequest(AdjustOperationApproveDTO operationApproveDTO);

    /**
     * 调价-运营专员-批量审核驳回
     * @param operationApproveDTO d
     * @return b
     */
    Boolean sendBackRequest(OperationSendBackDTO operationApproveDTO);

    /**
     * 复审通过
     * @param dto d
     * @return b
     */
    Boolean reviewPassRequest( AdjustOperationReviewDTO dto);

    /**
     * 复审驳回
     * @param dto d
     * @return b
     */
    Boolean reviewBackRequest( AdjustOperationReviewDTO dto);

    /**
     * 组长单位初审驳回
     * @param initialReviewRejectedDTO  初审驳回参数
     * @return                          Boolean
     */
    Boolean initialReviewRejected(InitialReviewRejectedDTO initialReviewRejectedDTO);

    /**
     * 组长单位初审通过
     * @param teamLeaderUnitAuditDTO  初审参数
     * @return                          Boolean
     */
    Boolean initialReviewPassed(TeamLeaderUnitAuditDTO teamLeaderUnitAuditDTO);

    /**
     * 补充a码 26码
     * @param makeUpCodeDto dto
     * @return b
     */
    Boolean makeUpRequest(AdjustRequestMakeUpCodeDTO makeUpCodeDto);

    /**
     * 需求提报 -补充a码 26码
     * @param makeUpCodeDto dto
     * @return b
     */
    Boolean makeUpRequestSubmission(AdjustRequestMakeUpCodeDTO makeUpCodeDto);

    /**
     * 需求提报补充a码26码 -批量提交
     * @param needsRequestIds 需求提报id列表
     * @return b
     */
    Boolean makeUpRequestSubmissionBatch(List<Long> needsRequestIds);

    /**
     * 调价商品补充a码26码 -批量提交
     * @param needsRequestIds 需求提报id列表
     * @return b
     */
    Boolean makeUpRequestBatch(List<Long> needsRequestIds);

    /**
     * 物装部公示
     * @param adjustBatch 调价批次
     * @return
     */
    Boolean equipmentPubliclyDisplayed(AdjustBatch adjustBatch);

    /**
     * 查询商品采购申请的变更记录
     *
     * @param id
     * @return
     */
    List<RequestEditInfoVO> queryBusinessChangeInfoById(Long id);
}
