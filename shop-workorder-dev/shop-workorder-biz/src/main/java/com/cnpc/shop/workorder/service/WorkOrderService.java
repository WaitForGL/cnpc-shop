package com.cnpc.shop.workorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.workorder.dto.TransferRecordDTO;
import com.cnpc.shop.workorder.dto.WorkOrderDTO;
import com.cnpc.shop.workorder.dto.WorkOrderStatisticsDTO;
import com.cnpc.shop.workorder.entity.WorkOrder;
import com.cnpc.shop.workorder.query.EvaluateWorkOrderQuery;
import com.cnpc.shop.workorder.query.OrderAuditQuery;
import com.cnpc.shop.workorder.query.WorkOrderQuery;
import com.cnpc.shop.workorder.vo.WorkOrderStatisticsVO;
import com.cnpc.shop.workorder.vo.WorkOrderVO;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

/**
 * 工单表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
public interface WorkOrderService extends IService<WorkOrder> {

    /**
     * 分页查询
     * @param page      分页对象
     * @param query     工单表
     * @return          IPage<WorkOrderVO>
     */
    IPage<WorkOrderVO> getWorkOrderPage(Page<WorkOrder> page, WorkOrderQuery query);

    /**
     * 新增工单表
     * @param workOrderDTO 工单表
     * @return R
     */
    Boolean saveWorkOrder(WorkOrderDTO workOrderDTO);

    /**
     * 认领工单
     * @param workOrderId 工单id
     * @return R
     */
    Boolean claimWorkOrder(String workOrderId);

    /**
     * 转单
     * @param transferRecordDTO     转单信息
     * @return R
     */
    Boolean transferOrder(TransferRecordDTO transferRecordDTO);

    /**
     * 工单统计
     * @param workOrderStatisticsDTO    参数
     * @return          WorkOrderStatisticsVO
     */
    WorkOrderStatisticsVO workOrderStatistics(WorkOrderStatisticsDTO workOrderStatisticsDTO);

    /**
     * 工单统计，服务单类型区分
     * @param workOrderStatisticsDTO
     * @return
     */
    WorkOrderStatisticsVO workOrderStatisticsByServiceOrderType(WorkOrderStatisticsDTO workOrderStatisticsDTO);

    /**
     * 获得当前用户参与的所有工单
     * @return          WorkOrderStatisticsVO
     */
    List<WorkOrderVO> getParticipatedWorkOrders();


    /**
     * 查询工单信息
     * @param query 查询条件
     * @return      工单信息
     */
    List<WorkOrderVO> queryChatWorkOrderList(WorkOrderQuery query);

    /**
     * 局级单位审核投诉单
     * @param orderAuditQuery   查询参数
     * @return                  权限判断
     */
    Boolean auditComplaintOrder(OrderAuditQuery orderAuditQuery);

    /**
     * 分页获取工单信息
     * @param page      分页参数
     * @param query     查询条件
     * @return          返回
     */
    IPage<WorkOrderVO> complaintOrderPage(Page<WorkOrder> page, WorkOrderQuery query);

    /**
     * 评价工单
     * @param orderAuditQuery   查询条件
     * @return                  Boolean
     */
    Boolean evaluateWorkOrder(@Valid EvaluateWorkOrderQuery orderAuditQuery);

    /**
     * 删除单
     * @param id    id
     * @return      Boolean
     */
    Boolean del(Long id);

    /**
     * 转正式投诉单(定时任务判断已过五个工作日，则修改投诉单为正式投诉单)
     * @param comparisonDate 当前日期的前五个工作日
     */
    void transferFormalComplaint(LocalDate comparisonDate);

    /**
     * 投诉单客户确认已解决，关闭投诉单
     * @param ids
     * @return
     */
    Boolean complaintOrderCustomerClose(List<Long> ids);

    /**
     * 工单分页查询(提报使用的分页列表,根据服务单类型进行区分查询)
     * @param page
     * @param query
     * @return
     */
    IPage<WorkOrderVO> workOrderPageByServiceOrderType(Page<WorkOrder> page, WorkOrderQuery query);

    /**
     * 提报问题解决完成，发起让用户确认时，如果用户没有确认2个工作日系统自动确认
     */
    void workOrderSystemAutoConfirm();


    /**
     * 根据工单Id查询工单详情
     * @param workOrderId     工单id
     * @return                WorkOrderVO
     */
    WorkOrderVO getWorkOrderById(String workOrderId);
}
