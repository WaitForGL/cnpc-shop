package com.cnpc.shop.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.SysPostExportDTO;
import com.cnpc.shop.admin.api.entity.SysPost;
import com.cnpc.shop.admin.service.SysPostService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.common.security.util.SecurityUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.SneakyThrows;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;


/**
 * 岗位表
 *
 * @author yangmingquan
 * @date 2021-09-26 16:26:26
 */
@RestController
@AllArgsConstructor
@RequestMapping("/syspost" )
@Api(value = "syspost", tags = "岗位表管理")
public class SysPostController {

    private final SysPostService sysPostService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param sysPost 岗位表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
   // @PreAuthorize("@pms.hasPermission('generator_syspost_view')" )
    public R getSysPostPage(Page page, SysPost sysPost) {
        return R.ok(sysPostService.getSysPostPage(page, sysPost));
    }


	/**
	 * 根据岗位级别查询
	 *
	 * @param postIdentification 岗位表
	 * @return
	 */
	@ApiOperation(value = "根据岗位级别查询", notes = "根据岗位级别查询")
	@GetMapping("/getSysPostLists/{postIdentification}" )
	@Inner
	// @PreAuthorize("@pms.hasPermission('generator_syspost_view')" )
	public R getSysPostList(@PathVariable String postIdentification) {
		return R.ok(sysPostService.getSysPostList(postIdentification));
	}

	/**
	 * 获取所有岗位
	 *
	 * @return 岗位列表
	 */
	@Inner
	@ApiOperation(value = "获取所有岗位", notes = "获取所有岗位")
	@GetMapping("/getAllSysPost/{tenantId}")
	public R<List<SysPost>> getAllSysPost(@PathVariable("tenantId") Integer tenantId) {
		return R.ok(this.sysPostService.getList(new SysPost(),tenantId));
	}


	/**
	 * 查询
	 *
	 * @param
	 * @return
	 */
	@ApiOperation(value = "岗位列表查询", notes = "岗位列表查询")
	@GetMapping("/getSysPostList")
	public R getSupplier(SysPost sysPost) {
		return R.ok(this.sysPostService.getList(sysPost, SecurityUtils.getUser().getTenantId()));
	}


    /**
     * 通过id查询岗位表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    //@PreAuthorize("@pms.hasPermission('generator_syspost_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(sysPostService.getDetail(id));
    }



    /**
     * 新增岗位表
     * @param sysPost 岗位表
     * @return R
     */
    @ApiOperation(value = "新增岗位表", notes = "新增岗位表")
    @SysLog("新增岗位表" )
    @PostMapping
   @PreAuthorize("@pms.hasPermission('sys_post_add')" )
    public R save(@RequestBody SysPost sysPost ) {
        return R.ok(sysPostService.insertSysPost(sysPost ));
    }

    /**
     * 修改岗位表
     * @param sysPost 岗位表
     * @return R
     */
    @ApiOperation(value = "修改岗位表", notes = "修改岗位表")
    @SysLog("修改岗位表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('sys_post_edit')" )
    public R updateById(@RequestBody SysPost sysPost) {
        return R.ok(sysPostService.updateById(sysPost));
    }

    /**
     * 通过id删除岗位表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除岗位表", notes = "通过id删除岗位表")
    @SysLog("通过id删除岗位表" )
    @DeleteMapping("/{id}" )
   	@PreAuthorize("@pms.hasPermission('sys_post_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(sysPostService.updateSysPost(id));
    }


	/**
	 * 导出列表
	 *
	 * @param
	 * @return R
	 */
	@ApiOperation(value = "导出", notes = "导出列表")
	@GetMapping("/supplierExcelExport")
	@SneakyThrows
	public void assetMaintainExcelExport(HttpServletResponse response, SysPostExportDTO supplierExportDTO) {
		this.sysPostService.sysPostExcelExport(response,supplierExportDTO);
	}

	/**
	 * 通过用户名称获取岗位信息
	 * @param userName 用户名
	 * @return List<SysPost>
	 */
	@ApiOperation(value = "通过用户名称获取岗位信息", notes = "通过用户名称获取岗位信息")
	@GetMapping("/getSysPostByUserName/{userName}")
	@Inner
	public R<List<SysPost>> getSysPostByUserName(@PathVariable("userName") String userName) {
		return R.ok(this.sysPostService.getSysPostByUserName(userName));
	}

	/**
	 * 通过ID获取岗位信息
	 * @param id
	 * @return
	 */
	@ApiModelProperty(value = "通过ID获取岗位信息", notes = "通过ID获取岗位信息")
	@GetMapping("/getPostInfoById/{id}")
	@Inner
	public R<SysPost> getPostInfoById(@PathVariable("id") Long id) {
		return R.ok(sysPostService.getDetail(id));
	}

}
