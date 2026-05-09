package com.cnpc.shop.admin.mapper;

import com.cnpc.shop.admin.api.entity.SysDeptRelation;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author shop
 * @since 2018-02-12
 */
@Mapper
public interface SysDeptRelationMapper extends ShopBaseMapper<SysDeptRelation> {

	/**
	 * 删除部门关系表数据
	 * @param id 部门ID
	 */
	void deleteDeptRelationsById(Integer id);

	/**
	 * 更改部分关系表数据
	 * @param deptRelation
	 */
	void updateDeptRelations(SysDeptRelation deptRelation);

}
