package com.cnpc.shop.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.PositionDTO;
import com.cnpc.shop.admin.api.entity.SysPost;
import com.cnpc.shop.admin.api.query.PositionPageQuery;
import com.cnpc.shop.admin.api.vo.PositionInfoVO;
import com.cnpc.shop.admin.service.PositionManagementService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author shichaochao
 * ClassName:PositionManagementController.java
 * date:2022-12-05 18:38
 * Description: 职位管理控制器
 */
@RestController
@AllArgsConstructor
@RequestMapping("/positionManagement" )
@Api(value = "positionManagement", tags = "职位管理")
public class PositionManagementController {
    /**
     * 职位管理服务
     */
    private final PositionManagementService positionManagementService;

    /**
     * 新增职位信息
     * @param dto 职位信息
     * @return {@link R}
     */
    @PostMapping
    @SysLog("新增职位信息")
    @ApiOperation(value = "新增",notes = "新增")
    public R<Object> save(@RequestBody @Validated PositionDTO dto){
        //新增职位信息
        positionManagementService.save(dto);
        return R.ok();
    }

    /**
     * 职位信息分页查询
     * @param pageRequest 分页条件
     * @param query 查询过滤条件
     * @return 职位信息列表
     */
    @GetMapping("/page")
    @ApiOperation(value = "职位信息分页列表",notes = "职位信息分页列表")
    public R<IPage<PositionInfoVO>> page(Page<SysPost> pageRequest, PositionPageQuery query){
        return R.ok(positionManagementService.page(pageRequest,query));
    }

    /**
     * 修改职位信息
     * @param dto 职位信息
     * @return {@link R}
     */
    @PutMapping
    @SysLog("修改职位信息")
    @ApiOperation(value = "修改职位信息",notes = "修改职位信息")
    public R<Object> update(@RequestBody @Validated PositionDTO dto){
        //更新职位信息
        positionManagementService.update(dto);
        return R.ok();
    }

    /**
     * 删除职位信息
     * @param id 职位id
     * @return {@link R}
     */
    @DeleteMapping("/{id}")
    @SysLog("删除职位信息")
    @ApiOperation(value = "删除",notes = "删除")
    public R<Object> delete(@PathVariable("id") Long id){
        //删除
        positionManagementService.delete(id);
        return R.ok();
    }

}
