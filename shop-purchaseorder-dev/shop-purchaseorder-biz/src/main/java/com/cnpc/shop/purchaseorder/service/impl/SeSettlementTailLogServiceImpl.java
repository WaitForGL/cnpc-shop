package com.cnpc.shop.purchaseorder.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.SeSettlementTailLog;
import com.cnpc.shop.purchaseorder.mapper.SeSettlementTailLogMapper;
import com.cnpc.shop.purchaseorder.query.taillog.SettlementTailLogListQuery;
import com.cnpc.shop.purchaseorder.service.SeSettlementTailLogService;
import com.cnpc.shop.purchaseorder.vo.taillog.SettlementTailLogListVO;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 结算单尾差调整记录
 *
 * @author yangmingquan
 * @date 2025-09-02 15:22:23
 */
@Service
@AllArgsConstructor
public class SeSettlementTailLogServiceImpl extends ServiceImpl<SeSettlementTailLogMapper, SeSettlementTailLog> implements SeSettlementTailLogService {

    @Override
    public IPage<SettlementTailLogListVO> getSeSettlementTailLogPage(Page<SeSettlementTailLog> page, SettlementTailLogListQuery query) {
        Page<SettlementTailLogListVO> result = baseMapper.getSeSettlementTailLogPage(page, query);
        return result;
    }
}
