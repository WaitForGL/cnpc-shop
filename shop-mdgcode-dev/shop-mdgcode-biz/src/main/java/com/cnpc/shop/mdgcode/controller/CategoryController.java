package com.cnpc.shop.mdgcode.controller;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.dto.CategoryDTO;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.mdgcode.dto.importparam.CategoryImport;
import com.cnpc.shop.mdgcode.dto.importparam.MaterialClassificationImport;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.query.CategoryRemoteQuery;
import com.cnpc.shop.mdgcode.service.CategoryService;
import com.cnpc.shop.mdgcode.vo.CategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.CategoryVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.standardcommodity.api.feign.RemoteNeedsRequestService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 品类表
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
@RestController
@AllArgsConstructor
@Slf4j
@RequestMapping("/category")
@Api(value = "category", tags = "品类表管理")
public class CategoryController {

    private final CategoryService categoryService;

    private final RemoteNeedsRequestService remoteNeedsRequestService;

    /**
     * 新增商品分类
     *
     * @param categoryDto 品类表dto
     * @return R
     */
    @ApiOperation(value = "新增商品分类", notes = "新增商品分类")
    @SysLog("新增商品分类")
    @PostMapping("/saveCategory")
    public R<Boolean> saveCategory(@RequestBody CategoryDTO categoryDto) {
        return R.ok(categoryService.saveCategory(categoryDto));
    }

    /**
     * 修改商品分类
     *
     * @param categoryDto 品类表
     * @return R
     */
    @ApiOperation(value = "修改商品分类", notes = "修改商品分类")
    @SysLog("修改商品分类")
    @PostMapping("/editCategory")
    @CacheEvict(value = CategoryConstant.MDG_CODE_DETAILS, key = "#categoryDto.id")
    public R<Boolean> editCategory(@RequestBody CategoryDTO categoryDto) {
        return R.ok(categoryService.editCategory(categoryDto));
    }

    /**
     * 通过id删除品类表
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除品类表", notes = "通过id删除品类表")
    @SysLog("通过id删除品类表")
    @DeleteMapping("/removeById/{id}")
    @CacheEvict(value = CategoryConstant.MDG_CODE_DETAILS, key = "#id")
    public R<Boolean> removeById(@PathVariable Long id) {
        return R.ok(categoryService.removeBatch(id.toString()));
    }

    /**
     * 查询商品分类的树形结构
     *
     * @param catCode 商品物资分类code
     * @return {@link R}<{@link List}<{@link CategoryTreeVO}>>
     */
    @ApiOperation(value = "查询商品分类的树形结构", notes = "查询商品分类的树形结构")
    @GetMapping("/getCategoryTreeTree/{catCode}")
    public R<List<CategoryTreeVO>> getCategoryTreeTree(@PathVariable("catCode") String catCode) {
        List<CategoryTreeVO> trees = categoryService.getCategoryTreeTree(catCode);
        return R.ok(trees);
    }

    /**
     * 查询Mdg全量树形结构
     *
     * @return {@link R}<{@link List}<{@link CategoryTreeVO}>>
     */
    @ApiOperation(value = "查询Mdg全量树形结构", notes = "查询Mdg全量树形结构")
    @GetMapping("/getMdgAllCategoryTree")
    public R<List<CategoryTreeVO>> getMdgAllCategoryTree() {
        List<CategoryTreeVO> trees = categoryService.getMdgAllCategoryTree();
        return R.ok(trees);
    }

    /**
     * 分页查询
     *
     * @param page     分页对象
     * @param category 品类表
     * @return page
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/getCategoryPage")
    public R<Page<Category>> getCategoryPage(Page<Category> page, Category category) {
        return R.ok(categoryService.getCategoryPage(page, category));
    }

    /**
     * 通过id查询品类表-不过滤停用特性值
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询-不过滤停用特性值", notes = "通过id查询-不过滤停用特性值")
    @GetMapping("/getDetailAll/{id}")
    public R<CategoryVO> getDetailAll(@PathVariable("id") Long id) {
        return R.ok(categoryService.getDetailAll(id));
    }

    /**
     * 通过id查询-过滤停用特性值
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询-过滤停用特性值", notes = "通过id查询-过滤停用特性值")
    @GetMapping("/getDetail/{id}")
    @Cacheable(value = CategoryConstant.MDG_CODE_DETAILS_BUSINESS, key = "#id", unless = "#result.data.catLevel!=4")
    public R<CategoryVO> getDetail(@PathVariable("id") Long id) {
        return R.ok(categoryService.getDetail(id));
    }

    @Inner
    @ApiOperation(value = "根据编码列表查询a码品类集合", notes = "根据编码列表查询a码品类集合")
    @PostMapping("/getCategoryMapRemote")
    public R<Map<String, Category>> getCategoryMapRemote(@RequestBody CategoryRemoteQuery query) {
        return R.ok(categoryService.getCategoryMap(query));
    }

    @Inner
    @ApiOperation(value = "远程接口批量查询特性及特性值信息", notes = "远程接口批量查询特性及特性值信息")
    @PostMapping("/getDetailBatchRemote")
    public R<Map<String, CategoryVO>> getDetailBatchRemote(@RequestBody List<String> mdgCodeList) {
        return R.ok(categoryService.getDetailBatchRemote(mdgCodeList));
    }

    @Inner
    @ApiOperation(value = "远程接口查询单个分类特性及特性值信息", notes = "远程接口查询单个分类特性及特性值信息")
    @PostMapping("/getDetailRemote")
    public R<CategoryVO> getDetailRemote(@RequestBody String mdgCode) {
        return R.ok(categoryService.getDetailRemote(mdgCode));
    }

    /**
     * 获取所有A码分类集合
     *
     * @return R
     */
    @Inner
    @ApiOperation(value = "获取所有A码分类集合", notes = "获取所有A码分类集合")
    @PostMapping("/getAllCategoryMapRemote")
    public R<Map<String, Category>> getAllCategoryMapRemote() {
        return R.ok(categoryService.getAllCategoryMap());
    }

