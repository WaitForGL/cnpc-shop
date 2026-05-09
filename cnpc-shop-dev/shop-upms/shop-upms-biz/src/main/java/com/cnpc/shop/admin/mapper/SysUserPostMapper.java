package com.cnpc.shop.admin.mapper;

import com.cnpc.shop.admin.api.entity.SysPost;
import com.cnpc.shop.admin.api.entity.SysUserPost;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 用户岗位表 Mapper 接口
 * </p>
 *
 * @author shop
 * @since 2017-10-29
 */
@Mapper
public interface SysUserPostMapper extends ShopBaseMapper<SysUserPost> {

	List<SysPost> listPostsByUserId(Integer userId);
}
