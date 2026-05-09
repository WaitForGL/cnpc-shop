package com.cnpc.shop.admin.mapper;

import com.baomidou.mybatisplus.annotation.SqlParser;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysUserQuited;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 用户离职表 Mapper 接口
 * </p>
 *
 * @author shop
 * @since 2017-10-29
 */
@Mapper
public interface SysUserQuitedMapper extends ShopBaseMapper<SysUserQuited> {

	@SqlParser(filter = true)
	IPage<SysUserQuited> getSysUserQuiteds(Page page, @Param("sysUserQuited") SysUserQuited sysUserQuited);
}
