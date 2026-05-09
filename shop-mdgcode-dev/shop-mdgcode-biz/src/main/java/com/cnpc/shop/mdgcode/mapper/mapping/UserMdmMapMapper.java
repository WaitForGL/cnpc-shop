package com.cnpc.shop.mdgcode.mapper.mapping;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.mdgcode.entity.mapping.UserMdmMap;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.UserQuery;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 电商运营专员与MDM分类映射管理表
 *
 * @author yangmingquan
 * @date 2024-12-26 15:12:20
 */
@Mapper
public interface UserMdmMapMapper extends ShopBaseMapper<UserMdmMap> {

    /**
     * 获取电商运营专员id列表
     * @param userQuery 查询条件
     * @return id列表
     */
    List<Integer> selectUserIdList(@Param("query") UserQuery userQuery);

    /**
     * 获取MDM分类树叶子节点
     * @param mdmCategoryTreeQuery 查询条件
     * @return 叶子节点列表
     */
    List<MdmCategoryTreeVO> filterForMdmTree(@Param("query") MdmCategoryTreeQuery mdmCategoryTreeQuery);
}
