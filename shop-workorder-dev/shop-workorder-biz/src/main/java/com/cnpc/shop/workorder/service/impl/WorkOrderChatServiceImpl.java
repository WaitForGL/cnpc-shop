package com.cnpc.shop.workorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.*;
import com.alibaba.fastjson.JSON;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.workorder.constant.RedisConstant;
import com.cnpc.shop.workorder.constant.WorkOrderConstant;
import com.cnpc.shop.workorder.dto.ChatMessageDTO;
import com.cnpc.shop.workorder.dto.WorkOrderFlowLogDTO;
import com.cnpc.shop.workorder.entity.WorkOrder;
import com.cnpc.shop.workorder.entity.WorkOrderChatRecord;
import com.cnpc.shop.workorder.enums.MessageTypeEnum;
import com.cnpc.shop.workorder.enums.OrderTypeEnum;
import com.cnpc.shop.workorder.enums.SenderTypeEnum;
import com.cnpc.shop.workorder.enums.WorkOrderStatusEnum;
import com.cnpc.shop.workorder.mapper.WorkOrderChatRecordMapper;
import com.cnpc.shop.workorder.mapper.WorkOrderMapper;
import com.cnpc.shop.workorder.service.WorkOrderChatService;
import com.cnpc.shop.workorder.service.WorkOrderFlowLogService;
import com.cnpc.shop.workorder.util.RedisUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 聊天工作台
 *
 * @author wyy
 * @date 2025-04-29
 */
@Slf4j
@Service
@AllArgsConstructor
public class WorkOrderChatServiceImpl implements WorkOrderChatService {

    private final WorkOrderMapper workOrderMapper;

    private final WorkOrderChatRecordMapper workOrderChatRecordMapper;

    private static final Logger logger = LoggerFactory.getLogger(WorkOrderChatServiceImpl.class);
    private final SimpUserRegistry simpUserRegistry;

    private final SimpMessagingTemplate messagingTemplate;
    private final RedisUtil redisUtil;
    private final WorkOrderFlowLogService workOrderFlowLogService;


    /**
     * 验证用户是否为工单参与者（客户或工程师）
     *
     * @param workOrderId    工单id
     * @param username       用户名
     * @param chatMessageDTO 消息内容
     */
    @Override
    public void validateParticipant(Long workOrderId, String username, ChatMessageDTO chatMessageDTO) {
        try {
            WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
            if (BeanUtil.isEmpty(workOrder)) {
                throw new ValidateCodeException("工单不存在");
            }
            if (StringUtils.isBlank(workOrder.getOrderType())) {
                throw new ValidateCodeException("工单类型不能为空！");
            }
            if (StringUtils.isBlank(chatMessageDTO.getMessageType())) {
                throw new ValidateCodeException("消息类型不能为空！");
            }
            if (StringUtils.isBlank(workOrder.getWorkOrderStatus())) {
                throw new ValidateCodeException("工单状态不能为空！");
            }
            // 工单类型校验
            verificationOrderType(workOrder.getOrderType(), chatMessageDTO);
            // 工单状态校验
            verificationOrderStatus(workOrder.getWorkOrderStatus(), chatMessageDTO);
            //验证工单该用户是否有权限
            String senderType = chatMessageDTO.getSenderType();
            if (StringUtils.isBlank(senderType)) {
                throw new ValidateCodeException("用户类型不能为空");
            }
            switch (senderType) {
                // 客户
                case "1":
                    if(!workOrder.getCreatedBy().equals(username) && workOrder.getEngineerUsername().equals(chatMessageDTO.getRecipientUsername())) {
                        throw new ValidateCodeException("无权访问此工单");
                    }
                    break;
                // 工程师
                case "2":
                    if(!workOrder.getEngineerUsername().equals(username) && workOrder.getCreatedBy().equals(chatMessageDTO.getRecipientUsername())) {
                        throw new ValidateCodeException("无权访问此工单");
                    }
                    break;
                default:
                    throw new ValidateCodeException("无权访问此工单");
            }
        } catch (Exception e) {
            throw new ValidateCodeException("验证工单权限出现异常");
        }
    }

