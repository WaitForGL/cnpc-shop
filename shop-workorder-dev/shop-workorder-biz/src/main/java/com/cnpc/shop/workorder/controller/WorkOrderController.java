package com.cnpc.shop.workorder.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.workorder.dto.TransferRecordDTO;
import com.cnpc.shop.workorder.dto.WorkOrderDTO;
import com.cnpc.shop.workorder.dto.WorkOrderStatisticsDTO;
import com.cnpc.shop.workorder.entity.WorkOrder;
import com.cnpc.shop.workorder.entity.WorkOrderType;
import com.cnpc.shop.workorder.query.EvaluateWorkOrderQuery;
import com.cnpc.shop.workorder.query.OrderAuditQuery;
import com.cnpc.shop.workorder.query.WorkOrderQuery;
import com.cnpc.shop.workorder.service.WorkOrderService;
import com.cnpc.shop.workorder.service.WorkOrderTypeService;
import com.cnpc.shop.workorder.vo.WorkOrderStatisticsVO;
import com.cnpc.shop.workorder.vo.WorkOrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 工单表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@RestController
@AllArgsConstructor
@RequestMapping("/workOrder" )
@Api(value = "workOrder", tags = "工单表管理")
public class WorkOrderController {

    private final  WorkOrderService workOrderService;
    private final WorkOrderTypeService workOrderTypeService;

    /**
     * 工单分页查询
     * @param page      分页对象
     * @param query     工单表
     * @return          IPage<WorkOrderVO>
     */
    @ApiOperation(value = "工单分页查询", notes = "工单分页查询")
    @GetMapping("/workOrderPage" )
    public R<IPage<WorkOrderVO>> getWorkOrderPage(Page<WorkOrder> page, WorkOrderQuery query) {
        return R.ok(workOrderService.getWorkOrderPage(page,query));
    }

    /**
     * 根据工单Id查询工单详情
     * @param workOrderId     工单id
     * @return                WorkOrderVO
     */
    @ApiOperation(value = "根据工单Id查询工单详情", notes = "根据工单Id查询工单详情")
    @GetMapping("/getWorkOrderById" )
    public R<WorkOrderVO> getWorkOrderById(String workOrderId) {
        return R.ok(workOrderService.getWorkOrderById(workOrderId));
    }

    @ApiOperation(value = "工单分页查询(提报使用的分页列表,根据服务单类型进行区分查询)", notes = "工单分页查询(提报使用的分页列表,根据服务单类型进行区分查询)")
    @GetMapping("/workOrderPageByServiceOrderType" )
    public R<IPage<WorkOrderVO>> workOrderPageByServiceOrderType(Page<WorkOrder> page, WorkOrderQuery query) {
        return R.ok(workOrderService.workOrderPageByServiceOrderType(page,query));
    }

    /**
     * 工单统计
     *
     * @param workOrderStatisticsDTO 参数
     * @return WorkOrderStatisticsVO
     */
    @ApiOperation(value = "工单统计", notes = "工单统计")
    @GetMapping("/workOrderStatisticsByServiceOrderType")
    public R<WorkOrderStatisticsVO> workOrderStatisticsByServiceOrderType(WorkOrderStatisticsDTO workOrderStatisticsDTO) {
        return R.ok(workOrderService.workOrderStatisticsByServiceOrderType(workOrderStatisticsDTO));
    }

    /**
     * 工单统计
     *
     * @param workOrderStatisticsDTO 参数
     * @return WorkOrderStatisticsVO
     */
    @ApiOperation(value = "工单统计", notes = "工单统计")
    @GetMapping("/workOrderStatistics")
    public R<WorkOrderStatisticsVO> workOrderStatistics(WorkOrderStatisticsDTO workOrderStatisticsDTO) {
        return R.ok(workOrderService.workOrderStatistics(workOrderStatisticsDTO));
    }

    /**
     * 投诉单分页查询
     * @param page      分页对象
     * @param query     工单表
     * @return          IPage<WorkOrderVO>
     */
    @ApiOperation(value = "投诉单分页查询", notes = "投诉单分页查询")
    @GetMapping("/complaintOrderPage" )
    public R<IPage<WorkOrderVO>> complaintOrderPage(Page<WorkOrder> page, WorkOrderQuery query) {
        return R.ok(workOrderService.complaintOrderPage(page,query));
    }

    @ApiOperation(value = "查询当前用户聊天工单列表数量", notes = "查询当前用户聊天工单列表数量")
    @GetMapping("/queryChatWorkOrderListCount")
    public R<Map<String, Integer>> queryChatWorkOrderListCount(@RequestParam("orderType") String orderType) {
        Map<String, Integer> resultMap = new HashMap<>(16);
        resultMap.put("1", 0);
        resultMap.put("2", 0);
        resultMap.put("3", 0);
        resultMap.put("全部", 0);
        WorkOrderQuery query = new WorkOrderQuery();
        query.setOrderType(orderType);
        List<WorkOrderVO> workOrders = workOrderService.queryChatWorkOrderList(query);
        workOrders.forEach(o -> {
            if (StringUtils.isBlank(o.getUrgency())) {
                resultMap.put("全部", resultMap.get("全部") + 1);
            } else {
                switch (o.getUrgency()) {
                    case "1":
                        resultMap.put("1",  resultMap.get("1") + 1);
                        resultMap.put("全部", resultMap.get("全部") + 1);
                        break;
                    case "2":
                        resultMap.put("2",  resultMap.get("2") + 1);
                        resultMap.put("全部", resultMap.get("全部") + 1);
                        break;
                    case "3":
                        resultMap.put("3",  resultMap.get("3") + 1);
                        resultMap.put("全部", resultMap.get("全部") + 1);
                        break;
                    default:
                        resultMap.put("全部", resultMap.get("全部") + 1);
                }
            }
        });
        return R.ok(resultMap);
    }

