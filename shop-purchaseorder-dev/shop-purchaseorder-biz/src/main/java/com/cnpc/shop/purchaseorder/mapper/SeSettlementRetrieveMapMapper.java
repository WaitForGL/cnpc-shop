package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeSettlementRetrieveMap;
import com.cnpc.shop.purchaseorder.vo.retrievemoney.SettlementRetrieveMapVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 结算单关联回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Mapper
public interface SeSettlementRetrieveMapMapper extends ShopBaseMapper<SeSettlementRetrieveMap> {

    List<SettlementRetrieveMapVO> selectMapList(@Param("settlementIds") List<Long> ids);
}
