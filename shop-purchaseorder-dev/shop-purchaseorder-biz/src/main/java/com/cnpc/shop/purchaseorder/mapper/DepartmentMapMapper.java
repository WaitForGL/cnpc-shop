package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.DepartmentMap;
import com.cnpc.shop.purchaseorder.entity.OverduePurchaseEditLog;
import com.cnpc.shop.purchaseorder.query.overdueeditlog.OverduePurchaseEditLogQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 部门与编号关联表
 *
 * @author yangmingquan
 * @date 2025-05-23 14:00:11
 */
@Mapper
public interface DepartmentMapMapper extends ShopBaseMapper<DepartmentMap> {

    Page<OverduePurchaseEditLog> getPage1(Page<OverduePurchaseEditLog>page, @Param("query") OverduePurchaseEditLogQuery query);


}
