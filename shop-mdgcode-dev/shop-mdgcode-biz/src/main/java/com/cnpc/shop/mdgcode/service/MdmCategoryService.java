package com.cnpc.shop.mdgcode.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.MdmCategoryChildDTO;
import com.cnpc.shop.mdgcode.dto.MdmCategoryDTO;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.mdgcode.dto.importparam.CategoryImport;
import com.cnpc.shop.mdgcode.entity.MdmCategory;
import com.cnpc.shop.mdgcode.query.CategoryRemoteQuery;
import com.cnpc.shop.mdgcode.vo.CategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.MdmCategoryVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 品类表
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
public interface MdmCategoryService extends IService<MdmCategory> {

    /**
     * mdg编码树查询
     * @param catCode 品类编码
     * @return CategoryTreeVO
     */
    List<CategoryTreeVO> getCategoryTreeTree(String catCode);

    /**
     * 保存mdg
     * @param categoryDTO dto
     * @return boolean
     */
    Boolean saveCategory(MdmCategoryDTO categoryDTO);

    /**
     * 编辑mdg
     * @param categoryDTO dto
     * @return boolean
     */
    Boolean editCategory(MdmCategoryDTO categoryDTO);

    /**
     * mdg编码详情
     * @param id 主键
     * @return 详情vo
     */
    MdmCategoryVO getDetail(Long id);

    /**
     * mdg编码分页
     * @param page  分页参数
     * @param category  品类
     * @return 分页结果
     */
    Page<MdmCategory> getCategoryPage(Page<MdmCategory> page, MdmCategory category);

    /**
     * 远程查询mdg编码map
     * @param query 查询参数
     * @return map
     */
    Map<String, MdmCategory> getCategoryMap(CategoryRemoteQuery query);

    /**
     * 远程查询mdg编码map
     * @param query 查询参数
     * @return map
     */
    Map<String, MdmCategory> getOnlyCategoryMap(CategoryRemoteQuery query);

    /**
     * 批量删除品类
     * @param ids  主键逗号拼接
     * @return boolean
     */
    Boolean removeBatch(String ids);

    /**
     * 远程获取品类分页
     * @param query  查询条件
     * @return page
     */
    Page<MdmCategory> getCategoryPageRemote(CategoryRemoteQuery query);

    /**
     * excel导入品类信息
     * @param list 读取的列表
     * @return boolean
     */
    Boolean importCategory(List<CategoryImport> list);

    /**
     * 获取所有mdm品类保留层级关系
     * @return MdmCategoryChildDTO
     */
    List<MdmCategoryChildDTO> getCatLevelRelationOnAssociated();

    /**
     * 获取当前品类所有涵盖的下级的mdm品类
     * @param catCode 当前品类code
     * @return List<StandardCategoryDTO>
     */
    List<StandardCategoryDTO> queryCurrentCatAllUnderlying(String catCode);

    /**
     * 获取MDM分类的完整描述
     * @param catCode 当前品类code
     * @return String 完整描述
     */
    String getCompleteDescription(String catCode);

    /**
     * 通过懒加载获取分类树
     *
     * @param parentCode 父节点商品物资分类code
     * @return {@link List<MdmCategoryTreeVO>}
     */
    List<MdmCategoryTreeVO> getLazyCategoryTree(String parentCode);

    /**
     * 通过编码查询品类表
     * @param catCode MDM分类编码
     * @return MdmCategoryVO
     */
    MdmCategoryVO getDetailByCode(String catCode);

    Map<String, String> getManyCompleteDescription(Set<String> catCodes);
}
