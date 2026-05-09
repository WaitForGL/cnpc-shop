package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.dto.DepartmentMapDTO;
import com.cnpc.shop.purchaseorder.entity.DepartmentMap;
import com.cnpc.shop.purchaseorder.vo.DepartmentMapVO;

import java.util.List;

/**
 * 部门与编号关联表
 *
 * @author yangmingquan
 * @date 2025-05-23 14:00:11
 */
public interface DepartmentMapService extends IService<DepartmentMap> {

    /**
     * 获取关联分页
     * @param page 分页参数
     * @param query 查询参数
     * @return 关联对象分页
     */
    IPage<DepartmentMapVO> pageList(Page<DepartmentMap> page, DepartmentMap query);

    /**
     * 根据id获取详情
     * @param id 对象id
     * @return 关联对象
     */
    DepartmentMapVO getMapById(Long id);

    /**
     * 新增部门与编号关联表
     * @param departmentMapDTO 关联对象
     * @return 成功标识
     */
    Boolean saveMap(DepartmentMapDTO departmentMapDTO);

    /**
     * 修改部门与编号关联表
     * @param departmentMapDTO 关联对象
     * @return 成功标识
     */
    Boolean updateDepartmentMap(DepartmentMapDTO departmentMapDTO);

    /**
     * 获取地区公司信息(云梦泽)
     * @return 地区公司信息列表
     */
    List<DepartmentMap> getDepartmentMapList(List<Integer> deptIds);
}
