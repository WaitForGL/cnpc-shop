package com.cnpc.shop.standardcommodity.mapper;


import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeamUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 采购品类审核组用户
 *
 * @author yangmingquan
 * @date 2025-10-12 12:02:02
 */
@Mapper
public interface CategoryReviewTeamUserMapper extends ShopBaseMapper<CategoryReviewTeamUser> {

    void physicalDelByReviewTeamId(@Param("reviewTeamId") Long reviewTeamId);

    Integer selectMaxLevel(@Param("userId") Integer userId);

    List<CategoryReviewTeamUser> selectTeamNameByUserName(@Param("userNames") List<String> userNames);
}