    @ApiOperation(value = "查询当前用户聊天工单列表", notes = "查询当前用户聊天工单列表")
    @GetMapping("/queryChatWorkOrderList")
    public R<List<WorkOrderVO>> queryChatWorkOrderList(WorkOrderQuery query) {
        return R.ok(workOrderService.queryChatWorkOrderList(query));
    }

    /**
     * 新增工单表
     * @param workOrderDTO 工单表
     * @return R
     */
    @ApiOperation(value = "新增工单表", notes = "新增工单表")
    @SysLog("新增工单表" )
    @PostMapping("/saveWorkOrder")
    public R<Boolean> saveWorkOrder(@RequestBody WorkOrderDTO workOrderDTO) {
        return R.ok(workOrderService.saveWorkOrder(workOrderDTO));
    }

    @ApiOperation(value = "删除工单", notes = "删除工单")
    @SysLog("删除工单")
    @PostMapping("/del")
    public R<Boolean> del(@RequestBody WorkOrder workOrder) {
        if (ObjectUtils.isEmpty(workOrder.getId())) {
            return R.failed("请选择要删除的数据！");
        }
        return R.ok(workOrderService.del(workOrder.getId()));
    }

    /**
     * 认领工单
     * @param workOrderId 工单id
     * @return R
     */
    @ApiOperation(value = "认领工单", notes = "认领工单")
    @SysLog("认领工单" )
    @PostMapping("/claimWorkOrder")
    public R<Boolean> claimWorkOrder(String workOrderId) {
        return R.ok(workOrderService.claimWorkOrder(workOrderId));
    }

    /**
     * 转单
     * @param transferRecordDTO     转单信息
     * @return R
     */
    @ApiOperation(value = "转单", notes = "转单")
    @SysLog("转单" )
    @PostMapping("/transferOrder")
    public R<Boolean> transferOrder(@RequestBody TransferRecordDTO transferRecordDTO) {
        return R.ok(workOrderService.transferOrder(transferRecordDTO));
    }

    /**
     * 获得当前用户参与的所有工单
     * @return          WorkOrderStatisticsVO
     */
    @ApiOperation(value = "获得当前用户参与的所有工单", notes = "获得当前用户参与的所有工单")
    @GetMapping("/getParticipatedWorkOrders" )
    public R<List<WorkOrderVO>> getParticipatedWorkOrders() {
        return R.ok(workOrderService.getParticipatedWorkOrders());
    }

    @ApiOperation(value = "局级单位审核投诉单", notes = "局级单位审核投诉单")
    @PostMapping("/auditComplaintOrder")
    public R<Boolean> auditComplaintOrder(@RequestBody OrderAuditQuery orderAuditQuery) {
        if (ObjectUtils.isEmpty(orderAuditQuery.getWorkOrderId())) {
            return R.failed("请选择要审核的投诉单");
        }
        return R.ok(workOrderService.auditComplaintOrder(orderAuditQuery));
    }

    @ApiOperation(value = "评价工单", notes = "评价工单")
    @PostMapping("/evaluateWorkOrder")
    public R<Boolean> evaluateWorkOrder(@Valid @RequestBody EvaluateWorkOrderQuery orderAuditQuery) {
        return R.ok(workOrderService.evaluateWorkOrder(orderAuditQuery));
    }

    /**
     * 投诉单客户确认已解决，关闭投诉单
     * @param ids 投诉单ids
     * @return
     */
    @ApiOperation(value = "投诉单客户确认已解决，关闭投诉单", notes = "投诉单客户确认已解决，关闭投诉单")
    @PostMapping("/complaintOrderCustomerClose")
    public R<Boolean> complaintOrderCustomerClose(@RequestBody List<Long> ids) {
        return R.ok(workOrderService.complaintOrderCustomerClose(ids));
    }

    @ApiOperation(value = "查询工单是否可转单", notes = "查询工单是否可转单")
    @GetMapping("/isTransferComplaint" )
    public R<Boolean> isTransferComplaint(@RequestParam("workOrderId") Long workOrderId) {
        WorkOrder order = workOrderService.getById(workOrderId);
        if (ObjectUtils.isEmpty(order)) {
            return R.ok(Boolean.FALSE);
        }
        Long workOrderTypeId = order.getWorkOrderTypeId();
        if (ObjectUtils.isEmpty(workOrderTypeId)) {
            return R.ok(Boolean.FALSE);
        }
        WorkOrderType workOrderType = workOrderTypeService.getById(workOrderTypeId);
        if (ObjectUtils.isEmpty(workOrderType)) {
            return R.ok(Boolean.FALSE);
        }
        String isTransferableComplaint = workOrderType.getIsTransferableComplaint();
        if ("1".equals(isTransferableComplaint)) {
            return R.ok(Boolean.TRUE);
        } else {
            return R.ok(Boolean.FALSE);
        }
    }
}