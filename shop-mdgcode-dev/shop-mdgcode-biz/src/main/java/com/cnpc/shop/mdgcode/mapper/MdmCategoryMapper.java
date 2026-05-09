package com.cnpc.shop.mdgcode.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.mdgcode.entity.MdmCategory;
import com.cnpc.shop.mdgcode.vo.CategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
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
public interface MdmCategoryMapper extends ShopBaseMapper<MdmCategory> {

    /**
     * 查询商品物料分类信息
     *
     * @param category 资产分类查询入参
     * @return List<vo>
     */
    List<CategoryTreeVO> getCategoryTree(MdmCategory category);
    /**
     * 查询mdm分类树
     * @return mdm分类集合
     */
    List<MdmCategoryTreeVO> selectMdmCategoryTree();

    /**
     * 获取以该节点为父节点的所有子节点
     * @return mdgm分类集合
     */
    List<MdmCategoryTreeVO> selectChildren(@Param("parentCode") String parentCode);
}
