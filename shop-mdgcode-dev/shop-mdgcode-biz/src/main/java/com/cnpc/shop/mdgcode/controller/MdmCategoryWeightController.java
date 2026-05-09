package com.cnpc.shop.mdgcode.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.mdgcode.entity.MdmCategoryWeight;
import com.cnpc.shop.mdgcode.service.MdmCategoryWeightService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * mdm品类关联计算模型权重
 *
 * @author yangmingquan
 * @date 2024-12-13 13:39:56
 */
@RestController
@AllArgsConstructor
@RequestMapping("/mdmcategoryweight" )
@Api(value = "mdmcategoryweight", tags = "mdm品类关联计算模型权重管理")
public class MdmCategoryWeightController {

    private final MdmCategoryWeightService mdmCategoryWeightService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param mdmCategoryWeight mdm品类关联计算模型权重
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<Page<MdmCategoryWeight>> getMdmCategoryWeightPage(Page<MdmCategoryWeight> page, MdmCategoryWeight mdmCategoryWeight) {
        return R.ok(mdmCategoryWeightService.page(page, Wrappers.query(mdmCategoryWeight)));
    }


    /**
     * 通过id查询mdm品类关联计算模型权重
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}" )
    public R<MdmCategoryWeight> getById(@PathVariable("id" ) Long id) {
        return R.ok(mdmCategoryWeightService.getById(id));
    }

    /**
     * 新增mdm品类关联计算模型权重
     * @param mdmCategoryWeight mdm品类关联计算模型权重
     * @return R
     */
    @ApiOperation(value = "新增mdm品类关联计算模型权重", notes = "新增mdm品类关联计算模型权重")
    @SysLog("新增mdm品类关联计算模型权重" )
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody MdmCategoryWeight mdmCategoryWeight) {
        return R.ok(mdmCategoryWeightService.save(mdmCategoryWeight));
    }

    /**
     * 修改mdm品类关联计算模型权重
     * @param mdmCategoryWeight mdm品类关联计算模型权重
     * @return R
     */
    @ApiOperation(value = "修改mdm品类关联计算模型权重", notes = "修改mdm品类关联计算模型权重")
    @SysLog("修改mdm品类关联计算模型权重" )
    @PutMapping("/updateById")
    public R<Boolean> updateById(@RequestBody MdmCategoryWeight mdmCategoryWeight) {
        return R.ok(mdmCategoryWeightService.updateById(mdmCategoryWeight));
    }

    /**
     * 通过id删除mdm品类关联计算模型权重
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除mdm品类关联计算模型权重", notes = "通过id删除mdm品类关联计算模型权重")
    @SysLog("通过id删除mdm品类关联计算模型权重" )
    @DeleteMapping("/removeById/{id}" )
    public R<Boolean> removeById(@PathVariable Long id) {
        return R.ok(mdmCategoryWeightService.removeById(id));
    }

}
