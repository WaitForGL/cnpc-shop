package com.cnpc.shop.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.InChargeOfDTO;
import com.cnpc.shop.admin.api.entity.SysInChargeOf;
import com.cnpc.shop.admin.api.query.InChargeOfQuery;
import com.cnpc.shop.admin.api.vo.InChargeOfVO;
import com.cnpc.shop.admin.service.InChargeOfService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author shichaochao
 * ClassName:InChargeOfController.java
 * date:2022-12-06 16:58
 * Description: 分管领导管理控制器
 */
@RestController
@AllArgsConstructor
@RequestMapping("/inChargeOf")
@Api(value = "inChargeOf", tags = "分管领导管理")
public class InChargeOfController {

    /**
     * 分管领导管理服务
     */
    private final InChargeOfService inChargeOfService;


    /**
     * 新增分管领导部门范围信息
     *
     * @param dto 分管领导部门关联信息
     * @return {@link R}
     */
    @PostMapping
    @SysLog("新增分管领导部门范围信息")
    @ApiOperation(value = "新增", notes = "新增")
    public R<Object> save(@RequestBody @Validated InChargeOfDTO dto) {
        //保存
        inChargeOfService.save(dto);
        return R.ok();
    }

    /**
     * 修改分管领导部门范围信息
     *
     * @param dto 部门关系
     * @return {@link R}
     */
    @PutMapping
    @SysLog("修改分管领导部门范围信息")
    @ApiOperation(value = "修改", notes = "修改")
    public R<Object> update(@RequestBody @Validated InChargeOfDTO dto) {
        //更新
        inChargeOfService.update(dto);
        return R.ok();
    }

    /**
     * 删除
     *
     * @param userId 用户id
     * @return {@link R}
     */
    @DeleteMapping("/{userId}")
    @SysLog("删除分管领导部门范围信息")
    @ApiOperation(value = "删除", notes = "删除")
    public R<Object> delete(@PathVariable("userId") Long userId) {
        //删除
        inChargeOfService.delete(userId);
        return R.ok();
    }

    /**
     * 分页查询
     *
     * @param pageRequest 分页参数
     * @param query       查询过滤条件
     * @return 列表数据
     */
    @GetMapping("/page")
    @ApiOperation(value = "分管领导信息分页列表", notes = "分管领导信息分页列表")
    public R<IPage<InChargeOfVO>> page(Page<SysInChargeOf> pageRequest, InChargeOfQuery query) {
        return R.ok(inChargeOfService.page(pageRequest, query));
    }
}
