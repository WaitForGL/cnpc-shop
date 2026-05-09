package com.cnpc.shop.mdgcode.controller;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.dto.MdmCategoryChildDTO;
import com.cnpc.shop.mdgcode.dto.MdmCategoryDTO;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.mdgcode.dto.importparam.CategoryImport;
import com.cnpc.shop.mdgcode.entity.MdmCategory;
import com.cnpc.shop.mdgcode.query.CategoryRemoteQuery;
import com.cnpc.shop.mdgcode.service.MdmCategoryService;
import com.cnpc.shop.mdgcode.vo.CategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.MdmCategoryVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
@RequestMapping("/mdmcategory")
@Api(value = "mdmcategory", tags = "mdm-品类表管理")
public class MdmCategoryController {

    private final MdmCategoryService categoryService;

    /**
     * 新增商品分类
     *
     * @param categoryDto 品类表dto
     * @return R
     */
    @ApiOperation(value = "新增商品分类", notes = "新增商品分类")
    @SysLog("新增商品分类")
    @PostMapping("/saveCategory")
    public R<Boolean> saveCategory(@RequestBody MdmCategoryDTO categoryDto) {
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
    @CacheEvict(value = CategoryConstant.MDM_CODE_DETAILS, key = "#categoryDto.id")
    public R<Boolean> editCategory(@RequestBody MdmCategoryDTO categoryDto) {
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
    @CacheEvict(value = CategoryConstant.MDM_CODE_DETAILS, key = "#id")
    public R<Boolean> removeById(@PathVariable Long id) {
        return R.ok(categoryService.removeBatch(id.toString()));
    }

    /**
     * 查询商品分类的树形结构
     *
     * @param catCode 商品物资分类code
     * @return {@link R<List< CategoryTreeVO >>}
     */
    @ApiOperation(value = "查询商品分类的树形结构", notes = "查询商品分类的树形结构")
    @GetMapping("/getCategoryTreeTree/{catCode}")
    public R<List<CategoryTreeVO>> getCategoryTreeTree(@PathVariable("catCode") String catCode) {
        List<CategoryTreeVO> trees = categoryService.getCategoryTreeTree(catCode);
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
    public R<Page<MdmCategory>> getCategoryPage(Page<MdmCategory> page, MdmCategory category) {
        return R.ok(categoryService.getCategoryPage(page, category));
    }

    /**
     * 通过id查询品类表
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getDetail/{id}")
    @Cacheable(value = CategoryConstant.MDM_CODE_DETAILS, key = "#id", unless = "#result.data.catLevel!=4")
    public R<MdmCategoryVO> getDetail(@PathVariable("id") Long id) {
        return R.ok(categoryService.getDetail(id));
    }

    /**
     * 通过编码查询品类表
     *
     * @param catCode MDM分类编码
     * @return R
     */
    @ApiOperation(value = "通过编码查询品类表", notes = "通过编码查询品类表")
    @GetMapping("/getDetailByCode/{code}")
    public R<MdmCategoryVO> getDetailByCode(@PathVariable("code") String catCode) {
        return R.ok(categoryService.getDetailByCode(catCode));
    }

    @Inner
    @ApiOperation(value = "根据编码列表查询a码品类集合", notes = "根据编码列表查询a码品类集合")
    @PostMapping("/getCategoryMapRemote")
    public R<Map<String, MdmCategory>> getCategoryMapRemote(@RequestBody CategoryRemoteQuery query) {
        return R.ok(categoryService.getCategoryMap(query));
    }

    @Inner
    @ApiOperation(value = "根据编码列表查询a码品类集合", notes = "根据编码列表查询a码品类集合")
    @PostMapping("/getOnlyCategoryMapRemote")
    public R<Map<String, MdmCategory>> getOnlyCategoryMapRemote(@RequestBody CategoryRemoteQuery query) {
        return R.ok(categoryService.getOnlyCategoryMap(query));
    }

    /**
     * 通过id删除品类表
     *
     * @param ids ids
     * @return R
     */
    @ApiOperation(value = "mdm-通过主键逗号拼接批量删除品类表", notes = "mdm-通过主键逗号拼接批量删除品类表")
    @SysLog("mdm-通过主键逗号拼接批量删除品类表")
    @DeleteMapping("/removeBatch")
    public R<Boolean> removeBatch(String ids) {
        return R.ok(categoryService.removeBatch(ids));
    }

    @Inner
    @ApiOperation(value = "远程接口查询品类分页", notes = "远程接口查询品类分页")
    @PostMapping("/getCategoryPageRemote")
    public R<Page<MdmCategory>> getCategoryPageRemote(@RequestBody CategoryRemoteQuery query) {
        return R.ok(categoryService.getCategoryPageRemote(query));
    }

    @Inner
    @ApiOperation(value = "远程接口拼接分类完整描述", notes = "远程接口拼接分类完整描述")
    @GetMapping("/getCompleteDescription")
    public R<String> getCompleteDescription(@RequestParam("catCode") String catCode) {
        return R.ok(categoryService.getCompleteDescription(catCode));
    }

    @Inner
    @ApiOperation(value = "远程接口拼接分类完整描述", notes = "远程接口拼接分类完整描述")
    @PostMapping("/getManyCompleteDescription")
    public R<Map<String, String>> getManyCompleteDescription(@RequestBody Set<String> catCodes) {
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

    @ApiOperation(value = "获取所有mdm品类保留层级关系", notes = "获取所有mdm品类保留层级关系")
    @GetMapping("/getCatLevelRelationOnAssociated")
    public R<List<MdmCategoryChildDTO>> getCatLevelRelationOnAssociated() {
        return R.ok(categoryService.getCatLevelRelationOnAssociated());
    }

    @Inner
    @ApiOperation(value = "获取当前品类所有涵盖的下级的mdm品类", notes = "获取当前品类所有涵盖的下级的mdm品类")
    @GetMapping("/queryCurrentCatAllUnderlying")
    public R<List<StandardCategoryDTO>> queryCurrentCatAllUnderlying(@RequestParam("catCode") String catCode) {
        return R.ok(categoryService.queryCurrentCatAllUnderlying(catCode));
    }

    /**
     * 通过懒加载获取分类树
     *
     * @param parentCode 父节点商品物资分类code
     * @return {@link R<List>}
     */
    @ApiOperation(value = "通过懒加载获取分类树", notes = "通过懒加载获取分类树")
    @GetMapping("/getLazyCategoryTree")
    public R<List<MdmCategoryTreeVO>> getLazyCategoryTree(@RequestParam("catCode") String parentCode) {
        List<MdmCategoryTreeVO> trees = categoryService.getLazyCategoryTree(parentCode);
        return R.ok(trees);
    }


    @Inner
    @ApiOperation(value = "查询MDM分类", notes = "查询MDM分类")
    @PostMapping("/getMdmCategoryList")
    public R<List<MdmCategory>> getMdmCategoryList(@RequestBody MdmCategory query) {
        LambdaQueryWrapper<MdmCategory> wrapper = new LambdaQueryWrapper<>();
        //层级
        wrapper.eq(ObjectUtils.isNotEmpty(query.getCatLevel()), MdmCategory::getCatLevel, query.getCatLevel());
        //物资分类
        wrapper.eq(StringUtils.isNotBlank(query.getMaterialClassification()), MdmCategory::getMaterialClassification, query.getMaterialClassification());
        //状态(1:有效，0:无效)
        wrapper.eq(StringUtils.isNotBlank(query.getState()), MdmCategory::getState, query.getState());
        return R.ok(categoryService.list(wrapper));
    }
}
