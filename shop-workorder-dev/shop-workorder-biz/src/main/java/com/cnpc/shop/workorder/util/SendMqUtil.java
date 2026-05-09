package com.cnpc.shop.workorder.util;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.cnpc.shop.admin.api.vo.UserVO;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.workorder.constant.MqConstant;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @title: SendMqUtil
 * @Author: wangyangyang
 * @Data: 2024/7/2 16:41
 * @Version 1.0
 */
public class SendMqUtil {


    /**
     * 发送SMSMQ消息 工单问题
     */
    public static void sendSmsMessage(String workOrderCode, String createdTime, UserVO userVO) {
        //填充参数
        Map<String, String> paramMap = new HashMap<>(16);
        paramMap.put("phoneNumber", userVO.getPhone());
        paramMap.put("userId", userVO.getUserId()+"");
        paramMap.put("userName", userVO.getUsername());
        paramMap.put("templateCode", MqConstant.START_REVIEW_TEMPLATE_CODE);
        paramMap.put("systemCode", MqConstant.SYSTEM_CODE_KEY);
        paramMap.put("content", "【服务提醒】尊敬的"+userVO.getFullname()+"您好："+"为了更好的解决您的工单问题，您需要提供更多信息。请通过“电商业务运营平台-工单中心-工作台”反馈。工单编号："+workOrderCode+" 提交时间："+createdTime);
        paramMap.put("sendSys", MqConstant.SEND_SYS_PROBLEM);
        // 工单编号
        paramMap.put("approvalBatch", workOrderCode);
        // 评审完成时间
        paramMap.put("completionTime", createdTime);
        //rabbitmq 消息通知
        sendMqMessage(paramMap, MqConstant.SMS_SEND_KEY);
    }

    /**
     * 发送SMSMQ消息 投诉建议
     */
    public static void sendSmsMessageFeedback(String workOrderCode, String createdTime, UserVO userVO) {
        //填充参数
        Map<String, String> paramMap = new HashMap<>(16);
        paramMap.put("phoneNumber", userVO.getPhone());
        paramMap.put("userId", userVO.getUserId()+"");
        paramMap.put("userName", userVO.getUsername());
        paramMap.put("templateCode", MqConstant.START_REVIEW_TEMPLATE_CODE);
        paramMap.put("systemCode", MqConstant.SYSTEM_CODE_KEY);
        paramMap.put("content", "【工单提醒】尊敬的"+userVO.getFullname()+"您好："+"为了更好的解决您的工单投诉建议，您需要提供更多信息。请通过“电商业务运营平台-工单中心-工作台”反馈。工单编号："+workOrderCode+" 提交时间："+createdTime);
        paramMap.put("sendSys", MqConstant.SEND_SYS_FEEDBACK);
        // 工单编号
        paramMap.put("approvalBatch", workOrderCode);
        // 评审完成时间
        paramMap.put("completionTime", createdTime);
        //rabbitmq 消息通知
        sendMqMessage(paramMap, MqConstant.SMS_QUEUE);
    }

    /**
     * 发送Mq消息
     *
     * @param paramMap 发送参数
     * @param key      通道key
     */
    private static void sendMqMessage(Map<String, String> paramMap, String key) {
        RabbitTemplate rabbitTemplate = SpringContextHolder.getBean(RabbitTemplate.class);
        //rabbitmq 消息通知
        rabbitTemplate.convertAndSend(key, JSON.toJSONString(paramMap), message -> {
                    //消息持久化
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    return message;
                },
                new CorrelationData(UUID.randomUUID().toString().replace("-", "")));
    }

//    /**
//     * 发送系统内消息 工单问题
//     *
//     * @param userVO 接收人
//     * @param workOrderCode 工单编号
//     */
//    public static void sendNotifyMessage(UserVO userVO, String workOrderCode, String orderId,String createdTime,String workOrderTypeId,String workOrderTypeName) {
//            //发消息
//            SendMqUtil.sendNotifyMessage(
//                    userVO.getUsername(),
//                    "服务编号"+workOrderCode+"有新回复",
//                    "【服务提醒】尊敬的"+userVO.getFullname()+"您好："+"为了更好的解决您的工单问题，您需要提供更多信息。请通过“电商业务运营平台-支持服务”反馈。服务编号："+workOrderCode+" 提交时间："+createdTime,
//                    "2",
//                    workOrderCode,
//                    null,
//                    null,
//                    null,
//                    "",
//                    workOrderTypeId,
//                    workOrderTypeName,
//                    orderId
//            );
//    }

