package com.cnpc.shop.mdgcode.service.mapping;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.mapping.MdmMdgMapDTO;
import com.cnpc.shop.mdgcode.entity.mapping.MdmMdgMap;
import com.cnpc.shop.mdgcode.query.mapping.MdgCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;

import java.util.List;

/**
 * 品类与8位码映射
 *
 * @author yangmingquan
 * @date 2024-11-14 09:56:41
 */
public interface MdmMdgMapService extends IService<MdmMdgMap> {
    /**
     * 新增MDG与MDM映射
     * @param mdmMdgMapDTO 新增MDG与MDM映射
     * @return R
     */
    Boolean saveDetails(MdmMdgMapDTO mdmMdgMapDTO);

    /**
     * 查询MDG分类树
     * @param mdgCategoryTreeQuery 查询对象
     * @return List<ThirdPartyCategoryTreeVO> 第三方商品结构树
     */
    List<MdgCategoryTreeVO> getMdgCategoryTree(MdgCategoryTreeQuery mdgCategoryTreeQuery);

    /**
     * 查询MDM分类树结构
     * @param mdmCategoryTreeQuery 查询对象
     * @return List<MdmCategoryTreeVO> MDM分类结构树
     */
    List<MdmCategoryTreeVO> getMdmCategoryTree(MdmCategoryTreeQuery mdmCategoryTreeQuery);

    /**
     * 查询MDG分类树-用于搜索条件
     * @param mdgCategoryTreeQuery 查询对象
     * @return List<ThirdPartyCategoryTreeVO> 第三方商品结构树
     */
    List<MdgCategoryTreeVO> getMdgCategoryTreeForSearch(MdgCategoryTreeQuery mdgCategoryTreeQuery);

    /**
     * 查询MDM分类树结构-用于搜索条件
     * @param mdmCategoryTreeQuery 查询对象
     * @return List<MdmCategoryTreeVO> MDM分类结构树
     */
    List<MdmCategoryTreeVO> getMdmCategoryTreeForSearch(MdmCategoryTreeQuery mdmCategoryTreeQuery);

    /**
     * 删除关联关系
     * @param mdmMdgMap 关联对象
     * @return R
     */
    Boolean removeConnection(MdmMdgMap mdmMdgMap);

    /**
     * 获取与给定MDM分类关联的MDG分类列表
     * @param mdgCategoryTreeQuery 查询条件
     * @return List<MdgCategoryTreeVO>
     */
    List<MdgCategoryTreeVO> getMdgCategoryList(MdgCategoryTreeQuery mdgCategoryTreeQuery);
}
