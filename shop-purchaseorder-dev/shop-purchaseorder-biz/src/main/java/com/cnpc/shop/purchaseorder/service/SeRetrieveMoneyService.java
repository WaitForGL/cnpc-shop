package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.dto.retrievemoney.AllocationRetrieveMoneyDTO;
import com.cnpc.shop.purchaseorder.dto.retrievemoney.RetrieveMoneyAddDTO;
import com.cnpc.shop.purchaseorder.entity.SeRetrieveMoney;
import com.cnpc.shop.purchaseorder.query.retrievemoney.RetrieveMoneyQuery;

/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
public interface SeRetrieveMoneyService extends IService<SeRetrieveMoney> {

    /**
     * 新增回款单
     * @param dto
     * @return
     */
    Boolean saveRetrieveMoney(RetrieveMoneyAddDTO dto);

    /**
     * 分配回款
     * @param dto
     * @return
     */
    Boolean allocationRetrieveMoney(AllocationRetrieveMoneyDTO dto);

    /**
     * 回款单分页
     * @param page
     * @param query
     * @return
     */
    IPage<SeRetrieveMoney> getSeRetrieveMoneyPage(Page<SeRetrieveMoney> page, RetrieveMoneyQuery query);

    /**
     * 删除
     * @param id
     * @return
     */
    Boolean deleteById(Long id);

    /**
     * 更新
     * @param seRetrieveMoney
     * @return
     */
    Boolean updateRetrieveById(SeRetrieveMoney seRetrieveMoney);

    /**
     * 详情
     * @param id
     * @return
     */
    SeRetrieveMoney getRetrieveById(Long id);
}
