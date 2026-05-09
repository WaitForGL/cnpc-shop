package com.cnpc.shop.workorder.controller;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.workorder.constant.WorkOrderConstant;
import com.cnpc.shop.workorder.dto.ChatMessageDTO;
import com.cnpc.shop.workorder.entity.WorkOrder;
import com.cnpc.shop.workorder.entity.WorkOrderChatRecord;
import com.cnpc.shop.workorder.enums.MessageTypeEnum;
import com.cnpc.shop.workorder.enums.ReadStatusEnum;
import com.cnpc.shop.workorder.service.EngineerService;
import com.cnpc.shop.workorder.service.HolidaysService;
import com.cnpc.shop.workorder.service.WorkOrderChatService;
import com.cnpc.shop.workorder.service.WorkOrderService;
import com.cnpc.shop.workorder.util.SendMqUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 聊天工作台
 *
 * @author wangyangyang
 * @date 2025-04-21 15:55:29
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class WorkOrderChatController {
    private final SimpMessagingTemplate messagingTemplate;
    private final WorkOrderChatService chatService;
    private final WorkOrderService workService;
    private final RemoteUserService remoteUserService;
    private final HolidaysService holidaysService;

    private static final DateTimeFormatter DATA_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final EngineerService engineerService;

    /**
     * 监听消息并推送
     * @param workOrderId       订单id
     * @param messageDTO        消息体
     * @param principal         信息
     */
    @MessageMapping("/workorder/{workOrderId}/send")
    public void handleMessage(
            @DestinationVariable Long workOrderId,
            @Payload ChatMessageDTO messageDTO,
            Principal principal) {
        String senderUsername = principal.getName();
        // 获取接收人
        String recipient = chatService.getRecipient(workOrderId, messageDTO.getSenderType());
        messageDTO.setRecipientUsername(recipient);
        log.info("接受消息：/workorder/"+workOrderId+"/send/ | messageDTO:" + messageDTO);
        // 校验订单状态以及发送人接收人是否满足条件
        chatService.validateParticipant(workOrderId, senderUsername, messageDTO);
        if (WorkOrderConstant.MESSAGE_TYPE_READ.equals(messageDTO.getMessageType())) {
            // 设置消息为已读
            chatService.setMessageRead(workOrderId, senderUsername);
            return;
        }
        // 3. 构建消息实体（使用枚举代码存储）
        WorkOrderChatRecord chatMessage = new WorkOrderChatRecord();
        chatMessage.setWorkOrderId(workOrderId);
        chatMessage.setSender(senderUsername);
        chatMessage.setRecipient(messageDTO.getRecipientUsername());
        chatMessage.setSenderType(messageDTO.getSenderType());
        chatMessage.setMessage(messageDTO.getContent());
        chatMessage.setMessageType(messageDTO.getMessageType());
        chatMessage.setSendTime(LocalDateTime.now());
        // 初始状态为未读（代码 2）
        chatMessage.setIsRead(String.valueOf(ReadStatusEnum.UNREAD.getCode()));
        chatMessage.setIsSystemMessage("0");
        if (!MessageTypeEnum.CHAT_MESSAGE.getCode().equals(messageDTO.getMessageType())) {
            chatMessage.setIsSystemMessage("1");
        }
        // 保存消息,并修改订单状态
        chatService.saveMessageAndUpdateOrderStatus(chatMessage);
        // 发送实时消息
        boolean userOnline = chatService.isUserOnline(messageDTO.getRecipientUsername());
        log.info("推送消息判断是否接收人是否在线：接收人：" + messageDTO.getRecipientUsername() + ",是否在线：" + userOnline);
        if (userOnline) {
            //提取创建人
            String createBy = chatMessage.getSender() + "," + chatMessage.getRecipient();
            Map<String, SysUser> createMap = remoteUserService.getUserByUsernames(createBy, "1", SecurityConstants.FROM_IN).getData();
            if (CollectionUtils.isNotEmpty(createMap)) {
                if (createMap.containsKey(chatMessage.getSender())) {
                    chatMessage.setSenderName(createMap.get(chatMessage.getSender()).getFullname());
                }
                if (createMap.containsKey(chatMessage.getRecipient())) {
                    chatMessage.setRecipientName(createMap.get(chatMessage.getRecipient()).getFullname());
                }
            }
            // 发送人或接收人如果是客服，则将名称替换为客服名称
            if ("1".equals(chatMessage.getSenderType())) {
                // 客户，替换接收人名称
                chatMessage.setRecipientName(engineerService.getCustomerServiceNameByUserName(chatMessage.getRecipient()));
            } else if ("2".equals(chatMessage.getSenderType())) {
                // 工程师，替换发送人名称
                chatMessage.setSenderName(engineerService.getCustomerServiceNameByUserName(chatMessage.getSender()));
            }
            // 如果是投诉单专员确认诉求生效操作，则补充投诉单诉求确认日期和投诉生效日期
            if (MessageTypeEnum.COMPLAIN_TAKES_EFFECT.getCode().equals(messageDTO.getMessageType())) {
                LocalDateTime now = LocalDateTime.now();
                // 投诉单诉求确认日期
                chatMessage.setConfirmationClaimDate(now);
                // 投诉生效日期
                Map<String, LocalDateTime> stringLocalDateTimeMap = holidaysService.queryWorkingLimitingDate(new HashMap<String, LocalDateTime>() {{
                    put(chatMessage.getWorkOrderId().toString(), now);
                }}, 5);
                if (CollectionUtils.isNotEmpty(stringLocalDateTimeMap) && stringLocalDateTimeMap.containsKey(chatMessage.getWorkOrderId().toString())) {
                    chatMessage.setComplaintEffectiveDate(stringLocalDateTimeMap.get(chatMessage.getWorkOrderId().toString()));
                }
            }
            messagingTemplate.convertAndSendToUser(
                    messageDTO.getRecipientUsername(),
                    "/queue/workorder/" + workOrderId,
                    chatMessage
            );
            log.info("推送消息成功，接收人:"+messageDTO.getRecipientUsername() + ",workOrderId:" + workOrderId + ",chatMessage:" + chatMessage);
            // 给接收人推送消息弹窗使用
            chatService.pushReceivedNewMessage(messageDTO.getRecipientUsername(), chatMessage);
            // 只给接收人是客服(工程师)推送消息，告知前端需要更新工作台聊天列表消息发送人是客户，则接收人是客服(工程师)
            if (WorkOrderConstant.USER_TYPE_CUSTOMER.equals(messageDTO.getSenderType())) {
                chatService.pushUpdateWorkbenchOrderList(messageDTO.getRecipientUsername());
            }
        }
        // 如果是用户确认时，发送站内信消息
//        if (WorkOrderConstant.USER_TYPE_ENGINEER.equals(messageDTO.getSenderType())) {
            WorkOrder order = workService.getById(chatMessage.getWorkOrderId());

            String concat = StringUtils.isNotBlank(chatMessage.getMessage()) ? chatMessage.getMessage() : "";
            //工单
            if (WorkOrderConstant.WORK_ORDER_PROBLEM.equals(order.getOrderType())) {
//                SendMqUtil.sendNotifyMessage(vo, order.getWorkOrderCode(), workOrderId.toString(), LocalDateTime.now().format(DATA_FORMAT), order.getWorkOrderTypeId().toString(), order.getWorkOrderTypeName());
                String title = "服务编号"+order.getWorkOrderCode()+"有新回复";
                SendMqUtil.sendNotifyMessage(messageDTO.getRecipientUsername(), chatMessage.getSender(),order.getWorkOrderCode(), workOrderId.toString(), order.getWorkOrderTypeId().toString(), order.getWorkOrderTypeName(), title, concat);
                log.info("已成功发送工单站内信！code:" + order.getWorkOrderCode());
            }
            //投诉单
            if (WorkOrderConstant.WORK_ORDER_COMPLAINT.equals(order.getOrderType())) {
//                SendMqUtil.sendNotifyMessageFeedback(vo, order.getWorkOrderCode(), workOrderId.toString(),LocalDateTime.now().format(DATA_FORMAT), null, null);
                String title = "投诉编号"+order.getWorkOrderCode()+"有新回复";
                SendMqUtil.sendNotifyMessageFeedback(messageDTO.getRecipientUsername(), chatMessage.getSender(), order.getWorkOrderCode(), workOrderId.toString(), title, concat);
                log.info("已成功发送投诉单站内信！code:" + order.getWorkOrderCode());
            }
        }
//    }
}