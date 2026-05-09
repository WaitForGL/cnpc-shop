package com.cnpc.shop.standardcommodity.service;

import com.cnpc.shop.standardcommodity.entity.es.RejectedProduct;
import com.cnpc.shop.standardcommodity.query.RejectedProductQuery;
import org.dromara.easyes.core.biz.SAPageInfo;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  拒绝商品库
 * @date Created in 2025/1/6 14:30
 * @modified by ***
 */
public interface RejectedProductService {

    /**
     * 拒绝商品分页
     * @param query  查询参数
     * @return  page
     */
    SAPageInfo<RejectedProduct> getRejectedProductPage(RejectedProductQuery query);

    /**
     * 提出拒绝商品库
     * @param ids  id列表
     * @return  boolean
     */
    Boolean removeRejectProduct(List<String> ids);

    /**
     * 导出
     * @param query
     * @param req
     * @param resp
     */
    void export(RejectedProductQuery query, HttpServletRequest req, HttpServletResponse resp);
}
