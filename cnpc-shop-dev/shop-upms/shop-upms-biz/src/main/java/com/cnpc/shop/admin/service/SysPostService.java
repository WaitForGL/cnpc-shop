package com.cnpc.shop.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.admin.api.dto.SysPostExportDTO;
import com.cnpc.shop.admin.api.entity.SysPost;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 岗位表
 *
 * @author yangmingquan
 * @date 2021-09-26 16:26:26
 */
public interface SysPostService extends IService<SysPost> {
	/**
	 * 岗位列表
	 *
	 * @param page
	 * @param SysPost
	 * @return {@link IPage}
	 */
	IPage getSysPostPage(Page page, SysPost SysPost);


	/**
	 * 根据岗位级别查询
	 *
	 * @param sysPost 岗位表
	 * @return
	 */
	List<SysPost> getSysPostList(String postIdentification);

	/**
	 * 获取详情信息
	 *
	 * @param id 主键
	 * @return InvestmentPlanReportVo
	 */
	SysPost getDetail(Long id);



	/**
	 * 获取岗位列表
	 *
	 * @param SysPost 查询信息
	 * @param tenantId 租户id
	 * @return List<AssetUsedLog>
	 */
	List<SysPost> getList(SysPost SysPost,Integer tenantId);


	/**
	 * 新增岗位信息
	 *
	 * @param sysPost 新增数据
	 */
	String insertSysPost(SysPost sysPost);

	/**
	 * 导出功能
	 *
	 */
	void sysPostExcelExport(HttpServletResponse response, SysPostExportDTO SysPostExportDTO);

	/**
	 * 逻辑删除
	 * @param id
	 * @return
	 */
	String updateSysPost(Long id);

	List<SysPost> getSysPostByUserName(String userName);
}
