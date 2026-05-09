package com.cnpc.shop.standardcommodity.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.CnpcSupplierSku;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 调价-调价批次表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Mapper
public interface CnpcSupplierSkuMapper extends ShopBaseMapper<CnpcSupplierSku> {

    void batchInsertOrUpdate(@Param("list") List<CnpcSupplierSku> list);
}
