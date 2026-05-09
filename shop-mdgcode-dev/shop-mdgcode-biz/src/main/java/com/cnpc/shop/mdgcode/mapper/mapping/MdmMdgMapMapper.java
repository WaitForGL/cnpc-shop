package com.cnpc.shop.mdgcode.mapper.mapping;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.mdgcode.entity.mapping.MdmMdgMap;
import com.cnpc.shop.mdgcode.query.mapping.MdgCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 品类与8位码映射
 *
 * @author yangmingquan
 * @date 2024-11-14 09:56:41
 */
@Mapper
public interface MdmMdgMapMapper extends ShopBaseMapper<MdmMdgMap> {

    /**
     * 获取MDG树结构
     * @param mdgCategoryTreeQuery 查询条件
     * @return 叶子节点
     */
    List<MdgCategoryTreeVO> filterForMdgTree(@Param("query") MdgCategoryTreeQuery mdgCategoryTreeQuery);

    /**
     * 根据MDM分类列表获取MDG分类树结构
     * @param mdgCategoryTreeQuery 查询条件
     * @return 叶子节点
     */
    List<MdgCategoryTreeVO> filterForMdgTreeMultiMdm(@Param("query") MdgCategoryTreeQuery mdgCategoryTreeQuery);

    /**
     * 获取MDM树结构
     * @param mdmCategoryTreeQuery 查询条件
     * @return 叶子节点
     */
    List<MdmCategoryTreeVO> filterForMdmTree(@Param("query") MdmCategoryTreeQuery mdmCategoryTreeQuery);
}
