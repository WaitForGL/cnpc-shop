package com.cnpc.shop.standardcommodity.util;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.cnpc.shop.admin.api.vo.UserVO;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.constant.MqConstant;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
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
     * 发送SMSMQ消息
     */
    public static void sendSmsMessage(String evaluationBatchCode, String completionTime, UserVO userVO) {
        //填充参数
        Map<String, String> paramMap = new HashMap<>(16);
        paramMap.put("phoneNumber", userVO.getPhone());
        paramMap.put("userId", userVO.getUserId()+"");
        paramMap.put("userName", userVO.getUsername());
        paramMap.put("templateCode", MqConstant.START_REVIEW_TEMPLATE_CODE);
        paramMap.put("systemCode", MqConstant.SYSTEM_CODE_KEY);
        paramMap.put("content", "评审批次[" + evaluationBatchCode + "]重复商品已清理完毕（完成时间：" + completionTime + "），当前可正常发起评审，请及时处理。");
        paramMap.put("sendSys", MqConstant.SEND_SYS);
        // 评审批次号
        paramMap.put("approvalBatch", evaluationBatchCode);
        // 评审完成时间
        paramMap.put("completionTime", completionTime);
        //rabbitmq 消息通知
        sendMqMessage(paramMap, MqConstant.SMS_SEND_KEY);
    }

    /**
     * 发送Mq消息
     *
     * @param paramMap 发送参数
     * @param key      通道key
     */
    public static void sendMqMessage(Map<String, String> paramMap, String key) {
        RabbitTemplate rabbitTemplate = SpringContextHolder.getBean(RabbitTemplate.class);
        //rabbitmq 消息通知
        rabbitTemplate.convertAndSend(MqConstant.SMS_EXCHANGE, key, JSON.toJSONString(paramMap), message -> {
                    //消息持久化
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    return message;
                },
                new CorrelationData(UUID.randomUUID().toString().replaceAll("-", "")));
    }

    /**
     * 发送系统内消息
     *
     * @param userVOS 接收人
     * @param evaluationBatchCode 批次号
     */
    public static void sendNotifyMessage(List<UserVO> userVOS, String evaluationBatchCode) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String time = LocalDateTime.now().format(dateTimeFormatter);
        for (UserVO userVO : userVOS) {
            //发消息
            SendMqUtil.sendNotifyMessage(
                    userVO.getUsername(),
                    "评审提醒",
                    "评审批次[" + evaluationBatchCode + "]重复商品已清理完毕（完成时间：" + time + "），当前可正常发起评审，请及时处理。",
                    "1",
                    null,
                    null,
                    null,
                    null,
                    SecurityUtils.getUser().getUsername());
            //发短信
            sendSmsMessage(evaluationBatchCode,time,userVO);
        }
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
    public static void sendNotifyMessage(String recName, String title, String content, String msgType, String orderCode, String categoryId, String categoryName, String hyperlink, String applyUserName) {
        Map<String, String> paramMap = new HashMap<>(16);
        paramMap.put("msgId", IdUtil.randomUUID());
        paramMap.put("recId", recName);
        paramMap.put("title", title);
        paramMap.put("content", content);
        paramMap.put("msgType", msgType);
        paramMap.put("orderCode", orderCode);
        paramMap.put("categoryId", categoryId);
        paramMap.put("categoryName", categoryName);
        paramMap.put("hyperlink", hyperlink);
        paramMap.put("applyUserName", applyUserName);
        //rabbitmq 消息通知
        RabbitTemplate rabbitTemplate = SpringContextHolder.getBean(RabbitTemplate.class);
        rabbitTemplate.convertAndSend(MqConstant.SMS_EXCHANGE, MqConstant.MGS_SEND_KEY, JSON.toJSONString(paramMap), message -> {
            //消息持久化
            message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            return message;
        }, new CorrelationData(UUID.randomUUID().toString().replaceAll("-", "")));
    }


}
