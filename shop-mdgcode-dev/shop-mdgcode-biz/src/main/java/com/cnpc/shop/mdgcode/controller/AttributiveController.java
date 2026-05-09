package com.cnpc.shop.mdgcode.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.mdgcode.service.AttributiveService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


/**
 * 属性特征
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/attributive" )
@Api(value = "attributive", tags = "属性特征管理")
public class AttributiveController {

    private final AttributiveService attributiveService;

//    @SneakyThrows
//    @ApiOperation(value = "属性特征值导入", notes = "属性特征值导入")
//    @PostMapping("/importAttributiveRpa")
//    public R<Boolean> importAttributiveRpa(@RequestParam("file") MultipartFile upload) {
//        attributiveService.importAttributiveRpa(upload.getInputStream());
//        return R.ok(true);
//    }
}
