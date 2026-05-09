package com.cnpc.shop.mdgcode.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.mdgcode.entity.StandardBrand;
import com.cnpc.shop.mdgcode.query.StandardBrandQuery;
import com.cnpc.shop.mdgcode.vo.StandardBrandVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 标准库品牌编码
 *
 * @author yangmingquan
 * @date 2024-12-28 17:42:47
 */
@Mapper
public interface StandardBrandMapper extends ShopBaseMapper<StandardBrand> {

    /**
     * 获取品牌列表
     * @param standardBrandQuery 搜索条件
     * @return List<StandardBrandVO>
     */
    List<StandardBrandVO> getList(@Param("query") StandardBrandQuery standardBrandQuery);

    /**
     * 获取一定数量的品牌列表
     * @param standardBrandQuery 搜索条件
     * @param defaultListNumber 列表数量
     * @return List<StandardBrandVO>
     */
    List<StandardBrandVO> getListByNumber(@Param("query") StandardBrandQuery standardBrandQuery, @Param("number") Integer defaultListNumber);
}
