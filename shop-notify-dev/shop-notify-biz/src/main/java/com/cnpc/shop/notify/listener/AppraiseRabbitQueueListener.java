package com.cnpc.shop.notify.listener;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.cnpc.shop.notify.constant.SendStatus;
import com.cnpc.shop.notify.entity.PrivateMessage;
import com.cnpc.shop.notify.mapper.PrivateMessageMapper;
import com.rabbitmq.client.Channel;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

/**
* @ClassName AppraiseRabbitQueueListener.java
* @author zhangshuai
* @date 2023/3/15
* @Description 人事测评监听
*/
@Component
@Slf4j
@AllArgsConstructor
public class AppraiseRabbitQueueListener {

    private final PrivateMessageMapper privateMessageMapper;


    @RabbitListener(queuesToDeclare = {@Queue("inside_notice_code_queue")})
    @RabbitHandler
    @SneakyThrows
    public void receiveDonTask(String data, Message message, Channel channel) {
        //消息id
        String msgId = (String) message.getMessageProperties().getHeaders().get("spring_returned_message_correlation");

        // 获取入参
        Map map = JSON.parseObject(data, Map.class);
        String messageType = map.get("messageType") == null ? null : String.valueOf(map.get("messageType"));
        //判断是否为催办消息
        if(ObjectUtil.isNotNull(messageType) && messageType.equals("12")){
            buildMessage(data, message, channel, msgId);
            return;
        }
        String userName = map.get("userName") == null ? null : String.valueOf(map.get("userName"));
        String fullName = map.get("fullName") == null ? null : String.valueOf(map.get("fullName"));
        String questionnaireUrl = map.get("questionnaireUrl") == null ? null : String.valueOf(map.get("questionnaireUrl"));
        String sendSys = map.get("sendSys") == null ? null : String.valueOf(map.get("sendSys"));
        String questionnaireId = map.get("questionnaireId") == null ? null : String.valueOf(map.get("questionnaireId"));
        //组装通知标题
        String title = "尊敬的领导"+fullName+"，您好，人事处向您发起工作满意度网上测评，希望您能够百忙之中抽出一点时间填写此问卷，您的支持就是我们前进的动力，感谢您的支持！测评链接："+questionnaireUrl+"。";
        //创建消息实体
        PrivateMessage privateMessage = new PrivateMessage();
        //消息ID
        privateMessage.setMessageId(msgId);
        //接受人
        privateMessage.setAcceptUserName(userName);
        //消息类型
        privateMessage.setMessageType(messageType);
        //标题
        privateMessage.setTitle(title);
        //消息内容
        privateMessage.setContext(title);
        //设置问卷id
        privateMessage.setOrderCode(questionnaireId);
        //发送时间
        privateMessage.setSendTime(LocalDateTime.now());
        //创建时间
        privateMessage.setCreatedTime(LocalDateTime.now());
        //发送系统：1、移动办公系统通知 2、人事测评消息通知；3、满意度调查消息通
        privateMessage.setSendSys(sendSys);
        //是否已读
        privateMessage.setReadStatus(SendStatus.READ_STATUS_TWO.getValue());
        privateMessageMapper.insert(privateMessage);
        log.info("消息通知已保存:{}", JSONObject.toJSONString(privateMessage));

        //处理成功  更新状态
        channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
    }

    /**
     * 督察督办内部消息处理
     * @param data
     * @param message
     * @param channel
     * @param msgId
     */
    @SneakyThrows
    private void buildMessage(String data, Message message, Channel channel, String msgId){
        // 获取入参
        Map map = JSON.parseObject(data, Map.class);
        String userName = map.get("userName") == null ? null : String.valueOf(map.get("userName"));
        String reminder = map.get("reminder") == null ? null : String.valueOf(map.get("reminder"));
        String eventName = map.get("eventName") == null ? null : String.valueOf(map.get("eventName"));
        String messageType = map.get("messageType") == null ? null : String.valueOf(map.get("messageType"));
        String sendSys = map.get("sendSys") == null ? null : String.valueOf(map.get("sendSys"));
        //组装通知标题
        String title =  reminder+ "，向您催办了"+ eventName +"，请及时处理。";
        //创建消息实体
        PrivateMessage privateMessage = new PrivateMessage();
        //消息ID
        privateMessage.setMessageId(msgId);
        //接受人
        privateMessage.setAcceptUserName(userName);
        //消息类型
        privateMessage.setMessageType(messageType);
        //标题
        privateMessage.setTitle(title);
        //消息内容
        privateMessage.setContext(title);
        //发送时间
        privateMessage.setSendTime(LocalDateTime.now());
        //创建时间
        privateMessage.setCreatedTime(LocalDateTime.now());
        //发送系统：1、移动办公系统通知 2、人事测评消息通知；3、满意度调查消息通
        privateMessage.setSendSys(sendSys);
        //是否已读
        privateMessage.setReadStatus(SendStatus.READ_STATUS_TWO.getValue());
        privateMessageMapper.insert(privateMessage);
        log.info("消息通知已保存:{}", JSONObject.toJSONString(privateMessage));

        //处理成功  更新状态
        channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
    }

}
