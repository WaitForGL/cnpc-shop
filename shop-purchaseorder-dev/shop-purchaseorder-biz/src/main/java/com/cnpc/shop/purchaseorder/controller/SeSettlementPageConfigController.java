package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.entity.SeSettlementPageConfig;
import com.cnpc.shop.purchaseorder.service.SeSettlementPageConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 结算单列表配置
 *
 * @author yangmingquan
 * @date 2026-02-04 09:29:21
 */
@RestController
@AllArgsConstructor
@RequestMapping("/settlementPageConfig")
@Api(value = "settlementPageConfig", tags = "结算单列表配置")
public class SeSettlementPageConfigController {

    private final SeSettlementPageConfigService seSettlementPageConfigService;

    /**
     * 列表查询
     *
     * @return
     */
    @ApiOperation(value = "列表查询", notes = "列表查询")
    @GetMapping("/list")
    public R<List<SeSettlementPageConfig>> getSeSettlementPageConfigList() {
        return R.ok(seSettlementPageConfigService.list(Wrappers.<SeSettlementPageConfig>lambdaQuery()
                .eq(SeSettlementPageConfig::getUserName, SecurityUtils.getUser().getUsername()))
        );
    }


    /**
     * 通过id查询结算单
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}")
    public R getById(@PathVariable("id") Long id) {
        return R.ok(seSettlementPageConfigService.getById(id));
    }

    /**
     * 结算单列表配置
     *
     * @param seSettlementPageConfig 结算单
     * @return R
     */
    @ApiOperation(value = "结算单列表配置", notes = "结算单列表配置")
    @SysLog("结算单列表配置")
    @PostMapping("/saveOrUpdate")
    public R<Boolean> save(@RequestBody SeSettlementPageConfig seSettlementPageConfig) {
        SeSettlementPageConfig update = new SeSettlementPageConfig();
        update.setUserName(SecurityUtils.getUser().getUsername());
        update.setPageConfig(seSettlementPageConfig.getPageConfig());
        //查询当前用户是否已经有数据
        List<SeSettlementPageConfig> cuurentList = seSettlementPageConfigService.list();
        if (cuurentList != null && !cuurentList.isEmpty()) {
            update.setId(cuurentList.get(0).getId());
        }
        return R.ok(seSettlementPageConfigService.saveOrUpdate(update));
    }

}
