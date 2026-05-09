package com.cnpc.shop.mdgcode.service.mapping;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.mapping.MdgThirdPartyMapDTO;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyMdgMap;
import com.cnpc.shop.mdgcode.query.mapping.MdgCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.ThirdPartyCategoryTreeQuery;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdgMapMdmCatVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.ThirdPartyCategoryTreeVO;

import java.util.List;

/**
 * 
 *
 * @author yangmingquan
 * @date 2024-12-24 08:32:23
 */
public interface ThirdPartyMdgMapService extends IService<ThirdPartyMdgMap> {

    /**
     * 查询第三方商品树结构
     * @param thirdPartyCategoryTreeQuery 查询对象
     * @return List<ThirdPartyCategoryTreeVO> 第三方商品结构树
     */
    List<ThirdPartyCategoryTreeVO> getThirdPartyTree(ThirdPartyCategoryTreeQuery thirdPartyCategoryTreeQuery);

    /**
     * 查询MDG分类树
     * @param mdgCategoryTreeQuery 新增对象
     * @return List<ThirdPartyCategoryTreeVO> 第三方商品结构树
     */
    List<MdgCategoryTreeVO> getMdgCategoryTree(MdgCategoryTreeQuery mdgCategoryTreeQuery);

    /**
     * 删除关联关系
     * @param thirdPartyMdgMap 要删除的关联关系
     * @return Boolean
     */
    Boolean removeConnection(ThirdPartyMdgMap thirdPartyMdgMap);

    /**
     * 新增第三方分类与mdg关联关系
     * @param thirdPartyMdgMapDetailList 第三方分类列表
     * @param mdgCode mdg分类编码
     * @param mdgName mdg分类名称
     * @return Boolean
     */
    Boolean saveDetails(List<ThirdPartyMdgMap> thirdPartyMdgMapDetailList, String mdgCode, String mdgName);

    /**
     * 通过第三方商品分类查询MDM分类树
     * @param mdmCategoryTreeQuery 查询条件
     * @return List<getMdmCategoryTree>
     */
    List<MdmCategoryTreeVO> getMdmCategoryTree(MdmCategoryTreeQuery mdmCategoryTreeQuery);

    /**
     * 通过第三方商品分类查询具有关联关系的Mdg和Mdm，只取一条
     * @param mdmCategoryTreeQuery 查询条件
     * @return List<getMdmCategoryTree>
     */
    MdgMapMdmCatVO getDefaultOne(MdmCategoryTreeQuery mdmCategoryTreeQuery);

    /**
     * 获取与给定MDG分类关联的第三方分类列表
     * @param thirdPartyCategoryTreeQuery 查询条件
     * @return List<MdmCategoryTreeVO>
     */
    List<ThirdPartyCategoryTreeVO> getThirdPartyCategoryList(ThirdPartyCategoryTreeQuery thirdPartyCategoryTreeQuery);

    /**
     * 查询未有关联关系的三方分类数据
     * @param mdmCategoryTreeQuery 查询条件
     * @return List<MdmCategoryTreeVO>
     */
    List<ThirdPartyCategoryTreeVO> getThirdPartyUnMapList(MdmCategoryTreeQuery mdmCategoryTreeQuery);

    /**
     * 新增未关联第三方MDG映射
     * @param mdgThirdPartyMapDTO 第三方与MDG映射
     * @return Boolean
     */
    Boolean saveThirdPartyMdgMap(MdgThirdPartyMapDTO mdgThirdPartyMapDTO);

    /**
     * 查询未关联第三方分类数
     * @return Integer
     */
    Integer getUnMapNumber();
}
