package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.operationpre.ImportOperationPreAuditResult;
import com.cnpc.shop.standardcommodity.dto.operationpre.OperationPreAuditDTO;
import com.cnpc.shop.standardcommodity.query.OperationProductPreQuery;
import com.cnpc.shop.standardcommodity.vo.OperationProductGroupVO;
import com.cnpc.shop.standardcommodity.vo.ProductInMdmInfoVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 运营机构审核业务表-待办
 *
 * @author yangmingquan
 * @date 2024-12-27 18:34:39
 */
public interface OperationAuditPreService {


//    /**
//     * 运营机构业务员分页查询
//     *
//     * @param page  页面参数
//     * @param query 自定义参数
//     * @return page
//     */
//    Page<OperationProductGroupVO> getOperationProductGroupPage(Page<OperationProductGroupVO> page, OperationProductPreQuery query);

    /**
     * 商品需求汇总页面分页查询
     *
     * @param page  页面参数
     * @param query 自定义参数
     * @return page
     */
    IPage<NeedsRequestListVO> getNeedsRequestPage(Page<NeedsRequestListVO> page, OperationProductPreQuery query);

    /**
     * 商品需求汇总页面分页查询（只有分页数据，没有补充数据）
     *
     * @param page  页面参数
     * @param query 自定义参数
     * @return page
     */
    Page<NeedsRequestListVO> getNeedsRequest(Page<NeedsRequestListVO> page, OperationProductPreQuery query);

    /**
     * 批量审核-通过
     *
     * @param dto 批量审核数据
     * @return boolean
     */
    R<List<ProductInMdmInfoVO>> approveRequest(OperationPreAuditDTO dto);

//    /**
//     * 批量审核-通过待处理
//     *
//     * @param dto 批量审核数据
//     * @return boolean
//     */
//    R<List<ProductInMdmInfoVO>> toApprovePending(OperationPreAuditDTO dto);

    /**
     * 被驳回通过
     * @param dto
     * @return
     */
    R<List<ProductInMdmInfoVO>> toReturnApprove(OperationPreAuditDTO dto);

    /**
     * 批量审核-拒绝
     *
     * @param dto 批量审核数据
     * @return boolean
     */
    Boolean rejectRequest(OperationPreAuditDTO dto);

    /**
     * 批量审核-驳回
     *
     * @param dto 批量审核数据
     * @return boolean
     */
    Boolean sendBackRequest(OperationPreAuditDTO dto);

    /**
     * 导出
     *
     * @param query
     * @param req
     * @param resp
     */
    void export(OperationProductPreQuery query, HttpServletRequest req, HttpServletResponse resp);

    /**
     * 导入 审核
     *
     * @param file
     * @return
     */
    ImportOperationPreAuditResult importAudit(MultipartFile file) throws Exception;
}
