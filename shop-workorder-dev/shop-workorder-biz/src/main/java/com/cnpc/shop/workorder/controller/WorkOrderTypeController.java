package com.cnpc.shop.workorder.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.workorder.dto.WorkOrderTypeDTO;
import com.cnpc.shop.workorder.entity.WorkOrderType;
import com.cnpc.shop.workorder.query.WorkOrderTypeQuery;
import com.cnpc.shop.workorder.service.WorkOrderTypeService;
import com.cnpc.shop.workorder.vo.WorkOrderTypeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 工单类别表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@RestController
@AllArgsConstructor
@RequestMapping("/workOrderType" )
@Api(value = "workOrderType", tags = "工单类别表管理")
public class WorkOrderTypeController {

    private final  WorkOrderTypeService workOrderTypeService;

    /**
     * 分页查询
     * @param page  分页对象
     * @param query 查询条件
     * @return      分页列表
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/getWorkOrderTypePage" )
    public R<IPage<WorkOrderTypeVO>> getWorkOrderTypePage(Page<WorkOrderType> page, WorkOrderTypeQuery query) {
        return R.ok(workOrderTypeService.getWorkOrderTypePage(page,query));
    }

    /**
     * 类别集合
     * @param query 查询条件
     * @return      类别集合
     */
    @ApiOperation(value = "类别集合", notes = "类别集合")
    @GetMapping("/getWorkOrderTypeList" )
    public R<List<WorkOrderTypeVO>> getWorkOrderTypeList(WorkOrderTypeQuery query) {
        return R.ok(workOrderTypeService.getWorkOrderTypeList(query));
    }

    /**
     * 获取一级类型
     * @param query 查询条件
     * @return      分页列表
     */
    @ApiOperation(value = "获取一级类型", notes = "获取一级类型")
    @GetMapping("/getWorkOrderTypeParentList" )
    public R<List<WorkOrderTypeVO>> getWorkOrderTypeParentList(WorkOrderTypeQuery query) {
        return R.ok(workOrderTypeService.getWorkOrderTypeParentList(query));
    }

    /**
     * 新增工单类别表
     * @param workOrderTypeDTO  工单类别
     * @return Boolean
     */
    @ApiOperation(value = "新增工单类别表", notes = "新增工单类别表")
    @SysLog("新增工单类别表" )
    @PostMapping("/saveWorkOrderType")
    public R<Boolean> save(@RequestBody WorkOrderTypeDTO workOrderTypeDTO) {
        return R.ok(workOrderTypeService.saveWorkOrderType(workOrderTypeDTO));
    }

    /**
     * 修改工单类别表
     * @param workOrderTypeDTO 工单类别表
     * @return R
     */
    @ApiOperation(value = "修改工单类别表", notes = "修改工单类别表")
    @SysLog("修改工单类别表" )
    @PutMapping("/updateWorkOrderType")
    public R<Boolean> updateWorkOrderType(@RequestBody WorkOrderTypeDTO workOrderTypeDTO) {
        return R.ok(workOrderTypeService.updateWorkOrderType(workOrderTypeDTO));
    }

    /**
     * 通过id删除工单类别表
     * @param ids id
     * @return R
     */
    @ApiOperation(value = "通过id删除工单类别表", notes = "通过id删除工单类别表")
    @SysLog("通过id删除工单类别表" )
    @PostMapping("/deleteWorkOrderType" )
    public R<Boolean> removeById(@RequestBody List<Long> ids) {
        return R.ok(workOrderTypeService.deleteWorkOrderType(ids));
    }

}
