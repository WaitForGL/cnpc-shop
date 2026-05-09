package com.cnpc.shop.standardcommodity.service;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.es.CnpcProduct;
import com.cnpc.shop.standardcommodity.query.CnpcProductQuery;
import com.cnpc.shop.standardcommodity.vo.CnpcProductExportVO;
import com.cnpc.shop.standardcommodity.vo.ProductInMdmInfoVO;
import org.dromara.easyes.core.biz.SAPageInfo;

import java.io.IOException;
import java.util.List;

/**
 * 商品字段（将存储到es）
 *
 * @author yangmingquan
 * @date 2024-12-03 14:30:10
 */
public interface CnpcProductService {

    /**
     * 查询es数据库mdg_sku 与 mdm_sku 是否存在
     * @param mdgSku
     * @param mdmSku
     * @return
     */
    Long queryMdgSkuAndMdmSkuNum(String mdgSku, String mdmSku);

    /**
     * 校验 商品在商品库存在
     * @param needsRequest
     */
    List<String> checkInMdmProduct(NeedsRequest needsRequest);

    /**
     * 校验 商品在限制库存在
     * @param needsRequest
     */
    List<String> checkInRejectedProduct(NeedsRequest needsRequest);

    /**
     * 校验 商品在商品库存在
     * @param needsRequest
     */
    List<ProductInMdmInfoVO> checkInMdmProduct(List<NeedsRequest> needsRequest);

    /**
     * 校验 商品在商品库存在
     * @param needsRequest
     */
    List<ProductInMdmInfoVO> checkInRejectedProduct(List<NeedsRequest> needsRequest);

    /**
     * 校验 商品在商品库、限制库存在
     * @param needsRequest
     */
    R<List<ProductInMdmInfoVO>> checkNeedsRequestHaveAudit(NeedsRequest needsRequest);

    /**
     * 校验 商品在商品库、限制库存在
     * @param needsRequest
     */
    R<List<ProductInMdmInfoVO>> checkNeedsRequestHaveAudit(List<NeedsRequest> needsRequest);

    Boolean save(CnpcProduct cnpcProduct);

    /**
     * es查询标准库商品
     * @param cnpcProductQuery
     * @param cnpcProductQuery
     * @return
     */
    SAPageInfo<CnpcProduct> selectProductPage(CnpcProductQuery cnpcProductQuery);
    /**
     * 标准库商品导出
     * @param cnpcProductQuery
     * @param cnpcProductQuery
     */
    List<CnpcProductExportVO> selctExportCnpcProductList(CnpcProductQuery cnpcProductQuery) throws IOException;
}
