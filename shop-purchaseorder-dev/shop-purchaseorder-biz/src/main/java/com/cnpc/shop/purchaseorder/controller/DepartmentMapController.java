package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.purchaseorder.dto.DepartmentMapDTO;
import com.cnpc.shop.purchaseorder.entity.DepartmentMap;
import com.cnpc.shop.purchaseorder.service.DepartmentMapService;
import com.cnpc.shop.purchaseorder.vo.DepartmentMapVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;


/**
 * 部门与编号关联表
 *
 * @author yangmingquan
 * @date 2025-05-23 14:00:11
 */
@RestController
@AllArgsConstructor
@RequestMapping("/departmentMap" )
@Api(value = "departmentMap", tags = "部门与编号关联表管理")
public class DepartmentMapController {

    private final  DepartmentMapService departmentMapService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param departmentMap 部门与编号关联表
     * @return 关联关系分页
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<IPage<DepartmentMapVO>> getDepartmentMapPage(Page<DepartmentMap> page, DepartmentMap departmentMap) {
        return R.ok(departmentMapService.pageList(page, departmentMap));
    }


    /**
     * 通过id查询部门与编号关联表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}" )
    public R<DepartmentMapVO> getById(@PathVariable("id" ) Long id) {
        return R.ok(departmentMapService.getMapById(id));
    }

    /**
     * 新增部门与编号关联表
     * @param departmentMapDTO 部门与编号关联表
     * @return R
     */
    @ApiOperation(value = "新增部门与编号关联表", notes = "新增部门与编号关联表")
    @SysLog("新增部门与编号关联表" )
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody DepartmentMapDTO departmentMapDTO) {
        return R.ok(departmentMapService.saveMap(departmentMapDTO));
    }

    /**
     * 修改部门与编号关联表
     * @param departmentMapDTO 部门与编号关联表
     * @return R
     */
    @ApiOperation(value = "修改部门与编号关联表", notes = "修改部门与编号关联表")
    @SysLog("修改部门与编号关联表" )
    @PostMapping("/update")
    public R<Boolean> updateById(@RequestBody DepartmentMapDTO departmentMapDTO) {
        return R.ok(departmentMapService.updateDepartmentMap(departmentMapDTO));
    }

    /**
     * 通过id删除部门与编号关联表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除部门与编号关联表", notes = "通过id删除部门与编号关联表")
    @SysLog("通过id删除部门与编号关联表" )
    @PostMapping("/removeById/{id}" )
    public R<Boolean> removeById(@PathVariable Long id) {
        return R.ok(departmentMapService.removeById(id));
    }

    /**
     * 获取地区公司信息(云梦泽)
     * @return 地区公司信息列表
     */
    @ApiOperation(value = "获取地区公司信息(云梦泽)", notes = "获取地区公司信息(云梦泽)")
    @PostMapping("/getDepartmentMapList")
    @Inner
    public R<List<DepartmentMap>> getDepartmentMapList(@RequestBody List<Integer> deptIds) {
        return R.ok(departmentMapService.getDepartmentMapList(deptIds));
    }

    @ApiOperation(value = "获取地区公司信息(云梦泽)", notes = "获取地区公司信息(云梦泽)")
    @GetMapping("/tree")
    public R<List<DepartmentMap>> getDepartmentMapTree() {
        return R.ok(departmentMapService.getDepartmentMapList(new ArrayList<>()));
    }
}
