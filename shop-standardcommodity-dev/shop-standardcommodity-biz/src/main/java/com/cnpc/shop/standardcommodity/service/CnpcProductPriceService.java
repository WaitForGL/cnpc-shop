package com.cnpc.shop.standardcommodity.service;

import com.cnpc.shop.standardcommodity.entity.es.CnpcProductPrice;
import com.cnpc.shop.standardcommodity.query.ProductPriceEsQuery;
import com.cnpc.shop.standardcommodity.vo.CnpcProductPriceExcelVO;
import org.dromara.easyes.core.biz.SAPageInfo;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  Es商品价格库
 * @date Created in 2024/12/18 8:43
 * @modified by ***
 */
public interface CnpcProductPriceService {

    /**
     * 查询商品价格库
     * @param query  查询参数
     * @return saPage
     */
    SAPageInfo<CnpcProductPrice> getCnpcProductPricePage(ProductPriceEsQuery query);

    /**
     * 价格库excel列表
     * @param query 查询参数
     * @return list
     */
    List<CnpcProductPriceExcelVO>  exportExcelList(ProductPriceEsQuery query);
}
