package com.cnpc.shop.workorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.workorder.entity.Engineer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工程师表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Mapper
public interface EngineerMapper extends ShopBaseMapper<Engineer> {

    /**
     * 获取工程师分组
     * @param workOrderCategoryId   分组id
     * @return                      工程师分组
     */
    List<Engineer> getEngineerListOnOrderCategoryId(@Param("workOrderCategoryId") String workOrderCategoryId);
}
