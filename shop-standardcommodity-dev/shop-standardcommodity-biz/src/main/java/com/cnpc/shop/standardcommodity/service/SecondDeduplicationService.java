package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.SecondDeduplicationEndDTO;
import com.cnpc.shop.standardcommodity.dto.SecondDeduplicationMergeDTO;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.vo.OperationProductGroupVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author Created by gongzhenhuan
 * @description  运营机构专员二次排重
 * @date Created in 2025/2/21 10:42
 * @modified by ***
 */
public interface SecondDeduplicationService {

    /**
     * 电商运营专员二次排重分页查询
     *
     * @param page 分页参数
     * @param query 查询条件
     * @return 按排重规则分组分页
     */
    Page<OperationProductGroupVO> getOperationProductGroupPage(Page<OperationProductGroupVO>page, OperationProductQuery query);

    /**
     * 电商运营专员二次排重分页查询
     *
     * @param page 分页参数
     * @param query 查询条件
     * @return 按排重规则分组分页
     */
    Page<OperationProductGroupVO> getOperationProductGroup(Page<OperationProductGroupVO>page, OperationProductQuery query);

    /**
     * 电商运营专员审核分页查询
     *
     * @param page 分页参数
     * @param query 查询条件
     * @return 需求提报分页
     */
    IPage<NeedsRequestListVO> getNeedsRequestPage(Page<NeedsRequestListVO>page, OperationProductQuery query);

    /**
     * 运营专员-合并通过
     * @param dto 合并提交对象
     * @return 成功标识
     */
    R<Boolean> toMergeApprove(SecondDeduplicationMergeDTO dto);

    /**
     * 排重结束
     * @param dto 排重结束对象
     * @return 成功标识
     */
    Boolean endDeduplication(SecondDeduplicationEndDTO dto);

    /**
     * 导出需求提报
     * @param query 查询条件
     * @param req request
     * @param resp response
     */
    void export(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp);

    /**
     * 二次排重导出 基础信息加特性值
     * @param query 查询参数
     * @param req
     * @param resp
     */
    void exportData(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp);
}
