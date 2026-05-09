package com.cnpc.shop.standardcommodity.controller;

import com.alibaba.excel.EasyExcel;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.es.RejectedProduct;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.query.RejectedProductQuery;
import com.cnpc.shop.standardcommodity.service.RejectedProductService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  拒绝商品库
 * @date Created in 2025/1/6 14:22
 * @modified by ***
 */
@RestController
@AllArgsConstructor
@RequestMapping("/rejectedProduct" )
@Api(value = "rejectedProduct", tags = "限制商品库")
public class RejectedProductController {

    private final RejectedProductService rejectedProductService;

    @ApiOperation(value = "限制商品库分页查询", notes = "限制商品库分页查询")
    @GetMapping("/getRejectedProductPage")
    public R<SAPageInfo<RejectedProduct>> getRejectedProductPage(RejectedProductQuery query){
        return R.ok(rejectedProductService.getRejectedProductPage(query));
    }

    @ApiOperation(value = "提出限制商品库", notes = "提出限制商品库")
    @SysLog("提出限制商品库")
    @PostMapping("/removeRejectProduct")
    public R<Boolean> removeRejectProduct(@RequestBody List<String> ids) {
        return R.ok(rejectedProductService.removeRejectProduct(ids));
    }

    @ApiOperation(value = "导出", notes = "导出")
    @PostMapping("/export")
    public void export(@RequestBody @Validated RejectedProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        rejectedProductService.export(query, req, resp);
    }
}
