package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestMdgAttr;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestPendingMdgRecord;
import com.cnpc.shop.standardcommodity.query.pendingmdgrecord.NeedsRequestPendingMdgRecordListQuery;
import com.cnpc.shop.standardcommodity.vo.pendingmdgrecord.NeedsRequestPendingMdgRecordListVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 商品mdg特性值待申请记录表
 *
 * @author yangmingquan
 * @date 2025-06-30 15:45:42
 */
public interface NeedsRequestPendingMdgRecordService extends IService<NeedsRequestPendingMdgRecord> {

    /**
     * 分页
     *
     * @param page
     * @param query
     * @return
     */
    Page<NeedsRequestPendingMdgRecordListVO> getPage(Page<NeedsRequestPendingMdgRecordListVO> page, NeedsRequestPendingMdgRecordListQuery query);

    /**
     * 批量增加【待定】特性值申请记录
     *
     * @param needsRequests
     */
    void addBatchByRequest(List<NeedsRequest> needsRequests);

    /**
     * 生成mdg待申请阈值记录
     * @param needsRequests
     * @param attrs
     * @param records
     * @return
     */
    List<NeedsRequestPendingMdgRecord> getInsertPendingMdgRecordList(List<NeedsRequest> needsRequests, List<NeedsRequestMdgAttr> attrs,
                                                                     List<NeedsRequestPendingMdgRecord> records);

    /**
     * 导出
     *
     * @param query
     */
    void exprot(HttpServletRequest req, HttpServletResponse resp, NeedsRequestPendingMdgRecordListQuery query) throws IOException;
}
