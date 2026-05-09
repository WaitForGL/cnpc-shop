package com.cnpc.shop.workorder.service;

import com.cnpc.shop.workorder.dto.ChatMessageDTO;
import com.cnpc.shop.workorder.entity.WorkOrderChatRecord;

import java.util.List;

/**
 * 聊天工作台
 *
 * @author wangyangyang
 * @date 2025-04-21 15:55:29
 */
public interface WorkOrderChatService {


    /**
     * 验证用户是否有权限访问工单
     * @param workOrderId       工单id
     * @param username          用户
     * @param chatMessageDTO    消息体
     */
    void validateParticipant(Long workOrderId, String username, ChatMessageDTO chatMessageDTO);


    /**
     * 判断用户是否在线（基于STOMP连接状态）
     * @param username      用户名称
     * @return              在线标识
     */
    boolean isUserOnline(String username);

    /**
     * 获取用户id
     * @param username  用户名
     * @return          用id
     */
    Long getUserIdByUsername(String username);


    /**
     * 判断用户是否为工程师（根据角色或用户类型）
     * @param workOrderId       工单id
     * @param username          用户名
     * @return                  角色
     */
    boolean isEngineer(Long workOrderId,String username);

    /**
     * 查询未读消息
     * @param username      接收人
     * @return              未读消息列表
     */
    List<WorkOrderChatRecord> getUnreadMessages(String username);

    /**
     * 推送消息告知前端工作台订单列表需要更新
     * @param username 接收人
     */
    void pushUpdateWorkbenchOrderList(String username);

    /**
     * 保存聊天记录到数据库并修改工单状态
     * @param chatMessage 消息内容
     */
    void saveMessageAndUpdateOrderStatus(WorkOrderChatRecord chatMessage);

    /**
     * 设置用户作为消息接收方，消息是已读的
     * @param workOrderId 工单id
     * @param senderUsername 用户
     */
    void setMessageRead(Long workOrderId, String senderUsername);

    /**
     * 推送接收到的新消息通知
     * @param recipientUsername 接收人
     * @param chatMessage 消息
     */
    void pushReceivedNewMessage(String recipientUsername, WorkOrderChatRecord chatMessage);

    /**
     * 获取消息接收人
     * @param workOrderId 工单id
     * @param senderType 用户类型（1.客户 2.工程师）
     * @return 接收人用户名
     */
    String getRecipient(Long workOrderId, String senderType);
}