package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.dto.SeYmzAftermarketQuantityDTO;
import com.cnpc.shop.purchaseorder.entity.SeYmzAftermarket;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 云梦泽售后订单表
 *
 * @author yangmingquan
 * @date 2025-08-20 13:42:21
 */
@Mapper
public interface SeYmzAftermarketMapper extends ShopBaseMapper<SeYmzAftermarket> {


    List<SeYmzAftermarketQuantityDTO> getSaleQuantityOnSupplierCode(@Param("supplierCode") String supplierCode);

    List<SeYmzAftermarketQuantityDTO> getSaleQuantityOnPurchaseOrderNos(@Param("purchaseOrderNos") List<String> purchaseOrderNos);

    Page<SeYmzAftermarket> queryYmzAfterPageOnOrderNoLineNo(Page<SeYmzAftermarket> page, @Param("orderNoAndLineNos") List<String> orderNoAndLineNos, @Param("startTime") String startTime, @Param("endTime") String endTime);

    List<SeYmzAftermarket> queryYmzAfterListOnOrderNoLineNo(@Param("orderNoAndLineNos") List<String> orderNoAndLineNos, @Param("startTime") String startTime, @Param("endTime") String endTime);
}
