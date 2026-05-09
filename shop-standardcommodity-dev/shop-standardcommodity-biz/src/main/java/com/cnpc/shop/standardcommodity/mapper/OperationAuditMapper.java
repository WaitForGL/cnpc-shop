package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestMdgAttr;
import com.cnpc.shop.standardcommodity.entity.OperationAudit;
import com.cnpc.shop.standardcommodity.query.EquipmentApprovedQuery;
import com.cnpc.shop.standardcommodity.query.NeedsRequestSimpleQuery;
import com.cnpc.shop.standardcommodity.query.OperationProductPreQuery;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.vo.EncodingFlagCountVO;
import com.cnpc.shop.standardcommodity.vo.EquipmentApprovedVO;
import com.cnpc.shop.standardcommodity.vo.OperationProductGroupVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.BusinessDataVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsArmedUnitRequestBatchInExportVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestBatchInExportVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 运营机构审核业务表-待办
 *
 * @author yangmingquan
 * @date 2024-12-27 18:34:39
 */
@Mapper
public interface OperationAuditMapper extends ShopBaseMapper<OperationAudit> {

    Page<OperationProductGroupVO> getOperationProductGroupPage(Page<OperationProductGroupVO>page,@Param("query") OperationProductQuery query);

    Page<OperationProductGroupVO> getOperationProductGroup(Page<OperationProductGroupVO>page,@Param("query") OperationProductQuery query);

    List<OperationProductGroupVO> getOperationProductGroupList(@Param("query") OperationProductQuery query);

    List<OperationProductGroupVO> checkBatchDuplicate(@Param("query") OperationProductQuery query);

    List<Long> selectCompleteReqId(@Param("query") OperationProductQuery query);

    Page<NeedsRequestListVO> getNeedsRequestPage(Page<NeedsRequestListVO>page, @Param("query") OperationProductQuery query);

    Page<EquipmentApprovedVO> getNeedsRequestPageForEquipment(Page<EquipmentApprovedVO>page, @Param("query") EquipmentApprovedQuery query);

    List<EquipmentApprovedVO> getNeedsRequestListForEquipment(@Param("query") EquipmentApprovedQuery query);

    Page<NeedsRequestListVO> getUndertakerPreRequestPage(Page<NeedsRequestListVO>page, @Param("query") OperationProductPreQuery query);
    /**
     * 评审批次内-存疑与未标记存疑商品分页查询
     * @param page 页面参数
     * @param query 自定义参数
     * @return page
     */
    Page<NeedsRequestListVO> getDoubtfulNeedsRequestPage(Page<NeedsRequestListVO> page, @Param("query") OperationProductQuery query);

    /**
     * 管理小组批次详情导出-存疑与未标记存疑商品列表查询
     * @param query 页面参数
     * @return list
     */
    List<NeedsRequestBatchInExportVO> exportDoubtfulNeedsRequests(@Param("query") OperationProductQuery query);

    Page<NeedsRequestListVO> getUnauditedNeedsRequestPage(Page<NeedsRequestListVO>page, @Param("query") OperationProductQuery query);

    List<BusinessDataVO> queryBusinessDataOnNeedsIds(@Param("needsRequestIds") List<Long> needsRequestIds);

    List<BusinessDataVO> queryBusinessDataOnEvaluationBatchCodes(@Param("batchCodes") List<String> evaluationBatchCodes);

    List<Long> queryAllRequestId(@Param("query") OperationProductQuery query);

    int updateAuditState(@Param("updateEntity")OperationAudit update,@Param("ids") List<Long> ids);

    List<String> selectPurchaseRecordByEvaluationBatchCode(@Param("evaluationBatchCodes") List<String> evaluationBatchCodes);

    List<EncodingFlagCountVO> selectEncodingFlagCount(@Param("query") NeedsRequestSimpleQuery query);

    List<NeedsRequestMdgAttr> selectNeedsRequestMdgAttr(@Param("query") OperationProductQuery query);

    List<BusinessDataVO> queryBusinessDataOnPurchaseRecords(@Param("purchaseRecords") List<String> purchaseRecords);

    List<OperationAudit> queryEvaluationData(@Param("batchCode") String batchCode, @Param("submitState") String submitState);

    List<NeedsArmedUnitRequestBatchInExportVO> exportArmedForcesDoubtfulNeedsRequests(@Param("query")OperationProductQuery query);
}
