package com.cnpc.shop.xiyu.task;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.cnpc.shop.xiyu.constant.MqConstant;
import com.cnpc.shop.xiyu.dto.*;
import com.cnpc.shop.xiyu.enums.XyMessageEnum;
import com.cnpc.shop.xiyu.service.InterfaceCallService;
import com.cnpc.shop.xiyu.utils.XyInterfaceUtils;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@AllArgsConstructor
public class XyTaskService {

    private final RabbitTemplate rabbitTemplate;

    private final RedisTemplate<String, String> redisTemplate;

    private final InterfaceCallService interfaceCallService;

    private static final String MQ_XY_ERR_MSG = "mq:product:err_msg:xy:";

    /**
     * 每次执行获取所有西域推送的消息，直至消息为空，以保证商品信息为最新
     */
    @XxlJob("xyMessagePullOnAddAndDelHandler")
    public void xyMessagePullAddAndDelHandler() {
        XxlJobHelper.log("start--处理：商品添加、删除消息任务开始执行！");
        String token = interfaceCallService.getXyToken();
        // 1.处理商品添加、删除消息（类型为6）
        sixMessageHandler(token);
        XxlJobHelper.log("end--处理：商品添加、删除消息任务执行结束！");
    }

    /**
     * 每次执行获取所有西域推送的消息，直至消息为空，以保证商品信息为最新
     */
    @XxlJob("xyMessagePullOnShelfHandler")
    public void xyMessagePullOnShelfHandler() {
        XxlJobHelper.log("start--处理：商品上下架变更消息任务开始执行！");
        String token = interfaceCallService.getXyToken();
        // 2.处理商品上下架变更消息（类型为4）
        fourMessageHandler(token);
        XxlJobHelper.log("end--处理：商品上下架变更消息任务执行结束！");
    }

    /**
     * 每次执行获取所有西域推送的消息，直至消息为空，以保证商品信息为最新
     */
    @XxlJob("xyMessagePullOnPriceHandler")
    public void xyMessagePullOnPriceHandler() {
        XxlJobHelper.log("start--处理：商品价格变更消息任务开始执行！");
        String token = interfaceCallService.getXyToken();
        // 3.处理商品价格变更消息（类型为2）
        twoMessageHandler(token);
        XxlJobHelper.log("end--处理：商品价格变更消息任务执行结束！");
    }

    /**
     * 每次执行获取所有西域推送的消息，直至消息为空，以保证商品信息为最新
     */
    @XxlJob("xyMessagePullOnInfoHandler")
    public void xyMessagePullOnInfoHandler() {
        XxlJobHelper.log("start--处理：商品信息变更消息任务开始执行！");
        String token = interfaceCallService.getXyToken();
        // 4.处理商品信息变更消息（类型为16）
        sixteenMessageHandler(token);
        XxlJobHelper.log("end--处理：商品信息变更消息任务执行结束！");
    }

    /**
     * 轮询处理MQ异常消息，将失败的消息和重试次数小于等于300条的数据重新送入队列，消息类型变为待处理
     */
    @XxlJob("xyExceptionMqMessageHandler")
    public void xyExceptionMqMessageHandler() {
        log.info("开始轮询处理MQ异常消息（Redis）");
        // 获取所有失败队列的Key（格式：mq:product:err_msg:xy:队列名）
        Set<String> keys = redisTemplate.keys(MQ_XY_ERR_MSG + "*");
        if (CollectionUtils.isEmpty(keys)) {
            log.info("无失败消息，结束处理");
            return;
        }

        int totalProcessed = 0;
        int maxProcessPerRun = 1000; // 单次最多处理1000条，防止耗时过长

        for (String key : keys) {
            // 循环弹出消息，直到达到本次处理上限或队列为空
            while (totalProcessed < maxProcessPerRun) {
                // 原子弹出左侧一条消息（先进先出）
                String json = redisTemplate.opsForList().leftPop(key);
                if (json == null) {
                    break; // 队列已空
                }

                try {
                    // 解析JSON
                    Map<String, Object> failedMsg = JSON.parseObject(json);
                    String exchange = (String) failedMsg.get("exchange");
                    String routingKey = (String) failedMsg.get("routingKey");
                    List<String> messageList = (List<String>) failedMsg.get("message");

                    if (StringUtils.isEmpty(exchange) || StringUtils.isEmpty(routingKey) || CollectionUtils.isEmpty(messageList)) {
                        log.warn("失败消息数据不完整，跳过：{}", json);
                        continue;
                    }

                    // 将消息列表转换为JSON字符串（与原始消息格式一致）
                    String msgBody = JSON.toJSONString(messageList);

                    // 重新发送到MQ
                    rabbitTemplate.convertAndSend(exchange, routingKey, msgBody);
                    log.info("成功重发失败消息：exchange={}, routingKey={}, message={}", exchange, routingKey, msgBody);

                    totalProcessed++;
                } catch (Exception e) {
                    // 发送失败，将消息重新推回队列头部（或尾部），避免丢失
                    log.error("重发失败消息异常，重新入队：{}", json, e);
                    redisTemplate.opsForList().leftPush(key, json);
                    // 发生异常时跳出当前队列处理，避免因单条异常阻塞后续
                    break;
                }
            }

            if (totalProcessed >= maxProcessPerRun) {
                log.info("已达到单次处理上限 {} 条，停止本轮处理", maxProcessPerRun);
                break;
            }
        }
        log.info("MQ异常消息处理完成，共处理 {} 条", totalProcessed);
    }

