package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeSettlementTailLog;
import com.cnpc.shop.purchaseorder.query.taillog.SettlementTailLogListQuery;
import com.cnpc.shop.purchaseorder.vo.taillog.SettlementTailLogListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 结算单尾差调整记录
 *
 * @author yangmingquan
 * @date 2025-09-02 15:22:23
 */
@Mapper
public interface SeSettlementTailLogMapper extends ShopBaseMapper<SeSettlementTailLog> {

    Page<SettlementTailLogListVO> getSeSettlementTailLogPage(Page<SeSettlementTailLog> page,@Param("query") SettlementTailLogListQuery query);
}
