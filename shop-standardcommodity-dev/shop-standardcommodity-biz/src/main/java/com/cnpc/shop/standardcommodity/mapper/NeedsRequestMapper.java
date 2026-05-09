package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.dto.CategoryNeedsRequestDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestAdminUnauditedQueryDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestQueryDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequestall.NeedsRequestAllQuery;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.query.CategoryNeedsRequestQuery;
import com.cnpc.shop.standardcommodity.query.OperationBatchDetailQuery;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.query.ReviewProductionQuery;
import com.cnpc.shop.standardcommodity.vo.CnpcMdmProductExcelVO;
import com.cnpc.shop.standardcommodity.vo.EvaluationReviewRecordVO;
import com.cnpc.shop.standardcommodity.vo.OperationBatchDetailVO;
import com.cnpc.shop.standardcommodity.vo.ReviewProductionSingleVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestAdminListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Mapper
public interface NeedsRequestMapper extends ShopBaseMapper<NeedsRequest> {

    /**
     * 分页查询
     * @param page
     * @param needsRequest
     * @return
     */
    Page<NeedsRequestAdminListVO> getGroupPage(Page<NeedsRequestAdminListVO> page, @Param("query") NeedsRequestAdminUnauditedQueryDTO needsRequest);

    /**
     * 分页查询
     * @param page
     * @param needsRequest
     * @return
     */
    Page<NeedsRequestListVO> getUnGroupPage(Page<NeedsRequestListVO> page, @Param("query") NeedsRequestQueryDTO needsRequest);

    /**
     * 分页查询
     * @param page
     * @param needsRequest
     * @return
     */
    Page<NeedsRequestListVO> getAdminUnGroupPage(Page<NeedsRequestListVO> page, @Param("query") NeedsRequestQueryDTO needsRequest);

    /**
     * 未审核分页查询
     * @param page
     * @param needsRequest
     * @return
     */
    Page<NeedsRequestListVO> getUnauditedUnGroupPage(Page<NeedsRequestListVO> page, @Param("query") NeedsRequestQueryDTO needsRequest);

    /**
     * 查询当天最大流水号
     * @param recordPre
     * @return
     */
    Integer selectMaxPurchaseRecord(@Param("recordPre") String recordPre);

    /**
     * 通过第三方分类，MDM分类，MDG三者中的两者确定是否有相关提报及其状态
     */
    List<CategoryNeedsRequestDTO> getNeedsRequestListByCategoryRemote(@Param("query") CategoryNeedsRequestQuery query);

    /**
     * 更新业务字段时，不校验空字段
     * @param needsRequest
     * @return
     */
    int updateUncheckBusinessFields(NeedsRequest needsRequest);

    /**
     * 批量更新状态
     * @param state 状态
     * @param updateBy 更新人
     * @param ids 数据集
     * @return
     */
    int updateRequestState(@Param("state") String state, @Param("updateBy") String updateBy, @Param("ids") List<Long> ids, @Param("stateNow") String stateNow);

    /**
     * 查询公示的商品
     * @param page 分页信息
     * @param query 查询参数
     * @return
     */
    IPage<OperationBatchDetailVO> selectAnnouncementProduct(Page<NeedsRequest> page, @Param("query") OperationBatchDetailQuery query);

    /**
     * 查询公示的商品列表
     * @param query 查询参数
     * @return 待导出列表
     */
    List<NeedsRequest> selectAnnouncementProductList(@Param("query") OperationBatchDetailQuery query);

    /**
     * 查询待确认的商品列表
     * @param query 查询参数
     * @return 待导出列表
     */
    List<NeedsRequest> selectNotConfirmedProductList(@Param("query") OperationProductQuery query);

    /**
     * 公示商品按标准库格式导出
     * @param page
     * @param query
     * @return
     */
    IPage<CnpcMdmProductExcelVO> selectExportInfo(Page<NeedsRequest> page, @Param("query") OperationBatchDetailQuery query);

    /**
     * 电商采购管理员前置分页查询
     * @param page
     * @param dto
     * @return
     */
    Page<NeedsRequestListVO> getNeedsRequestAdminPreLevelPage(Page<NeedsRequestListVO> page, @Param("query") NeedsRequestQueryDTO dto);

    /**
     * 电商采购管理员后置分页查询
     * @param page
     * @param dto
     * @return
     */
    Page<NeedsRequestListVO> getNeedsRequestLevelPage(Page<NeedsRequestListVO> page, @Param("query") NeedsRequestQueryDTO dto);

    /**
     * 分页查询
     * @param page
     * @param dto
     * @return
     */
    Page<NeedsRequestListVO> getOperationAuditPreLevelPage(Page<NeedsRequestListVO> page, @Param("query") NeedsRequestQueryDTO dto);

    int updateBatchMdgAttrJson(List<NeedsRequest> needsRequestList);

    /**
     * 查询全部数据
     * @param page
     * @param query
     * @return
     */
    IPage<NeedsRequestListVO> getNeedsRequestAllPage(Page<NeedsRequestListVO> page, @Param("query") NeedsRequestAllQuery query);

    int updatePublicityRequestState(@Param("state") String state, @Param("updateBy") String updateBy, @Param("ids") List<Long> ids, @Param("stateNow") String stateNow, @Param("publicityOpinion") String publicityOpinion);

    /**
     * 获取已审核的初审数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getReviewedPreliminaryReview(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 获取已审核的品类组复核数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getReviewedReEvaluation(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 获取已审核的备审数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getReviewedPendingReview(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 获取已审核的专员数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getReviewedSpecialist(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 获取已审核的复核数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getReviewedReCheck(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 获取已审核的组长单位数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getReviewedGroupLeadUnit(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 获取未审核的初审数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getUnreviewedPreliminaryReview(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 获取未审核的品类组复核数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getUnreviewedReEvaluation(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 获取未审核的备审数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getUnreviewedPendingReview(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 获取未审核的专员数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getUnreviewedSpecialist(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 获取未审核的复核数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getUnreviewedReCheck(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 获取未审核的组长单位数据
     * @param teamIdList 查询条件
     * @return 统计结果
     */
    List<ReviewProductionSingleVO> getUnreviewedGroupLeadUnit(@Param("teamIdList") List<Long> teamIdList);

    /**
     * 查询评审意见信息
     * @param query
     * @return
     */
    List<EvaluationReviewRecordVO> selectReviewRecord(@Param("query")OperationProductQuery query);

    /**
     * 武装部查询评审意见
     * @param query
     * @return
     */
    List<EvaluationReviewRecordVO> selectArmedForcesReviewRecord(@Param("query")OperationProductQuery query);
}
