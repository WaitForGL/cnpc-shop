package com.cnpc.shop.standardcommodity.mapper;


import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeamMdgCat;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 采购品类审核组-A码分类（大类）
 *
 * @author yangmingquan
 * @date 2025-10-12 12:02:02
 */
@Mapper
public interface CategoryReviewTeamMdgCatMapper extends ShopBaseMapper<CategoryReviewTeamMdgCat> {

    void physicalDelByReviewTeamId(@Param("reviewTeamId") Long reviewTeamId);

    List<CategoryReviewTeamMdgCat> selectTeamNameByMdgTopCode(@Param("mdgCatCodeTops") List<String> mdgCatCodeTops);

    @MapKey("cat_code")
    Map<String, Map<String, Object>> selectTeamNameMapByCatCode(@Param("query")OperationProductQuery query);

    List<CategoryReviewTeamMdgCat> selectTeamNameMapByTeamId(@Param("query")OperationProductQuery query);
}
