package com.cnpc.shop.workorder.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.workorder.constant.RedisConstant;
import com.cnpc.shop.workorder.entity.WorkOrder;
import com.cnpc.shop.workorder.entity.WorkOrderChatRecord;
import com.cnpc.shop.workorder.service.EngineerService;
import com.cnpc.shop.workorder.service.WorkOrderChatRecordService;
import com.cnpc.shop.workorder.service.WorkOrderService;
import com.cnpc.shop.workorder.util.RedisUtil;
import com.cnpc.shop.workorder.vo.CharRecordVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 工单聊天记录表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@RestController
@AllArgsConstructor
@RequestMapping("/workOrderChatRecord")
@Api(value = "workOrderChatRecord", tags = "工单聊天记录表管理")
public class WorkOrderChatRecordController {

    private final WorkOrderChatRecordService workOrderChatRecordService;
    private final WorkOrderService workOrderService;
    private final RemoteUserService remoteUserService;
    private final RedisUtil redisUtil;
    private final EngineerService engineerService;

    /**
     * 通过工单id查询工单聊天记录表
     *
     * @param workOrderId workOrderId
     * @return R
     */
    @ApiOperation(value = "通过工单id查询聊天记录", notes = "通过id查询")
    @GetMapping("/queryChatRecordOnWorkOrderId")
    public R<CharRecordVO> queryChatRecordOnWorkOrderId(@RequestParam("workOrderId") Long workOrderId) {
        String username = SecurityUtils.getUser().getUsername();
        WorkOrder order = workOrderService.getById(workOrderId);
        if (ObjectUtils.isEmpty(order)) {
            throw new ValidateCodeException("工单不存在！");
        }
//        //从缓存中获取数据
//        List<String> cacheList = redisUtil.getHashAllToList(RedisConstant.WORK_ORDER_PRE + workOrderId);
//        List<WorkOrderChatRecord> cacheObject = new ArrayList<>(cacheList.size());
//        for (String cache : cacheList) {
//            WorkOrderChatRecord record = JSON.parseObject(cache, WorkOrderChatRecord.class);
//            cacheObject.add(record);
//        }
//        cacheObject.sort(Comparator.comparingLong(WorkOrderChatRecord::getId));
//        //缓存数据和数据库数据拼接
        List<WorkOrderChatRecord> list = workOrderChatRecordService.list(Wrappers.<WorkOrderChatRecord>lambdaQuery()
                .eq(WorkOrderChatRecord::getWorkOrderId, workOrderId)
                .orderByAsc(WorkOrderChatRecord::getSendTime)
        );
//        list.addAll(cacheObject);
        if (CollectionUtils.isNotEmpty(list)) {
            Set<String> userNameSet = new HashSet<>();
            for (WorkOrderChatRecord workOrderChatRecord : list) {
                if (StringUtils.isNotBlank(workOrderChatRecord.getRecipient())) {
                    userNameSet.add(workOrderChatRecord.getRecipient());
                }
                if (StringUtils.isNotBlank(workOrderChatRecord.getSender())) {
                    userNameSet.add(workOrderChatRecord.getSender());
                }
            }
            String userNames = String.join(",", userNameSet);
            // 设置发送人、接收人姓名
            Map<String, String> serviceNamesMap = engineerService.getCustomerServiceNamesByUserNames(new ArrayList<>(userNameSet));
            Map<String, SysUser> userMap = remoteUserService.getUserByUsernames(userNames, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
            for (WorkOrderChatRecord workOrderChatRecord : list) {
                if (userMap.containsKey(workOrderChatRecord.getSender())) {
                    workOrderChatRecord.setSenderName(userMap.get(workOrderChatRecord.getSender()).getFullname());
                }
                if (userMap.containsKey(workOrderChatRecord.getRecipient())) {
                    workOrderChatRecord.setRecipientName(userMap.get(workOrderChatRecord.getRecipient()).getFullname());
                }
                if ("1".equals(workOrderChatRecord.getSenderType())) {
                    // 设置接收人名称 recipientName
                    if (serviceNamesMap.containsKey(workOrderChatRecord.getRecipient())) {
                        workOrderChatRecord.setRecipientName(serviceNamesMap.get(workOrderChatRecord.getRecipient()));
                    }
                }
                if ("2".equals(workOrderChatRecord.getSenderType())) {
                    // 设置发送人名称 senderName
                    if (serviceNamesMap.containsKey(workOrderChatRecord.getSender())) {
                        workOrderChatRecord.setSenderName(serviceNamesMap.get(workOrderChatRecord.getSender()));
                    }
                }
            }
            //对数据去重
//            Map<Long, WorkOrderChatRecord> personMap = list.stream()
//                    .collect(Collectors.toMap(WorkOrderChatRecord::getId, p -> p, (existing, replacement) -> existing));
//            list = new ArrayList<>(personMap.values());
//            // 将当前用户发送的消息变成已读
//            workOrderChatRecordService.update(Wrappers.<WorkOrderChatRecord>lambdaUpdate()
//                    .in(WorkOrderChatRecord::getId, list.stream().map(WorkOrderChatRecord::getId).collect(Collectors.toList()))
//                    .and(o ->
//                            o.eq(WorkOrderChatRecord::getSender, username)
//                                    .or()
//                                    .eq(WorkOrderChatRecord::getRecipient, username)
//                    )
//                    .set(WorkOrderChatRecord::getIsRead, "1")
//            );
            // 将当前用户发送的消息变成已读
            workOrderChatRecordService.update(Wrappers.<WorkOrderChatRecord>lambdaUpdate()
                    .in(WorkOrderChatRecord::getId, list.stream().map(WorkOrderChatRecord::getId).collect(Collectors.toList()))
                    .and(o->
                            o.eq(WorkOrderChatRecord::getSender, username)
                                    .or()
                                    .eq(WorkOrderChatRecord::getRecipient, username)
                    )
                    .set(WorkOrderChatRecord::getIsRead, "1")
            );
        }
        CharRecordVO vo = new CharRecordVO();
        vo.setWorkOrderStatus(order.getWorkOrderStatus());
        vo.setWorkOrderChatRecord(list);
        return R.ok(vo);
    }
}
