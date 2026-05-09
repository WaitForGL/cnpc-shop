package com.cnpc.shop.standardcommodity.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.CategoryNeedsRequestDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.*;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.query.CategoryNeedsRequestQuery;
import com.cnpc.shop.standardcommodity.query.MdgCategoryExportQuery;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.vo.EvaluationReviewRecordVO;
import com.cnpc.shop.standardcommodity.vo.ProductInMdmInfoVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestAdminListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestVO;
import com.cnpc.shop.standardcommodity.vo.needsrequestlog.RequestEditInfoVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 企业电商管理员-采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
public interface NeedsRequestService extends IService<NeedsRequest> {

    /**
     * 【电商采购专员】采购信息分页
     * @param page
     * @param needsRequest
     * @return
     */
    IPage<NeedsRequestListVO> getNeedsRequestPage(Page<NeedsRequestListVO> page, NeedsRequestQueryDTO needsRequest);

    /**
     * 【电商采购专员】查询采购信息详情
     *
     * @param id
     * @return
     */
    NeedsRequestVO getNeedsRequestById(Long id);

    /**
     * 【电商采购专员】提交
     *
     * @param ids
     * @return
     */
    R<List<ProductInMdmInfoVO>> submit(List<Long> ids);

    /**
     * 补充用户的审批信息【审核部门的祖宗部门】
     * @param list
     */
    void getAuditRecordInfo(List<NeedsRequestListVO> list);

    /**
     * 查看最终主数据信息
     * @param id
     * @return
     */
    NeedsRequestVO getFinalMainById(Long id);

    /**
     * 【电商采购专员】新增
     *
     * @param dto
     * @return
     */
    Boolean add(NeedsRequestAddDTO dto);

    /**
     * 【电商采购专员】更新
     *
     * @param dto
     * @return
     */
    Boolean updateNeedsRequestById(NeedsRequestAddDTO dto);

    void checkDataIntegrity(NeedsRequest needsRequest);

    void checkDataIntegrity(List<NeedsRequest> needsRequests);

    void checkDataIntegrityAndFullMdg(List<NeedsRequest> needsRequests);

    void checkDataMoney(List<NeedsRequest> needsRequests);

    void checkBasePriceSelect(List<NeedsRequest> needsRequests);

    /**
     * 【电商采购专员】保存并提交
     *
     * @param dto
     * @return
     */
    R<List<String>> saveAndSubmit(NeedsRequestAddDTO dto);

    /**
     * 【电商采购专员】导出
     *
     * @param query
     * @param req
     * @param resp
     * @throws Exception
     */
    void export(NeedsRequestQueryDTO query, HttpServletRequest req, HttpServletResponse resp) throws IOException;


    /**
     * 【电商采购管理员】汇总采购信息分页
     * @param page
     * @param needsRequestPre
     * @return
     */
    IPage<NeedsRequestAdminListVO> getAdminUnauditedPage(Page<NeedsRequestAdminListVO>page, NeedsRequestAdminUnauditedQueryDTO needsRequestPre);

    /**
     * 【电商采购管理员】分页
     *
     * @param page
     * @param needsRequestPre
     * @return
     */
    IPage<NeedsRequestListVO> getAdminPage(Page<NeedsRequestListVO>page, NeedsRequestQueryDTO needsRequestPre);

    /**
     * 【电商采购管理员】提交
     *
     * @param dto
     * @return
     */
    R<List<ProductInMdmInfoVO>> adminSubmit(NeedsRequestAdminAuditDTO dto);

    /**
     * 【电商采购管理员】取消
     *
     * @param dto
     * @return
     */
    Boolean cancel(NeedsRequestAdminAuditDTO dto);

    Page<NeedsRequestListVO> getAdminNeedsRequest(Page<NeedsRequestListVO> page, NeedsRequestQueryDTO query);

    /**
     * 【电商采购管理员】导出
     *
     * @param query
     * @return
     */
    void adminExport(NeedsRequestQueryDTO query, HttpServletRequest req, HttpServletResponse resp) throws IOException;

    /**
     * 查询商品采购申请的变更记录
     *
     * @param id
     * @return
     */
    List<RequestEditInfoVO> queryBusinessChangeInfoById(Long id);

    /**
     * 远程接口-通过第三方分类，MDM分类，MDG三者中的两者确定是否有相关提报及其状态
     *
     * @param query 查询条件
     * @return List<CategoryNeedsRequestDTO>
     */
    List<CategoryNeedsRequestDTO> getNeedsRequestListByCategoryRemote(CategoryNeedsRequestQuery query);

    /**
     * 合并提交
     * @param dto
     * @return
     */
    R<List<ProductInMdmInfoVO>> mergeSubmit(NeedsRequestAdminMergeAuditDTO dto);

    /**
     * 合并列表
     * @param dto
     * @return
     */
    R<Page<NeedsRequestListVO>> mergeList(Page<NeedsRequestListVO>page,NeedsRequestMergeQueryDTO dto);

    void exportMdg(MdgCategoryExportQuery query, HttpServletRequest req, HttpServletResponse resp);

    Boolean updateMdgCategoryAttributive(NeedsRequestAddDTO dto);

    List<SysDept> getDept();

    R<String> getAlphaCode(NeedsRequestAlphaQueryDTO dto);

    R<String> generateShortDescription(MdgShortDescriptionDTO dto);

    void importStartPublicityUpdate(List<NeedsRequest> needsRequests);

    List<EvaluationReviewRecordVO> selectReviewRecord(OperationProductQuery query);

    void aCodeFrozenStatusHandler(List<String> aCodes);

    List<EvaluationReviewRecordVO> selectArmedForcesReviewRecord(OperationProductQuery query);
}
