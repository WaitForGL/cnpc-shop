package com.cnpc.shop.mdgcode.controller.mapping;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.mdgcode.dto.mapping.ProductClassMapParams;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyCategory;
import com.cnpc.shop.mdgcode.service.mapping.ProductClassService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 京东商品分类信息表
 *
 * @author yangmingquan
 * @date 2024-11-14 09:56:41
 */
@RestController
@AllArgsConstructor
@RequestMapping("/productClass")
@Api(value = "productClass", tags = "商品分类")
public class ProductClassController {

    private final ProductClassService productClassService;

    @ApiOperation(value = "mdg分页查询", notes = "mdg分页查询")
    @GetMapping("/getMdgCodePage")
    public R<Page> getMdgCodePage(Page<ThirdPartyCategory> page, ProductClassMapParams productClassMapParams) {
        return R.ok(productClassService.getMdgCodePage(page, productClassMapParams));
    }

    @ApiOperation(value = "mdm分页查询", notes = "mdm分页查询")
    @GetMapping("/getMdmCodePage")
    public R<Page> getMdmCodePage(Page<ThirdPartyCategory> page, ProductClassMapParams productClassMapParams) {
        return R.ok(productClassService.getMdmCodePage(page, productClassMapParams));
    }

    @Inner
    @ApiOperation(value = "获取分类对应的京东品类编码List", notes = "获取分类对应的京东品类编码List")
    @PostMapping("/queryThirdPartyCategoryMapping")
    public R<List<String>> queryThirdPartyCategoryMapping(@RequestBody StandardCategoryDTO standardCategoryDTO) {
        return R.ok(productClassService.queryThirdPartyCategoryMapping(standardCategoryDTO));
    }
}
