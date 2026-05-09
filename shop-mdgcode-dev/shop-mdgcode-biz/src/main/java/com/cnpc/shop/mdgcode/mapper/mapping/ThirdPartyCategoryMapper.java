package com.cnpc.shop.mdgcode.mapper.mapping;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyCategory;
import com.cnpc.shop.mdgcode.query.mapping.ThirdPartyCategoryTreeQuery;
import com.cnpc.shop.mdgcode.vo.mapping.ThirdPartyCategoryTreeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 第三方商品分类管理表
 *
 * @author yangmingquan
 * @date 2024-12-24 08:32:23
 */
@Mapper
public interface ThirdPartyCategoryMapper extends ShopBaseMapper<ThirdPartyCategory> {

    /**
     * 获取第三方分类树结构
     * @param thirdPartyCategoryTreeQuery 查询条件
     * @return 第三方分类树叶子节点
     */
    List<ThirdPartyCategoryTreeVO> filterForTree(@Param("query") ThirdPartyCategoryTreeQuery thirdPartyCategoryTreeQuery);

    /**
     * 查询第三方分类树
     * @return mdg分类集合
     */
    List<ThirdPartyCategoryTreeVO> selectThirdPartyCategoryTree();
}
