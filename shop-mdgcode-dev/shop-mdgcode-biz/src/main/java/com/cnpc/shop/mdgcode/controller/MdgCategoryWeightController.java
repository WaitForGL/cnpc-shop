package com.cnpc.shop.mdgcode.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.mdgcode.dto.MdgCategoryWeightDTO;
import com.cnpc.shop.mdgcode.dto.MdmCategoryWeightDTO;
import com.cnpc.shop.mdgcode.entity.MdgCategoryWeight;
import com.cnpc.shop.mdgcode.entity.MdmCategoryWeight;
import com.cnpc.shop.mdgcode.service.MdgCategoryWeightService;
import com.cnpc.shop.mdgcode.vo.MdgCategoryWeightVO;
import com.cnpc.shop.mdgcode.vo.MdmCategoryWeightVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


/**
 * mdg品类关联计算模型权重
 *
 * @author yangmingquan
 * @date 2024-12-13 13:39:56
 */
@RestController
@AllArgsConstructor
@RequestMapping("/mdgcategoryweight" )
@Api(value = "mdgcategoryweight", tags = "mdg品类关联计算模型权重管理")
public class MdgCategoryWeightController {

    private final MdgCategoryWeightService mdgCategoryWeightService;

    /**
     * 查询mdg加权参数map
     * @param catCodes 品类编码列表
     * @return map
     */
    @Inner
    @PostMapping("/getMdgWeightMap")
    public R<Map<String, List<MdgCategoryWeight>>> getMdgWeightMap(@RequestBody List<String> catCodes){
        return R.ok(mdgCategoryWeightService.getMdgWeightMap(catCodes));
    }

    /**
     * 查询mdm加权参数map
     * @param catCodes 品类编码列表
     * @return map
     */
    @Inner
    @PostMapping("/getMdmWeightMap")
    public R<Map<String, List<MdmCategoryWeight>>> getMdmWeightMap(@RequestBody List<String> catCodes){
        return R.ok(mdgCategoryWeightService.getMdmWeightMap(catCodes));
    }

    @PostMapping("/editMdgCategoryWeight")
    @ApiOperation(value = "编辑mdg品类权重", notes = "编辑mdg品类权重")
    @SysLog("编辑mdg品类权重")
    public R<Boolean> editMdgCategoryWeight(@RequestBody MdgCategoryWeightDTO mdgCategoryWeightDto){
        return R.ok(mdgCategoryWeightService.editMdgCategoryWeight(mdgCategoryWeightDto));
    }

    @PostMapping("/editMdmCategoryWeight")
    @ApiOperation(value = "编辑mdm品类权重", notes = "编辑mdm品类权重")
    @SysLog("编辑mdm品类权重")
    public R<Boolean> editMdmCategoryWeight(@RequestBody MdmCategoryWeightDTO mdmCategoryWeightDto){
        return R.ok(mdgCategoryWeightService.editMdmCategoryWeight(mdmCategoryWeightDto));
    }

    @ApiOperation(value = "mdg获取权重详情", notes = "mdg获取权重详情")
    @GetMapping("/getMdgCategoryWeightVO/{catCode}")
    public R<MdgCategoryWeightVO> getMdgCategoryWeightVO(@PathVariable("catCode") String catCode){
        return R.ok(mdgCategoryWeightService.getMdgCategoryWeightVO(catCode));
    }

    @ApiOperation(value = "mdm获取权重详情", notes = "mdm获取权重详情")
    @GetMapping("/getMdmCategoryWeightVO/{catCode}")
    public R<MdmCategoryWeightVO> getMdmCategoryWeightVO(@PathVariable("catCode") String catCode){
        return R.ok(mdgCategoryWeightService.getMdmCategoryWeightVO(catCode));
    }
}
