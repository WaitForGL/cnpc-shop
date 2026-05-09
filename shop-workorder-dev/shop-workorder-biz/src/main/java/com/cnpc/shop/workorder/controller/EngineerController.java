package com.cnpc.shop.workorder.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.workorder.dto.ResponsibleCategoryConfigDTO;
import com.cnpc.shop.workorder.entity.Engineer;
import com.cnpc.shop.workorder.query.EngineerQuery;
import com.cnpc.shop.workorder.service.EngineerService;
import com.cnpc.shop.workorder.vo.EngineerVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 工程师表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@RestController
@AllArgsConstructor
@RequestMapping("/engineer" )
@Api(value = "engineer", tags = "工程师表管理")
public class EngineerController {

    private final  EngineerService engineerService;

    /**
     * 分页查询
     * @param page      分页对象
     * @param query     查询条件
     * @return          工程师分页
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/getEngineerPage" )
    public R<IPage<EngineerVO>> getEngineerPage(Page<Engineer> page, EngineerQuery query) {
        return R.ok(engineerService.getEngineerPage(page,query));
    }


    /**
     * 查询客服列表
     * @param workOrderCategoryId   分类id
     * @return                      客服列表
     */
    @ApiOperation(value = "查询客服列表", notes = "查询客服列表")
    @GetMapping("/getEngineerList" )
    public R<List<EngineerVO>> getEngineerList(@RequestParam(value = "workOrderCategoryId") String workOrderCategoryId) {
        return R.ok(engineerService.getEngineerList(workOrderCategoryId));
    }

    /**
     * 配置工程师负责类别
     * @param responsibleCategoryConfigDTO      配置工程师负责类别
     * @return                                  Boolean
     */
    @ApiOperation(value = "配置工程师负责类别", notes = "配置工程师负责类别")
    @PostMapping("/responsibleCategoryConfig" )
    public R<Boolean> responsibleCategoryConfig(@RequestBody ResponsibleCategoryConfigDTO responsibleCategoryConfigDTO) {
        return R.ok(engineerService.responsibleCategoryConfig(responsibleCategoryConfigDTO));
    }

}