    /**
     * 处理商品信息变更消息（类型为16）
     */
    private void sixteenMessageHandler(String token) {
        // 调用西域推送信息接口获取数据
//        List<SixteenMessageDTO.SixteenResult> messageData = new ArrayList<>();
        List<String> messageData = new ArrayList<>();
        // 一直循环处理，直到西域推送的商品信息变更消息为空
        boolean flag = true;
        int count = 1;
        while (flag) {
            count++;
            // 确保任务在执行一段时间后正常停止，不会出现一个任务卡死的情况。
            if (count > 1000) {
                XxlJobHelper.handleSuccess();
                return;
            }
            try {
//                List<SixteenMessageDTO> sixteenMessageDTOS = xyMessageBatchQuery(token, XyMessageEnum.INFO_CHANGE);
                List<SixteenMessageDTO> sixteenMessageDTOS = XyInterfaceUtils.getSixteenMessage(token);
                if (CollectionUtils.isEmpty(sixteenMessageDTOS)) {
                    // 标记任务已成功,结束
                    XxlJobHelper.handleSuccess();
                    return;
                }
                if (sixteenMessageDTOS.size() < 30) {
                    flag = false;
                }
                for (SixteenMessageDTO sixteenMessageDTO : sixteenMessageDTOS) {
                    // 商品信息变更消息
                    messageData.add(sixteenMessageDTO.getResult().getSkuId());
                }
                // 发送mq消息
                rabbitTemplate.convertAndSend(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.INFO_UPDATE_ROUTING_KEY, JSONObject.toJSONString(messageData));
                List<String> delMsgIds = sixteenMessageDTOS.stream().map(SixteenMessageDTO::getId).collect(Collectors.toList());
                String ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                // 调用接口删除推送信息
//                    XyInterfaceUtils.deleteMessage(token, ids);
                log.warn("已删除消息：{}", ids);
                messageData.clear();

            } catch (Exception e) {
                String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
                XxlJobHelper.log("xxl-job处理：商品信息变更消息任务执行异常！" + errMsg);
                XxlJobHelper.handleFail(errMsg);
            }
        }
    }

    /**
     * 处理商品价格变更消息（类型为2）
     */
    private void twoMessageHandler(String token) {
        // 调用西域推送信息接口获取数据
//        List<TwoMessageDTO.TwoResult> messageData = new ArrayList<>();
        List<String> messageData = new ArrayList<>();
        // 一直循环处理，直到西域推送的商品价格变更消息为空
        boolean flag = true;
        int count = 1;
        while (flag) {
            count++;
            // 确保任务在执行一段时间后正常停止，不会出现一个任务卡死的情况。
            if (count > 1000) {
                XxlJobHelper.handleSuccess();
                return;
            }
            try {
                // 1千条消息为一组，每次接口调用获取100条，调用100次
//                List<TwoMessageDTO> twoMessageDTOS = xyMessageBatchQuery(token, XyMessageEnum.PRICE_CHANGE);
                List<TwoMessageDTO> twoMessageDTOS = XyInterfaceUtils.getTwoMessage(token);
                if (CollectionUtils.isEmpty(twoMessageDTOS)) {
                    // 标记任务已成功,结束
                    XxlJobHelper.handleSuccess();
                    return;
                }
                if (twoMessageDTOS.size() < 30) {
                    flag = false;
                }
                for (TwoMessageDTO twoMessageDTO : twoMessageDTOS) {
                    // 商品价格变更消息
                    messageData.add(twoMessageDTO.getResult().getSkuId());
                }
                // 发送mq消息
                rabbitTemplate.convertAndSend(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.PRICE_UPDATE_ROUTING_KEY, JSONObject.toJSONString(messageData));
                List<String> delMsgIds = twoMessageDTOS.stream().map(TwoMessageDTO::getId).collect(Collectors.toList());
                String ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                // 调用接口删除推送信息
//                    XyInterfaceUtils.deleteMessage(token, ids);
                log.warn("已删除消息：{}", ids);
                messageData.clear();

            } catch (Exception e) {
                String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
                XxlJobHelper.log("xxl-job处理：商品价格变更消息任务执行异常！" + errMsg);
                XxlJobHelper.handleFail(errMsg);
            }
        }
    }

