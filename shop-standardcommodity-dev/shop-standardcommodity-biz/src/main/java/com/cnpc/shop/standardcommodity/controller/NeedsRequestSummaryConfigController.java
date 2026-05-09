package com.cnpc.shop.standardcommodity.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.dto.needsrequestsummaryconfig.NeedsRequestSummaryConfigUpdateDTO;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestSummaryConfig;
import com.cnpc.shop.standardcommodity.service.NeedsRequestSummaryConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 商品信息聚合配置表
 *
 * @author yangmingquan
 * @date 2025-01-07 09:02:57
 */
@RestController
@AllArgsConstructor
@RequestMapping("/needsRequestSummaryConfig")
@Api(value = "needsRequestSummaryConfig", tags = "商品信息聚合配置表管理")
public class NeedsRequestSummaryConfigController {

    private final NeedsRequestSummaryConfigService needsRequestSummaryConfigService;

    /**
     * 分页查询
     *
     * @param page                      分页对象
     * @param needsRequestSummaryConfig 商品信息聚合配置表
     * @return R
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<Page<NeedsRequestSummaryConfig>> getNeedsRequestSummaryConfigPage(Page<NeedsRequestSummaryConfig> page, NeedsRequestSummaryConfig needsRequestSummaryConfig) {
        return R.ok(needsRequestSummaryConfigService.page(page, Wrappers.query(needsRequestSummaryConfig)));
    }

    /**
     * 查询全部
     *
     * @return R
     */
    @ApiOperation(value = "查询全部", notes = "查询全部")
    @GetMapping("/all")
    public R<List<NeedsRequestSummaryConfig>> getAll(@RequestParam(value = "status", required = false) String status) {
        LambdaQueryWrapper<NeedsRequestSummaryConfig> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.orderByAsc(NeedsRequestSummaryConfig::getId);
        if (StringUtils.isNotBlank(status)) {
            queryWrapper.eq(NeedsRequestSummaryConfig::getStatus, status);
        }
        return R.ok(needsRequestSummaryConfigService.list(queryWrapper));
    }


    /**
     * 修改商品信息聚合配置表
     *
     * @param dto 商品信息聚合配置表
     * @return R
     */
    @ApiOperation(value = "修改商品信息聚合配置表", notes = "修改商品信息聚合配置表")
    @SysLog("修改商品信息聚合配置表")
    @PostMapping("/update")
    public R<Boolean> updateStatus(@RequestBody @Validated NeedsRequestSummaryConfigUpdateDTO dto) {
        NeedsRequestSummaryConfig needsRequestSummaryConfig = new NeedsRequestSummaryConfig();
        BeanUtil.copyProperties(dto, needsRequestSummaryConfig);
        return R.ok(needsRequestSummaryConfigService.updateById(needsRequestSummaryConfig));
    }


}
