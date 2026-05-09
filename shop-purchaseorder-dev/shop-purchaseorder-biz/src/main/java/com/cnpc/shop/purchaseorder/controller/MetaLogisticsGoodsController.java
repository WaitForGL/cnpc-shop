package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.entity.*;
import com.cnpc.shop.purchaseorder.mapper.MetaLogisticsGoodsMapper;
import com.cnpc.shop.purchaseorder.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/metaLogisticsGoods")
@Api(value = "metaLogisticsGoods", tags = "订单追踪")
public class MetaLogisticsGoodsController {

    private final MetaLogisticsGoodsService metaLogisticsGoodsService;


    /**
     * 物流轨迹商品列表
     * @param metaLogisticsGoods
     * @return
     */
    @ApiOperation(value = "物流轨迹商品列表", notes = "物流轨迹商品列表")
    @PostMapping("/getMetaLogisticsGoodsList")
    public R<List<MetaLogisticsGoods>> getMetaLogisticsGoodsList(@RequestBody MetaLogisticsGoods  metaLogisticsGoods){
        return R.ok(metaLogisticsGoodsService.getMetaLogisticsGoodsList(metaLogisticsGoods));
    }

}