    private void verificationOrderStatus(String workOrderStatus, ChatMessageDTO chatMessageDTO) {
        // 消息类型（0.标识为已读消息，1.聊天消息，2.工单请求提交用户确认，3.工单用户确认已解决，4.工单用户确认未解决，5.投诉单专员确认诉求生效，6.投诉单专员关闭工单，确认不是投诉。7.投诉单客户确认已解决）
        MessageTypeEnum messageTypeEnum = MessageTypeEnum.getEnumByCode(chatMessageDTO.getMessageType());
        switch (messageTypeEnum) {
            // 消息设置为已读
            case READ_MESSAGE:
                return;
            // 聊天消息
            case CHAT_MESSAGE:
                // 工单状态 -1:已关单(投诉专员确认不是投诉) 1:待审核 2:已驳回 3:待处理 4:正在处理 5:已撤销 6:待客户确认 7:已完成 8.诉求执行中 9.诉求期到，投诉已生效(不能聊天了)
                if (!workOrderStatus.equals(WorkOrderStatusEnum.PROCESSING.getCode()) && !workOrderStatus.equals(WorkOrderStatusEnum.CUSTOMER_NOT_CONFIRMED.getCode()) &&
                !workOrderStatus.equals(WorkOrderStatusEnum.CLAIM_IN_EXECUTION.getCode())
                ) {
                    // 工单状态不是 正在处理
                    throw new ValidateCodeException("工单还未开始或已关闭，不能进行聊天！");
                }
                break;
            // 请求提交用户确认
            case QUESTION_USER_CONFIRMATION_MESSAGE:
                // 工单状态1:待审核2：已驳回3:待处理4:正在处理5:已撤销6:待客户确认7:已完成 -1:已关单
                if (!WorkOrderConstant.BEING_PROCESSED.equals(workOrderStatus)) {
                    // 工单状态不是 正在处理
                    throw new ValidateCodeException("工单状态不是正在处理中，不能发送用户确认消息！");
                }
                break;
            // 用户确认已解决
            case QUESTION_RESOLVED:
                // 工单状态1:待审核2：已驳回3:待处理4:正在处理5:已撤销6:待客户确认7:已完成 -1:已关单
                if (!WorkOrderConstant.WAITING_FOR_CUSTOMER_CONFIRMATION.equals(workOrderStatus) && !WorkOrderConstant.BEING_PROCESSED.equals(workOrderStatus)) {
                    // 工单状态不是 待客户确认
                    throw new ValidateCodeException("工单状态不能操作为工单已解决！");
                }
                break;
            // 用户确认未解决
            case QUESTION_UNRESOLVED:
                // 工单状态1:待审核2：已驳回3:待处理4:正在处理5:已撤销6:待客户确认7:已完成 -1:已关单
                if (!WorkOrderConstant.WAITING_FOR_CUSTOMER_CONFIRMATION.equals(workOrderStatus)) {
                    // 工单状态不是 待客户确认
                    throw new ValidateCodeException("工单状态不是待客户确认，不能发起待客户确认！");
                }
                break;
            // 投诉单专员确认诉求生效
            case COMPLAIN_TAKES_EFFECT:
                if (!workOrderStatus.equals(WorkOrderStatusEnum.PROCESSING.getCode())
                ) {
                    // 工单状态不是 正在处理
                    throw new ValidateCodeException("工单状态不是正在处理，不能确认诉求生效！");
                }
                break;
            // 投诉单专员关闭工单，确认不是投诉
            case COMPLAIN_IS_NOT:
                if (!workOrderStatus.equals(WorkOrderStatusEnum.PROCESSING.getCode())
                ) {
                    // 工单状态不是 正在处理
                    throw new ValidateCodeException("工单状态不是正在处理，不能关闭工单！");
                }
                break;
            // 投诉单客户确认已解决
            case COMPLAIN_RESOLVED:
                break;
            default:
                throw new ValidateCodeException("消息类型异常");
        }
    }