    /**
     * 通过id删除品类表
     *
     * @param ids ids
     * @return R
     */
    @ApiOperation(value = "通过主键逗号拼接批量删除品类表", notes = "通过主键逗号拼接批量删除品类表")
    @SysLog("通过主键逗号拼接批量删除品类表")
    @DeleteMapping("/removeBatch")
    public R<Boolean> removeBatch(String ids) {
        return R.ok(categoryService.removeBatch(ids));
    }

    @Inner
    @ApiOperation(value = "远程接口查询品类分页", notes = "远程接口查询品类分页")
    @PostMapping("/getCategoryPageRemote")
    public R<Page<Category>> getCategoryPageRemote(@RequestBody CategoryRemoteQuery query) {
        return R.ok(categoryService.getCategoryPageRemote(query));
    }

    @Inner
    @ApiOperation(value = "远程接口拼接分类完整描述", notes = "远程接口拼接分类完整描述")
    @GetMapping("/getCompleteDescription")
    public R<String> getCompleteDescription(@RequestParam("catCode") String catCode){
        return R.ok(categoryService.getCompleteDescription(catCode));
    }

    @Inner
    @ApiOperation(value = "远程接口拼接分类完整描述", notes = "远程接口拼接分类完整描述")
    @PostMapping("/getManyCompleteDescription")
    public R<Map<String,String>> getManyCompleteDescription(@RequestBody Set<String> catCodes){
        return R.ok(categoryService.getManyCompleteDescription(catCodes));
    }

