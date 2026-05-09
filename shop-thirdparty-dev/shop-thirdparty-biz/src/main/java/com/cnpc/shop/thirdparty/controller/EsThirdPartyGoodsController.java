package com.cnpc.shop.thirdparty.controller;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.thirdparty.api.dto.SearchParamDTO;
import com.cnpc.shop.thirdparty.api.dto.jd.ProductEvaluateDTO;
import com.cnpc.shop.thirdparty.api.entity.EsThirdPartyProduct;
import com.cnpc.shop.thirdparty.api.vo.SearchProductVo;
import com.cnpc.shop.thirdparty.service.EsThirdPartyGoodsService;
import com.cnpc.shop.thirdparty.service.InterfaceCallService;
import com.cnpc.shop.thirdparty.util.JdInterfaceUtils;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @program: 第三方商品
 * @description: es查询第三方商品
 * @author: zjw
 * @create: 2024-12-14 10:15
 **/
@RestController
@AllArgsConstructor
@RequestMapping("/thirdPartyGoods")
@Api(value = "thirdPartyGoods", tags = "第三方商品")
public class EsThirdPartyGoodsController {

    private final EsThirdPartyGoodsService esThirdPartyGoodsService;
    private final InterfaceCallService interfaceCallService;

    /**
     * es查询第三方商品
     * @param page
     * @param thirdPartyGoods
     * @return
     */
    @GetMapping("/selectProduct")
    public R selectProduct(Page<EsThirdPartyProduct> page, EsThirdPartyProduct thirdPartyGoods){
        return R.ok(esThirdPartyGoodsService.selectGoods(page, thirdPartyGoods));
    }

    /**
     * 商品搜索
     * @param searchParam 搜索参数
     * @return 商品信息
     */
    @PostMapping("/search")
    public R<SearchProductVo> search(@RequestBody SearchParamDTO searchParam){
        return R.ok(esThirdPartyGoodsService.search(searchParam));
    }

    /**
     * 搜索词联想
     * @param keyword 搜索词
     * @return
     */
    @GetMapping("/searchSuggestion")
    public R<List<String>> searchSuggestion(@RequestParam(value = "keyword") String keyword){
        if (StringUtils.isBlank(keyword)) {
            return R.ok(new ArrayList<>());
        }
        return R.ok(esThirdPartyGoodsService.searchSuggestion(keyword));
    }

    /**
     * 相似商品搜索（根据商品名称搜索返回前三个）
     * @param wareName 商品名称
     * @param excludedWareId 排除的商品sku
     * @return
     */
    @GetMapping("/similarProductSearch")
    public R<List<EsThirdPartyProduct>> similarProductSearch(@RequestParam(value = "wareName") String wareName, @RequestParam(value = "excludedWareId") String excludedWareId){
        return R.ok(esThirdPartyGoodsService.similarProductSearch(wareName, excludedWareId));
    }

    /**
     * 根据id搜索商品
     * @param id id
     * @return
     */
    @GetMapping("/getById")
    public R<EsThirdPartyProduct> getById(@RequestParam(value = "id") String id){
        return R.ok(esThirdPartyGoodsService.getById(id));
    }

    /**
     * 商品评价
     * @param wareId id 第三方商品sku
     * @return
     */
    @GetMapping("/getProductEvaluate")
    public R<ProductEvaluateDTO> getProductEvaluate(@RequestParam(value = "wareId") String wareId){
        String token = interfaceCallService.getJdToken();
        List<ProductEvaluateDTO> productEvaluateDTOS = JdInterfaceUtils.queryCommentEvaluation(token, wareId);
        if (CollectionUtils.isEmpty(productEvaluateDTOS)) {
            return R.ok();
        }
        return R.ok(productEvaluateDTOS.get(0));
    }
}