    /**
     * 消息工单类型校验
     * @param orderType 工单类型
     * @param chatMessageDTO 消息
     */
    private void verificationOrderType(String orderType, ChatMessageDTO chatMessageDTO) {
        OrderTypeEnum orderTypeEnum = OrderTypeEnum.getEnumByCode(orderType);
        MessageTypeEnum messageTypeEnum = MessageTypeEnum.getEnumByCode(chatMessageDTO.getMessageType());
        switch (orderTypeEnum) {
            case QUESTION:
                switch (messageTypeEnum) {
                    case READ_MESSAGE:
                    case CHAT_MESSAGE:
                    case QUESTION_USER_CONFIRMATION_MESSAGE:
                    case QUESTION_RESOLVED:
                    case QUESTION_UNRESOLVED:
                        break;
                    case COMPLAIN_TAKES_EFFECT:
                    case COMPLAIN_IS_NOT:
                    case COMPLAIN_RESOLVED:
                        throw new ValidateCodeException("消息类型与订单类型不服，发送消息失败！");
                }
                break;
            case COMPLAINT:
                switch (messageTypeEnum) {
                    case READ_MESSAGE:
                    case CHAT_MESSAGE:
                    case COMPLAIN_TAKES_EFFECT:
                    case COMPLAIN_IS_NOT:
                    case COMPLAIN_RESOLVED:
                        break;
                    case QUESTION_USER_CONFIRMATION_MESSAGE:
                    case QUESTION_RESOLVED:
                    case QUESTION_UNRESOLVED:
                        throw new ValidateCodeException("消息类型与订单类型不服，发送消息失败！");
                }
                break;
            default:
                throw new ValidateCodeException("消息类型不正确，发送消息失败！");
        }
    }

    /**
     * 判断用户是否在线（通过STOMP连接状态）
     */
    @Override
    public boolean isUserOnline(String username) {
        Set<SimpUser> users = simpUserRegistry.getUsers();
        if (CollectionUtils.isNotEmpty(users)) {
            List<String> strings = users.stream().map(SimpUser::getName).collect(Collectors.toList());
            log.info("websocket在线用户列表为：" + strings);
        } else {
            log.info("websocket无在线用户");
        }
        return simpUserRegistry.getUser(username) != null;
    }

    @Override
    public Long getUserIdByUsername(String username) {
        return null;
    }


    /**
     * 判断用户是否为工程师（根据角色或用户类型）
     */
    @Override
    public boolean isEngineer(Long workOrderId, String username) {
        try {
            WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
            //验证是否为客服
            return username.equals(workOrder.getEngineerUsername());
        } catch (Exception e) {
            // 记录错误信息
            logger.error("判断用户是否为工程师时出错，用户名: {}", username, e);
            // 使用上下文信息重新抛出异常
            return false;
        }
    }

    /**
     * 查询未读消息
     *
     * @param username 接收人
     * @return 未读消息列表
     */
    @Override
    public List<WorkOrderChatRecord> getUnreadMessages(String username) {
        return workOrderChatRecordMapper.selectList(Wrappers.<WorkOrderChatRecord>lambdaQuery()
                .eq(WorkOrderChatRecord::getRecipient, username)
                .eq(WorkOrderChatRecord::getIsRead, "2")
        );
    }

