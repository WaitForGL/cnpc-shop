package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeRetrieveMoney;
import com.cnpc.shop.purchaseorder.query.retrievemoney.RetrieveMoneyQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Mapper
public interface SeRetrieveMoneyMapper extends ShopBaseMapper<SeRetrieveMoney> {

    Page<SeRetrieveMoney> getSeRetrieveMoneyPage(Page<SeRetrieveMoney> page, @Param("query") RetrieveMoneyQuery query);

    Integer selectMaxRetrieveMoneyCodeNum(@Param("retrieveMoneyPre") String pre);
}
