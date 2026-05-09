package com.cnpc.shop.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.DeptLeaderDTO;
import com.cnpc.shop.admin.api.entity.SysDeptLeader;
import com.cnpc.shop.admin.api.query.DeptLeaderQuery;
import com.cnpc.shop.admin.api.vo.DeptLeaderVO;
import com.cnpc.shop.admin.service.DeptLeaderService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author shichaochao
 * ClassName:DeptLeaderController.java
 * date:2022-12-07 15:39
 * Description: 部门领导管理控制器
 */
@RestController
@AllArgsConstructor
@RequestMapping("/deptLeader")
@Api(value = "deptLeader", tags = "部门领导管理")
public class DeptLeaderController {

    /**
     * 分管领导管理服务
     */
    private final DeptLeaderService deptLeaderService;


    /**
     * 新增部门领导
     *
     * @param dto 部门领导信息
     * @return {@link R}
     */
    @PostMapping
    @SysLog("新增部门领导")
    @ApiOperation(value = "新增", notes = "新增")
    public R<Object> save(@RequestBody @Validated DeptLeaderDTO dto) {
        //保存
        deptLeaderService.save(dto);
        return R.ok();
    }

    /**
     * 修改部门领导信息
     *
     * @param dto 部门关系
     * @return {@link R}
     */
    @PutMapping
    @SysLog("修改部门领导信息")
    @ApiOperation(value = "修改", notes = "修改")
    public R<Object> update(@RequestBody @Validated DeptLeaderDTO dto) {
        //更新
        deptLeaderService.update(dto);
        return R.ok();
    }

    /**
     * 删除
     *
     * @param userId 用户id
     * @return {@link R}
     */
    @DeleteMapping("/{userId}")
    @SysLog("删除部门领导信息")
    @ApiOperation(value = "删除", notes = "删除")
    public R<Object> delete(@PathVariable("userId") Long userId) {
        //删除
        deptLeaderService.delete(userId);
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
    @ApiOperation(value = "部门领导信息分页列表", notes = "部门领导信息分页列表")
    public R<IPage<DeptLeaderVO>> page(Page<SysDeptLeader> pageRequest, DeptLeaderQuery query) {
        return R.ok(deptLeaderService.page(pageRequest, query));
    }
}