    @Override
    public void pushUpdateWorkbenchOrderList(String username) {
        // 推送消息
        boolean isOnline = this.isUserOnline(username);
        if (isOnline) {
            messagingTemplate.convertAndSendToUser(
                    username,
                    "/queue/workorder/updateWorkOrderFlag",
                    username
            );
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMessageAndUpdateOrderStatus(WorkOrderChatRecord chatMessage) {
        try {
            // 保存消息
            workOrderChatRecordMapper.insert(chatMessage);
//            chatMessage.setId(IdWorker.getId());
//
//            redisUtil.saveHash(RedisConstant.WORK_ORDER_PRE + chatMessage.getWorkOrderId(), chatMessage.getId() + "", JSON.toJSONString(chatMessage));
//            redisUtil.saveListRight(RedisConstant.CHAT_MESSAGE, JSON.toJSONString(chatMessage));

            // 更新订单状态
            MessageTypeEnum messageTypeEnum = MessageTypeEnum.getEnumByCode(chatMessage.getMessageType());
            // 消息类型（1.聊天消息，2.请求提交用户确认，3.用户确认已解决，4.用户确认未解决）
            // 工单状态1:待审核2：已驳回3:待处理4:正在处理5:已撤销6:待客户确认7:已完成 -1:已关单
            WorkOrderFlowLogDTO flowLogDTO = new WorkOrderFlowLogDTO();
            switch (messageTypeEnum) {
                // 聊天消息
                case CHAT_MESSAGE:
                    break;
                // 请求提交用户确认
                case QUESTION_USER_CONFIRMATION_MESSAGE:
                    // 更新工单状态
                    workOrderMapper.update(null, Wrappers.<WorkOrder>lambdaUpdate()
                            .eq(WorkOrder::getId, chatMessage.getWorkOrderId())
                            .set(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.CUSTOMER_NOT_CONFIRMED.getCode())
                    );
                    // 保存工单流转记录
                    flowLogDTO.setWorkOrderId(chatMessage.getWorkOrderId());
                    //操作人
                    flowLogDTO.setOperator(chatMessage.getSender());
                    //记录工单操作记录
                    flowLogDTO.setWorkOrderStatus(WorkOrderStatusEnum.CUSTOMER_NOT_CONFIRMED.getCode());
                    flowLogDTO.setOperation("请求提交用户确认");
                    workOrderFlowLogService.saveWorkOrderFlowLog(flowLogDTO);
                    break;
                // 用户确认已解决
                case QUESTION_RESOLVED:
                    workOrderMapper.update(null, Wrappers.<WorkOrder>lambdaUpdate()
                            .eq(WorkOrder::getId, chatMessage.getWorkOrderId())
                            .set(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.COMPLETED.getCode())
                    );
                    // 保存工单流转记录
                    flowLogDTO.setWorkOrderId(chatMessage.getWorkOrderId());
                    //操作人
                    flowLogDTO.setOperator(chatMessage.getSender());
                    //记录工单操作记录
                    flowLogDTO.setWorkOrderStatus(WorkOrderStatusEnum.COMPLETED.getCode());
                    flowLogDTO.setOperation("用户确认已解决");
                    workOrderFlowLogService.saveWorkOrderFlowLog(flowLogDTO);
                    break;
                // 用户确认未解决
                case QUESTION_UNRESOLVED:
                    workOrderMapper.update(null, Wrappers.<WorkOrder>lambdaUpdate()
                            .eq(WorkOrder::getId, chatMessage.getWorkOrderId())
                            .set(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.PROCESSING.getCode())
                    );
                    // 保存工单流转记录
                    flowLogDTO.setWorkOrderId(chatMessage.getWorkOrderId());
                    //操作人
                    flowLogDTO.setOperator(chatMessage.getSender());
                    //记录工单操作记录
                    flowLogDTO.setWorkOrderStatus(WorkOrderStatusEnum.PROCESSING.getCode());
                    flowLogDTO.setOperation("用户确认未解决，工单继续沟通处理中");
                    workOrderFlowLogService.saveWorkOrderFlowLog(flowLogDTO);
                    break;
                // 投诉单专员确认诉求生效
                case COMPLAIN_TAKES_EFFECT:
                    workOrderMapper.update(null, Wrappers.<WorkOrder>lambdaUpdate()
                            .eq(WorkOrder::getId, chatMessage.getWorkOrderId())
                            .set(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.CLAIM_IN_EXECUTION.getCode())
                            .set(WorkOrder::getConfirmationClaimDate, LocalDateTime.now())
                    );
                    // 保存工单流转记录
                    flowLogDTO.setWorkOrderId(chatMessage.getWorkOrderId());
                    //操作人
                    flowLogDTO.setOperator(chatMessage.getSender());
                    //记录工单操作记录
                    flowLogDTO.setWorkOrderStatus(WorkOrderStatusEnum.CLAIM_IN_EXECUTION.getCode());
                    flowLogDTO.setOperation("投诉单专员确认诉求生效");
                    workOrderFlowLogService.saveWorkOrderFlowLog(flowLogDTO);
                    break;
                // 投诉单专员关闭工单，确认不是投诉
                case COMPLAIN_IS_NOT:
                    workOrderMapper.update(null, Wrappers.<WorkOrder>lambdaUpdate()
                            .eq(WorkOrder::getId, chatMessage.getWorkOrderId())
                            .set(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.CLOSED.getCode())
                    );
                    // 保存工单流转记录
                    flowLogDTO.setWorkOrderId(chatMessage.getWorkOrderId());
                    //操作人
                    flowLogDTO.setOperator(chatMessage.getSender());
                    //记录工单操作记录
                    flowLogDTO.setWorkOrderStatus(WorkOrderStatusEnum.CLOSED.getCode());
                    flowLogDTO.setOperation("投诉单专员关闭工单，确认不是投诉");
                    workOrderFlowLogService.saveWorkOrderFlowLog(flowLogDTO);
                    break;
                // 投诉单客户确认已解决
                case COMPLAIN_RESOLVED:
                    // 保存诉求解决日期
                    workOrderMapper.update(null, Wrappers.<WorkOrder>lambdaUpdate()
                            .eq(WorkOrder::getId, chatMessage.getWorkOrderId())
                            .set(WorkOrder::getWorkOrderStatus, WorkOrderStatusEnum.COMPLETED.getCode())
                            .set(WorkOrder::getConfirmationFinishDate, LocalDateTime.now())
                    );
                    // 保存工单流转记录
                    flowLogDTO.setWorkOrderId(chatMessage.getWorkOrderId());
                    //操作人
                    flowLogDTO.setOperator(chatMessage.getSender());
                    //记录工单操作记录
                    flowLogDTO.setWorkOrderStatus(WorkOrderStatusEnum.COMPLETED.getCode());
                    flowLogDTO.setOperation("投诉单客户确认已解决");
                    workOrderFlowLogService.saveWorkOrderFlowLog(flowLogDTO);
                    break;
                default:
                    throw new ValidateCodeException("消息类型异常");
            }
        } catch (Exception e) {
            logger.error("保存聊天记录到数据库时出错，消息ID: {}", chatMessage.getId(), e);
            throw new ValidateCodeException("保存聊天记录到数据库时出错，消息ID: {}" + chatMessage.getId());
        }
    }

    @Override
    public void setMessageRead(Long workOrderId, String senderUsername) {
        workOrderChatRecordMapper.update(null, Wrappers.<WorkOrderChatRecord>lambdaUpdate()
                .eq(WorkOrderChatRecord::getWorkOrderId, workOrderId)
                .eq(WorkOrderChatRecord::getRecipient, senderUsername)
                .set(WorkOrderChatRecord::getIsRead, "1")
        );
    }

    @Override
    public void pushReceivedNewMessage(String username, WorkOrderChatRecord chatMessage) {
        // 推送消息
        boolean isOnline = this.isUserOnline(username);
        if (isOnline) {
            messagingTemplate.convertAndSendToUser(
                    username,
                    "/queue/workorder/newMessage/" + username,
                    chatMessage
            );
        }
    }

    @Override
    public String getRecipient(Long workOrderId, String senderType) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (ObjectUtils.isEmpty(workOrder)) {
            throw new ValidateCodeException("无法查询到此工单！");
        }
        if (SenderTypeEnum.CUSTOMER.getCode().equals(Integer.valueOf(senderType))) {
            return workOrder.getEngineerUsername();
        }
        else if (SenderTypeEnum.ENGINEER.getCode().equals(Integer.valueOf(senderType))) {
            return workOrder.getCreatedBy();
        } else {
            throw new ValidateCodeException("用户类型不能为空！");
        }
    }
}