    @ApiOperation(value = "mdg编码导入", notes = "mdg编码导入")
    @PostMapping("/importCategory")
    public R<Boolean> importCategory(@RequestParam("file") MultipartFile upload) {
        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //校验设置
            importParams.setNeedVerify(true);
            //读取excel数据
            ExcelImportResult<CategoryImport> result = ExcelImportUtil.importExcelMore(upload.getInputStream(), CategoryImport.class, importParams);
            //导入
            List<CategoryImport> list = result.getList();
            if (ObjectUtil.isEmpty(list)) {
                return R.failed();
            }
            return R.ok(categoryService.importCategory(list));
        } catch (Exception e) {
            return R.failed(e.getMessage());
        }
    }

    @ApiOperation(value = "mdg物资分类导入", notes = "mdg物资分类导入")
    @PostMapping("/importMaterialClassification")
    public R<Boolean> importMaterialClassification(@RequestParam("file") MultipartFile upload) {
        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //校验设置
            importParams.setNeedVerify(true);
            //读取excel数据
            ExcelImportResult<MaterialClassificationImport> result = ExcelImportUtil.importExcelMore(upload.getInputStream(), MaterialClassificationImport.class, importParams);
            //导入
            List<MaterialClassificationImport> list = result.getList();
            if (ObjectUtil.isEmpty(list)) {
                return R.failed();
            }
            return R.ok(categoryService.importMaterialClassification(list));
        } catch (Exception e) {
            return R.failed(e.getMessage());
        }
    }

    @Inner
    @ApiOperation(value = "远程接口当前品类的下一级品类列表", notes = "远程接口当前品类的下一级品类列表")
    @PostMapping("/queryNextLevelCategory")
    public R<List<StandardCategoryDTO>> queryNextLevelCategory(@RequestBody StandardCategoryDTO standardCategoryDTO) {
        return R.ok(categoryService.queryNextLevelCategory(standardCategoryDTO));
    }

    /**
     * 通过懒加载获取分类树
     *
     * @param parentCode 父节点商品物资分类code
     * @return {@link R<List>}
     */
    @ApiOperation(value = "通过懒加载获取分类树", notes = "通过懒加载获取分类树")
    @GetMapping("/getLazyCategoryTree")
    public R<List<MdgCategoryTreeVO>> getLazyCategoryTree(@RequestParam("catCode") String parentCode) {
        List<MdgCategoryTreeVO> trees = categoryService.getLazyCategoryTree(parentCode);
        return R.ok(trees);
    }

    @Inner(value = false)
    @ApiOperation(value = "获取4级品类编码列表", notes = "获取4级品类编码列表")
    @GetMapping("/getMiniCateCodes")
    public R<List<String>> getMiniCateCodes(@RequestParam String key) {
        return R.ok(categoryService.getMiniCateCodes(key));
    }

    @Inner(value = false)
    @ApiOperation(value = "获取3级品类编码列表", notes = "获取3级品类编码列表")
    @GetMapping("/getSubClassCateCodes")
    public R<List<String>> getSubClassCateCodes(@RequestParam String key) {
        return R.ok(categoryService.getSubClassCateCodes(key));
    }

    @Inner(value = false)
    @ApiOperation(value = "根据品类code查询最下级分类关联的mdmCodeList", notes = "根据品类code查询最下级分类关联的mdmCodeList")
    @PostMapping("/queryLastLevelByCodeList")
    public R<List<String>> queryLastLevelByCodeList(@RequestBody List<String> codeList) {
        return R.ok(categoryService.queryLastLevelByCodeList(codeList));
    }

    @Inner(value = false)
    @ApiOperation(value = "根据A码大类查询最下级分类的mdgCodeList", notes = "根据A码大类查询最下级分类的mdgCodeList")
    @PostMapping("/queryLastLevelByMdgCodeList")
    public R<List<String>> queryLastLevelByMdgCodeList(@RequestBody List<String> majorCategoryList) {
        return R.ok(categoryService.queryLastLevelByMdgCodeList(majorCategoryList));
    }

    @ApiOperation(value = "获取1级品类编码列表", notes = "获取1级品类编码列表")
    @GetMapping("/getFirstClassCateCodes")
    public R<List<Category>> getFirstClassCateCodes(@RequestParam(value = "reviewTeamId", required = false) Long reviewTeamId) {
        List<String> existingCodes = new ArrayList<>();
        try {
            if (ObjectUtils.isEmpty(reviewTeamId)) {
                reviewTeamId = 0L;
            }
            List<String> data = remoteNeedsRequestService.queryCategoryReviewTeamCatCodes(reviewTeamId, SecurityConstants.FROM_IN).getData();
            existingCodes.addAll(data);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return R.ok(categoryService.list(Wrappers.<Category>lambdaQuery()
                .notIn(CollectionUtils.isNotEmpty(existingCodes), Category::getCatCode, existingCodes)
                .eq(Category::getCatLevel, 1)
                .eq(Category::getState, "1")
                .orderByAsc(Category::getCatCode)
        ));
    }

    @ApiOperation(value = "获取物资分类列表", notes = "获取物资分类列表")
    @GetMapping("/getProdInfoGoodsTypeList")
    public R<List<Map<String, String>>> getProdInfoGoodsTypeList(@RequestParam("mdgCode") String mdgCode) {
        return R.ok(categoryService.getProdInfoGoodsTypeList(mdgCode));
    }

    /**
     * 查询电商目录下商品的树形结构
     *
     * @return {@link R}<{@link List}<{@link CategoryTreeVO}>>
     */
    @ApiOperation(value = "查询电商目录下商品的树形结构", notes = "查询电商目录下商品的树形结构")
    @GetMapping("/getEcommerceCategoryTree/{catCode}")
    public R<List<CategoryTreeVO>> getEcommerceCategoryTree(@PathVariable("catCode") String catCode) {
        List<CategoryTreeVO> trees = categoryService.getEcommerceCategoryTree();
        return R.ok(trees);
    }

    /**
     * 查询电商目录下分页查询
     *
     * @param page     分页对象
     * @param category 品类表
     * @return page
     */
    @ApiOperation(value = "查询电商目录下分页查询", notes = "查询电商目录下分页查询")
    @GetMapping("/getEcommerceCategoryPage")
    public R<Page<Category>> getEcommerceCategoryPage(Page<Category> page, Category category) {
        return R.ok(categoryService.getEcommerceCategoryPage(page, category));
    }

    @Inner
    @ApiOperation(value = "查询MDG分类", notes = "查询MDG分类")
    @PostMapping("/getCategoryList")
    public R<List<Category>> getCategoryList(@RequestBody Category category) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(category.getState()), Category::getState, category.getState());
        wrapper.eq(ObjectUtils.isNotEmpty(category.getCatLevel()), Category::getCatLevel, category.getCatLevel());
        wrapper.eq(StringUtils.isNotBlank(category.getEcommerceFlag()), Category::getEcommerceFlag, category.getEcommerceFlag());
        wrapper.eq(StringUtils.isNotBlank(category.getMaterialClassification()), Category::getMaterialClassification, category.getMaterialClassification());
        return R.ok(categoryService.list(wrapper));
    }
}
