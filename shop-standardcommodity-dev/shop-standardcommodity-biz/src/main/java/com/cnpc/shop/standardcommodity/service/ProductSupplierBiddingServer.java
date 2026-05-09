package com.cnpc.shop.standardcommodity.service;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.cnpc.shop.standardcommodity.dto.ProductSupplierBiddingExcel;
import com.cnpc.shop.standardcommodity.entity.es.CnpcProductSupplierBidding;
import com.cnpc.shop.standardcommodity.query.ProductSupplierQuery;
import com.cnpc.shop.standardcommodity.vo.ImportProductSupplierResult;
import org.dromara.easyes.core.biz.SAPageInfo;

/**
 * @title: ProductSupplierBiddingServerImpl
 * @Author: wangyangyang
 * @Data: 2024/12/15 11:45
 * @Version 1.0
 */
public interface ProductSupplierBiddingServer{

    /**
     * 插入审核记录表
     *
     */
    ImportProductSupplierResult importProductSupplier(ExcelImportResult<ProductSupplierBiddingExcel> result);


    /**
     * Es竞价商品库分页
     * @param query     查询条件
     * @return IPage<ProductSupplierVO> 分页结果
     */
    SAPageInfo<CnpcProductSupplierBidding> getProductSupplierPage(ProductSupplierQuery query);
}
