package com.cnpc.shop.standardcommodity.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestThirdProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 第三方商品关联信息
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Mapper
public interface NeedsRequestThirdProductMapper extends ShopBaseMapper<NeedsRequestThirdProduct> {

    List<NeedsRequestThirdProduct> getThirdProductByPurchaseRecord(@Param("purchaseRecords") List<String> purchaseRecords);
}
