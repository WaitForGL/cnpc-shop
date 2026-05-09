package com.cnpc.shop.admin.mapper;

import com.cnpc.shop.admin.api.entity.SysTenant;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 租户
 *
 * @author shop
 * @date 2019-05-15 15:55:41
 */
@Mapper
public interface SysTenantMapper extends ShopBaseMapper<SysTenant> {

    List<SysTenant> selectTenant(@Param("statusNormal") String statusNormal);
}
