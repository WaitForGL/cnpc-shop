package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.AdjustOperationAudit;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.vo.OperationProductGroupVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 调价-业务审核扩展信息表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Mapper
public interface AdjustOperationAuditMapper extends ShopBaseMapper<AdjustOperationAudit> {

    /**
     * 运营机构业务员分页查询-调价
     * @param page 页面参数
     * @param query 自定义参数
     * @return page
     */
    Page<OperationProductGroupVO> getOperationProductGroupPageAdjust(Page<OperationProductGroupVO>page, @Param("query") OperationProductQuery query);
}