    /**
     * 发送系统内消息 工单问题
     *
     * @param recName 接收人
     * @param workOrderCode 工单编号
     */
    public static void sendNotifyMessage(String recName, String applyUserName, String workOrderCode, String orderId,String workOrderTypeId,String workOrderTypeName, String title, String content) {
        //发消息
        SendMqUtil.sendNotifyMessage(
                recName,
//                "服务编号"+workOrderCode+"有新回复",
//                "【服务提醒】尊敬的"+userVO.getFullname()+"您好："+"为了更好的解决您的工单问题，您需要提供更多信息。请通过“电商业务运营平台-支持服务”反馈。服务编号："+workOrderCode+" 提交时间："+createdTime,
                title,
                content,
                "2",
                workOrderCode,
                null,
                null,
                null,
                applyUserName,
                workOrderTypeId,
                workOrderTypeName,
                orderId
        );
    }

//    /**
//     * 发送系统内消息 投诉建议
//     *
//     * @param userVO 接收人
//     * @param workOrderCode 工单编号
//     */
//    public static void sendNotifyMessageFeedback(UserVO userVO, String workOrderCode, String orderId, String createdTime,String workOrderTypeId,String workOrderTypeName) {
//            //发消息
//            SendMqUtil.sendNotifyMessage(
//                    userVO.getUsername(),
//                    "投诉编号"+workOrderCode+"有新回复",
//                    "【服务提醒】尊敬的"+userVO.getFullname()+"您好："+"为了更好的解决您的工单投诉建议，您需要提供更多信息。请通过“电商业务运营平台-支持服务-我要投诉”反馈。投诉编号："+workOrderCode+" 提交时间："+createdTime,
//                    "3",
//                    workOrderCode,
//                    orderId,
//                    null,
//                    null,
//                    null,
//                    "",
//                    workOrderTypeId,
//                    workOrderTypeName
//            );
//    }

    /**
     * 发送系统内消息 投诉建议
     *
     * @param recName 接收人
     * @param workOrderCode 工单编号
     */
    public static void sendNotifyMessageFeedback(String recName, String applyUserName, String workOrderCode, String orderId, String title, String content) {
        //发消息
        SendMqUtil.sendNotifyMessage(
                recName,
//                "投诉编号"+workOrderCode+"有新回复",
//                "【服务提醒】尊敬的"+userVO.getFullname()+"您好："+"为了更好的解决您的工单投诉建议，您需要提供更多信息。请通过“电商业务运营平台-支持服务-我要投诉”反馈。投诉编号："+workOrderCode+" 提交时间："+createdTime,
                title,
                content,
                "3",
                workOrderCode,
                orderId,
                null,
                null,
                applyUserName,
                "",
                "",
                orderId
        );
    }

    /**
     * 发送系统内消息
     *
     * @param recName       接收人
     * @param title         标题
     * @param content       消息内容
     * @param msgType       消息类型
     * @param orderCode     表单编号
     * @param categoryId    分组id
     * @param categoryName  分组名
     * @param hyperlink     链接
     * @param applyUserName 发送人
     */
    private static void sendNotifyMessage(String recName, String title, String content, String msgType, String orderCode, String categoryId, String categoryName, String hyperlink, String applyUserName,String workOrderTypeId,String workOrderTypeName, String orderId) {
        Map<String, String> paramMap = new HashMap<>(16);
        paramMap.put("msgId", IdUtil.randomUUID());
        paramMap.put("recId", recName);
        paramMap.put("title", title);
        paramMap.put("content", content);
        paramMap.put("msgType", msgType);
        paramMap.put("orderCode", orderCode);
        paramMap.put("orderId", orderId);
        paramMap.put("categoryId", categoryId);
        paramMap.put("categoryName", categoryName);
        paramMap.put("hyperlink", hyperlink);
        paramMap.put("workOrderTypeId", workOrderTypeId);
        paramMap.put("workOrderTypeName", workOrderTypeName);
        paramMap.put("applyUserName", applyUserName);
        //rabbitmq 消息通知
        RabbitTemplate rabbitTemplate = SpringContextHolder.getBean(RabbitTemplate.class);
        rabbitTemplate.convertAndSend(MqConstant.MGS_QUEUE, JSON.toJSONString(paramMap), message -> {
            //消息持久化
            message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            return message;
        }, new CorrelationData(UUID.randomUUID().toString().replace("-", "")));
    }


}
