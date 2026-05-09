package com.cnpc.shop.workorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.entity.SysRole;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.admin.api.query.UserDeptQuery;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.workorder.constant.RoleConstant;
import com.cnpc.shop.workorder.constant.WorkOrderConstant;
import com.cnpc.shop.workorder.dto.*;
import com.cnpc.shop.workorder.entity.*;
import com.cnpc.shop.workorder.enums.OrderTypeEnum;
import com.cnpc.shop.workorder.enums.ReadStatusEnum;
import com.cnpc.shop.workorder.enums.WorkOrderStatusEnum;
import com.cnpc.shop.workorder.mapper.TransferRecordMapper;
import com.cnpc.shop.workorder.mapper.WorkOrderMapper;
import com.cnpc.shop.workorder.mapper.WorkOrderTypeMapper;
import com.cnpc.shop.workorder.query.EvaluateWorkOrderQuery;
import com.cnpc.shop.workorder.query.OrderAuditQuery;
import com.cnpc.shop.workorder.query.WorkOrderQuery;
import com.cnpc.shop.workorder.service.*;
import com.cnpc.shop.workorder.util.MyUtil;
import com.cnpc.shop.workorder.util.SendMqUtil;
import com.cnpc.shop.workorder.vo.WorkOrderStatisticsVO;
import com.cnpc.shop.workorder.vo.WorkOrderVO;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 工单表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Service
@AllArgsConstructor
public class WorkOrderServiceImpl extends ServiceImpl<WorkOrderMapper, WorkOrder> implements WorkOrderService {

    /**
     * 角色
     */
    private final RemoteRoleService remoteRoleService;

    /**
     * 工单记录
     */
    private final WorkOrderFlowLogService workOrderFlowLogService;

    /**
     * 转单记录
     */
    private final TransferRecordMapper transferRecordMapper;

    private final WorkOrderChatService workOrderChatService;

    private final RemoteDeptService remoteDeptService;

    private final WorkOrderTypeMapper workOrderTypeMapper;

    private final EngineerService engineerService;

    private final WorkOrderChatService chatService;

    private final SimpMessagingTemplate messagingTemplate;

    private final RemoteUserService remoteUserService;

    private final HolidaysService holidaysService;
    private final WorkOrderChatRecordService workOrderChatRecordService;

    private final RemoteDictService remoteDictService;

    private final WorkOrderPurchaseOrderService workOrderPurchaseOrderService;

