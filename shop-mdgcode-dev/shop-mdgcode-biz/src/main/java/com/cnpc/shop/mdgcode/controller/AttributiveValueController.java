package com.cnpc.shop.mdgcode.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.mdgcode.dto.AttributiveValueDTO;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;
import com.cnpc.shop.mdgcode.service.AttributiveValueService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;


/**
 * 属性特征
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/attributivevalue" )
@Api(value = "attributivevalue", tags = "属性特征值管理")
public class AttributiveValueController {

    private final AttributiveValueService attributiveValueService;

    @Inner
    @ApiOperation(value = "获取特性值分组map远程接口",notes = "获取特性值分组map远程接口")
    @PostMapping("/getAttrValueMapRemote")
    public R<Map<String, List<AttributiveValue>>> getAttrValueMapRemote(@RequestBody List<String> attrCodes){
        return R.ok(attributiveValueService.getAttrValueMap(attrCodes));
    }

    @SneakyThrows
    @ApiOperation(value = "属性特征值导入", notes = "属性特征值导入")
    @PostMapping("/importAttributiveValue")
    public R<Boolean> importAttributiveValue(@RequestParam("file") MultipartFile upload) {
        attributiveValueService.importAttributiveValue(upload.getInputStream());
        return R.ok(true);
    }

    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/getPage")
    public R<Page<AttributiveValue>> getAttributiveValuePage(Page<AttributiveValue> page, AttributiveValueDTO dto) {
        return R.ok(attributiveValueService.getPage(page, dto));
    }
}
