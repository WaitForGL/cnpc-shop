package com.cnpc.shop.mdgcode.controller;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.mdgcode.common.FileUtils;
import com.cnpc.shop.mdgcode.entity.MdmDiscount;
import com.cnpc.shop.mdgcode.query.MdmDiscountPageQuery;
import com.cnpc.shop.mdgcode.service.MdmDiscountService;
import com.cnpc.shop.mdgcode.vo.mdmdiscount.MdmDiscountExcelVO;
import com.cnpc.shop.mdgcode.vo.mdmdiscount.MdmDiscountImportExcelVO;
import com.cnpc.shop.mdgcode.vo.mdmdiscount.MdmDiscountImportResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  供应商折扣率
 * @date Created in 2024/12/20 10:11
 * @modified by ***
 */
@RestController
@AllArgsConstructor
@RequestMapping("/mdmdiscount" )
@Api(value = "mdmdiscount", tags = "供应商折扣率")
public class MdmDiscountController {

    private final MdmDiscountService mdmDiscountService;

    @ApiOperation(value = "折扣率分页查询", notes = "折扣率分页查询")
    @GetMapping("/getMdmDiscountPage")
    public R<Page<MdmDiscount>> getMdmDiscountPage(Page<MdmDiscount> page, MdmDiscountPageQuery query){
        return R.ok(mdmDiscountService.getMdmDiscountPage(page, query));
    }

    @ApiOperation(value = "导出折扣率信息列表", notes = "导出折扣率信息列表")
    @PostMapping("/exportExcel")
    public void exportExcel(@RequestBody MdmDiscountPageQuery query, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        //获取列表
        List<MdmDiscountExcelVO> supplierList = mdmDiscountService.exportExcelList(query);
        FileUtils.writeExcel(req, resp, supplierList, "折扣率信息列表.xlsx", "折扣率信息列表", MdmDiscountExcelVO.class);
    }

    /**
     * 导入折扣率信息excel
     * @param upload 文件流
     * @return result 导入结果
     */
    @ApiOperation(value = "导入折扣率信息excel", notes = "导入折扣率信息excel")
    @SysLog("导入折扣率信息excel")
    @PostMapping("/importMdmDiscount")
    public MdmDiscountImportResult importMdmDiscount(@RequestParam("file") MultipartFile upload){
        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //设置必需校验
            //从excel表格中提取数据
            ExcelImportResult<MdmDiscountImportExcelVO> result = ExcelImportUtil.importExcelMore(upload.getInputStream(), MdmDiscountImportExcelVO.class, importParams);
            //导入
            return mdmDiscountService.importMdmDiscount(result);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 导入折扣率信息excel-easyExcel
     * @param upload 文件流
     * @return result 导入结果
     */
    @ApiOperation(value = "导入折扣率信息excel-easyExcel", notes = "导入折扣率信息excel-easyExcel")
    @SysLog("导入折扣率信息excel")
    @PostMapping("/importMdmDiscount2")
    @SneakyThrows
    public R<Boolean> importMdmDiscount2(@RequestParam("file") MultipartFile upload){
        mdmDiscountService.dealImport(upload.getInputStream());
        return R.ok(true);
    }

    /**
     * 通过id查询mdm关联折扣率
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}" )
    public R<MdmDiscount> getById(@PathVariable("id" ) Long id) {
        return R.ok(mdmDiscountService.getById(id));
    }

    /**
     * 新增mdm关联折扣率
     * @param mdmDiscount mdm关联折扣率
     * @return R
     */
    @ApiOperation(value = "新增mdm关联折扣率", notes = "新增mdm关联折扣率")
    @SysLog("新增mdm关联折扣率" )
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody MdmDiscount mdmDiscount) {
        return R.ok(mdmDiscountService.save(mdmDiscount));
    }

    /**
     * 修改mdm关联折扣率
     * @param mdmDiscount mdm关联折扣率
     * @return R
     */
    @ApiOperation(value = "修改mdm关联折扣率", notes = "修改mdm关联折扣率")
    @SysLog("修改mdm关联折扣率" )
    @PutMapping("/updateById")
    public R<Boolean> updateById(@RequestBody MdmDiscount mdmDiscount) {
        return R.ok(mdmDiscountService.updateById(mdmDiscount));
    }

    /**
     * 通过id删除mdm关联折扣率
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除mdm关联折扣率", notes = "通过id删除mdm关联折扣率")
    @SysLog("通过id删除mdm关联折扣率" )
    @DeleteMapping("/removeById/{id}" )
    public R<Boolean> removeById(@PathVariable Long id) {
        return R.ok(mdmDiscountService.removeById(id));
    }
}
