package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.dto.CnpcSupplierSkuDTO;
import com.cnpc.shop.purchaseorder.entity.Supplier;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * 供应商表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@Mapper
public interface SupplierMapper extends ShopBaseMapper<Supplier> {

    List<CnpcSupplierSkuDTO> queryCnpcSupplierSkuMap();
}