    /**
     * 处理商品上下架变更消息（类型为4）
     */
    private void fourMessageHandler(String token) {
        // 调用西域推送信息接口获取数据
//        List<FourMessageDTO.FourResult> messageData = new ArrayList<>();
        List<String> messageData = new ArrayList<>();
        // 一直循环处理，直到西域推送的商品上下架变更消息为空
        boolean flag = true;
        int count = 1;
        while (flag) {
            count++;
            // 确保任务在执行一段时间后正常停止，不会出现一个任务卡死的情况。
            if (count > 1000) {
                XxlJobHelper.handleSuccess();
                return;
            }
            try {
//                List<FourMessageDTO> fourMessageDTOS = xyMessageBatchQuery(token, XyMessageEnum.OFF_RACK_CHANGE);
                List<FourMessageDTO> fourMessageDTOS = XyInterfaceUtils.getFourMessage(token);
                if (CollectionUtils.isEmpty(fourMessageDTOS)) {
                    // 标记任务已成功,结束
                    XxlJobHelper.handleSuccess();
                    return;
                }
                if (fourMessageDTOS.size() < 30) {
                    flag = false;
                }
                for (FourMessageDTO fourMessageDTO : fourMessageDTOS) {
                    // 商品上下架变更消息
                    messageData.add(fourMessageDTO.getResult().getSkuId());
                }
                // 发送mq消息
                rabbitTemplate.convertAndSend(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.SHELF_UPDATE_ROUTING_KEY, JSON.toJSONString(messageData));
                List<String> delMsgIds = fourMessageDTOS.stream().map(FourMessageDTO::getId).collect(Collectors.toList());
                String ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                // 调用接口删除推送信息
//                    XyInterfaceUtils.deleteMessage(token, ids);
                log.warn("已删除消息：{}", ids);
                messageData.clear();

            } catch (Exception e) {
                String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
                XxlJobHelper.log("xxl-job处理：商品上下架变更消息异常！" + errMsg);
                XxlJobHelper.handleFail(errMsg);
            }
        }
    }

