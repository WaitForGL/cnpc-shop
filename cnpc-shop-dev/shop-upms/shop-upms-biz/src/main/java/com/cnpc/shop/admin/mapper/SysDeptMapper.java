package com.cnpc.shop.admin.mapper;

import com.baomidou.mybatisplus.annotation.SqlParser;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.vo.DeptInfoVO;
import com.cnpc.shop.admin.api.vo.SubmitDeptVO;
import com.cnpc.shop.admin.api.vo.SysDeptTopVO;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.MapKey;


import java.util.List;
import java.util.Map;

/**
 * <p>
 * 部门管理 Mapper 接口
 * </p>
 *
 * @author shop
 * @since 2018-01-20
 */
@Mapper
public interface SysDeptMapper extends ShopBaseMapper<SysDept> {

	@SqlParser(filter = true)
	List<SysDept> getDeptListById(@Param("deptId") Integer deptId);

	@SqlParser(filter = true)
	List<SysDept> getDeptListByDeptType();

	@SqlParser(filter = true)
	List<SysDept> getDeptListByDeptTypeTz();

	/**
	 * 获取部门列表
	 * @param deptIds
	 * @param tenantId
	 * @return
	 */
	@SqlParser(filter = true)
	List<SysDept> getDeptsByIds(@Param("deptIds") String deptIds, @Param("tenantId") Integer tenantId);

	/**
	 * 获取上级部门id
	 * @param parentName
	 * @param name
	 * @param tenantId
	 * @return
	 */
	Integer getParentIdByGroupName(@Param("parentName") String parentName, @Param("name") String name,@Param("tenantId") Integer tenantId);

    List<DeptInfoVO> getDeptInfoList(@Param("deptIdList") List<String> deptIdList);

	/**
	 * 根据id查询下面的子集
	 * @param deptId	初始部门id
	 * @return			子集
	 */
	List<SysDept> selectDept(@Param("deptId")String deptId);

	/**
	 * 获取当前提报单位的父子全名称【例如：上海分公司-招标一处】
	 *
	 * @param sysDept
	 * @return
	 */
	String getDeptFullPath(@Param("query") SysDept sysDept);

	/**
	 * 查询当前部门所属的指定层级部门
	 *
	 * @param sysDept
	 * @return
	 */
    SysDept getBelongBureauDept(SysDept sysDept);

	/**
	 * 查询当前部门下的所有部门（包括自己）
	 * @param deptId
	 * @return
	 */
	List<SysDept> getBelongBureauDeptBranchDept(Integer deptId);

	/**
	 * 查询当前部门所属的顶级部门
	 * @param deptIdList
	 * @return
	 */
	List<SysDeptTopVO> selectTopDeptName(@Param("deptIdList") List<Integer> deptIdList);

	@MapKey("deptId")
	List<Map<String, Object>> selectSubordinateDept(
			@Param("currentDeptId") Integer currentDeptId,
			@Param("excludedDeptIds") List<Integer> excludedDeptIds
	);

    List<SubmitDeptVO> selectSubmittingUnit(@Param("deptIds") List<Integer> deptIds);
}
