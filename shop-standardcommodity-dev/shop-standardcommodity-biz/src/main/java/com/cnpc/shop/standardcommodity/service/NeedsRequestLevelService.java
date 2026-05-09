package com.cnpc.shop.standardcommodity.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestAdminAuditDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestQueryDTO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;

/**
 * 企业电商管理员-采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
public interface NeedsRequestLevelService{

    /**
     * 【电商采购专员】采购信息分页
     * @param page
     * @param needsRequest
     * @return
     */
    IPage<NeedsRequestListVO> getPage(Page<NeedsRequestListVO> page, NeedsRequestQueryDTO needsRequest);


    Boolean passNeedRequest(NeedsRequestAdminAuditDTO dto);

    Boolean rejectNeedRequest(NeedsRequestAdminAuditDTO dto);

    R<Boolean> checkUserPermission();
}
