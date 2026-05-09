package com.cnpc.shop.standardcommodity.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.needsrequestall.NeedsRequestAllMergeQuery;
import com.cnpc.shop.standardcommodity.dto.needsrequestall.NeedsRequestAllQuery;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 企业电商管理员-采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
public interface NeedsRequestAllService{

    /**
     * 【电商采购专员】采购信息分页
     * @param page
     * @param needsRequest
     * @return
     */
    IPage<NeedsRequestListVO> getNeedsRequestPage(Page<NeedsRequestListVO> page, NeedsRequestAllQuery needsRequest);

    /**
     *
     * @param page
     * @param query
     * @return
     */
    R<Page<NeedsRequestListVO>> mergeList(Page<NeedsRequestListVO> page, NeedsRequestAllMergeQuery query);

    /**
     * 导出
     * @param query
     * @return
     */
    void export(NeedsRequestAllQuery query, HttpServletRequest req, HttpServletResponse resp);
}
