package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.entity.ProductImportBatch;
import com.cnpc.shop.standardcommodity.entity.es.MdmProductImportErrorMsg;
import com.cnpc.shop.standardcommodity.query.MdmProductEsQuery;
import org.dromara.easyes.core.biz.SAPageInfo;

/**
 * 商品导入批次
 *
 * @author yangmingquan
 * @date 2024-12-28 16:47:14
 */
public interface ProductImportBatchService extends IService<ProductImportBatch> {

    /**
     * 导入错误记录明细
     * @param query 查询参数
     * @return page
     */
    SAPageInfo<MdmProductImportErrorMsg> getBatchImportErrorPage(MdmProductEsQuery query);
}
