package com.cnpc.shop.mdgcode.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.mdgcode.dto.MdgDiscountRateDTO;
import com.cnpc.shop.mdgcode.entity.MdgDiscountRate;
import com.cnpc.shop.mdgcode.query.MdgDiscountRateQuery;
import com.cnpc.shop.mdgcode.service.MdgDiscountRateService;
import com.cnpc.shop.mdgcode.vo.MdgDiscountRateVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;


/**
 * mdg分类折扣率映射表
 *
 * @author yangmingquan
 * @date 2025-12-25 11:18:03
 */
@RestController
@AllArgsConstructor
@RequestMapping("/mdgdDiscountRate" )
@Api(value = "mdgdDiscountRate", tags = "mdg分类折扣率映射表管理")
public class MdgDiscountRateController {

    private final MdgDiscountRateService mdgDiscountRateService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param query mdg分类折扣率映射表
     * @return 数据分页
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<IPage<MdgDiscountRateVO>> getTbMdgDiscountRatePage(Page<MdgDiscountRate> page, MdgDiscountRateQuery query) {
        return R.ok(mdgDiscountRateService.pageList(page, query));
    }


    /**
     * 通过id查询mdg分类折扣率映射表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("getData/{id}" )
    public R<MdgDiscountRateVO> getById(@PathVariable Long id) {
        return R.ok(mdgDiscountRateService.getDataById(id));
    }

    /**
     * 新增mdg分类折扣率映射表
     * @param discountRateDTO mdg分类折扣率映射表
     * @return R
     */
    @ApiOperation(value = "新增mdg分类折扣率映射表", notes = "新增mdg分类折扣率映射表")
    @SysLog("新增mdg分类折扣率映射表" )
    @PostMapping("/add")
    public R<Boolean> save(@RequestBody MdgDiscountRateDTO discountRateDTO) {
        return R.ok(mdgDiscountRateService.saveData(discountRateDTO));
    }

    /**
     * 修改mdg分类折扣率映射表
     * @param discountRateDTO mdg分类折扣率映射表
     * @return R
     */
    @ApiOperation(value = "修改mdg分类折扣率映射表", notes = "修改mdg分类折扣率映射表")
    @SysLog("修改mdg分类折扣率映射表" )
    @PostMapping("/update")
    public R<Boolean> updateById(@RequestBody MdgDiscountRateDTO discountRateDTO) {
        return R.ok(mdgDiscountRateService.updateData(discountRateDTO));
    }

    /**
     * 通过id删除mdg分类折扣率映射表
     * @param discountRateDTO id
     * @return R
     */
    @ApiOperation(value = "通过id删除mdg分类折扣率映射表", notes = "通过id删除mdg分类折扣率映射表")
    @SysLog("通过id删除mdg分类折扣率映射表" )
    @PostMapping("/delete" )
    public R<Boolean> removeById(@RequestBody MdgDiscountRateDTO discountRateDTO) {
        return R.ok(mdgDiscountRateService.removeData(discountRateDTO));
    }

    /**
     * 导出mdg分类折扣率映射表
     * @param response response
     */
    @ApiOperation(value = "导出mdg分类折扣率映射表", notes = "导出mdg分类折扣率映射表")
    @PostMapping("/export" )
    public void export(HttpServletResponse response) {
        mdgDiscountRateService.export(response);
    }

    /**
     * 导入折扣率
     * @param upload 文件
     * @return 成功标识
     */
    @ApiOperation(value = "导入折扣率", notes = "导入折扣率")
    @PostMapping("/importDiscountRateImport")
    public R<Boolean> importDiscountRateImport(@RequestParam("file") MultipartFile upload) {
        return R.ok(mdgDiscountRateService.importDiscountRateImport(upload));
    }

    /**
     * 检查是否有折扣率
     * @param query 查询条件
     * @return 成功标识
     */
    @ApiOperation(value = "检查是否有折扣率", notes = "检查是否有折扣率")
    @PostMapping("/check")
    public R<Boolean> check(@RequestBody MdgDiscountRateQuery query) {
        return R.ok(mdgDiscountRateService.check(query));
    }

}
