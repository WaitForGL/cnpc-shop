package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SupplierContact;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 供应商联系人表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@Mapper
public interface SupplierContactMapper extends ShopBaseMapper<SupplierContact> {
    List<SupplierContact> selectMainSupplierContact(@Param("supplierCodes") List<String> supplierCodes);

}
