package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.SeSettlementTailLog;
import com.cnpc.shop.purchaseorder.query.taillog.SettlementTailLogListQuery;
import com.cnpc.shop.purchaseorder.vo.taillog.SettlementTailLogListVO;

/**
 * 结算单尾差调整记录
 *
 * @author yangmingquan
 * @date 2025-09-02 15:22:23
 */
public interface SeSettlementTailLogService extends IService<SeSettlementTailLog> {

    IPage<SettlementTailLogListVO> getSeSettlementTailLogPage(Page<SeSettlementTailLog> page, SettlementTailLogListQuery query);
}