    /**
     * 分页查询
     *
     * @param page  分页对象
     * @param query 工单表
     * @return IPage<WorkOrderVO>
     */
    @Override
    public IPage<WorkOrderVO> getWorkOrderPage(Page<WorkOrder> page, WorkOrderQuery query) {

        //获取当前登录人的角色
        List<String> roleCodes = getRoleCodes();
        String username = SecurityUtils.getUser().getUsername();
        List<Long> categoryIds = new ArrayList<>();
        LambdaQueryWrapper<WorkOrder> wrapper = Wrappers.<WorkOrder>lambdaQuery()
                .eq(WorkOrder::getOrderType, "1")
                .like(StringUtils.isNotBlank(query.getWorkOrderCode()), WorkOrder::getWorkOrderCode, query.getWorkOrderCode())
                .eq(StringUtils.isNotBlank(query.getWorkOrderStatus()), WorkOrder::getWorkOrderStatus, query.getWorkOrderStatus())
                .eq(StringUtils.isNotBlank(query.getUrgency()), WorkOrder::getUrgency, query.getUrgency())
                .orderByDesc(WorkOrder::getCreatedTime);
        // 工单管理员：查看所有工单
        if (roleCodes.contains(RoleConstant.CUS_ADMIN)) {
        }
        // 电商采购专员只能看自己创建的
        else if (roleCodes.contains(RoleConstant.DEMAND_REPORTER)) {
            wrapper.eq(WorkOrder::getCreatedBy, username);
        } else {
            // 即是工单客服，又是工单部门管理员
            if (roleCodes.contains(RoleConstant.CUSTOMER_SERVICE) && roleCodes.contains(RoleConstant.CUS_DEPT_ADMIN)) {
                // 查看所在部门下所有用户认领的工单
                Integer deptId = SecurityUtils.getUser().getDeptId();
                // 获取部门下的所有用户
                UserDeptQuery userDeptQuery = new UserDeptQuery();
                userDeptQuery.setDeptIdList(new ArrayList<Integer>() {{
                    add(deptId);
                }});
                List<SysUser> sysUserList = remoteUserService.listUserByDeptIds(userDeptQuery, SecurityConstants.FROM_IN).getData();
                // 和 未分配的自己类别的工单
                Engineer engineer = engineerService.getOne(Wrappers.<Engineer>lambdaQuery()
                        .eq(Engineer::getUsername, username)
                );
                if (ObjectUtils.isNotEmpty(engineer)) {
                    String workOrderCategoryId = engineer.getWorkOrderCategoryId();
                    if (StringUtils.isNotBlank(workOrderCategoryId)) {
                        categoryIds = Arrays.stream(workOrderCategoryId.split(",")).map(Long::valueOf).collect(Collectors.toList());
                    }
                }
                // 全都不为空，查看所在部门下所有用户认领的工单 或 未分配的自己类别的工单
                if (CollectionUtils.isNotEmpty(sysUserList) && CollectionUtils.isNotEmpty(categoryIds)) {
                    List<String> userNames = sysUserList.stream().map(SysUser::getUsername).collect(Collectors.toList());
                    List<Long> finalCategoryIds = categoryIds;
                    wrapper.and(o ->
                            o.in(WorkOrder::getEngineerUsername, userNames)
                                    .or()
                                    .nested(o1 ->
                                            o1.in(WorkOrder::getWorkOrderTypeId, finalCategoryIds)
                                                    .isNull(WorkOrder::getEngineerUsername))
                    );
                } else {
                    if (CollectionUtils.isNotEmpty(sysUserList)) {
                        List<String> userNames = sysUserList.stream().map(SysUser::getUsername).collect(Collectors.toList());
                        wrapper.in(WorkOrder::getEngineerUsername, userNames);
                    } else if (CollectionUtils.isNotEmpty(categoryIds)) {
                        wrapper.in(WorkOrder::getWorkOrderTypeId, categoryIds)
                                .isNull(WorkOrder::getEngineerUsername);
                    } else {
                        return new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
                    }
                }

            } else if (roleCodes.contains(RoleConstant.CUSTOMER_SERVICE)) {
                // 工单客服只能看到未分配的自己的类别的订单，和分配给自己的
                Engineer engineer = engineerService.getOne(Wrappers.<Engineer>lambdaQuery()
                        .eq(Engineer::getUsername, username)
                );
                if (ObjectUtils.isNotEmpty(engineer)) {
                    String workOrderCategoryId = engineer.getWorkOrderCategoryId();
                    if (StringUtils.isNotBlank(workOrderCategoryId)) {
                        categoryIds = Arrays.stream(workOrderCategoryId.split(",")).map(Long::valueOf).collect(Collectors.toList());
                    }
                }
                if (CollectionUtils.isNotEmpty(categoryIds)) {
                    wrapper.in(WorkOrder::getWorkOrderTypeId, categoryIds);
                } else {
                    return new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
                }
                wrapper.and(o ->
                        o.isNull(WorkOrder::getEngineerUsername)
                                .or()
                                .eq(WorkOrder::getEngineerUsername, username)
                );
            } else if (roleCodes.contains(RoleConstant.CUS_DEPT_ADMIN)) {
                // 只是工单部门管理员：查看当前用户所在部门下的客服认领的工单
                Integer deptId = SecurityUtils.getUser().getDeptId();
                // 获取部门下的所有用户
                UserDeptQuery userDeptQuery = new UserDeptQuery();
                userDeptQuery.setDeptIdList(new ArrayList<Integer>() {{
                    add(deptId);
                }});
                List<SysUser> sysUserList = remoteUserService.listUserByDeptIds(userDeptQuery, SecurityConstants.FROM_IN).getData();
                if (CollectionUtils.isNotEmpty(sysUserList)) {
                    List<String> userNames = sysUserList.stream().map(SysUser::getUsername).collect(Collectors.toList());
                    wrapper.in(WorkOrder::getEngineerUsername, userNames);
                }
            } else {
                // 其他角色无数据
                return new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
            }
        }
        //是否只查询可转投诉的服务单
        if ("1".equals(query.getConvertibleForComplaint())) {
            wrapper.ne(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.CLOSED.getCode());
            List<WorkOrderType> workOrderTypes = workOrderTypeMapper.selectList(Wrappers.<WorkOrderType>lambdaQuery()
                    .eq(WorkOrderType::getStatus, "1")
                    .eq(WorkOrderType::getIsTransferableComplaint, "1")
                    .select(WorkOrderType::getId)
            );
            if (CollectionUtils.isNotEmpty(workOrderTypes)) {
                List<Long> workOrderTypeIds = workOrderTypes.stream().map(WorkOrderType::getId).collect(Collectors.toList());
                wrapper.in(WorkOrder::getWorkOrderTypeId, workOrderTypeIds);
            }
        }
        Page<WorkOrder> workOrderPage = this.page(page, wrapper);
        List<WorkOrder> records = workOrderPage.getRecords();
        //获取返回值
        if (CollectionUtils.isEmpty(records)) {
            return new Page<>(workOrderPage.getCurrent(), workOrderPage.getSize(), workOrderPage.getTotal());
        }
        //提取创建人
        String createBy = records.stream().map(WorkOrder::getCreatedBy).distinct().collect(Collectors.joining(","));

        //提取关联工程师
        String engineerUsername = records.stream()
                .filter(entry -> entry.getEngineerUsername() != null && !entry.getEngineerUsername().isEmpty())
                .map(WorkOrder::getEngineerUsername)
                .distinct()
                .collect(Collectors.joining(","));
        Map<String, SysUser> engineerMap = new HashMap<>();
        //远程调用获得创建人姓名集
        Map<String, SysUser> createMap = remoteUserService.getUserByUsernames(createBy, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
        List<String> engineerNameList = records.stream().filter(entry -> entry.getEngineerUsername() != null && !entry.getEngineerUsername().isEmpty()).distinct().map(WorkOrder::getEngineerUsername).collect(Collectors.toList());
        Map<String, String> customerServiceNamesMap = engineerService.getCustomerServiceNamesByUserNames(engineerNameList);
        //远程调用获得更新人姓名集
        if (StringUtils.isNotBlank(engineerUsername)) {
            engineerMap = remoteUserService.getUserByUsernames(engineerUsername, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
        }
        //提取工单类型id
        List<Long> wordOrderTypeIds = records.stream().map(WorkOrder::getWorkOrderTypeId).collect(Collectors.toList());
        List<WorkOrderType> workOrderTypes = workOrderTypeMapper.selectList(Wrappers.<WorkOrderType>lambdaQuery()
                .in(WorkOrderType::getId, wordOrderTypeIds)
        );
        // 根据 id 分组，每个 id 对应一个 WorkOrderType 对象
        Map<Long, WorkOrderType> groupedWorkOrderTypes = new HashMap<>(16);
        if (CollUtil.isNotEmpty(workOrderTypes)) {
            groupedWorkOrderTypes = workOrderTypes.stream()
                    .collect(Collectors.toMap(WorkOrderType::getId, workOrderType -> workOrderType, (existing, replacement) -> existing));
        }
        Map<Long, WorkOrderType> finalGroupedWorkOrderTypes = groupedWorkOrderTypes;
        Map<String, SysUser> finalEngineerMap = engineerMap;
        List<Long> finalCategoryIds1 = categoryIds;
        return workOrderPage.convert(entity -> {
            WorkOrderVO workOrderVO = new WorkOrderVO();
            BeanUtil.copyProperties(entity, workOrderVO);
            //设置创建人更新人
            setFullName(createMap, finalEngineerMap, entity, workOrderVO);
            // 设置客服名称
            if (customerServiceNamesMap.containsKey(workOrderVO.getEngineerUsername())) {
                workOrderVO.setEngineerUserFullName(customerServiceNamesMap.get(workOrderVO.getEngineerUsername()));
            }
            WorkOrderType workOrderType = finalGroupedWorkOrderTypes.get(entity.getWorkOrderTypeId());
            if (workOrderType != null) {
                workOrderVO.setIsTransferableComplaint(workOrderType.getIsTransferableComplaint());
            }
            // 设置onlyViewFlag是否只是管理员查看标识
            if (roleCodes.contains(RoleConstant.CUS_ADMIN) || roleCodes.contains(RoleConstant.CUS_DEPT_ADMIN)) {
                // 如果有工单管理员或工单部门管理员，则判断数据中，负责人不是当前用户，或者负责人为空，但是类别没有自己类别的，设置为只能查看
                if (ObjectUtils.isNotEmpty(workOrderVO.getEngineerUsername()) && !username.equals(workOrderVO.getEngineerUsername())) {
                    workOrderVO.setOnlyViewFlag("1");
                }
                if (ObjectUtils.isEmpty(workOrderVO.getEngineerUsername()) && !finalCategoryIds1.contains(workOrderVO.getWorkOrderTypeId())) {
                    workOrderVO.setOnlyViewFlag("1");
                }
            }
            return workOrderVO;
        });
    }

    /**
     * 根据工单Id查询工单详情
     *
     * @param workOrderId 工单id
     * @return WorkOrderVO
     */
    @Override
    public WorkOrderVO getWorkOrderById(String workOrderId) {

        //根据id查询工单信息
        WorkOrder workOrder = this.getById(workOrderId);
        //校验工单
        if (BeanUtil.isEmpty(workOrder)) {
            throw new ValidateCodeException("工单不存在请重试!!!");
        }
        //工程师信息map
        Map<String, SysUser> engineerMap = new HashMap<>();
        //获得创建人姓名集
        Map<String, SysUser> createMap = remoteUserService.getUserByUsernames(workOrder.getCreatedBy(), SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
        //远程调用获得工程师姓名
        if (StringUtils.isNotBlank(workOrder.getEngineerUsername())) {
            engineerMap = remoteUserService.getUserByUsernames(workOrder.getEngineerUsername(), SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
        }
        //根据工单类型查询工单类型信息
        WorkOrderType workOrderType = workOrderTypeMapper.selectById(workOrder.getWorkOrderTypeId());
        //创建返回vo
        WorkOrderVO workOrderVO = new WorkOrderVO();
        //属性复制
        BeanUtil.copyProperties(workOrder, workOrderVO);
        if (ObjectUtils.isNotEmpty(workOrder.getAssociationOrderId())) {
            WorkOrderVO workOrderVO1 = new WorkOrderVO();
            WorkOrder workOrder1 = this.getById(workOrder.getAssociationOrderId());
            BeanUtil.copyProperties(workOrder1, workOrderVO1);
            workOrderVO.setAssociationOrder(workOrderVO1);
        }
        setFullName(createMap, engineerMap, workOrder, workOrderVO);
        if (workOrderType != null) {
            workOrderVO.setIsTransferableComplaint(workOrderType.getIsTransferableComplaint());
        }
        return workOrderVO;
    }


    /**
     * 新增工单表
     *
     * @param workOrderDTO 工单表
     * @return R
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveWorkOrder(WorkOrderDTO workOrderDTO) {
        if ("1".equals(workOrderDTO.getOrderType())) {
            String serviceOrderType = workOrderDTO.getServiceOrderType();
            if (StringUtils.isBlank(serviceOrderType)) {
                throw new ValidateCodeException("服务单类型不能为空！");
            }
            List<SysDictItem> data = remoteDictService.getDictByTypeFromIn(WorkOrderConstant.SERVICE_ORDER_TYPE_DICT, SecurityConstants.FROM_IN).getData();
            if (CollectionUtils.isEmpty(data)) {
                throw new ValidateCodeException("未配置服务单类型数据字典！");
            }
            List<SysDictItem> dataItems = data.stream().filter(o -> serviceOrderType.equals(o.getValue())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(dataItems)) {
                throw new ValidateCodeException("服务单类型未匹配成功！");
            }
            String typeName = dataItems.get(0).getLabel();
            // 根据typeName 查询 typeId
            WorkOrderType type = workOrderTypeMapper.selectOne(Wrappers.<WorkOrderType>lambdaQuery()
                    .eq(WorkOrderType::getTypeName, typeName)
                    .last("limit 1")
            );
            if (ObjectUtils.isEmpty(type)) {
                throw new ValidateCodeException("服务单类别匹配失败，请检查服务单类别名称是否正确");
            }
            workOrderDTO.setWorkOrderTypeId(type.getId());
        }
        WorkOrder workOrder = new WorkOrder();
        WorkOrderFlowLogDTO workOrderFlowLogDTO = new WorkOrderFlowLogDTO();
        // 单号
        String no = "";
        for (int i = 0; i < 5; i++) {
            if (WorkOrderConstant.WORK_ORDER_PROBLEM.equals(workOrderDTO.getOrderType())) {
                no = "Q" + MyUtil.generateNo();
            } else if (WorkOrderConstant.WORK_ORDER_COMPLAINT.equals(workOrderDTO.getOrderType())) {
                no = "T" + MyUtil.generateNo();
            } else {
                throw new ValidateCodeException("工单类型有误！");
            }
            int count = this.count(Wrappers.<WorkOrder>lambdaQuery()
                    .eq(WorkOrder::getWorkOrderCode, no)
            );
            if (count == 0) {
                break;
            }
            if (count > 0 && i == 4) {
                throw new ValidateCodeException("订单号尝试多次后均已重复，创建失败！");
            }
        }
        //属性复制
        BeanUtil.copyProperties(workOrderDTO, workOrder);
        if (ObjectUtils.isNotEmpty(workOrderDTO.getWorkOrderTypeId())) {
            // 设置分类名称
            WorkOrderType workOrderType = workOrderTypeMapper.selectById(workOrderDTO.getWorkOrderTypeId());
            StringBuilder sb = new StringBuilder();
            if (ObjectUtils.isNotEmpty(workOrderType)) {
                if (ObjectUtils.isNotEmpty(workOrderType.getParentId())) {
                    WorkOrderType workOrderType1 = workOrderTypeMapper.selectById(workOrderType.getParentId());
                    if (ObjectUtils.isNotEmpty(workOrderType1) && StringUtils.isNotBlank(workOrderType1.getTypeName())) {
                        sb.append(workOrderType1.getTypeName());
                    }
                }
                if (StringUtils.isNotBlank(workOrderType.getTypeName())) {
                    sb.append("/").append(workOrderType.getTypeName());
                }
            }
            if (ObjectUtils.isNotEmpty(sb)) {
                if (sb.length() > 0 && sb.charAt(0) == '/') {
                    sb.deleteCharAt(0); // 删除第一个字符
                }
                workOrder.setWorkOrderTypeName(sb.toString());
            }
            workOrder.setCustomerWorkOrderTypeName(workOrder.getWorkOrderTypeName());
            workOrder.setCustomerWorkOrderTypeId(workOrder.getWorkOrderTypeId());
        }
        //判断是投诉还是工单问题
        if (WorkOrderConstant.WORK_ORDER_PROBLEM.equals(workOrderDTO.getOrderType())) {
            //问题初始化状态为待处理
            workOrder.setWorkOrderStatus("3");
            workOrderFlowLogDTO.setOperation("创建问题工单");
        }
        //判断是投诉还是工单问题
        if (WorkOrderConstant.WORK_ORDER_COMPLAINT.equals(workOrderDTO.getOrderType())) {
            //投诉初始化状态为审核
            workOrder.setWorkOrderStatus("1");
            workOrderFlowLogDTO.setOperation("创建投诉工单");
            // 处理原工单状态修改为关闭
            if (ObjectUtils.isNotEmpty(workOrderDTO.getAssociationOrderId())) {
                //判断工单类型是否可转投诉
                WorkOrder associationWorkOrder = this.getById(workOrderDTO.getAssociationOrderId());
                //根据关联工单类型id判断该工单是否可转投诉
                WorkOrderType workOrderType = workOrderTypeMapper.selectById(associationWorkOrder.getWorkOrderTypeId());
                if (WorkOrderConstant.CANNOT_TRANSFER.equals(workOrderType.getIsTransferableComplaint())) {
                    throw new ValidateCodeException("该工单不可转投诉");
                }
                this.update(Wrappers.<WorkOrder>lambdaUpdate()
                        .eq(WorkOrder::getId, workOrderDTO.getAssociationOrderId())
                        .set(WorkOrder::getWorkOrderStatus, "-1")
                        .set(WorkOrder::getReasonForCustomsClearance, "已转投诉单：[" + no + "]")
                );
                WorkOrderFlowLogDTO flowLogDTO = new WorkOrderFlowLogDTO();
                flowLogDTO.setWorkOrderId(workOrderDTO.getAssociationOrderId());
                //操作人
                flowLogDTO.setOperator(SecurityUtils.getUser().getUsername());
                //记录工单操作记录
                flowLogDTO.setWorkOrderStatus(workOrder.getWorkOrderStatus());
                flowLogDTO.setOperation("已转投诉单：[" + no + "],现已关闭");
                workOrderFlowLogService.saveWorkOrderFlowLog(flowLogDTO);
            }
        }
        // 附件处理
        List<AnnexDTO> annexList = workOrderDTO.getAnnexList();
        if (CollectionUtils.isNotEmpty(annexList)) {
            List<String> names = annexList.stream().map(AnnexDTO::getAnnexName).collect(Collectors.toList());
            List<String> urls = annexList.stream().map(AnnexDTO::getAnnexUrl).collect(Collectors.toList());
            String annexNames = String.join(",", names);
            String annexUrls = String.join(",", urls);
            workOrder.setAnnexName(annexNames);
            workOrder.setAnnexUrl(annexUrls);
        }
        // 工单编号
        workOrder.setWorkOrderCode(no);
        //新增
        this.save(workOrder);
        // 订单催单、发货有误、货品质量、售后服务、商品服务、我要投诉 必填，其他选填
        if ("2".equals(workOrderDTO.getOrderType()) ||
                // 订单催单
                "1".equals(workOrderDTO.getServiceOrderType()) ||
                // 发货有误-商家错发
                "31".equals(workOrderDTO.getServiceOrderType()) ||
                // 发货有误-商家漏发
                "32".equals(workOrderDTO.getServiceOrderType()) ||
                // 货品质量-涉嫌假冒
                "41".equals(workOrderDTO.getServiceOrderType()) ||
                // 货品质量-质量不合格
                "42".equals(workOrderDTO.getServiceOrderType()) ||
                // 货品质量-验收标准不一致
                "43".equals(workOrderDTO.getServiceOrderType()) ||
                // 售后服务-未提供安装服务
                "51".equals(workOrderDTO.getServiceOrderType()) ||
                // 售后服务-商家服务不及时
                "52".equals(workOrderDTO.getServiceOrderType()) ||
                // 售后服务-结算服务
                "53".equals(workOrderDTO.getServiceOrderType()) ||
                // 售后服务-其他售后
                "54".equals(workOrderDTO.getServiceOrderType())
//                // 商品服务-一码多物
//                "61".equals(workOrderDTO.getServiceOrderType()) ||
//                // 商品服务-图文不符
//                "62".equals(workOrderDTO.getServiceOrderType()) ||
//                // 商品服务-商品属性值
//                "63".equals(workOrderDTO.getServiceOrderType()) ||
//                // 商品服务-价格
//                "64".equals(workOrderDTO.getServiceOrderType())
        ) {
            if (CollectionUtils.isEmpty(workOrderDTO.getWorkOrderPurchaseOrders())) {
                throw new ValidateCodeException("订单信息不能为空，请选择订单！");
            }
        }
        List<WorkOrderPurchaseOrderDTO> orderPurchaseOrders = workOrderDTO.getWorkOrderPurchaseOrders();
        if (CollectionUtils.isNotEmpty(orderPurchaseOrders)) {
            List<WorkOrderPurchaseOrder> insertPurchaseOrderList = new ArrayList<>();
            orderPurchaseOrders.forEach(orderPurchaseOrder -> {
                WorkOrderPurchaseOrder workOrderPurchaseOrder = new WorkOrderPurchaseOrder();
                BeanUtils.copyProperties(orderPurchaseOrder, workOrderPurchaseOrder, "id");
                workOrderPurchaseOrder.setWorkOrderId(workOrder.getId());
                workOrderPurchaseOrder.setWorkOrderCode(workOrder.getWorkOrderCode());
                workOrderPurchaseOrder.setPurchaseOrderId(orderPurchaseOrder.getId());
                insertPurchaseOrderList.add(workOrderPurchaseOrder);
            });
            workOrderPurchaseOrderService.saveBatch(insertPurchaseOrderList);
        }
        //操作人
        workOrderFlowLogDTO.setOperator(SecurityUtils.getUser().getUsername());
        workOrderFlowLogDTO.setWorkOrderId(workOrder.getId());
        //记录工单操作记录
        workOrderFlowLogDTO.setWorkOrderStatus(workOrder.getWorkOrderStatus());
        workOrderFlowLogService.saveWorkOrderFlowLog(workOrderFlowLogDTO);
        return Boolean.TRUE;
    }


    /**
     * 认领工单
     *
     * @return Boolean
     */
    @Override
    public Boolean claimWorkOrder(String workOrderId) {
        //校验当前人是否有权限认领
        List<String> roleCodes = getRoleCodes();
        //校验当前人是否有权限认领
        //判断是否为客户
        if (!roleCodes.contains(RoleConstant.CUSTOMER_SERVICE)) {
            throw new ValidateCodeException("无操作权限");
        }
        //根据工单id查询工单
        WorkOrder workOrder = this.getById(workOrderId);
        //校验工单
        if (BeanUtil.isEmpty(workOrder)) {
            throw new ValidateCodeException("工单不存在请重试");
        }
        String username = SecurityUtils.getUser().getUsername();
        workOrder.setEngineerUsername(username);
        // 状态变更为处理中
        workOrder.setWorkOrderStatus("4");
        //更新
        this.updateById(workOrder);
        WorkOrderFlowLogDTO workOrderFlowLogDTO = new WorkOrderFlowLogDTO();
        //操作人
        workOrderFlowLogDTO.setOperator(username);
        workOrderFlowLogDTO.setWorkOrderId(workOrder.getId());
        workOrderFlowLogDTO.setWorkOrderStatus(workOrder.getWorkOrderStatus());
        workOrderFlowLogDTO.setOperation("认领工单");
        //记录工单操作记录
        workOrderFlowLogService.saveWorkOrderFlowLog(workOrderFlowLogDTO);
        //保存认领系统消息
        WorkOrderChatRecord workOrderChatRecord = new WorkOrderChatRecord();
        workOrderChatRecord.setWorkOrderId(workOrder.getId());
        workOrderChatRecord.setSender(SecurityUtils.getUser().getUsername());
        workOrderChatRecord.setRecipient(workOrder.getCreatedBy());
        workOrderChatRecord.setSenderType("2");
        workOrderChatRecord.setMessage("该工单已由" + engineerService.getCustomerServiceNameByUserName(SecurityUtils.getUser().getUsername()) + "认领处理！");
        workOrderChatRecord.setSendTime(LocalDateTime.now());
        workOrderChatRecord.setIsRead(String.valueOf(ReadStatusEnum.UNREAD.getCode()));
        workOrderChatRecord.setMessageType("1");
        workOrderChatRecord.setIsSystemMessage("1");
        workOrderChatRecordService.save(workOrderChatRecord);
        // 推送消息告知前端需要更新工作台聊天列表
        workOrderChatService.pushUpdateWorkbenchOrderList(username);
        //工单
        if (WorkOrderConstant.WORK_ORDER_PROBLEM.equals(workOrder.getOrderType())) {
            String title = "服务编号" + workOrder.getWorkOrderCode() + "有新回复";
            SendMqUtil.sendNotifyMessage(workOrderChatRecord.getRecipient(), workOrderChatRecord.getSender(), workOrder.getWorkOrderCode(), workOrderId, workOrder.getWorkOrderTypeId().toString(), workOrder.getWorkOrderTypeName(), title, workOrderChatRecord.getMessage());
        }
        //投诉单
        if (WorkOrderConstant.WORK_ORDER_COMPLAINT.equals(workOrder.getOrderType())) {
            String title = "投诉编号" + workOrder.getWorkOrderCode() + "有新回复";
            SendMqUtil.sendNotifyMessageFeedback(workOrderChatRecord.getRecipient(), workOrderChatRecord.getSender(), workOrder.getWorkOrderCode(), workOrderId, title, workOrderChatRecord.getMessage());
        }
        return Boolean.TRUE;
    }

    /**
     * 转单
     *
     * @param transferRecordDTO 转单信息
     * @return R
     */
    @Override
    public Boolean transferOrder(TransferRecordDTO transferRecordDTO) {
        //根据工单id查询工单
        WorkOrder workOrder = this.getById(transferRecordDTO.getWorkOrderId());
        //校验工单
        if (BeanUtil.isEmpty(workOrder)) {
            throw new ValidateCodeException("工单不存在请重试");
        }
        //创建转单记录
        TransferRecord transferRecord = new TransferRecord();
        transferRecord.setOriginalWorkOrderType(workOrder.getWorkOrderTypeName());
        //工单流转记录
        WorkOrderFlowLogDTO workOrderFlowLogDTO = new WorkOrderFlowLogDTO();
        //判断转单类型相同情况
        if (transferRecordDTO.getWorkOrderTypeId().equals(workOrder.getWorkOrderTypeId()) && StringUtils.isBlank(transferRecordDTO.getTransferee())) {
            //该情况为为未改变类型且未改变工程师
            return Boolean.FALSE;
        }
        //判断转单类型相同且转给自己
        if (transferRecordDTO.getWorkOrderTypeId().equals(workOrder.getWorkOrderTypeId()) && StringUtils.isNotBlank(transferRecordDTO.getTransferee()) && transferRecordDTO.getTransferee().equals(workOrder.getEngineerUsername())) {
            //判断转单类型相同且转给自己
            return Boolean.FALSE;
        }
        //处理转单情况
        handleOrderTransferSituation(transferRecordDTO, workOrder, workOrderFlowLogDTO);
        //更新
        this.update(workOrder, Wrappers.<WorkOrder>lambdaUpdate()
                .eq(WorkOrder::getId, workOrder.getId())
                .set(WorkOrder::getEngineerUsername, workOrder.getEngineerUsername())
                .set(WorkOrder::getWorkOrderTypeId, workOrder.getWorkOrderTypeId())
                .set(WorkOrder::getWorkOrderTypeName, workOrder.getWorkOrderTypeName())
                .set(WorkOrder::getWorkOrderStatus, workOrder.getWorkOrderStatus())
        );
        String username = SecurityUtils.getUser().getUsername();
        transferRecord.setWorkOrderId(workOrder.getId());
        transferRecord.setTransferee(transferRecordDTO.getTransferee());
        transferRecord.setTransferRer(username);
        transferRecord.setCurrentWorkOrderType(transferRecordDTO.getWorkOrderTypeName());
        transferRecord.setRemark(transferRecordDTO.getRemark());
        //留存转单记录
        transferRecordMapper.insert(transferRecord);
        //操作人
        workOrderFlowLogDTO.setOperator(username);
        workOrderFlowLogDTO.setWorkOrderId(workOrder.getId());
        workOrderFlowLogDTO.setWorkOrderStatus(workOrder.getWorkOrderStatus());
        workOrderFlowLogDTO.setOperation("转单:工单" + workOrder.getWorkOrderCode() + "由" + engineerService.getCustomerServiceNameByUserName(username) + "转给" + engineerService.getCustomerServiceNameByUserName(transferRecordDTO.getTransferee()));
        //记录工单操作记录
        workOrderFlowLogService.saveWorkOrderFlowLog(workOrderFlowLogDTO);
        // 推送消息告知前端需要更新工作台聊天列表
        workOrderChatService.pushUpdateWorkbenchOrderList(username);
        return Boolean.TRUE;
    }

    /**
     * 处理转单情况
     *
     * @param transferRecordDTO   转单内容
     * @param workOrder           工单信息
     * @param workOrderFlowLogDTO 转单记录
     */
    private void handleOrderTransferSituation(TransferRecordDTO transferRecordDTO, WorkOrder workOrder, WorkOrderFlowLogDTO workOrderFlowLogDTO) {
        WorkOrderChatRecord chatMessage = null;
        //查询工单类型名称并拼接上级
        String typeName = workOrderTypeMapper.getTwoLevelWorkOrderTypeNameById(transferRecordDTO.getWorkOrderTypeId());
        transferRecordDTO.setWorkOrderTypeName(typeName);
        //是否变更工单类型
        boolean isWorkOrderTypeChanged = !transferRecordDTO.getWorkOrderTypeId().equals(workOrder.getWorkOrderTypeId());
        //是否仅变更工单类型
        boolean isTransfereeSpecified = StringUtils.isNotBlank(transferRecordDTO.getTransferee());
        //是否变更客服
        boolean isTransfereeChanged = isTransfereeSpecified && !transferRecordDTO.getTransferee().equals(workOrder.getEngineerUsername());
        //
        if (isWorkOrderTypeChanged && !isTransfereeSpecified) {
            // 仅变更工单类型不选转单人
            setTransferLog(workOrderFlowLogDTO, workOrder, transferRecordDTO, null);
            //变更工单数据
            updateWorkOrder(workOrder, transferRecordDTO, null, "3");
        } else if (isTransfereeChanged) {
            // 变更转单人
            Map<String, SysUser> userMap = remoteUserService.getUserByUsernames(workOrder.getEngineerUsername() + "," + transferRecordDTO.getTransferee(), SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
            String fullname1 = workOrder.getEngineerUsername();
            String fullname2 = transferRecordDTO.getTransferee();
            if (ObjectUtils.isNotEmpty(userMap)) {
                if (userMap.containsKey(fullname1)) {
                    fullname1 = userMap.get(fullname1).getFullname();
                }
                if (userMap.containsKey(fullname2)) {
                    fullname2 = userMap.get(fullname2).getFullname();
                }
            }
            chatMessage = buildChatMessage(workOrder, "该工单由" + engineerService.getCustomerServiceNameByUserName(workOrder.getEngineerUsername()) + "转为" + engineerService.getCustomerServiceNameByUserName(transferRecordDTO.getTransferee()) + "处理");
            setTransferLog(workOrderFlowLogDTO, workOrder, transferRecordDTO, transferRecordDTO.getTransferee());
            updateWorkOrder(workOrder, transferRecordDTO, transferRecordDTO.getTransferee(), "4");
            //推送内部消息
            transferOrderMsgPush(chatMessage);
        } else if (isWorkOrderTypeChanged && transferRecordDTO.getTransferee().equals(workOrder.getEngineerUsername())) {
            // 变更工单类型，转单人不变
            //chatMessage = buildChatMessage(workOrder, "该工单类型由" + workOrder.getWorkOrderTypeName() + "转为" + transferRecordDTO.getWorkOrderTypeName());
            setTransferLog(workOrderFlowLogDTO, workOrder, transferRecordDTO, transferRecordDTO.getTransferee());
            updateWorkOrder(workOrder, transferRecordDTO, transferRecordDTO.getTransferee(), "4");
//            transferOrderMsgPush(chatMessage);
        }

        // 保存消息,并修改订单状态
        if (chatMessage != null) {
            chatService.saveMessageAndUpdateOrderStatus(chatMessage);
        }
    }

    /**
     * 构建消息内容
     *
     * @param workOrder 工单
     * @param message   消息
     * @return 消息内容
     */
    private WorkOrderChatRecord buildChatMessage(WorkOrder workOrder, String message) {
        WorkOrderChatRecord workOrderChatRecord = new WorkOrderChatRecord();
        workOrderChatRecord.setWorkOrderId(workOrder.getId());
        workOrderChatRecord.setSender(SecurityUtils.getUser().getUsername());
        workOrderChatRecord.setRecipient(workOrder.getCreatedBy());
        workOrderChatRecord.setSenderType("2");
        workOrderChatRecord.setMessage(message);
        workOrderChatRecord.setMessageType("1");
        workOrderChatRecord.setIsSystemMessage("1");
        workOrderChatRecord.setSendTime(LocalDateTime.now());
        workOrderChatRecord.setIsRead(String.valueOf(ReadStatusEnum.UNREAD.getCode()));
        return workOrderChatRecord;
    }

    /**
     * 构建转单日志
     *
     * @param workOrderFlowLogDTO 工单操作记录
     * @param workOrder           工单
     * @param transferRecordDTO   转单记录
     * @param transferee          转单接收人
     */
    private void setTransferLog(WorkOrderFlowLogDTO workOrderFlowLogDTO, WorkOrder workOrder, TransferRecordDTO transferRecordDTO, String transferee) {
        String operation;
        if (transferee == null) {
            operation = "转单:工单" + workOrder.getWorkOrderCode() + "由" + workOrder.getWorkOrderTypeName() + "转为" + transferRecordDTO.getWorkOrderTypeName();
        } else {
            operation = "转单:工单" + workOrder.getWorkOrderCode() + "由" + workOrder.getEngineerUsername() + "转为" + transferee;
        }
        workOrderFlowLogDTO.setOperation(operation);
    }

    /**
     * 变更工单数据
     *
     * @param workOrder         工单
     * @param transferRecordDTO 转单信息
     * @param transferee        接收人
     * @param status            工单状态
     */
    private void updateWorkOrder(WorkOrder workOrder, TransferRecordDTO transferRecordDTO, String transferee, String status) {
        workOrder.setEngineerUsername(transferee);
        workOrder.setWorkOrderTypeId(transferRecordDTO.getWorkOrderTypeId());
        workOrder.setWorkOrderTypeName(transferRecordDTO.getWorkOrderTypeName());
        workOrder.setWorkOrderStatus(status);
    }

    /**
     * 转单推送内部消息
     */
    private void transferOrderMsgPush(WorkOrderChatRecord chatMessage) {
        if (chatService.isUserOnline(chatMessage.getRecipient())) {
            messagingTemplate.convertAndSendToUser(
                    chatMessage.getRecipient(),
                    "/queue/workorder/" + chatMessage.getWorkOrderId(),
                    chatMessage
            );
        }
    }


    /**
     * 工单统计
     *
     * @param workOrderStatisticsDTO 参数
     * @return WorkOrderStatisticsVO
     */
    @Override
    public WorkOrderStatisticsVO workOrderStatistics(WorkOrderStatisticsDTO workOrderStatisticsDTO) {
        //获取当前登录人的角色
        List<String> roleCodes = getRoleCodes();
        String username = SecurityUtils.getUser().getUsername();
        WorkOrderStatisticsVO result = new WorkOrderStatisticsVO();
        result.setTotalWorkOrders(0);
        result.setPendingWorkOrders(0);
        result.setToBeConfirmedWorkOrders(0);
        result.setToBeEvaluatedWorkOrders(0);
        //构建wrapper
        LambdaQueryWrapper<WorkOrder> baseQuery = Wrappers.lambdaQuery();
        if (WorkOrderConstant.WORK_ORDER_PROBLEM.equals(workOrderStatisticsDTO.getOrderType())) {
            baseQuery.eq(WorkOrder::getOrderType, "1");
            List<Long> categoryIds = new ArrayList<>();
            // 工单管理员：查看所有工单
            if (roleCodes.contains(RoleConstant.CUS_ADMIN)) {
            }
            // 电商采购专员只能看自己创建的
            else if (roleCodes.contains(RoleConstant.DEMAND_REPORTER)) {
                baseQuery.eq(WorkOrder::getCreatedBy, username);
                // 服务单分类
                String serviceOrderType = workOrderStatisticsDTO.getServiceOrderType();
                if (StringUtils.isBlank(serviceOrderType)) {
                    return result;
                }
                List<SysDictItem> data = remoteDictService.getDictByTypeFromIn(WorkOrderConstant.SERVICE_ORDER_TYPE_DICT, SecurityConstants.FROM_IN).getData();
                if (CollectionUtils.isEmpty(data)) {
                    return result;
                }
                List<SysDictItem> dataItems = data.stream().filter(o -> serviceOrderType.equals(o.getValue())).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(dataItems)) {
                    return result;
                }
                String typeName = dataItems.get(0).getLabel();
                // 根据typeName 查询 typeId
                WorkOrderType type = workOrderTypeMapper.selectOne(Wrappers.<WorkOrderType>lambdaQuery()
                        .eq(WorkOrderType::getTypeName, typeName)
                        .last("limit 1")
                );
                if (ObjectUtils.isEmpty(type)) {
                    return result;
                }
                baseQuery.eq(WorkOrder::getCustomerWorkOrderTypeId, type.getId());

            } else {
                // 即是工单客服，又是工单部门管理员
                if (roleCodes.contains(RoleConstant.CUSTOMER_SERVICE) && roleCodes.contains(RoleConstant.CUS_DEPT_ADMIN)) {
                    // 查看所在部门下所有用户认领的工单
                    Integer deptId = SecurityUtils.getUser().getDeptId();
                    // 获取部门下的所有用户
                    UserDeptQuery userDeptQuery = new UserDeptQuery();
                    userDeptQuery.setDeptIdList(new ArrayList<Integer>() {{
                        add(deptId);
                    }});
                    List<SysUser> sysUserList = remoteUserService.listUserByDeptIds(userDeptQuery, SecurityConstants.FROM_IN).getData();
                    // 和 未分配的自己类别的工单
                    Engineer engineer = engineerService.getOne(Wrappers.<Engineer>lambdaQuery()
                            .eq(Engineer::getUsername, username)
                    );
                    if (ObjectUtils.isNotEmpty(engineer)) {
                        String workOrderCategoryId = engineer.getWorkOrderCategoryId();
                        if (StringUtils.isNotBlank(workOrderCategoryId)) {
                            categoryIds = Arrays.stream(workOrderCategoryId.split(",")).map(Long::valueOf).collect(Collectors.toList());
                        }
                    }
                    // 全都不为空，查看所在部门下所有用户认领的工单 或 未分配的自己类别的工单
                    if (CollectionUtils.isNotEmpty(sysUserList) && CollectionUtils.isNotEmpty(categoryIds)) {
                        List<String> userNames = sysUserList.stream().map(SysUser::getUsername).collect(Collectors.toList());
                        List<Long> finalCategoryIds = categoryIds;
                        baseQuery.and(o ->
                                o.in(WorkOrder::getEngineerUsername, userNames)
                                        .or()
                                        .nested(o1 ->
                                                o1.in(WorkOrder::getWorkOrderTypeId, finalCategoryIds)
                                                        .isNull(WorkOrder::getEngineerUsername))
                        );
                    } else {
                        if (CollectionUtils.isNotEmpty(sysUserList)) {
                            List<String> userNames = sysUserList.stream().map(SysUser::getUsername).collect(Collectors.toList());
                            baseQuery.in(WorkOrder::getEngineerUsername, userNames);
                        } else if (CollectionUtils.isNotEmpty(categoryIds)) {
                            baseQuery.in(WorkOrder::getWorkOrderTypeId, categoryIds)
                                    .isNull(WorkOrder::getEngineerUsername);
                        } else {
                            return result;
                        }
                    }

                } else if (roleCodes.contains(RoleConstant.CUSTOMER_SERVICE)) {
                    // 工单客服只能看到未分配的自己的类别的订单，和分配给自己的
                    Engineer engineer = engineerService.getOne(Wrappers.<Engineer>lambdaQuery()
                            .eq(Engineer::getUsername, username)
                    );
                    if (ObjectUtils.isNotEmpty(engineer)) {
                        String workOrderCategoryId = engineer.getWorkOrderCategoryId();
                        if (StringUtils.isNotBlank(workOrderCategoryId)) {
                            categoryIds = Arrays.stream(workOrderCategoryId.split(",")).map(Long::valueOf).collect(Collectors.toList());
                        }
                    }
                    if (CollectionUtils.isNotEmpty(categoryIds)) {
                        baseQuery.in(WorkOrder::getWorkOrderTypeId, categoryIds);
                    } else {
                        return result;
                    }
                    baseQuery.and(o ->
                            o.isNull(WorkOrder::getEngineerUsername)
                                    .or()
                                    .eq(WorkOrder::getEngineerUsername, username)
                    );
                } else if (roleCodes.contains(RoleConstant.CUS_DEPT_ADMIN)) {
                    // 只是工单部门管理员：查看当前用户所在部门下的客服认领的工单
                    Integer deptId = SecurityUtils.getUser().getDeptId();
                    // 获取部门下的所有用户
                    UserDeptQuery userDeptQuery = new UserDeptQuery();
                    userDeptQuery.setDeptIdList(new ArrayList<Integer>() {{
                        add(deptId);
                    }});
                    List<SysUser> sysUserList = remoteUserService.listUserByDeptIds(userDeptQuery, SecurityConstants.FROM_IN).getData();
                    if (CollectionUtils.isNotEmpty(sysUserList)) {
                        List<String> userNames = sysUserList.stream().map(SysUser::getUsername).collect(Collectors.toList());
                        baseQuery.in(WorkOrder::getEngineerUsername, userNames);
                    }
                } else {
                    // 其他角色无数据
                    return result;
                }
            }

//            // 工单客服只能看到未分配的自己的类别的订单，和分配给自己的
//            if (roleCodes.contains(RoleConstant.CUSTOMER_SERVICE)) {
//                // 查询作为客服自己的类别
//                Engineer engineer = engineerService.getOne(Wrappers.<Engineer>lambdaQuery()
//                        .eq(Engineer::getUsername, username)
//                );
//                List<Long> categoryIds = new ArrayList<>();
//                if (ObjectUtils.isNotEmpty(engineer)) {
//                    String workOrderCategoryId = engineer.getWorkOrderCategoryId();
//                    if (StringUtils.isNotBlank(workOrderCategoryId)) {
//                        categoryIds = Arrays.stream(workOrderCategoryId.split(",")).map(Long::valueOf).collect(Collectors.toList());
//                    }
//                }
//                if (CollectionUtils.isNotEmpty(categoryIds)) {
//                    baseQuery.in(WorkOrder::getWorkOrderTypeId, categoryIds);
//                } else {
//                    return result;
//                }
//                baseQuery.and(o ->
//                        o.isNull(WorkOrder::getEngineerUsername)
//                                .or()
//                                .eq(WorkOrder::getEngineerUsername, username)
//                );
//            }
//            // 电商采购专员只能看自己创建的
//            else if (roleCodes.contains(RoleConstant.DEMAND_REPORTER)) {
//                baseQuery.eq(WorkOrder::getCreatedBy, username);
//                // 服务单分类
//                String serviceOrderType = workOrderStatisticsDTO.getServiceOrderType();
//                if (StringUtils.isBlank(serviceOrderType)) {
//                    return result;
//                }
//                List<SysDictItem> data = remoteDictService.getDictByTypeFromIn(WorkOrderConstant.SERVICE_ORDER_TYPE_DICT, SecurityConstants.FROM_IN).getData();
//                if (CollectionUtils.isEmpty(data)) {
//                    return result;
//                }
//                List<SysDictItem> dataItems = data.stream().filter(o -> serviceOrderType.equals(o.getValue())).collect(Collectors.toList());
//                if (CollectionUtils.isEmpty(dataItems)) {
//                    return result;
//                }
//                String typeName = dataItems.get(0).getLabel();
//                // 根据typeName 查询 typeId
//                WorkOrderType type = workOrderTypeMapper.selectOne(Wrappers.<WorkOrderType>lambdaQuery()
//                        .eq(WorkOrderType::getTypeName, typeName)
//                        .last("limit 1")
//                );
//                if (ObjectUtils.isEmpty(type)) {
//                    return result;
//                }
//                baseQuery.eq(WorkOrder::getCustomerWorkOrderTypeId, type.getId());
//            } else { // 其他角色无数据
//                return result;
//            }
        }
        if (WorkOrderConstant.WORK_ORDER_COMPLAINT.equals(workOrderStatisticsDTO.getOrderType())) {
            baseQuery.eq(WorkOrder::getOrderType, "2");

            Integer deptId = SecurityUtils.getUser().getDeptId();
            // 工单管理员：能查看所有投诉单
            if (roleCodes.contains(RoleConstant.CUS_ADMIN)) {
            }
            // 局级单位，需要展示所有处级提交的投诉单
            else if (roleCodes.contains(RoleConstant.ENTERPRISE_EC_ADMIN)) {
                R<List<SysDept>> deptResult = remoteDeptService.getBelongBureauDeptBranchDept(SecurityUtils.getUser().getDeptId(), SecurityConstants.FROM_IN);
                if (deptResult == null || CommonConstants.FAIL.equals(deptResult.getCode())) {
                    throw new ValidateCodeException("部门数据有问题!");
                }
                List<SysDept> deptList = deptResult.getData();
                if (deptList.isEmpty()) {
                    throw new ValidateCodeException("部门数据为空!");
                }
                List<Integer> deptIds = deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
                baseQuery.in(WorkOrder::getDeptId, deptIds);
            }
            // 电商采购专员只能看自己创建的
            else if (roleCodes.contains(RoleConstant.DEMAND_REPORTER)) {
                baseQuery.eq(WorkOrder::getCreatedBy, username);
            } else {
                // 即是投诉专员，又是工单部门管理员
                if (roleCodes.contains(RoleConstant.COMPLAINT_SPECIALIST) && roleCodes.contains(RoleConstant.CUS_DEPT_ADMIN)) {
                    // 获取部门下的所有用户
                    UserDeptQuery userDeptQuery = new UserDeptQuery();
                    userDeptQuery.setDeptIdList(new ArrayList<Integer>() {{
                        add(deptId);
                    }});
                    List<SysUser> sysUserList = remoteUserService.listUserByDeptIds(userDeptQuery, SecurityConstants.FROM_IN).getData();
                    if (CollectionUtils.isNotEmpty(sysUserList)) {
                        List<String> userNames = sysUserList.stream().map(SysUser::getUsername).collect(Collectors.toList());
                        baseQuery.and(o ->
                                o.in(WorkOrder::getEngineerUsername, userNames)
                                        .or()
                                        .nested(o1 ->
                                                o1.notIn(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.UNAUDITED.getCode(), WorkOrderStatusEnum.REJECTED.getCode())
                                                        .isNull(WorkOrder::getEngineerUsername))
                        );
                    } else {
                        baseQuery.notIn(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.UNAUDITED.getCode(), WorkOrderStatusEnum.REJECTED.getCode());
                        baseQuery.and(o -> o.isNull(WorkOrder::getEngineerUsername).or().eq(WorkOrder::getEngineerUsername, username));
                    }
                }
                // 投诉专员只能看到未分配的，和分配给自己的, 不能看到状态时待审核和已驳回的
                else if (roleCodes.contains(RoleConstant.COMPLAINT_SPECIALIST)) {
                    baseQuery.notIn(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.UNAUDITED.getCode(), WorkOrderStatusEnum.REJECTED.getCode());
                    baseQuery.and(o -> o.isNull(WorkOrder::getEngineerUsername).or().eq(WorkOrder::getEngineerUsername, username));
                } else if (roleCodes.contains(RoleConstant.CUS_DEPT_ADMIN)) {
                    // 工单部门管理员：查看当前用户所在部门下的客服认领的投诉单
                    // 获取部门下的所有用户
                    UserDeptQuery userDeptQuery = new UserDeptQuery();
                    userDeptQuery.setDeptIdList(new ArrayList<Integer>() {{
                        add(deptId);
                    }});
                    List<SysUser> sysUserList = remoteUserService.listUserByDeptIds(userDeptQuery, SecurityConstants.FROM_IN).getData();
                    if (CollectionUtils.isNotEmpty(sysUserList)) {
                        List<String> userNames = sysUserList.stream().map(SysUser::getUsername).collect(Collectors.toList());
                        baseQuery.in(WorkOrder::getEngineerUsername, userNames);
                    }
                } else {
                    // 其他角色无数据
                    return result;
                }
            }
//            // 局级单位，需要展示所有处级提交的投诉单
//            if (roleCodes.contains(RoleConstant.ENTERPRISE_EC_ADMIN)) {
//                R<List<SysDept>> deptResult = remoteDeptService.getBelongBureauDeptBranchDept(SecurityUtils.getUser().getDeptId(), SecurityConstants.FROM_IN);
//                if (deptResult == null || CommonConstants.FAIL.equals(deptResult.getCode())) {
//                    throw new ValidateCodeException("部门数据有问题!");
//                }
//                List<SysDept> deptList = deptResult.getData();
//                if (deptList.isEmpty()) {
//                    throw new ValidateCodeException("部门数据为空!");
//                }
//                List<Integer> deptIds = deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
//                baseQuery.in(WorkOrder::getDeptId, deptIds);
//            }
//            // 投诉专员只能看到未分配的，和分配给自己的, 不能看到状态时待审核和已驳回的
//            else if (roleCodes.contains(RoleConstant.COMPLAINT_SPECIALIST)) {
//                baseQuery.notIn(WorkOrder::getWorkOrderStatus, "1", "2");
//                baseQuery.and(o -> o.isNull(WorkOrder::getEngineerUsername).or().eq(WorkOrder::getEngineerUsername, username));
//            }
//            // 电商采购专员只能看自己创建的
//            else if (roleCodes.contains(RoleConstant.DEMAND_REPORTER)) {
//                baseQuery.eq(WorkOrder::getCreatedBy, username);
//            } else { // 其他角色无数据
//                return result;
//            }

        }
        // 全部工单数量
        int totalWorkOrders = list(baseQuery).size();
        // 待处理工单数量
        LambdaQueryWrapper<WorkOrder> pendingQuery = baseQuery.clone();
        pendingQuery.eq(WorkOrder::getWorkOrderStatus, "3");
        int pendingWorkOrders = count(pendingQuery);

        // 待确认工单数量
        LambdaQueryWrapper<WorkOrder> toBeConfirmedQuery = baseQuery.clone();
        toBeConfirmedQuery.eq(WorkOrder::getWorkOrderStatus, "6");
        int toBeConfirmedWorkOrders = list(toBeConfirmedQuery).size();

        // 待评价工单数量
        LambdaQueryWrapper<WorkOrder> toBeEvaluatedQuery = baseQuery.clone();
        toBeEvaluatedQuery.eq(WorkOrder::getIsEvaluated, "2");
        toBeEvaluatedQuery.in(WorkOrder::getWorkOrderStatus, "7", "-1");
        int toBeEvaluatedWorkOrders = list(toBeEvaluatedQuery).size();

        // 正在处理工单数量
        LambdaQueryWrapper<WorkOrder> beingProcessedQuery = baseQuery.clone();
        beingProcessedQuery.eq(WorkOrder::getWorkOrderStatus, "4");
        int beingProcessed = list(beingProcessedQuery).size();

        result.setTotalWorkOrders(totalWorkOrders);
        result.setPendingWorkOrders(pendingWorkOrders);
        result.setToBeConfirmedWorkOrders(toBeConfirmedWorkOrders);
        result.setToBeEvaluatedWorkOrders(toBeEvaluatedWorkOrders);
        result.setBeingProcessed(beingProcessed);

        return result;
    }

    @Override
    public WorkOrderStatisticsVO workOrderStatisticsByServiceOrderType(WorkOrderStatisticsDTO workOrderStatisticsDTO) {
        //获取当前登录人的角色
        List<String> roleCodes = getRoleCodes();
        String username = SecurityUtils.getUser().getUsername();
        WorkOrderStatisticsVO result = new WorkOrderStatisticsVO();
        result.setTotalWorkOrders(0);
        result.setPendingWorkOrders(0);
        result.setToBeConfirmedWorkOrders(0);
        result.setToBeEvaluatedWorkOrders(0);
        //构建wrapper
        LambdaQueryWrapper<WorkOrder> baseQuery = Wrappers.lambdaQuery();
        if (WorkOrderConstant.WORK_ORDER_PROBLEM.equals(workOrderStatisticsDTO.getOrderType())) {
            baseQuery.eq(WorkOrder::getOrderType, "1");
            // 电商采购专员只能看自己创建的
            if (roleCodes.contains(RoleConstant.DEMAND_REPORTER) || roleCodes.contains(RoleConstant.QUESTION)) {
                baseQuery.eq(WorkOrder::getCreatedBy, username);
                // 服务单分类
                String serviceOrderType = workOrderStatisticsDTO.getServiceOrderType();
                if (StringUtils.isBlank(serviceOrderType)) {
                    return result;
                }
                List<SysDictItem> data = remoteDictService.getDictByTypeFromIn(WorkOrderConstant.SERVICE_ORDER_TYPE_DICT, SecurityConstants.FROM_IN).getData();
                if (CollectionUtils.isEmpty(data)) {
                    return result;
                }
                List<SysDictItem> dataItems = data.stream().filter(o -> serviceOrderType.equals(o.getValue())).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(dataItems)) {
                    return result;
                }
                String typeName = dataItems.get(0).getLabel();
                // 根据typeName 查询 typeId
                WorkOrderType type = workOrderTypeMapper.selectOne(Wrappers.<WorkOrderType>lambdaQuery()
                        .eq(WorkOrderType::getTypeName, typeName)
                        .last("limit 1")
                );
                if (ObjectUtils.isEmpty(type)) {
                    return result;
                }
                baseQuery.eq(WorkOrder::getCustomerWorkOrderTypeId, type.getId());

            } else {
                    // 其他角色无数据
                    return result;
                }
        }
        if (WorkOrderConstant.WORK_ORDER_COMPLAINT.equals(workOrderStatisticsDTO.getOrderType())) {
            baseQuery.eq(WorkOrder::getOrderType, "2");

            Integer deptId = SecurityUtils.getUser().getDeptId();
            // 局级单位，需要展示所有处级提交的投诉单
            if (roleCodes.contains(RoleConstant.ENTERPRISE_EC_ADMIN)) {
                R<List<SysDept>> deptResult = remoteDeptService.getBelongBureauDeptBranchDept(SecurityUtils.getUser().getDeptId(), SecurityConstants.FROM_IN);
                if (deptResult == null || CommonConstants.FAIL.equals(deptResult.getCode())) {
                    throw new ValidateCodeException("部门数据有问题!");
                }
                List<SysDept> deptList = deptResult.getData();
                if (deptList.isEmpty()) {
                    throw new ValidateCodeException("部门数据为空!");
                }
                List<Integer> deptIds = deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
                baseQuery.in(WorkOrder::getDeptId, deptIds);
            }
            // 电商采购专员只能看自己创建的
            else if (roleCodes.contains(RoleConstant.DEMAND_REPORTER) || roleCodes.contains(RoleConstant.QUESTION)) {
                baseQuery.eq(WorkOrder::getCreatedBy, username);
            } else {
                // 投诉专员只能看到未分配的，和分配给自己的, 不能看到状态时待审核和已驳回的
                if (roleCodes.contains(RoleConstant.COMPLAINT_SPECIALIST)) {
                    baseQuery.notIn(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.UNAUDITED.getCode(), WorkOrderStatusEnum.REJECTED.getCode());
                    baseQuery.and(o -> o.isNull(WorkOrder::getEngineerUsername).or().eq(WorkOrder::getEngineerUsername, username));
                } else if (roleCodes.contains(RoleConstant.CUS_DEPT_ADMIN)) {
                    // 工单部门管理员：查看当前用户所在部门下的客服认领的投诉单
                    // 获取部门下的所有用户
                    UserDeptQuery userDeptQuery = new UserDeptQuery();
                    userDeptQuery.setDeptIdList(new ArrayList<Integer>() {{
                        add(deptId);
                    }});
                    List<SysUser> sysUserList = remoteUserService.listUserByDeptIds(userDeptQuery, SecurityConstants.FROM_IN).getData();
                    if (CollectionUtils.isNotEmpty(sysUserList)) {
                        List<String> userNames = sysUserList.stream().map(SysUser::getUsername).collect(Collectors.toList());
                        baseQuery.in(WorkOrder::getEngineerUsername, userNames);
                    }
                } else {
                    // 其他角色无数据
                    return result;
                }
            }
        }
        // 全部工单数量
        int totalWorkOrders = list(baseQuery).size();
        // 待处理工单数量
        LambdaQueryWrapper<WorkOrder> pendingQuery = baseQuery.clone();
        pendingQuery.eq(WorkOrder::getWorkOrderStatus, "3");
        int pendingWorkOrders = count(pendingQuery);

        // 待确认工单数量
        LambdaQueryWrapper<WorkOrder> toBeConfirmedQuery = baseQuery.clone();
        toBeConfirmedQuery.eq(WorkOrder::getWorkOrderStatus, "6");
        int toBeConfirmedWorkOrders = list(toBeConfirmedQuery).size();

        // 待评价工单数量
        LambdaQueryWrapper<WorkOrder> toBeEvaluatedQuery = baseQuery.clone();
        toBeEvaluatedQuery.eq(WorkOrder::getIsEvaluated, "2");
        toBeEvaluatedQuery.in(WorkOrder::getWorkOrderStatus, "7", "-1");
        int toBeEvaluatedWorkOrders = list(toBeEvaluatedQuery).size();

        // 正在处理工单数量
        LambdaQueryWrapper<WorkOrder> beingProcessedQuery = baseQuery.clone();
        beingProcessedQuery.eq(WorkOrder::getWorkOrderStatus, "4");
        int beingProcessed = list(beingProcessedQuery).size();

        result.setTotalWorkOrders(totalWorkOrders);
        result.setPendingWorkOrders(pendingWorkOrders);
        result.setToBeConfirmedWorkOrders(toBeConfirmedWorkOrders);
        result.setToBeEvaluatedWorkOrders(toBeEvaluatedWorkOrders);
        result.setBeingProcessed(beingProcessed);

        return result;
    }

    /**
     * 获得当前用户参与的所有工单
     *
     * @return WorkOrderStatisticsVO
     */
    @Override
    public List<WorkOrderVO> getParticipatedWorkOrders() {
        // 获取当前登录用户
        ShopUser currentUser = SecurityUtils.getUser();
        if (currentUser == null) {
            // 安全处理：用户未登录时返回空列表
            return Collections.emptyList();
        }
        // 定义查询条件：用户是工单创建者（createdBy）或指派工程师（engineerUsername）
        LambdaQueryWrapper<WorkOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WorkOrder::getCreatedBy, currentUser.getUsername())
                .or()
                .eq(WorkOrder::getEngineerUsername, currentUser.getUsername());

        // 执行数据库查询
        List<WorkOrder> workOrderEntities = this.list(queryWrapper);

        // 转换为视图对象（使用流式编程提升可读性）
        return CollUtil.isNotEmpty(workOrderEntities) ?
                workOrderEntities.stream()
                        .map(workOrder -> {
                            WorkOrderVO vo = new WorkOrderVO();
                            BeanUtil.copyProperties(workOrder, vo);
                            return vo;
                        })
                        .collect(Collectors.toList()) :
                Collections.emptyList();
    }

    @Override
    public List<WorkOrderVO> queryChatWorkOrderList(WorkOrderQuery query) {
        String username = SecurityUtils.getUser().getUsername();
        List<WorkOrderVO> workOrderVOS = getBaseMapper().queryChatWorkOrderListOnUserName(username, query);

        if (CollectionUtils.isNotEmpty(workOrderVOS)) {
            //提取创建人
            String createBy = workOrderVOS.stream().map(WorkOrderVO::getCreatedBy).distinct().collect(Collectors.joining(","));
            //远程调用获得创建人姓名集
            Map<String, SysUser> createMap = remoteUserService.getUserByUsernames(createBy, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
            for (WorkOrderVO workOrderVO : workOrderVOS) {
                if (createMap.containsKey(workOrderVO.getCreatedBy())) {
                    workOrderVO.setCreatedByName(createMap.get(workOrderVO.getCreatedBy()).getFullname());
                }
            }
            // 处理负责人客服姓名
            Map<String, String> serviceNamesMap;
            List<String> engineerUsers = workOrderVOS.stream().map(WorkOrderVO::getEngineerUsername).distinct().collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(engineerUsers)) {
                serviceNamesMap = engineerService.getCustomerServiceNamesByUserNames(engineerUsers);
                Map<String, String> finalServiceNamesMap = serviceNamesMap;
                workOrderVOS.forEach(o->{
                    if (finalServiceNamesMap.containsKey(o.getEngineerUsername())) {
                        o.setEngineerUserFullName(finalServiceNamesMap.get(o.getEngineerUsername()));
                    }
                });
            }
            List<Long> associationIds = workOrderVOS.stream().map(WorkOrderVO::getAssociationOrderId).filter(ObjectUtils::isNotEmpty).distinct().collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(associationIds)) {
                List<WorkOrder> associationWorkOrders = this.list(Wrappers.<WorkOrder>lambdaQuery().in(WorkOrder::getId, associationIds));
                if (CollectionUtils.isNotEmpty(associationWorkOrders)) {
                    Map<Long, WorkOrder> workOrderMap = associationWorkOrders.stream().collect(Collectors.toMap(WorkOrder::getId, o -> o));
                    workOrderVOS.forEach(o -> {
                        if (workOrderMap.containsKey(o.getAssociationOrderId())) {
                            WorkOrder workOrder = workOrderMap.get(o.getAssociationOrderId());
                            WorkOrderVO workOrderVO = new WorkOrderVO();
                            BeanUtil.copyProperties(workOrder, workOrderVO);
                            o.setAssociationOrder(workOrderVO);
                        }
                    });
                }
            }
        }
        return workOrderVOS;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean auditComplaintOrder(OrderAuditQuery orderAuditQuery) {
        ShopUser user = SecurityUtils.getUser();
        List<String> roleCodes = getRoleCodes();
        // 1.校验角色局级单位
        if (!roleCodes.contains(RoleConstant.ENTERPRISE_EC_ADMIN)) {
            throw new ValidateCodeException("无审核权限！");
        }
        // 2.校验审核单状态未待审核
        WorkOrder order = this.getById(orderAuditQuery.getWorkOrderId());
        if (!WorkOrderConstant.WORK_ORDER_COMPLAINT.equals(order.getOrderType())) {
            throw new ValidateCodeException("选择的工单不是投诉单！");
        }
        if (!WorkOrderConstant.PENDING_REVIEW.equals(order.getWorkOrderStatus())) {
            throw new ValidateCodeException("投诉单状态不是待审核！");
        }
        WorkOrder workOrder = new WorkOrder();
        workOrder.setId(orderAuditQuery.getWorkOrderId());
        switch (orderAuditQuery.getAuditStatus()) {
            // 驳回
            case "0":
                // 更新状态为 2：已驳回
                workOrder.setWorkOrderStatus("2");
                break;
            // 通过
            case "1":
                // 更新状态为 3:待处理
                workOrder.setWorkOrderStatus("3");
                break;
            default:
                throw new ValidateCodeException("审核操作类型有误！");
        }
        // 更新投诉单
        this.updateById(workOrder);
        WorkOrderFlowLogDTO workOrderFlowLogDTO = new WorkOrderFlowLogDTO();
        //操作人
        workOrderFlowLogDTO.setOperator(user.getUsername());
        workOrderFlowLogDTO.setWorkOrderId(workOrder.getId());
        workOrderFlowLogDTO.setWorkOrderStatus(workOrder.getWorkOrderStatus());
        workOrderFlowLogDTO.setOperation("局级单位审核投诉单");
        workOrderFlowLogDTO.setAuditTime(LocalDateTime.now());
        workOrderFlowLogDTO.setAuditUserName(user.getUsername());
        workOrderFlowLogDTO.setAuditUserFullName(user.getFullname());
        workOrderFlowLogDTO.setAuditRemark(orderAuditQuery.getAuditRemark());
        workOrderFlowLogDTO.setAuditType(order.getOrderType());
        //记录工单操作记录
        workOrderFlowLogService.saveWorkOrderFlowLog(workOrderFlowLogDTO);
        return Boolean.TRUE;
    }

    @Override
    public IPage<WorkOrderVO> complaintOrderPage(Page<WorkOrder> page, WorkOrderQuery query) {
        //获取当前登录人的角色
        List<String> roleCodes = getRoleCodes();
        String username = SecurityUtils.getUser().getUsername();
        LambdaQueryWrapper<WorkOrder> wrapper = Wrappers.<WorkOrder>lambdaQuery()
                .eq(WorkOrder::getOrderType, "2")
                .like(StringUtils.isNotBlank(query.getWorkOrderCode()), WorkOrder::getWorkOrderCode, query.getWorkOrderCode())
                .eq(StringUtils.isNotBlank(query.getWorkOrderStatus()), WorkOrder::getWorkOrderStatus, query.getWorkOrderStatus())
                .eq(StringUtils.isNotBlank(query.getUrgency()), WorkOrder::getUrgency, query.getUrgency())
                .orderByDesc(WorkOrder::getCreatedTime);
        Integer deptId = SecurityUtils.getUser().getDeptId();
        // 工单管理员：能查看所有投诉单
        if (roleCodes.contains(RoleConstant.CUS_ADMIN)) {
        }
        // 局级单位，需要展示所有处级提交的投诉单
        else if (roleCodes.contains(RoleConstant.ENTERPRISE_EC_ADMIN)) {
            R<List<SysDept>> deptResult = remoteDeptService.getBelongBureauDeptBranchDept(SecurityUtils.getUser().getDeptId(), SecurityConstants.FROM_IN);
            if (deptResult == null || CommonConstants.FAIL.equals(deptResult.getCode())) {
                throw new ValidateCodeException("部门数据有问题!");
            }
            List<SysDept> deptList = deptResult.getData();
            if (deptList.isEmpty()) {
                throw new ValidateCodeException("部门数据为空!");
            }
            List<Integer> deptIds = deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
            wrapper.in(WorkOrder::getDeptId, deptIds);
        }
        // 电商采购专员只能看自己创建的
        else if (roleCodes.contains(RoleConstant.DEMAND_REPORTER)) {
            wrapper.eq(WorkOrder::getCreatedBy, username);
        } else {
            // 即是投诉专员，又是工单部门管理员
            if (roleCodes.contains(RoleConstant.COMPLAINT_SPECIALIST) && roleCodes.contains(RoleConstant.CUS_DEPT_ADMIN)) {
                // 获取部门下的所有用户
                UserDeptQuery userDeptQuery = new UserDeptQuery();
                userDeptQuery.setDeptIdList(new ArrayList<Integer>() {{
                    add(deptId);
                }});
                List<SysUser> sysUserList = remoteUserService.listUserByDeptIds(userDeptQuery, SecurityConstants.FROM_IN).getData();
                if (CollectionUtils.isNotEmpty(sysUserList)) {
                    List<String> userNames = sysUserList.stream().map(SysUser::getUsername).collect(Collectors.toList());
                    wrapper.and(o ->
                            o.in(WorkOrder::getEngineerUsername, userNames)
                                    .or()
                                    .and(o1 ->
                                            o1.notIn(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.UNAUDITED.getCode(), WorkOrderStatusEnum.REJECTED.getCode())
                                                    .isNull(WorkOrder::getEngineerUsername))
                    );
                } else {
                    wrapper.notIn(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.UNAUDITED.getCode(), WorkOrderStatusEnum.REJECTED.getCode());
                    wrapper.and(o -> o.isNull(WorkOrder::getEngineerUsername).or().eq(WorkOrder::getEngineerUsername, username));
                }
            }
            // 投诉专员只能看到未分配的，和分配给自己的, 不能看到状态时待审核和已驳回的
            else if (roleCodes.contains(RoleConstant.COMPLAINT_SPECIALIST)) {
                wrapper.notIn(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.UNAUDITED.getCode(), WorkOrderStatusEnum.REJECTED.getCode());
                wrapper.and(o -> o.isNull(WorkOrder::getEngineerUsername).or().eq(WorkOrder::getEngineerUsername, username));
            } else if (roleCodes.contains(RoleConstant.CUS_DEPT_ADMIN)) {
                // 工单部门管理员：查看当前用户所在部门下的客服认领的投诉单
                // 获取部门下的所有用户
                UserDeptQuery userDeptQuery = new UserDeptQuery();
                userDeptQuery.setDeptIdList(new ArrayList<Integer>() {{
                    add(deptId);
                }});
                List<SysUser> sysUserList = remoteUserService.listUserByDeptIds(userDeptQuery, SecurityConstants.FROM_IN).getData();
                if (CollectionUtils.isNotEmpty(sysUserList)) {
                    List<String> userNames = sysUserList.stream().map(SysUser::getUsername).collect(Collectors.toList());
                    wrapper.in(WorkOrder::getEngineerUsername, userNames);
                }
            } else {
                // 其他角色无数据
                return new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
            }
        }

        Page<WorkOrder> workOrderPage = this.page(page, wrapper);
        List<WorkOrder> records = workOrderPage.getRecords();
        Map<String, List<LocalDate>> map = new HashMap<>();
        Map<String, LocalDateTime> limitingDateMap = new HashMap<>();

        List<Long> associationOrderIds = new ArrayList<>();
        for (WorkOrder record : records) {
            if (OrderTypeEnum.COMPLAINT.getCode().equals(record.getOrderType()) &&
                    ObjectUtils.isNotEmpty(record.getConfirmationClaimDate())
            ) {
                List<LocalDate> localDates = new ArrayList<>();
                localDates.add(record.getConfirmationClaimDate().toLocalDate());
                if (ObjectUtils.isEmpty(record.getConfirmationFinishDate())) {
                    localDates.add(LocalDate.now());
                } else {
                    localDates.add(record.getConfirmationClaimDate().toLocalDate());
                }
                map.put(record.getWorkOrderCode(), localDates);
                limitingDateMap.put(record.getWorkOrderCode(), record.getConfirmationClaimDate());
            }
            if (ObjectUtils.isNotEmpty(record.getAssociationOrderId())) {
                associationOrderIds.add(record.getAssociationOrderId());
            }
        }
        Map<Long, WorkOrder> workOrderCodeMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(associationOrderIds)) {
            List<WorkOrder> workOrders = this.list(Wrappers.<WorkOrder>lambdaQuery().in(WorkOrder::getId, associationOrderIds));
            if (CollectionUtils.isNotEmpty(workOrders)) {
                workOrderCodeMap = workOrders.stream().collect(Collectors.toMap(WorkOrder::getId, o -> o));
            }
        }
        Map<String, Integer> workingDayMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(map)) {
            workingDayMap = holidaysService.queryWorkingDays(map);
            limitingDateMap = holidaysService.queryWorkingLimitingDate(limitingDateMap, 5);
        }
        //提取创建人
        String createBy = records.stream().map(WorkOrder::getCreatedBy).distinct().collect(Collectors.joining(","));

        //提取关联工程师
        String engineerUsername = records.stream()
                .filter(entry -> entry.getEngineerUsername() != null && !entry.getEngineerUsername().isEmpty())
                .map(WorkOrder::getEngineerUsername)
                .distinct()
                .collect(Collectors.joining(","));

        //远程调用获得创建人姓名集
        Map<String, SysUser> createMap = remoteUserService.getUserByUsernames(createBy, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
        Map<String, SysUser> engineerMap = new HashMap<>();
        //远程调用获得更新人姓名集
        if (StringUtils.isNotBlank(engineerUsername)) {
            engineerMap = remoteUserService.getUserByUsernames(engineerUsername, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
        }

        //获取返回值
        if (CollectionUtils.isEmpty(records)) {
            return new Page<>(workOrderPage.getCurrent(), workOrderPage.getSize(), workOrderPage.getTotal());
        }
        Map<String, SysUser> finalEngineerMap = engineerMap;
        Map<String, Integer> finalWorkingDayMap = workingDayMap;
        Map<String, LocalDateTime> finalLimitingDateMap = limitingDateMap;
        Map<Long, WorkOrder> finalWorkOrderCodeMap = workOrderCodeMap;
        return workOrderPage.convert(vo -> {
            WorkOrderVO workOrderVO = new WorkOrderVO();
            BeanUtil.copyProperties(vo, workOrderVO);
            //设置创建人更新人
            setFullName(createMap, finalEngineerMap, vo, workOrderVO);
            // 设置诉求处理工作日天数
            if (finalWorkingDayMap.containsKey(workOrderVO.getWorkOrderCode())) {
                workOrderVO.setHandlingWorkingDays(finalWorkingDayMap.get(workOrderVO.getWorkOrderCode()));
            }
            if (finalLimitingDateMap.containsKey(workOrderVO.getWorkOrderCode())) {
                workOrderVO.setLimitingDate(finalLimitingDateMap.get(workOrderVO.getWorkOrderCode()));
            }
            if (finalWorkOrderCodeMap.containsKey(workOrderVO.getAssociationOrderId())) {

                WorkOrder order = finalWorkOrderCodeMap.get(workOrderVO.getAssociationOrderId());
                workOrderVO.setAssociationOrderCode(order.getWorkOrderCode());
                WorkOrderVO workOrderVO1 = new WorkOrderVO();
                BeanUtil.copyProperties(order, workOrderVO1);
                workOrderVO.setAssociationOrder(workOrderVO1);
            }
            // 设置onlyViewFlag是否只是管理员查看标识
            if (roleCodes.contains(RoleConstant.CUS_ADMIN) || roleCodes.contains(RoleConstant.CUS_DEPT_ADMIN)) {
                // 如果有工单管理员或工单部门管理员，则判断数据中，负责人不是当前用户，或者负责人为空，但是投诉单状态不是待审核和已驳回的，设置为只能查看
                if (ObjectUtils.isNotEmpty(workOrderVO.getEngineerUsername()) && !username.equals(workOrderVO.getEngineerUsername())) {
                    workOrderVO.setOnlyViewFlag("1");
                }
                if (ObjectUtils.isEmpty(workOrderVO.getEngineerUsername()) && !(WorkOrderStatusEnum.UNAUDITED.getCode().equals(workOrderVO.getWorkOrderStatus()) && WorkOrderStatusEnum.REJECTED.getCode().equals(workOrderVO.getWorkOrderStatus()))) {
                    workOrderVO.setOnlyViewFlag("1");
                }
            }
            return workOrderVO;
        });
    }

    /**
     * 设置创建人姓名
     *
     * @param createMap        创建人map
     * @param finalEngineerMap 转译map
     * @param workOrder        实体
     * @param workOrderVO      工单返回值
     */
    private void setFullName(Map<String, SysUser> createMap, Map<String, SysUser> finalEngineerMap, WorkOrder workOrder, WorkOrderVO workOrderVO) {
        SysUser createUser = createMap.get(workOrder.getCreatedBy());
        if (StringUtils.isNotBlank(workOrder.getEngineerUsername())) {
            SysUser updateUser = finalEngineerMap.get(workOrder.getEngineerUsername());
            workOrderVO.setEngineerUserFullName(updateUser.getFullname());
        }
        workOrderVO.setCreatedByName(createUser.getFullname());
    }

    @Override
    public Boolean evaluateWorkOrder(EvaluateWorkOrderQuery orderAuditQuery) {
        String username = SecurityUtils.getUser().getUsername();
        WorkOrder order = this.getById(orderAuditQuery.getWorkOrderId());
        if (ObjectUtils.isEmpty(order)) {
            throw new ValidateCodeException("无法查询到此工单！");
        }
        if (!order.getCreatedBy().equals(username)) {
            throw new ValidateCodeException("只有工单创建人才能进行评价！您不是工单创建人");
        }
        if (!WorkOrderStatusEnum.COMPLETED.getCode().equals(order.getWorkOrderStatus()) && !WorkOrderStatusEnum.CLOSED.getCode().equals(order.getWorkOrderStatus())) {
            throw new ValidateCodeException("工单未完成，不能进行评价！");
        }
        if (WorkOrderConstant.EVALUATED.equals(order.getIsEvaluated())) {
            throw new ValidateCodeException("工单已评价过，不能重复评价！");
        }
        WorkOrder workOrder = new WorkOrder();
        workOrder.setId(orderAuditQuery.getWorkOrderId());
        workOrder.setIsEvaluated("1");
        workOrder.setEvaluationContent(orderAuditQuery.getEvaluationContent());
        workOrder.setRatingScore(orderAuditQuery.getRatingScore());
        return this.updateById(workOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean del(Long id) {
        WorkOrder order = this.getById(id);
        if (OrderTypeEnum.QUESTION.getCode().equals(order.getOrderType()) && !WorkOrderStatusEnum.UNTREATED.getCode().equals(order.getWorkOrderStatus())) {
            throw new ValidateCodeException("当前工单状态不是待处理，不能删除！");
        }
        if (OrderTypeEnum.COMPLAINT.getCode().equals(order.getOrderType()) && !WorkOrderStatusEnum.UNAUDITED.getCode().equals(order.getWorkOrderStatus())) {
            throw new ValidateCodeException("当前工单状态不是待审核，不能删除！");
        }
        workOrderFlowLogService.remove(Wrappers.<WorkOrderFlowLog>lambdaQuery()
                .eq(WorkOrderFlowLog::getWorkOrderId, id)
        );
        this.removeById(id);
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferFormalComplaint(LocalDate comparisonDate) {
        LocalDateTime comparisonDateTime = comparisonDate.atTime(LocalTime.now());
        List<WorkOrder> workOrders = this.list(Wrappers.<WorkOrder>lambdaQuery()
                .eq(WorkOrder::getOrderType, OrderTypeEnum.COMPLAINT.getCode())
                .eq(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.CLAIM_IN_EXECUTION.getCode())
                .lt(WorkOrder::getConfirmationClaimDate, comparisonDateTime)
                .select(WorkOrder::getId, WorkOrder::getConfirmationClaimDate)
        );
        if (CollectionUtils.isEmpty(workOrders)) {
            return;
        }
        List<Long> ids = workOrders.stream().map(WorkOrder::getId).collect(Collectors.toList());
        this.update(Wrappers.<WorkOrder>lambdaUpdate()
                .in(WorkOrder::getId, ids)
                .set(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.COMPLAINT_IN_EFFECT.getCode())
                .set(WorkOrder::getIsComplaint, "1")
        );
        Map<Long, WorkOrder> workOrderMap = workOrders.stream().collect(Collectors.toMap(WorkOrder::getId, o -> o));
        List<WorkOrderFlowLog> workOrderFlowLogs = new ArrayList<>();
        List<WorkOrderChatRecord> workOrderChatRecords = new ArrayList<>();
        for (Long id : ids) {
            WorkOrder workOrder = workOrderMap.get(id);
            if (ObjectUtils.isEmpty(workOrder)) {
                continue;
            }
            WorkOrderFlowLog workOrderFlowLog = new WorkOrderFlowLog();
            //操作人
            workOrderFlowLog.setOperator("system");
            workOrderFlowLog.setWorkOrderId(id);
            workOrderFlowLog.setWorkOrderStatus(WorkOrderStatusEnum.COMPLAINT_IN_EFFECT.getCode());
            workOrderFlowLog.setOperation("距离诉求执行已过五个工作日，正式转为投诉单！");
            workOrderFlowLogs.add(workOrderFlowLog);
            //保存系统消息
            WorkOrderChatRecord workOrderChatRecord = new WorkOrderChatRecord();
            workOrderChatRecord.setWorkOrderId(id);
            workOrderChatRecord.setSender("system");
            workOrderChatRecord.setRecipient(workOrder.getCreatedBy());
            workOrderChatRecord.setSenderType("2");
            workOrderChatRecord.setMessage("该投诉单已生效");
            workOrderChatRecord.setSendTime(LocalDateTime.now());
            workOrderChatRecord.setIsRead(String.valueOf(ReadStatusEnum.UNREAD.getCode()));
            workOrderChatRecord.setMessageType("1");
            workOrderChatRecord.setIsSystemMessage("1");
            workOrderChatRecords.add(workOrderChatRecord);
            // 发送站内信
            String title = "投诉编号" + workOrder.getWorkOrderCode() + "有新回复";
            SendMqUtil.sendNotifyMessageFeedback(workOrderChatRecord.getRecipient(), workOrderChatRecord.getSender(), workOrder.getWorkOrderCode(), workOrder.getId().toString(), title, workOrderChatRecord.getMessage());
        }
        //记录工单操作记录
        workOrderFlowLogService.saveBatch(workOrderFlowLogs);
        //保存系统消息
        workOrderChatRecordService.saveBatch(workOrderChatRecords);
    }

    @Override
    public Boolean complaintOrderCustomerClose(List<Long> ids) {
        // 校验
        if (CollectionUtils.isEmpty(ids)) {
            throw new ValidateCodeException("请选择要关闭的投诉单！");
        }
        List<WorkOrder> workOrders = this.list(Wrappers.<WorkOrder>lambdaQuery().in(WorkOrder::getId, ids));
        for (WorkOrder workOrder : workOrders) {
            if (!"2".equals(workOrder.getOrderType())) {
                throw new ValidateCodeException("选择的不是投诉单，不能关闭！");
            }
            if (!WorkOrderStatusEnum.UNTREATED.getCode().equals(workOrder.getWorkOrderStatus()) &&
                    !WorkOrderStatusEnum.PROCESSING.getCode().equals(workOrder.getWorkOrderStatus()) &&
                    !WorkOrderStatusEnum.CLAIM_IN_EXECUTION.getCode().equals(workOrder.getWorkOrderStatus()) &&
                    !WorkOrderStatusEnum.COMPLAINT_IN_EFFECT.getCode().equals(workOrder.getWorkOrderStatus())
            ) {
                throw new ValidateCodeException("选择的投诉单状态不能关闭！");
            }
        }
        // 保存诉求解决日期
        return this.update(null, Wrappers.<WorkOrder>lambdaUpdate()
                .in(WorkOrder::getId, ids)
                .set(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.COMPLETED.getCode())
                .set(WorkOrder::getConfirmationFinishDate, LocalDateTime.now())
        );
    }

    @Override
    public IPage<WorkOrderVO> workOrderPageByServiceOrderType(Page<WorkOrder> page, WorkOrderQuery query) {
        String serviceOrderType = query.getServiceOrderType();
        if (StringUtils.isBlank(serviceOrderType)) {
            return new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        //获取当前登录人的角色
        List<String> roleCodes = getRoleCodes();
        String username = SecurityUtils.getUser().getUsername();
        LambdaQueryWrapper<WorkOrder> wrapper = Wrappers.<WorkOrder>lambdaQuery()
                .eq(WorkOrder::getOrderType, "1")
                .like(StringUtils.isNotBlank(query.getWorkOrderCode()), WorkOrder::getWorkOrderCode, query.getWorkOrderCode())
                .eq(StringUtils.isNotBlank(query.getWorkOrderStatus()), WorkOrder::getWorkOrderStatus, query.getWorkOrderStatus())
                .eq(StringUtils.isNotBlank(query.getUrgency()), WorkOrder::getUrgency, query.getUrgency())
                .orderByDesc(WorkOrder::getCreatedTime);
        // 电商采购专员只能看自己创建的
        if (roleCodes.contains(RoleConstant.DEMAND_REPORTER) || roleCodes.contains(RoleConstant.QUESTION)) {
            wrapper.eq(WorkOrder::getCreatedBy, username);
        } else { // 其他角色无数据
            return new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<SysDictItem> data = remoteDictService.getDictByTypeFromIn(WorkOrderConstant.SERVICE_ORDER_TYPE_DICT, SecurityConstants.FROM_IN).getData();
        if (CollectionUtils.isEmpty(data)) {
            return new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<SysDictItem> dataItems = data.stream().filter(o -> serviceOrderType.equals(o.getValue())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(dataItems)) {
            return new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        String typeName = dataItems.get(0).getLabel();
        // 根据typeName 查询 typeId
        WorkOrderType type = workOrderTypeMapper.selectOne(Wrappers.<WorkOrderType>lambdaQuery()
                .eq(WorkOrderType::getTypeName, typeName)
                .last("limit 1")
        );
        if (ObjectUtils.isEmpty(type)) {
            return new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        wrapper.eq(WorkOrder::getCustomerWorkOrderTypeId, type.getId());
        Page<WorkOrder> workOrderPage = this.page(page, wrapper);
        List<WorkOrder> records = workOrderPage.getRecords();
        //获取返回值
        if (CollectionUtils.isEmpty(records)) {
            return new Page<>(workOrderPage.getCurrent(), workOrderPage.getSize(), workOrderPage.getTotal());
        }
        //提取创建人
        String createBy = records.stream().map(WorkOrder::getCreatedBy).distinct().collect(Collectors.joining(","));

        //提取关联工程师
        String engineerUsername = records.stream()
                .filter(entry -> entry.getEngineerUsername() != null && !entry.getEngineerUsername().isEmpty())
                .map(WorkOrder::getEngineerUsername)
                .distinct()
                .collect(Collectors.joining(","));
        Map<String, SysUser> engineerMap = new HashMap<>();
        List<String> engineerNameList = records.stream().filter(entry -> entry.getEngineerUsername() != null && !entry.getEngineerUsername().isEmpty()).distinct().map(WorkOrder::getEngineerUsername).collect(Collectors.toList());
        Map<String, String> customerServiceNamesMap = engineerService.getCustomerServiceNamesByUserNames(engineerNameList);
        //远程调用获得创建人姓名集
        Map<String, SysUser> createMap = remoteUserService.getUserByUsernames(createBy, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
        //远程调用获得更新人姓名集
        if (StringUtils.isNotBlank(engineerUsername)) {
            engineerMap = remoteUserService.getUserByUsernames(engineerUsername, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
        }
        //提取工单类型id
        List<Long> wordOrderTypeIds = records.stream().map(WorkOrder::getWorkOrderTypeId).collect(Collectors.toList());
        List<WorkOrderType> workOrderTypes = workOrderTypeMapper.selectList(Wrappers.<WorkOrderType>lambdaQuery()
                .in(WorkOrderType::getId, wordOrderTypeIds)
        );
        // 根据 id 分组，每个 id 对应一个 WorkOrderType 对象
        Map<Long, WorkOrderType> groupedWorkOrderTypes = new HashMap<>(16);
        if (CollUtil.isNotEmpty(workOrderTypes)) {
            groupedWorkOrderTypes = workOrderTypes.stream()
                    .collect(Collectors.toMap(WorkOrderType::getId, workOrderType -> workOrderType, (existing, replacement) -> existing));
        }
        Map<Long, WorkOrderType> finalGroupedWorkOrderTypes = groupedWorkOrderTypes;
        Map<String, SysUser> finalEngineerMap = engineerMap;
        return workOrderPage.convert(vo -> {
            WorkOrderVO workOrderVO = new WorkOrderVO();
            BeanUtil.copyProperties(vo, workOrderVO);
            //设置创建人更新人
            setFullName(createMap, finalEngineerMap, vo, workOrderVO);
            // 设置客服名称
            if (customerServiceNamesMap.containsKey(workOrderVO.getEngineerUsername())) {
                workOrderVO.setEngineerUserFullName(customerServiceNamesMap.get(workOrderVO.getEngineerUsername()));
            }
            WorkOrderType workOrderType = finalGroupedWorkOrderTypes.get(vo.getWorkOrderTypeId());
            if (workOrderType != null) {
                workOrderVO.setIsTransferableComplaint(workOrderType.getIsTransferableComplaint());
            }
            return workOrderVO;
        });
    }

    @Override
    public void workOrderSystemAutoConfirm() {
        List<WorkOrder> workOrders = this.list(Wrappers.<WorkOrder>lambdaQuery()
                .eq(WorkOrder::getOrderType, "1")
                .eq(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.CUSTOMER_NOT_CONFIRMED.getCode())
                .select(WorkOrder::getId)
        );
        if (CollectionUtils.isEmpty(workOrders)) {
            return;
        }
        List<Long> ids = workOrders.stream().map(WorkOrder::getId).collect(Collectors.toList());
        Map<Long, WorkOrder> workOrderMap = workOrders.stream().collect(Collectors.toMap(WorkOrder::getId, v -> v));
        // 计算当前日期的前两天（截至 23:59:59）
        LocalDate twoDaysAgoDate = LocalDate.now().minusDays(2);
        LocalDateTime twoDaysAgoDateTime = twoDaysAgoDate.atTime(LocalTime.MAX); // 23:59:59

        List<WorkOrderFlowLog> workOrderFlowLogs = workOrderFlowLogService.list(Wrappers.<WorkOrderFlowLog>lambdaQuery()
                .in(WorkOrderFlowLog::getWorkOrderId, ids)
                .eq(WorkOrderFlowLog::getWorkOrderStatus, WorkOrderStatusEnum.CUSTOMER_NOT_CONFIRMED.getCode())
                .le(WorkOrderFlowLog::getCreatedTime, twoDaysAgoDateTime) // 添加小于等于条件
                .select(WorkOrderFlowLog::getCreatedTime, WorkOrderFlowLog::getWorkOrderId)
        );
        if (CollectionUtils.isEmpty(workOrderFlowLogs)) {
            return;
        }
        List<Long> updateOrderIds = workOrderFlowLogs.stream().map(WorkOrderFlowLog::getWorkOrderId).distinct().collect(Collectors.toList());
        this.update(Wrappers.<WorkOrder>lambdaUpdate()
                .in(WorkOrder::getId, updateOrderIds)
                .set(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.COMPLETED.getCode())
        );
        List<WorkOrderFlowLog> orderFlowLogs = new ArrayList<>();
        List<WorkOrderChatRecord> workOrderChatRecords = new ArrayList<>();
        for (Long orderId : updateOrderIds) {
            WorkOrder workOrder = workOrderMap.get(orderId);
            if (ObjectUtils.isEmpty(workOrder)) {
                continue;
            }
            WorkOrderFlowLog flowLog = new WorkOrderFlowLog();
            // 保存工单流转记录
            flowLog.setWorkOrderId(orderId);
            //操作人
            flowLog.setOperator("system");
            //记录工单操作记录
            flowLog.setWorkOrderStatus(WorkOrderStatusEnum.COMPLETED.getCode());
            flowLog.setOperation("用户确认已解决(系统自动确认)");
            orderFlowLogs.add(flowLog);
            //保存系统消息
            WorkOrderChatRecord workOrderChatRecord = new WorkOrderChatRecord();
            workOrderChatRecord.setWorkOrderId(orderId);
            workOrderChatRecord.setSender("system");
            workOrderChatRecord.setRecipient(workOrder.getCreatedBy());
            workOrderChatRecord.setSenderType("1");
            workOrderChatRecord.setMessage("系统自动确认工单已解决");
            workOrderChatRecord.setSendTime(LocalDateTime.now());
            workOrderChatRecord.setIsRead(String.valueOf(ReadStatusEnum.UNREAD.getCode()));
            workOrderChatRecord.setMessageType("3");
            workOrderChatRecord.setIsSystemMessage("1");
            workOrderChatRecords.add(workOrderChatRecord);
            // 发送站内信
            String title = "服务编号" + workOrder.getWorkOrderCode() + "有新回复";
            SendMqUtil.sendNotifyMessage(workOrderChatRecord.getRecipient(), workOrderChatRecord.getSender(), workOrder.getWorkOrderCode(), workOrder.getId().toString(), workOrder.getWorkOrderTypeId().toString(), workOrder.getWorkOrderTypeName(), title, workOrderChatRecord.getMessage());
        }
        //记录工单操作记录
        workOrderFlowLogService.saveBatch(orderFlowLogs);
        //保存系统消息
        workOrderChatRecordService.saveBatch(workOrderChatRecords);
    }


    /**
     * 获取当前登录人拥有的角色code
     *
     * @return code列表
     */
    private List<String> getRoleCodes() {
        //获取角色id列表
        List<Integer> roleIds = SecurityUtils.getRoles();
        if (ObjectUtil.isEmpty(roleIds)) {
            return new ArrayList<>();
        }
        //获取角色列表
        List<SysRole> roles = remoteRoleService.getRoleListByIds(roleIds, SecurityConstants.FROM_IN).getData();
        //角色编码集
        return roles.stream().map(SysRole::getRoleCode).collect(Collectors.toList());
    }
}
