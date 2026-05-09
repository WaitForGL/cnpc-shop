package com.cnpc.shop.standardcommodity.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.RegulationsDivisionPreConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 局级单位多级审核配置表
 *
 * @author yangmingquan
 * @date 2025-06-04 09:53:36
 */
@Mapper
public interface RegulationsDivisionPreConfigMapper extends ShopBaseMapper<RegulationsDivisionPreConfig> {

    Integer selectMaxLevel(@Param("regulationsDeptId") Integer regulationsDivisionId);

}
