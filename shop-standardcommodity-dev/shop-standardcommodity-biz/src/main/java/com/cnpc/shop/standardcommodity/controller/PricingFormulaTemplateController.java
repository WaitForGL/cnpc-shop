package com.cnpc.shop.standardcommodity.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.SavePricingFormulaDTO;
import com.cnpc.shop.standardcommodity.service.PricingFormulaTemplateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * @ClassName PricingFormulaTemplateController
 * @Description 价格计算模型控制层
 * @Author liu2Yuan
 * @Date 2025/3/6 17:13
 */
@RestController
@AllArgsConstructor
@RequestMapping("/pricingFormulaTemplate" )
@Api(value = "pricingFormulaTemplate", tags = "价格计算模型")
public class PricingFormulaTemplateController {

    private final PricingFormulaTemplateService pricingFormulaTemplateService;

    @PostMapping("/calculateAddedPrice")
    @ApiOperation(value = "根据参考链接计算商品基准价", notes = "根据参考链接计算商品基准价")
    public R<BigDecimal> calculateAddedPrice(@RequestBody SavePricingFormulaDTO savePricingFormulaDto){
        return R.ok(pricingFormulaTemplateService.calculateAddedPrice(savePricingFormulaDto));
    }
}
