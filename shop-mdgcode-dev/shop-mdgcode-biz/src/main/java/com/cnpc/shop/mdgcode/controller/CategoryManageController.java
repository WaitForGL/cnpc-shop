package com.cnpc.shop.mdgcode.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.mdgcode.common.FileUtils;
import com.cnpc.shop.mdgcode.dto.importparam.AttributiveValueImport;
import com.cnpc.shop.mdgcode.dto.importparam.CategoryEcSignExportVO;
import com.cnpc.shop.mdgcode.query.CategoryExportQuery;
import com.cnpc.shop.mdgcode.service.CategoryManageService;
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
 * @author liu2Yuan
 * @date 2025/6/24 14:16
 * @description: 品类管理扩展
 */
@RestController
@AllArgsConstructor
@RequestMapping("/categoryManage")
@Api(value = "categoryManage", tags = "品类表管理扩展")
public class CategoryManageController {

    private final CategoryManageService categoryManageService;

    @ApiOperation(value = "导出品类", notes = "导出品类")
    @PostMapping("/exportExcel")
    public void exportExcel(@RequestBody CategoryExportQuery query, HttpServletRequest req, HttpServletResponse resp) {
        //获取列表
        List<CategoryEcSignExportVO> supplierList = categoryManageService.exportExcelList(query);
        FileUtils.writeExcel(req, resp, supplierList, "mdg品类列表.xlsx", "mdg品类信息", CategoryEcSignExportVO.class);
    }

    @SneakyThrows
    @ApiOperation(value = "导入-维护非生产性物资标识", notes = "导入-维护非生产性物资标识")
    @PostMapping("/editNonProductiveCategory")
    public R<Boolean> editNonProductiveCategory(@RequestParam("file") MultipartFile file) {
        return R.ok(categoryManageService.editNonProductiveCategory(file.getInputStream()));
    }

    @ApiOperation(value = "将对应分类的特性与特性值批量导出", notes = "将对应分类的特性与特性值批量导出")
    @GetMapping("/valueExcelList")
    public void valueExcelList(@RequestParam String catCode, HttpServletRequest req, HttpServletResponse resp) {
        //获取列表
        List<AttributiveValueImport> supplierList = categoryManageService.getValueExcelList(catCode);
        FileUtils.writeExcel(req, resp, supplierList, "特性与特性值列表.xlsx", "特性与特性值信息", AttributiveValueImport.class);
    }
}
