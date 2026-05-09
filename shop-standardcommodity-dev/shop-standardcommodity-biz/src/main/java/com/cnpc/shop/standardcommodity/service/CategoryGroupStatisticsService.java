package com.cnpc.shop.standardcommodity.service;

import com.cnpc.shop.standardcommodity.query.ReviewProductionQuery;
import com.cnpc.shop.standardcommodity.vo.ReviewProductionVO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author gongzhenhuan
 */
public interface CategoryGroupStatisticsService {

    /**
     * 品类组审核统计
     * @param query 查询条件
     * @return 统计结果
     */
    List<ReviewProductionVO> reviewProductionList(ReviewProductionQuery query);

    /**
     * 品类组审核统计导出
     * @param response response
     * @param query 查询条件
     */
    void reviewProductionExport(HttpServletResponse response, ReviewProductionQuery query);
}
