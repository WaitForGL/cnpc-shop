package com.cnpc.shop.mdgcode.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.mdgcode.query.MdgCategoryInnerQuery;
import com.cnpc.shop.mdgcode.vo.CategoryTreeVO;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 品类表
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
@Mapper
public interface CategoryMapper extends ShopBaseMapper<Category> {

    /**
     * 查询商品物料分类信息
     *
     * @param query 资产分类查询入参
     * @return List<MaterialClassificationTreeDto>
     */
    List<CategoryTreeVO> geCategoryTree(MdgCategoryInnerQuery query);

    /**
     * 查询mdg分类树
     * @return mdg分类集合
     */
    List<MdgCategoryTreeVO> selectMdgCategoryTree();

    /**
     * 获取以该节点为父节点的所有子节点
     * @return mdg分类集合
     */
    List<MdgCategoryTreeVO> selectChildren(@Param("parentCode") String parentCode);

    /**
     * 获取以该节点为祖宗节点的所有的第四级叶子节点
     * @return mdg分类集合
     */
    List<MdgCategoryTreeVO> selectAllChildren(@Param("parentCode") String parentCode);

    /**
     * 根据品类code查询最下级分类关联的mdgCodeList
     * @param codeList
     * @return
     */
    List<String> queryLastLevelByCodeList(@Param("codeList") List<String> codeList);
}
