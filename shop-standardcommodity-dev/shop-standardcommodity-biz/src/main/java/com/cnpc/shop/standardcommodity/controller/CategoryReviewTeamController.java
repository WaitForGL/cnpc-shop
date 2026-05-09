package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.standardcommodity.dto.CategoryReviewTeamDTO;
import com.cnpc.shop.standardcommodity.dto.CategoryReviewTeamUserLevelDTO;
import com.cnpc.shop.standardcommodity.dto.TeamLevelReviewAuthorityDTO;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeam;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeamUser;
import com.cnpc.shop.standardcommodity.service.CategoryReviewTeamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


/**
 * 采购品类审核组
 *
 * @author yangmingquan
 * @date 2025-10-12 12:02:02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/categoryReviewTeam")
@Api(value = "categoryReviewTeam", tags = "采购品类审核组管理")
public class CategoryReviewTeamController {

    private final CategoryReviewTeamService categoryReviewTeamService;

    /**
     * 分页查询
     *
     * @param page               分页对象
     * @param categoryReviewTeam 采购品类审核组
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<IPage<CategoryReviewTeamDTO>> getCategoryReviewTeamPage(Page<CategoryReviewTeam> page, CategoryReviewTeam categoryReviewTeam) {
        return R.ok(categoryReviewTeamService.getCategoryReviewTeamPage(page, categoryReviewTeam));
    }

    /**
     * 列表查询
     *
     * @param categoryReviewTeam 采购品类审核组
     * @return
     */
    @ApiOperation(value = "列表查询", notes = "列表查询")
    @GetMapping("/list")
    public R<List<CategoryReviewTeamDTO>> getCategoryReviewTeamList(CategoryReviewTeam categoryReviewTeam) {
        return R.ok(categoryReviewTeamService.getCategoryReviewTeamList(categoryReviewTeam));
    }

    /**
     * 保存购品类审核组
     *
     * @param categoryReviewTeamDTO 采购品类审核组
     * @return R
     */
    @ApiOperation(value = "保存购品类审核组", notes = "保存购品类审核组")
    @SysLog("保存购品类审核组")
    @PostMapping("/saveCategoryReviewTeam")
    public R<Boolean> saveCategoryReviewTeam(@RequestBody CategoryReviewTeamDTO categoryReviewTeamDTO) {
        return R.ok(categoryReviewTeamService.saveCategoryReviewTeam(categoryReviewTeamDTO));
    }

    /**
     * 通过id删除采购品类审核组
     *
     * @param categoryReviewTeam id
     * @return R
     */
    @ApiOperation(value = "通过id删除采购品类审核组", notes = "通过id删除采购品类审核组")
    @SysLog("通过id删除采购品类审核组")
    @PostMapping("/del")
    public R<Boolean> removeById(@RequestBody CategoryReviewTeam categoryReviewTeam) {
        if (ObjectUtils.isEmpty(categoryReviewTeam.getId())) {
            return R.failed("请选择要删除的数据！");
        }
        return R.ok(categoryReviewTeamService.del(categoryReviewTeam.getId()));
    }


    @Inner
    @ApiOperation(value = "获取已配置的A码大类", notes = "获取已配置的A码大类")
    @GetMapping("/queryCategoryReviewTeamCatCodes")
    public R<List<String>> queryCategoryReviewTeamCatCodes(@RequestParam("reviewTeamId") Long reviewTeamId) {
        return R.ok(categoryReviewTeamService.queryCategoryReviewTeamCatCodes(reviewTeamId));
    }

    @ApiOperation(value = "获取当前用户的审核权限", notes = "获取当前用户的审核权限")
    @GetMapping("/getUserReviewAuthority")
    public R<CategoryReviewTeamUser> getUserReviewAuthority() {
        return R.ok(categoryReviewTeamService.getUserReviewAuthority());
    }

    @ApiOperation(value = "获取当前用户的按钮文本", notes = "获取当前用户的按钮文本")
    @GetMapping("/getUserReviewButtonLabel")
    public R<CategoryReviewTeamUserLevelDTO> getUserReviewButtonLabel() {
        return R.ok(categoryReviewTeamService.getUserReviewButtonLabel());
    }
}
