package com.cnpc.shop.mdgcode.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.CategoryDTO;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.mdgcode.dto.importparam.CategoryImport;
import com.cnpc.shop.mdgcode.dto.importparam.MaterialClassificationImport;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.query.CategoryRemoteQuery;
import com.cnpc.shop.mdgcode.vo.CategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.CategoryVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 品类表
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
public interface CategoryService extends IService<Category> {

    /**
     * mdg编码树查询
     * @param catCode 品类编码
     * @return CategoryTreeVO
     */
    List<CategoryTreeVO> getCategoryTreeTree(String catCode);

    /**
     * 获取全量树
     * @return 树结构列表
     */
    List<CategoryTreeVO> getMdgAllCategoryTree();

    /**
     * 保存mdg
     * @param categoryDTO dto
     * @return boolean
     */
    Boolean saveCategory(CategoryDTO categoryDTO);

    /**
     * 编辑mdg
     * @param categoryDTO dto
     * @return boolean
     */
    Boolean editCategory(CategoryDTO categoryDTO);

    /**
     * mdg编码详情
     * @param id 主键
     * @return 详情vo
     */
    CategoryVO getDetailAll(Long id);

    /**
     * mdg编码详情
     * @param id 主键
     * @return 详情vo
     */
    CategoryVO getDetail(Long id);

    /**
     * mdg编码分页
     * @param page  分页参数
     * @param category  品类
     * @return 分页结果
     */
    Page<Category> getCategoryPage(Page<Category> page, Category category);

    /**
     * 远程查询mdg编码map
     * @param query 查询参数
     * @return map
     */
    Map<String, Category> getCategoryMap(CategoryRemoteQuery query);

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
    Page<Category> getCategoryPageRemote(CategoryRemoteQuery query);

    /**
     * excel导入品类信息
     * @param list 读取的列表
     * @return boolean
     */
    Boolean importCategory(List<CategoryImport> list);

    /**
     * 远程查询所有mdg编码map
     * @return map
     */
    Map<String, Category> getAllCategoryMap();

    /**
     * 远程接口当前品类的下一级品类列表
     * @param standardCategoryDTO 查询条件
     * @return 品类列表
     */
    List<StandardCategoryDTO> queryNextLevelCategory(StandardCategoryDTO standardCategoryDTO);

    /**
     * 远程接口拼接分类完整描述
     * @param catCode 要拼接的MDG分类
     * @return 拼接完的完整描述
     */
    String getCompleteDescription(String catCode);

    /**
     * 远程接口拼接分类完整描述
     * @param catCodes 要拼接的MDG分类
     * @return 拼接完的完整描述
     */
    Map<String,String> getManyCompleteDescription(Set<String> catCodes);

    /**
     * 通过懒加载获取分类树
     *
     * @param parentCode 父节点商品物资分类code
     * @return {@link List<MdgCategoryTreeVO>}
     */
    List<MdgCategoryTreeVO> getLazyCategoryTree(String parentCode);

    /**
     * 远程接口查询特性及特性值信息
     * @param mdgCodeList 要查询的编码列表
     * @return 拼接完的完整描述
     */
    Map<String, CategoryVO> getDetailBatchRemote(List<String> mdgCodeList);

    /**
     * 远程接口查询单个分类特性及特性值信息
     * @param mdgCode 要查询的编码
     * @return 拼接完的完整描述
     */
    CategoryVO getDetailRemote(String mdgCode);

    /**
     * 获取4级品类编码列表
     * @param key 密钥
     * @return 列表
     */
    List<String> getMiniCateCodes(String key);

    /**
     * 获取3级品类编码列表
     * @param key 密钥
     * @return 列表
     */
    List<String> getSubClassCateCodes(String key);

    /**
     * 根据品类code查询最下级分类关联的mdmCodeList
     * @param codeList 品类编码列表
     * @return mdm编码列表
     */
    List<String> queryLastLevelByCodeList(List<String> codeList);

    /**
     * 根据A码大类查询最下级分类的mdgCodeList
     * @param majorCategoryList 品类编码列表
     * @return 最下级分类列表
     */
    List<String> queryLastLevelByMdgCodeList(List<String> majorCategoryList);

    /**
     * 根据mdgCode获取物资分类列表
     * @param mdgCode mdgCode
     * @return 物资分类列表
     */
    List<Map<String, String>> getProdInfoGoodsTypeList(String mdgCode);

    /**
     * 导入物资分类
     * @param list 导入参数列表
     * @return 成功标识
     */
    Boolean importMaterialClassification(List<MaterialClassificationImport> list);

    /**
     * 获取电商目录下的树形结构
     * @return 树形结构
     */
    List<CategoryTreeVO> getEcommerceCategoryTree();

    /**
     * 获取电商目录下的分页
     * @param page 分页参数
     * @param category 查询参数
     * @return 分页
     */
    Page<Category> getEcommerceCategoryPage(Page<Category> page, Category category);
}
