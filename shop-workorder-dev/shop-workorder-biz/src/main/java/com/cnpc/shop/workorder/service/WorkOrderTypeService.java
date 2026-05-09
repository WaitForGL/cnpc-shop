package com.cnpc.shop.workorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.workorder.dto.WorkOrderTypeDTO;
import com.cnpc.shop.workorder.entity.WorkOrderType;
import com.cnpc.shop.workorder.query.WorkOrderTypeQuery;
import com.cnpc.shop.workorder.vo.WorkOrderTypeVO;

import java.util.List;

/**
 * 工单类别表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
public interface WorkOrderTypeService extends IService<WorkOrderType> {


    /**
     * 分页查询
     * @param page  分页对象
     * @param query 查询条件
     * @return      分页列表
     */
    IPage<WorkOrderTypeVO> getWorkOrderTypePage(Page<WorkOrderType> page, WorkOrderTypeQuery query);

    /**
     * 新增工单类别表
     * @param workOrderTypeDTO  工单类别
     * @return Boolean
     */
    Boolean saveWorkOrderType(WorkOrderTypeDTO workOrderTypeDTO);

    /**
     * 获取一级类型
     * @param query 查询条件
     * @return      分页列表
     */
    List<WorkOrderTypeVO> getWorkOrderTypeParentList(WorkOrderTypeQuery query);

    /**
     * 修改工单类别表
     * @param workOrderTypeDTO 工单类别表
     * @return R
     */
    Boolean updateWorkOrderType(WorkOrderTypeDTO workOrderTypeDTO);

    /**
     * 通过id删除工单类别表
     * @param ids ids
     * @return R
     */
    Boolean deleteWorkOrderType(List<Long> ids);

    /**
     * 类别集合
     * @param query 查询条件
     * @return      类别集合
     */
    List<WorkOrderTypeVO> getWorkOrderTypeList(WorkOrderTypeQuery query);
}
