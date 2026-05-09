package com.cnpc.shop.mdgcode.mapper.mapping;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyMdgMap;
import com.cnpc.shop.mdgcode.query.mapping.MdgCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdgMapMdmCatVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.ThirdPartyCategoryTreeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 
 *
 * @author yangmingquan
 * @date 2024-12-24 08:32:23
 */
@Mapper
public interface ThirdPartyMdgMapMapper extends ShopBaseMapper<ThirdPartyMdgMap> {

    /**
     * 查询MDG树结构
     * @param mdgCategoryTreeQuery 查询条件
     * @return 叶子节点列表
     */
    List<MdgCategoryTreeVO> filterForMdgTree(@Param("query") MdgCategoryTreeQuery mdgCategoryTreeQuery);

    /**
     * 查询MDM树结构
     * @param mdmCategoryTreeQuery 查询条件
     * @return 叶子节点列表
     */
    List<MdmCategoryTreeVO> filterForMdmTree(@Param("query") MdmCategoryTreeQuery mdmCategoryTreeQuery);

    /**
     * 查询Mdg与mdm关联关系
     * @param mdmCategoryTreeQuery 查询条件
     * @return 叶子节点列表
     */
    List<MdgMapMdmCatVO> getMdgMapMdm(@Param("query") MdmCategoryTreeQuery mdmCategoryTreeQuery);

    /**
     * 查询Mdg与mdm关联关系
     * @param mdmCategoryTreeQuery 查询条件
     * @return 叶子节点列表
     */
    List<ThirdPartyCategoryTreeVO> getNoMdgMapThird(@Param("query") MdmCategoryTreeQuery mdmCategoryTreeQuery);

}
