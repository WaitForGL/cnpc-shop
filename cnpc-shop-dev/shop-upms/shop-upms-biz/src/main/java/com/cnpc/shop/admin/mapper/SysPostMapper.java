package com.cnpc.shop.admin.mapper;

import com.baomidou.mybatisplus.annotation.SqlParser;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.SysPostExportDTO;
import com.cnpc.shop.admin.api.entity.SysPost;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.common.data.datascope.DataScope;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 岗位表
 *
 * @author yangmingquan
 * @date 2021-09-26 16:26:26
 */
@Mapper
public interface SysPostMapper extends ShopBaseMapper<SysPost> {
	/**
	 * 岗位列表
	 *
	 * @param page
	 * @param sysPost
	 * @param tenantId
	 * @param dataScope
	 * @return {@link IPage}
	 */
	@SqlParser(filter = true)
	IPage<SysPost> getSysPostPage(Page page, @Param("sysPost") SysPost sysPost, @Param("tenantId") String tenantId, DataScope dataScope);

	/**
	 * 获取岗位列表
	 *
	 * @param sysPost 查询信息
	 * @return List<SysPost>
	 */
	List<SysPost> getList(@Param("sysPost") SysPost sysPost, @Param("tenantId") String tenantId);

	List<SysPost> getListByPostName(@Param("sysPost") SysPost sysPost, @Param("tenantId") String tenantId);



	/**
	 * 岗位导出列表
	 * @param SysPostExportDTO
	 * @return {@link List< SysPost >}
	 */
	@SqlParser(filter = true)
	List<SysPostExportDTO> qrySysPostExcelLists(@Param("sysPost")SysPostExportDTO SysPostExportDTO);

	/**
	 * 通过用户名获取岗位信息
	 * @param userName 用户名
	 * @return List<SysPost>
	 */
	List<SysPost> getSysPostByUserName(@Param("userName") String userName);


	/**
	 * 逻辑删除
	 * @param id
	 * @return
	 */
	int updateSysPost(Long id);
}