    /**
     * 处理商品添加、删除消息（类型为6）
     */
    private void sixMessageHandler(String token) {
        // 调用西域推送信息接口获取数据
        // 将消息分类 新增 和 删除的商品, 并发送消息
        List<String> addSkuIds = new ArrayList<>();
        List<String> delSkuIds = new ArrayList<>();
        // 一直循环处理西域推送的商品添加、删除消息
        boolean flag = true;
        int count = 1;
        while (flag) {
            count++;
            // 确保任务在执行一段时间后正常停止，不会出现一个任务卡死的情况。
            if (count > 1000) {
                XxlJobHelper.handleSuccess();
                return;
            }
            try {
                List<SixMessageDTO> sixMessageDTOS = XyInterfaceUtils.getSixMessage(token);
                if (CollectionUtils.isEmpty(sixMessageDTOS)) {
                    // 标记任务已成功,结束
                    XxlJobHelper.handleSuccess();
                    return;
                }
                if (sixMessageDTOS.size() < 30) {
                    flag = false;
                }
                for (SixMessageDTO sixMessageDTO : sixMessageDTOS) {
                    String state = sixMessageDTO.getResult().getState();
                    // 添加
                    if ("1".equals(state)) {
                        addSkuIds.add(sixMessageDTO.getResult().getSkuId());
                    }
                    // 删除
                    if ("2".equals(state)) {
                        delSkuIds.add(sixMessageDTO.getResult().getSkuId());
                    }
                }
                // 处理新增的商品
                if (!CollectionUtils.isEmpty(addSkuIds)) {
                    // 发送消息添加商品
                    rabbitTemplate.convertAndSend(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(addSkuIds));
                    addSkuIds.clear();
                }
                // 处理删除的商品
                if (!CollectionUtils.isEmpty(delSkuIds)) {
                    // 发送消息删除商品
                    rabbitTemplate.convertAndSend(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.DEL_ROUTING_KEY, JSON.toJSONString(delSkuIds));
                    delSkuIds.clear();
                }

                List<String> delMsgIds = sixMessageDTOS.stream().map(SixMessageDTO::getId).collect(Collectors.toList());
                String ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                // 调用接口删除推送信息
//                    XyInterfaceUtils.deleteMessage(token, ids);
                log.warn("未真删除：已删除消息：{}", ids);
            } catch (Exception e) {
                String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
                XxlJobHelper.log("xxl-job处理：商品添加、删除消息异常！" + errMsg);
                XxlJobHelper.handleFail(errMsg);
            }
        }
    }

    // 获取西域批次消息
    private <T extends MessageDTO> List<T> xyMessageBatchQuery(String token, XyMessageEnum xyMessageEnum) {
        List<T> messageDTOS = new ArrayList<>();
        List<String> delMsgIds;
        String ids;
        try {
            switch (xyMessageEnum) {
                case INFO_CHANGE:  // 商品信息变更
                    List<SixteenMessageDTO> sixteenMessageDTOS = XyInterfaceUtils.getSixteenMessage(token);
                    if (CollectionUtils.isEmpty(sixteenMessageDTOS)) {
                        break;
                    }
                    delMsgIds = sixteenMessageDTOS.stream().map(SixteenMessageDTO::getId).collect(Collectors.toList());
                    ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                    // 调用接口删除推送信息
//                    XyInterfaceUtils.deleteMessage(token, ids);
                    log.warn("已删除消息：{}", ids);
                    messageDTOS.addAll((List<T>) sixteenMessageDTOS);
                    break;
                case PRICE_CHANGE:  // 商品价格变更
                    List<TwoMessageDTO> twoMessageDTOS = XyInterfaceUtils.getTwoMessage(token);
                    if (CollectionUtils.isEmpty(twoMessageDTOS)) {
                        break;
                    }
                    delMsgIds = twoMessageDTOS.stream().map(TwoMessageDTO::getId).collect(Collectors.toList());
                    ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                    // 调用接口删除推送信息
//                    XyInterfaceUtils.deleteMessage(token, ids);
                    log.warn("已删除消息：{}", ids);
                    messageDTOS.addAll((List<T>) twoMessageDTOS);
                    break;
                case OFF_RACK_CHANGE:  // 商品上下架变更
                    List<FourMessageDTO> fourMessageDTOS = XyInterfaceUtils.getFourMessage(token);
                    if (CollectionUtils.isEmpty(fourMessageDTOS)) {
                        break;
                    }
                    delMsgIds = fourMessageDTOS.stream().map(FourMessageDTO::getId).collect(Collectors.toList());
                    ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                    // 调用接口删除推送信息
//                    XyInterfaceUtils.deleteMessage(token, ids);
                    log.warn("已删除消息：{}", ids);
                    messageDTOS.addAll((List<T>) fourMessageDTOS);
                    break;
                case ADD_DELETE_CHANGE:  // 商品添加、删除
                    List<SixMessageDTO> sixMessageDTOS = XyInterfaceUtils.getSixMessage(token);
                    if (CollectionUtils.isEmpty(sixMessageDTOS)) {
                        break;
                    }
                    delMsgIds = sixMessageDTOS.stream().map(SixMessageDTO::getId).collect(Collectors.toList());
                    ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                    // 调用接口删除推送信息
//                    XyInterfaceUtils.deleteMessage(token, ids);
                    log.warn("已删除消息：{}", ids);
                    messageDTOS.addAll((List<T>) sixMessageDTOS);
                    break;
            }
        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            XxlJobHelper.log("xxl-job调用获取消息报错：" + errMsg);
        }
        return messageDTOS;
    }
}
