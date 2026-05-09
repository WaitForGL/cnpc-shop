package com.cnpc.shop.thirdparty.task;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.MD5Utils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.thirdparty.api.constant.MqConstant;
import com.cnpc.shop.thirdparty.api.dto.jd.*;
import com.cnpc.shop.thirdparty.api.entity.MqRecord;
import com.cnpc.shop.thirdparty.api.enums.JdMessageEnum;
import com.cnpc.shop.thirdparty.service.InterfaceCallService;
import com.cnpc.shop.thirdparty.service.MqRecordService;
import com.cnpc.shop.thirdparty.util.JdInterfaceUtils;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
@AllArgsConstructor
public class ThirdPartyTaskService {

    private final RabbitTemplate rabbitTemplate;

    private final MqRecordService mqRecordService;

    private final InterfaceCallService interfaceCallService;

    /**
     * 每次执行获取所有京东推送的消息，直至消息为空，以保证商品信息为最新
     */
    @XxlJob("jdMessagePullOnAddAndDelHandler")
    public void jdMessagePullAddAndDelHandler() {
        XxlJobHelper.log("start--处理：商品添加、删除消息任务开始执行！");
        String token = interfaceCallService.getJdToken();
        // 1.处理商品添加、删除消息（类型为6）
        sixMessageHandler(token);
        XxlJobHelper.log("end--处理：商品添加、删除消息任务执行结束！");
    }

    /**
     * 每次执行获取所有京东推送的消息，直至消息为空，以保证商品信息为最新
     */
    @XxlJob("jdMessagePullOnShelfHandler")
    public void jdMessagePullOnShelfHandler() {
        XxlJobHelper.log("start--处理：商品上下架变更消息任务开始执行！");
        String token = interfaceCallService.getJdToken();
        // 2.处理商品上下架变更消息（类型为4）
        fourMessageHandler(token);
        XxlJobHelper.log("end--处理：商品上下架变更消息任务执行结束！");
    }

    /**
     * 每次执行获取所有京东推送的消息，直至消息为空，以保证商品信息为最新
     */
    @XxlJob("jdMessagePullOnPriceHandler")
    public void jdMessagePullOnPriceHandler() {
        XxlJobHelper.log("start--处理：商品价格变更消息任务开始执行！");
        String token = interfaceCallService.getJdToken();
        // 3.处理商品价格变更消息（类型为2）
        twoMessageHandler(token);
        XxlJobHelper.log("end--处理：商品价格变更消息任务执行结束！");
    }

    /**
     * 每次执行获取所有京东推送的消息，直至消息为空，以保证商品信息为最新
     */
    @XxlJob("jdMessagePullOnInfoHandler")
    public void jdMessagePullOnInfoHandler() {
        XxlJobHelper.log("start--处理：商品信息变更消息任务开始执行！");
        String token = interfaceCallService.getJdToken();
        // 4.处理商品信息变更消息（类型为16）
        sixteenMessageHandler(token);
        XxlJobHelper.log("end--处理：商品信息变更消息任务执行结束！");
    }

    /**
     * 轮询处理MQ异常消息，将失败的消息和重试次数小于等于300条的数据重新送入队列，消息类型变为待处理
     */
    @XxlJob("exceptionMqMessageHandler")
    public void exceptionMqMessageHandler() {
        List<MqRecord> mqRecordList = mqRecordService.list(Wrappers.<MqRecord>lambdaQuery()
                .eq(MqRecord::getState, "失败")
                .or(o -> o.eq(MqRecord::getState, "未消费")
                        .le(MqRecord::getPurchasesNumber, 300))
                .orderByAsc(MqRecord::getCreatedTime)
        );
        if (CollectionUtils.isEmpty(mqRecordList)) {
            return;
        }
        Set<Long> allIds = new HashSet<>();
        try {
            allIds = mqRecordList.stream().map(MqRecord::getId).collect(Collectors.toSet());
            // 先都更新成待处理
            mqRecordService.update(Wrappers.<MqRecord>lambdaUpdate().in(MqRecord::getId, allIds).set(MqRecord::getState, "待处理"));
            for (MqRecord mqRecord : mqRecordList) {
                rabbitTemplate.convertAndSend(mqRecord.getExchange(), mqRecord.getRoutingKey(), mqRecord.getMessage());
                allIds.remove(mqRecord.getId());
            }
        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            if (!CollectionUtils.isEmpty(allIds)) {
                // 更新成失败，下次重入队列
                mqRecordService.update(Wrappers.<MqRecord>lambdaUpdate().in(MqRecord::getId, allIds).set(MqRecord::getState, "失败").set(MqRecord::getExceptionMessage, "轮询重入队列失败：" + errMsg));
            }
        }
    }

    /**
     * 未消费消息处理：处理状态为未消费的重试次数大于300次的消息更新为新增消息
     */
    @XxlJob("unconsumedDataHandler")
    public void unconsumedDataHandler() {
        mqRecordService.exceptionMqMessageHandler();
    }

    /**
     * 处理商品信息变更消息（类型为16）
     */
    private void sixteenMessageHandler(String token) {
        // 调用京东推送信息接口获取数据
        List<SixteenMessageDTO.SixteenResult> messageData = new ArrayList<>();
        // 一直循环处理，直到京东推送的商品信息变更消息为空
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
                List<SixteenMessageDTO> sixteenMessageDTOS = jdMessageBatchQuery(token, JdMessageEnum.INFO_CHANGE);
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
                    messageData.add(sixteenMessageDTO.getResult());
                }
                // 发送mq消息
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("type", "16");
                jsonObject.put("data", messageData);
                try {
                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.INFO_UPDATE_ROUTING_KEY, jsonObject.toJSONString());
                } catch (Exception e) {
                    String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
                    XxlJobHelper.log("定时任务执行生产新增、删除商品消息是出现异常：" + errMsg);
                    // 插入mq消息记录表，状态为 ： 未消费
                    MqRecord mqRecord = new MqRecord();
                    String md5 = MD5Utils.md5Hex(jsonObject.toJSONString().concat(MqConstant.INFO_UPDATE_GOODS_QUEUE), "UTF-8");
                    // md5
                    mqRecord.setMd5(md5);
                    // 交换机
                    mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
                    // 队列名称
                    mqRecord.setQueue(MqConstant.INFO_UPDATE_GOODS_QUEUE);
                    // routing key
                    mqRecord.setRoutingKey(MqConstant.INFO_UPDATE_ROUTING_KEY);
                    // message
                    mqRecord.setMessage(jsonObject.toJSONString());
                    // 状态
                    mqRecord.setState("未消费");
                    // 消费次数
                    mqRecord.setPurchasesNumber(0);
                    // 异常消息
                    mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
                    mqRecordService.save(mqRecord);
                } finally {
                    messageData.clear();
                }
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
        // 调用京东推送信息接口获取数据
        List<TwoMessageDTO.TwoResult> messageData = new ArrayList<>();
        // 一直循环处理，直到京东推送的商品价格变更消息为空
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
                List<TwoMessageDTO> twoMessageDTOS = jdMessageBatchQuery(token, JdMessageEnum.PRICE_CHANGE);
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
                    messageData.add(twoMessageDTO.getResult());
                }
                // 发送mq消息
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("type", "2");
                jsonObject.put("data", messageData);
                try {
                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.PRICE_UPDATE_ROUTING_KEY, jsonObject.toJSONString());
                } catch (Exception e) {
                    String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
                    XxlJobHelper.log("定时任务执行商品价格变更消息是出现异常：" + errMsg);
                    // 插入mq消息记录表，状态为 ： 未消费
                    MqRecord mqRecord = new MqRecord();
                    String md5 = MD5Utils.md5Hex(jsonObject.toJSONString().concat(MqConstant.PRICE_UPDATE_GOODS_QUEUE), "UTF-8");
                    // md5
                    mqRecord.setMd5(md5);
                    // 交换机
                    mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
                    // 队列名称
                    mqRecord.setQueue(MqConstant.PRICE_UPDATE_GOODS_QUEUE);
                    // routing key
                    mqRecord.setRoutingKey(MqConstant.PRICE_UPDATE_ROUTING_KEY);
                    // message
                    mqRecord.setMessage(jsonObject.toJSONString());
                    // 状态
                    mqRecord.setState("未消费");
                    // 消费次数
                    mqRecord.setPurchasesNumber(0);
                    // 异常消息
                    mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
                    mqRecordService.save(mqRecord);
                } finally {
                    messageData.clear();
                }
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
        // 调用京东推送信息接口获取数据
        List<FourMessageDTO.FourResult> messageData = new ArrayList<>();
        // 一直循环处理，直到京东推送的商品上下架变更消息为空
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
                List<FourMessageDTO> fourMessageDTOS = jdMessageBatchQuery(token, JdMessageEnum.OFF_RACK_CHANGE);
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
                    messageData.add(fourMessageDTO.getResult());
                }
                // 发送mq消息
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("type", "4");
                jsonObject.put("data", messageData);
                try {
                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.SHELF_UPDATE_ROUTING_KEY, jsonObject.toJSONString());
                } catch (Exception e) {
                    String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
                    XxlJobHelper.log("定时任务执行生产商品上下架变更消息时出现异常：" + errMsg);
                    // 插入mq消息记录表，状态为 ： 未消费
                    String message = jsonObject.toJSONString();
                    MqRecord mqRecord = new MqRecord();
                    String md5 = MD5Utils.md5Hex(message.concat(MqConstant.SHELF_UPDATE_GOODS_QUEUE), "UTF-8");
                    // md5
                    mqRecord.setMd5(md5);
                    // 交换机
                    mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
                    // 队列名称
                    mqRecord.setQueue(MqConstant.SHELF_UPDATE_GOODS_QUEUE);
                    // routing key
                    mqRecord.setRoutingKey(MqConstant.SHELF_UPDATE_ROUTING_KEY);
                    // message
                    mqRecord.setMessage(message);
                    // 状态
                    mqRecord.setState("未消费");
                    // 消费次数
                    mqRecord.setPurchasesNumber(0);
                    // 异常消息
                    mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
                    mqRecordService.save(mqRecord);
                } finally {
                    messageData.clear();
                }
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
        // 调用京东推送信息接口获取数据
        // 将消息分类 新增 和 删除的商品, 并发送消息
        List<Long> addSkuIds = new ArrayList<>();
        List<Long> delSkuIds = new ArrayList<>();
        // 一直循环处理京东推送的商品添加、删除消息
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
                List<SixMessageDTO> sixMessageDTOS = jdMessageBatchQuery(token, JdMessageEnum.ADD_DELETE_CHANGE);
                if (CollectionUtils.isEmpty(sixMessageDTOS)) {
                    // 标记任务已成功,结束
                    XxlJobHelper.handleSuccess();
                    return;
                }
                if (sixMessageDTOS.size() < 30) {
                    flag = false;
                }
                for (SixMessageDTO sixMessageDTO : sixMessageDTOS) {
                    Integer state = sixMessageDTO.getResult().getState();
                    // 添加
                    if (1 == state) {
                        addSkuIds.add(sixMessageDTO.getResult().getSkuId());
                    }
                    // 删除
                    if (2 == state) {
                        delSkuIds.add(sixMessageDTO.getResult().getSkuId());
                    }
                }
                // 处理新增的商品
                if (!CollectionUtils.isEmpty(addSkuIds)) {
                    // 发送消息添加商品
                    try {
                        rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(addSkuIds));
                    } catch (Exception e) {
                        XxlJobHelper.log("定时任务执行生产新增、删除商品消息是出现异常：", e);
                        // 插入mq消息记录表，状态为 ： 未消费
                        String message = JSON.toJSONString(addSkuIds);
                        MqRecord mqRecord = new MqRecord();
                        String md5 = MD5Utils.md5Hex(message.concat(MqConstant.ADD_GOODS_QUEUE), "UTF-8");
                        // md5
                        mqRecord.setMd5(md5);
                        // 交换机
                        mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
                        // 队列名称
                        mqRecord.setQueue(MqConstant.ADD_GOODS_QUEUE);
                        // routing key
                        mqRecord.setRoutingKey(MqConstant.ADD_ROUTING_KEY);
                        // message
                        mqRecord.setMessage(message);
                        // 状态
                        mqRecord.setState("未消费");
                        // 消费次数
                        mqRecord.setPurchasesNumber(0);
                        // 异常消息
                        String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
                        mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
                        mqRecordService.save(mqRecord);
                    } finally {
                        addSkuIds.clear();
                    }
                }
                // 处理删除的商品
                if (!CollectionUtils.isEmpty(delSkuIds)) {
                    // 发送消息删除商品
                    try {
                        rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.DEL_ROUTING_KEY, JSON.toJSONString(delSkuIds));
                    } catch (Exception e) {
                        XxlJobHelper.log("定时任务执行生产新增、删除商品消息是出现异常：", e);
                        // 插入mq消息记录表，状态为 ： 未消费
                        String message = JSON.toJSONString(delSkuIds);
                        MqRecord mqRecord = new MqRecord();
                        String md5 = MD5Utils.md5Hex(message.concat(MqConstant.DEL_GOODS_QUEUE), "UTF-8");
                        // md5
                        mqRecord.setMd5(md5);
                        // 交换机
                        mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
                        // 队列名称
                        mqRecord.setQueue(MqConstant.DEL_GOODS_QUEUE);
                        // routing key
                        mqRecord.setRoutingKey(MqConstant.DEL_ROUTING_KEY);
                        // message
                        mqRecord.setMessage(message);
                        // 状态
                        mqRecord.setState("未消费");
                        // 消费次数
                        mqRecord.setPurchasesNumber(0);
                        // 异常消息
                        String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
                        mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
                        mqRecordService.save(mqRecord);
                    } finally {
                        delSkuIds.clear();
                    }
                }
            } catch (Exception e) {
                String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
                XxlJobHelper.log("xxl-job处理：商品添加、删除消息异常！" + errMsg);
                XxlJobHelper.handleFail(errMsg);
            }
        }
    }

    // 获取jd批次消息
    private <T extends MessageDTO> List<T> jdMessageBatchQuery(String token, JdMessageEnum jdMessageEnum) {
        List<T> messageDTOS = new ArrayList<>();
        List<Long> delMsgIds;
        String ids;
        try {
            switch (jdMessageEnum) {
                case INFO_CHANGE:  // 商品信息变更
                    List<SixteenMessageDTO> sixteenMessageDTOS = JdInterfaceUtils.getSixteenMessage(token);
                    if (CollectionUtils.isEmpty(sixteenMessageDTOS)) {
                        break;
                    }
                    delMsgIds = sixteenMessageDTOS.stream().map(SixteenMessageDTO::getId).collect(Collectors.toList());
                    ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                    // 调用接口删除推送信息
                    JdInterfaceUtils.delMessage(token, ids);
                    messageDTOS.addAll((List<T>) sixteenMessageDTOS);
                    break;
                case PRICE_CHANGE:  // 商品价格变更
                    List<TwoMessageDTO> twoMessageDTOS = JdInterfaceUtils.getTwoMessage(token);
                    if (CollectionUtils.isEmpty(twoMessageDTOS)) {
                        break;
                    }
                    delMsgIds = twoMessageDTOS.stream().map(TwoMessageDTO::getId).collect(Collectors.toList());
                    ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                    // 调用接口删除推送信息
                    JdInterfaceUtils.delMessage(token, ids);
                    messageDTOS.addAll((List<T>) twoMessageDTOS);
                    break;
                case OFF_RACK_CHANGE:  // 商品上下架变更
                    List<FourMessageDTO> fourMessageDTOS = JdInterfaceUtils.getFourMessage(token);
                    if (CollectionUtils.isEmpty(fourMessageDTOS)) {
                        break;
                    }
                    delMsgIds = fourMessageDTOS.stream().map(FourMessageDTO::getId).collect(Collectors.toList());
                    ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                    // 调用接口删除推送信息
                    JdInterfaceUtils.delMessage(token, ids);
                    messageDTOS.addAll((List<T>) fourMessageDTOS);
                    break;
                case ADD_DELETE_CHANGE:  // 商品添加、删除
                    List<SixMessageDTO> sixMessageDTOS = JdInterfaceUtils.getSixMessage(token);
                    if (CollectionUtils.isEmpty(sixMessageDTOS)) {
                        break;
                    }
                    delMsgIds = sixMessageDTOS.stream().map(SixMessageDTO::getId).collect(Collectors.toList());
                    ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                    // 调用接口删除推送信息
                    JdInterfaceUtils.delMessage(token, ids);
                    messageDTOS.addAll((List<T>) sixMessageDTOS);
                    break;
            }
        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            XxlJobHelper.log("xxl-job调用获取消息报错：" + errMsg);
        }
        return messageDTOS;
    }

// -------------------------------------------------------------- 以下是以1000个商品为一批次发送消息------------------------------------------------

//    /**
//     * 每次执行获取所有京东推送的消息，直至消息为空，以保证商品信息为最新
//     */
//    @XxlJob("jdMessagePullOnAddAndDelHandler")
//    public void jdMessagePullAddAndDelHandler() {
//        XxlJobHelper.log("start--处理：商品添加、删除消息任务开始执行！");
//        String token = interfaceCallService.getJdToken();
//        // 1.处理商品添加、删除消息（类型为6）
//        sixMessageHandler(token);
//        XxlJobHelper.log("end--处理：商品添加、删除消息任务执行结束！");
//    }
//
//    /**
//     * 每次执行获取所有京东推送的消息，直至消息为空，以保证商品信息为最新
//     */
//    @XxlJob("jdMessagePullOnShelfHandler")
//    public void jdMessagePullOnShelfHandler() {
//        XxlJobHelper.log("start--处理：商品上下架变更消息任务开始执行！");
//        String token = interfaceCallService.getJdToken();
//        // 2.处理商品上下架变更消息（类型为4）
//        fourMessageHandler(token);
//        XxlJobHelper.log("end--处理：商品上下架变更消息任务执行结束！");
//    }
//
//    /**
//     * 每次执行获取所有京东推送的消息，直至消息为空，以保证商品信息为最新
//     */
//    @XxlJob("jdMessagePullOnPriceHandler")
//    public void jdMessagePullOnPriceHandler() {
//        XxlJobHelper.log("start--处理：商品价格变更消息任务开始执行！");
//        String token = interfaceCallService.getJdToken();
//        // 3.处理商品价格变更消息（类型为2）
//        twoMessageHandler(token);
//        XxlJobHelper.log("end--处理：商品价格变更消息任务执行结束！");
//    }
//
//    /**
//     * 每次执行获取所有京东推送的消息，直至消息为空，以保证商品信息为最新
//     */
//    @XxlJob("jdMessagePullOnInfoHandler")
//    public void jdMessagePullOnInfoHandler() {
//        XxlJobHelper.log("start--处理：商品信息变更消息任务开始执行！");
//        String token = interfaceCallService.getJdToken();
//        // 4.处理商品信息变更消息（类型为16）
//        sixteenMessageHandler(token);
//        XxlJobHelper.log("end--处理：商品信息变更消息任务执行结束！");
//    }
//
//    /**
//     * 轮询处理MQ异常消息
//     */
//    @XxlJob("exceptionMqMessageHandler")
//    public void exceptionMqMessageHandler() {
//        List<MqRecord> mqRecordList = mqRecordService.list(Wrappers.<MqRecord>lambdaQuery()
//                .in(MqRecord::getState, "失败", "未消费")
//                .orderByAsc(MqRecord::getCreatedTime)
//        );
//        for (MqRecord mqRecord : mqRecordList) {
//            rabbitTemplate.convertAndSend(mqRecord.getExchange(), mqRecord.getRoutingKey(), mqRecord.getMessage());
//        }
//    }
//
//    /**
//     * 处理商品信息变更消息（类型为16）
//     */
//    private void sixteenMessageHandler(String token) {
//        // 调用京东推送信息接口获取数据
//        List<SixteenMessageDTO.SixteenResult> messageData = new ArrayList<>();
//        // 一直循环处理，直到京东推送的商品信息变更消息为空
//        while (true) {
//            try {
//                // 1千条消息为一组，每次接口调用获取100条，调用100次
//                List<SixteenMessageDTO> sixteenMessageDTOS = jdMessageBatchQuery(token, JdMessageEnum.INFO_CHANGE);
//                if (CollectionUtils.isEmpty(sixteenMessageDTOS)) {
//                    // 标记任务已成功,结束
//                    XxlJobHelper.handleSuccess();
//                    return;
//                }
//                for (SixteenMessageDTO sixteenMessageDTO : sixteenMessageDTOS) {
//                    // 商品信息变更消息
//                    messageData.add(sixteenMessageDTO.getResult());
//                }
//                // 发送mq消息
//                JSONObject jsonObject = new JSONObject();
//                jsonObject.put("type", "16");
//                jsonObject.put("data", messageData);
//                try {
//                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.INFO_UPDATE_ROUTING_KEY, jsonObject.toJSONString());
//                } catch (Exception e) {
//                    log.error("定时任务执行生产新增、删除商品消息是出现异常：", e);
//                    // 插入mq消息记录表，状态为 ： 未消费
//                    MqRecord mqRecord = new MqRecord();
//                    String md5 = MD5Utils.md5Hex(jsonObject.toJSONString().concat(MqConstant.INFO_UPDATE_GOODS_QUEUE), "UTF-8");
//                    // md5
//                    mqRecord.setMd5(md5);
//                    // 交换机
//                    mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
//                    // 队列名称
//                    mqRecord.setQueue(MqConstant.INFO_UPDATE_GOODS_QUEUE);
//                    // routing key
//                    mqRecord.setRoutingKey(MqConstant.INFO_UPDATE_ROUTING_KEY);
//                    // message
//                    mqRecord.setMessage(jsonObject.toJSONString());
//                    // 状态
//                    mqRecord.setState("未消费");
//                    // 消费次数
//                    mqRecord.setPurchasesNumber(0);
//                    // 异常消息
//                    String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                    mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
//                    mqRecordService.save(mqRecord);
//                } finally {
//                    messageData.clear();
//                }
//            } catch (Exception e) {
//                String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                XxlJobHelper.log("xxl-job处理：商品信息变更消息任务执行异常！" + errMsg);
//            }
//        }
//    }
//
//    /**
//     * 处理商品价格变更消息（类型为2）
//     */
//    private void twoMessageHandler(String token) {
//        // 调用京东推送信息接口获取数据
//        List<TwoMessageDTO.TwoResult> messageData = new ArrayList<>();
//        // 一直循环处理，直到京东推送的商品价格变更消息为空
//        while (true) {
//            try {
//                // 1千条消息为一组，每次接口调用获取100条，调用100次
//                List<TwoMessageDTO> twoMessageDTOS = jdMessageBatchQuery(token, JdMessageEnum.PRICE_CHANGE);
//                if (CollectionUtils.isEmpty(twoMessageDTOS)) {
//                    // 标记任务已成功,结束
//                    XxlJobHelper.handleSuccess();
//                    return;
//                }
//                for (TwoMessageDTO twoMessageDTO : twoMessageDTOS) {
//                    // 商品价格变更消息
//                    messageData.add(twoMessageDTO.getResult());
//                }
//                // 发送mq消息
//                JSONObject jsonObject = new JSONObject();
//                jsonObject.put("type", "2");
//                jsonObject.put("data", messageData);
//                try {
//                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.PRICE_UPDATE_ROUTING_KEY, jsonObject.toJSONString());
//                } catch (Exception e) {
//                    log.error("定时任务执行商品价格变更消息是出现异常：", e);
//                    // 插入mq消息记录表，状态为 ： 未消费
//                    MqRecord mqRecord = new MqRecord();
//                    String md5 = MD5Utils.md5Hex(jsonObject.toJSONString().concat(MqConstant.PRICE_UPDATE_GOODS_QUEUE), "UTF-8");
//                    // md5
//                    mqRecord.setMd5(md5);
//                    // 交换机
//                    mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
//                    // 队列名称
//                    mqRecord.setQueue(MqConstant.PRICE_UPDATE_GOODS_QUEUE);
//                    // routing key
//                    mqRecord.setRoutingKey(MqConstant.PRICE_UPDATE_ROUTING_KEY);
//                    // message
//                    mqRecord.setMessage(jsonObject.toJSONString());
//                    // 状态
//                    mqRecord.setState("未消费");
//                    // 消费次数
//                    mqRecord.setPurchasesNumber(0);
//                    // 异常消息
//                    String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                    mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
//                    mqRecordService.save(mqRecord);
//                } finally {
//                    messageData.clear();
//                }
//            } catch (Exception e) {
//                String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                XxlJobHelper.log("xxl-job处理：商品价格变更消息任务执行异常！" + errMsg);
//            }
//        }
//    }
//
//    /**
//     * 处理商品上下架变更消息（类型为4）
//     */
//    private void fourMessageHandler(String token) {
//        // 调用京东推送信息接口获取数据
//        List<FourMessageDTO.FourResult> messageData = new ArrayList<>();
//        // 一直循环处理，直到京东推送的商品上下架变更消息为空
//        while (true) {
//            try {
//                // 1千条消息为一组，每次接口调用获取100条，调用100次
//                List<FourMessageDTO> fourMessageDTOS = jdMessageBatchQuery(token, JdMessageEnum.OFF_RACK_CHANGE);
//                if (CollectionUtils.isEmpty(fourMessageDTOS)) {
//                    // 标记任务已成功,结束
//                    XxlJobHelper.handleSuccess();
//                    return;
//                }
//                for (FourMessageDTO fourMessageDTO : fourMessageDTOS) {
//                    // 商品上下架变更消息
//                    messageData.add(fourMessageDTO.getResult());
//                }
//                // 发送mq消息
//                JSONObject jsonObject = new JSONObject();
//                jsonObject.put("type", "4");
//                jsonObject.put("data", messageData);
//                try {
//                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.SHELF_UPDATE_ROUTING_KEY, jsonObject.toJSONString());
//                } catch (Exception e) {
//                    log.error("定时任务执行生产商品上下架变更消息时出现异常：", e);
//                    // 插入mq消息记录表，状态为 ： 未消费
//                    String message = jsonObject.toJSONString();
//                    MqRecord mqRecord = new MqRecord();
//                    String md5 = MD5Utils.md5Hex(message.concat(MqConstant.SHELF_UPDATE_GOODS_QUEUE), "UTF-8");
//                    // md5
//                    mqRecord.setMd5(md5);
//                    // 交换机
//                    mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
//                    // 队列名称
//                    mqRecord.setQueue(MqConstant.SHELF_UPDATE_GOODS_QUEUE);
//                    // routing key
//                    mqRecord.setRoutingKey(MqConstant.SHELF_UPDATE_ROUTING_KEY);
//                    // message
//                    mqRecord.setMessage(message);
//                    // 状态
//                    mqRecord.setState("未消费");
//                    // 消费次数
//                    mqRecord.setPurchasesNumber(0);
//                    // 异常消息
//                    String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                    mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
//                    mqRecordService.save(mqRecord);
//                } finally {
//                    messageData.clear();
//                }
//            } catch (Exception e) {
//                String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                XxlJobHelper.log("xxl-job处理：商品上下架变更消息异常！" + errMsg);
//            }
//        }
//    }
//
//    /**
//     * 处理商品添加、删除消息（类型为6）
//     */
//    private void sixMessageHandler(String token) {
//        // 调用京东推送信息接口获取数据
//        // 将消息分类 新增 和 删除的商品, 并发送消息
//        List<Long> addSkuIds = new ArrayList<>();
//        List<Long> delSkuIds = new ArrayList<>();
//        // 一直循环处理京东推送的商品添加、删除消息
//        while (true) {
//            try {
//                // 1万条消息为一组，每次接口调用获取100条，调用100次
//                List<SixMessageDTO> sixMessageDTOS = jdMessageBatchQuery(token, JdMessageEnum.ADD_DELETE_CHANGE);
//                if (CollectionUtils.isEmpty(sixMessageDTOS)) {
//                    // 标记任务已成功,结束
//                    XxlJobHelper.handleSuccess();
//                    return;
//                }
//                for (SixMessageDTO sixMessageDTO : sixMessageDTOS) {
//                    Integer state = sixMessageDTO.getResult().getState();
//                    // 添加
//                    if (1 == state) {
//                        addSkuIds.add(sixMessageDTO.getResult().getSkuId());
//                    }
//                    // 删除
//                    if (2 == state) {
//                        delSkuIds.add(sixMessageDTO.getResult().getSkuId());
//                    }
//                }
//
//                // 处理新增的商品
//                if (!CollectionUtils.isEmpty(addSkuIds)) {
//                    int addSize = addSkuIds.size();
//                    // 每1000个组成一个mq消息
//                    if (addSize < MESSAGE_SIZE) {
//                        // 发送消息添加商品
//                        try {
//                            rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(addSkuIds));
//                        } catch (Exception e) {
//                            XxlJobHelper.log("定时任务执行生产新增、删除商品消息是出现异常：", e);
//                            // 插入mq消息记录表，状态为 ： 未消费
//                            String message = JSON.toJSONString(addSkuIds);
//                            MqRecord mqRecord = new MqRecord();
//                            String md5 = MD5Utils.md5Hex(message.concat(MqConstant.ADD_GOODS_QUEUE), "UTF-8");
//                            // md5
//                            mqRecord.setMd5(md5);
//                            // 交换机
//                            mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
//                            // 队列名称
//                            mqRecord.setQueue(MqConstant.ADD_GOODS_QUEUE);
//                            // routing key
//                            mqRecord.setRoutingKey(MqConstant.ADD_ROUTING_KEY);
//                            // message
//                            mqRecord.setMessage(message);
//                            // 状态
//                            mqRecord.setState("未消费");
//                            // 消费次数
//                            mqRecord.setPurchasesNumber(0);
//                            // 异常消息
//                            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                            mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
//                            mqRecordService.save(mqRecord);
//                        }
//                    } else {
//                        for (int i = 0; i < addSize / MESSAGE_SIZE; i++) {
//                            // 起始索引
//                            int startIndex = MESSAGE_SIZE * i;
//                            // 结束索引
//                            int endIndex = (MESSAGE_SIZE * i) + MESSAGE_SIZE;
//                            // 切分子列表
//                            List<Long> subList = new ArrayList<>(MESSAGE_SIZE);
//                            try {
//                                subList = addSkuIds.subList(startIndex, endIndex);
//                                // 发送消息添加商品
//                                rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(subList));
//                            } catch (Exception e) {
//                                XxlJobHelper.log("定时任务执行生产新增、删除商品消息是出现异常：", e);
//                                // 插入mq消息记录表，状态为 ： 未消费
//                                if (!CollectionUtils.isEmpty(subList)) {
//                                    String message = JSON.toJSONString(subList);
//                                    MqRecord mqRecord = new MqRecord();
//                                    String md5 = MD5Utils.md5Hex(message.concat(MqConstant.ADD_GOODS_QUEUE), "UTF-8");
//                                    // md5
//                                    mqRecord.setMd5(md5);
//                                    // 交换机
//                                    mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
//                                    // 队列名称
//                                    mqRecord.setQueue(MqConstant.ADD_GOODS_QUEUE);
//                                    // routing key
//                                    mqRecord.setRoutingKey(MqConstant.ADD_ROUTING_KEY);
//                                    // message
//                                    mqRecord.setMessage(message);
//                                    // 状态
//                                    mqRecord.setState("未消费");
//                                    // 消费次数
//                                    mqRecord.setPurchasesNumber(0);
//                                    // 异常消息
//                                    String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                                    mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
//                                    mqRecordService.save(mqRecord);
//                                }
//                            }
//                        }
//                        if (addSize % MESSAGE_SIZE != 0) {
//                            // 切分子列表
//                            List<Long> subList = new ArrayList<>(addSize % MESSAGE_SIZE);
//                            try {
//                                subList = addSkuIds.subList(addSize - (addSize % MESSAGE_SIZE), addSize);
//                                // 发送消息添加商品
//                                rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(subList));
//                            } catch (Exception e) {
//                                XxlJobHelper.log("定时任务执行生产新增、删除商品消息是出现异常：", e);
//                                // 插入mq消息记录表，状态为 ： 未消费
//                                if (!CollectionUtils.isEmpty(subList)) {
//                                    String message = JSON.toJSONString(subList);
//                                    MqRecord mqRecord = new MqRecord();
//                                    String md5 = MD5Utils.md5Hex(message.concat(MqConstant.ADD_GOODS_QUEUE), "UTF-8");
//                                    // md5
//                                    mqRecord.setMd5(md5);
//                                    // 交换机
//                                    mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
//                                    // 队列名称
//                                    mqRecord.setQueue(MqConstant.ADD_GOODS_QUEUE);
//                                    // routing key
//                                    mqRecord.setRoutingKey(MqConstant.ADD_ROUTING_KEY);
//                                    // message
//                                    mqRecord.setMessage(message);
//                                    // 状态
//                                    mqRecord.setState("未消费");
//                                    // 消费次数
//                                    mqRecord.setPurchasesNumber(0);
//                                    // 异常消息
//                                    String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                                    mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
//                                    mqRecordService.save(mqRecord);
//                                }
//                            }
//                        }
//                    }
//                    addSkuIds.clear();
//
//                    // 处理删除的商品
//                    if (!CollectionUtils.isEmpty(delSkuIds)) {
//                        int delSize = delSkuIds.size();
//                        // 每1000个组成一个mq消息
//                        if (delSize < MESSAGE_SIZE) {
//                            // 发送消息删除商品
//                            try {
//                                rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.DEL_ROUTING_KEY, JSON.toJSONString(delSkuIds));
//                            } catch (Exception e) {
//                                XxlJobHelper.log("定时任务执行生产新增、删除商品消息是出现异常：", e);
//                                // 插入mq消息记录表，状态为 ： 未消费
//                                String message = JSON.toJSONString(delSkuIds);
//                                MqRecord mqRecord = new MqRecord();
//                                String md5 = MD5Utils.md5Hex(message.concat(MqConstant.DEL_GOODS_QUEUE), "UTF-8");
//                                // md5
//                                mqRecord.setMd5(md5);
//                                // 交换机
//                                mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
//                                // 队列名称
//                                mqRecord.setQueue(MqConstant.DEL_GOODS_QUEUE);
//                                // routing key
//                                mqRecord.setRoutingKey(MqConstant.DEL_ROUTING_KEY);
//                                // message
//                                mqRecord.setMessage(message);
//                                // 状态
//                                mqRecord.setState("未消费");
//                                // 消费次数
//                                mqRecord.setPurchasesNumber(0);
//                                // 异常消息
//                                String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                                mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
//                                mqRecordService.save(mqRecord);
//                            }
//                        } else {
//                            for (int i = 0; i < delSize / MESSAGE_SIZE; i++) {
//                                // 起始索引
//                                int startIndex = MESSAGE_SIZE * i;
//                                // 结束索引
//                                int endIndex = (MESSAGE_SIZE * i) + MESSAGE_SIZE;
//                                // 切分子列表
//                                List<Long> subList = new ArrayList<>(MESSAGE_SIZE);
//                                try {
//                                    subList = delSkuIds.subList(startIndex, endIndex);
//                                    // 发送消息删除商品
//                                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.DEL_ROUTING_KEY, JSON.toJSONString(subList));
//                                } catch (Exception e) {
//                                    XxlJobHelper.log("定时任务执行生产新增、删除商品消息是出现异常：", e);
//                                    if (!CollectionUtils.isEmpty(subList)) {
//                                        // 插入mq消息记录表，状态为 ： 未消费
//                                        String message = JSON.toJSONString(subList);
//                                        MqRecord mqRecord = new MqRecord();
//                                        String md5 = MD5Utils.md5Hex(message.concat(MqConstant.DEL_GOODS_QUEUE), "UTF-8");
//                                        // md5
//                                        mqRecord.setMd5(md5);
//                                        // 交换机
//                                        mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
//                                        // 队列名称
//                                        mqRecord.setQueue(MqConstant.DEL_GOODS_QUEUE);
//                                        // routing key
//                                        mqRecord.setRoutingKey(MqConstant.DEL_ROUTING_KEY);
//                                        // message
//                                        mqRecord.setMessage(message);
//                                        // 状态
//                                        mqRecord.setState("未消费");
//                                        // 消费次数
//                                        mqRecord.setPurchasesNumber(0);
//                                        // 异常消息
//                                        String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                                        mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
//                                        mqRecordService.save(mqRecord);
//                                    }
//                                }
//                            }
//                            if (delSize % MESSAGE_SIZE != 0) {
//                                // 切分子列表
//                                List<Long> subList = new ArrayList<>(delSize % MESSAGE_SIZE);
//                                try {
//                                    subList = delSkuIds.subList(delSize - (delSize % MESSAGE_SIZE), delSize);
//                                    // 发送消息删除商品
//                                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.DEL_ROUTING_KEY, JSON.toJSONString(subList));
//                                } catch (Exception e) {
//                                    XxlJobHelper.log("定时任务执行生产新增、删除商品消息是出现异常：", e);
//                                    if (!CollectionUtils.isEmpty(subList)) {
//                                        // 插入mq消息记录表，状态为 ： 未消费
//                                        String message = JSON.toJSONString(subList);
//                                        MqRecord mqRecord = new MqRecord();
//                                        String md5 = MD5Utils.md5Hex(message.concat(MqConstant.DEL_GOODS_QUEUE), "UTF-8");
//                                        // md5
//                                        mqRecord.setMd5(md5);
//                                        // 交换机
//                                        mqRecord.setExchange(MqConstant.JD_GOODS_SYNC_EXCHANGE);
//                                        // 队列名称
//                                        mqRecord.setQueue(MqConstant.DEL_GOODS_QUEUE);
//                                        // routing key
//                                        mqRecord.setRoutingKey(MqConstant.DEL_ROUTING_KEY);
//                                        // message
//                                        mqRecord.setMessage(message);
//                                        // 状态
//                                        mqRecord.setState("未消费");
//                                        // 消费次数
//                                        mqRecord.setPurchasesNumber(0);
//                                        // 异常消息
//                                        String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                                        mqRecord.setExceptionMessage("生产者执行程序出现异常，将未处理的消息记录。异常为：" + errMsg);
//                                        mqRecordService.save(mqRecord);
//                                    }
//                                }
//                            }
//                        }
//                        delSkuIds.clear();
//                    }
//                }
//            } catch (Exception e) {
//                String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//                XxlJobHelper.log("xxl-job处理：商品添加、删除消息异常！" + errMsg);
//            }
//        }
//    }
//
//    // 获取jd批次消息
//    private <T extends MessageDTO> List<T> jdMessageBatchQuery(String token, JdMessageEnum jdMessageEnum) {
//        List<T> messageDTOS = new ArrayList<>();
//        try {
//            switch (jdMessageEnum) {
//                case INFO_CHANGE:  // 商品信息变更
//                    for (int i = 0; i < 10; i++) {
//                        try {
//                            Thread.sleep(50);
//                        } catch (InterruptedException e1) {
//                            XxlJobHelper.log("商品信息变更等待时线程异常！");
//                            // 恢复中断状态
//                            Thread.currentThread().interrupt();
//                        }
//                        List<SixteenMessageDTO> sixteenMessageDTOS;
//                        try {
//                            sixteenMessageDTOS = JdInterfaceUtils.getSixteenMessage(token);
//                        } catch (Exception e) {
//                            try {
//                                Thread.sleep(1000);
//                            } catch (InterruptedException e2) {
//                                XxlJobHelper.log("商品信息变更等待时线程异常！");
//                                // 恢复中断状态
//                                Thread.currentThread().interrupt();
//                            }
//                            try {
//                                XxlJobHelper.log("商品信息变更：第一次调用获取京东推送信息中的商品信息变更消息接口异常重试第二次调用");
//                                sixteenMessageDTOS = JdInterfaceUtils.getSixteenMessage(token);
//                            } catch (Exception e2) {
//                                XxlJobHelper.log("商品信息变更：第二次调用获取京东推送信息中的商品信息变更消息接口异常");
//                                throw e2;
//                            }
//                        }
//                        if (CollectionUtils.isEmpty(sixteenMessageDTOS)) {
//                            break;
//                        }
//                        messageDTOS.addAll((List<T>) sixteenMessageDTOS);
//                        List<Long> delMsgIds = sixteenMessageDTOS.stream().map(SixteenMessageDTO::getId).collect(Collectors.toList());
//                        String ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
//                        // 调用接口删除推送信息
//                        try {
//                            JdInterfaceUtils.delMessage(token, ids);
//                        } catch (Exception e) {
//                            try {
//                                Thread.sleep(1000);
//                            } catch (InterruptedException e2) {
//                                XxlJobHelper.log("商品信息变更等待时线程异常！");
//                                // 恢复中断状态
//                                Thread.currentThread().interrupt();
//                            }
//                            JdInterfaceUtils.delMessage(token, ids);
//                        }
//                    }
//                    break;
//                case PRICE_CHANGE:  // 商品价格变更
//                    for (int i = 0; i < 10; i++) {
//                        try {
//                            Thread.sleep(50);
//                        } catch (InterruptedException e2) {
//                            XxlJobHelper.log("商品价格变更等待时线程异常！");
//                            // 恢复中断状态
//                            Thread.currentThread().interrupt();
//                        }
//                        List<TwoMessageDTO> twoMessageDTOS;
//                        try {
//                            twoMessageDTOS = JdInterfaceUtils.getTwoMessage(token);
//                        } catch (Exception e) {
//                            try {
//                                Thread.sleep(1000);
//                            } catch (InterruptedException e1) {
//                                XxlJobHelper.log("商品价格变更等待时线程异常！");
//                                // 恢复中断状态
//                                Thread.currentThread().interrupt();
//                            }
//                            try {
//                                XxlJobHelper.log("商品价格变更：第一次调用获取京东推送信息中的商品价格变更消息接口异常重试第二次调用");
//                                twoMessageDTOS = JdInterfaceUtils.getTwoMessage(token);
//                            } catch (Exception e2) {
//                                XxlJobHelper.log("商品价格变更：第二次调用获取京东推送信息中的商品价格变更消息接口失败");
//                                throw e2;
//                            }
//                        }
//                        if (CollectionUtils.isEmpty(twoMessageDTOS)) {
//                            break;
//                        }
//                        messageDTOS.addAll((List<T>) twoMessageDTOS);
//                        List<Long> delMsgIds = twoMessageDTOS.stream().map(TwoMessageDTO::getId).collect(Collectors.toList());
//                        String ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
//                        // 调用接口删除推送信息
//                        try {
//                            JdInterfaceUtils.delMessage(token, ids);
//                        } catch (Exception e) {
//                            try {
//                                Thread.sleep(1000);
//                            } catch (InterruptedException e2) {
//                                XxlJobHelper.log("商品价格变更等待时线程异常！");
//                                // 恢复中断状态
//                                Thread.currentThread().interrupt();
//                            }
//                            try {
//                                log.warn("商品价格变更：第一次调用删除推送信息接口异常重试第二次调用");
//                                XxlJobHelper.log("商品价格变更：第一次调用删除推送信息接口异常重试第二次调用");
//                                JdInterfaceUtils.delMessage(token, ids);
//                            } catch (Exception e1) {
//                                ThreadUtil.sleep(1000);
//                                try {
//                                    log.warn("商品价格变更：第二次调用删除推送信息接口异常重试第三次调用");
//                                    XxlJobHelper.log("商品价格变更：第二次调用删除推送信息接口异常重试第三次调用");
//                                    JdInterfaceUtils.delMessage(token, ids);
//                                } catch (Exception e2) {
//                                    log.error("商品价格变更：第三次调用删除推送信息接口失败", e2);
//                                    XxlJobHelper.log("商品价格变更：第三次调用删除推送信息接口失败", e2);
//                                    throw e2;
//                                }
//                            }
//                        }
//                    }
//                    break;
//                case OFF_RACK_CHANGE:  // 商品上下架变更
//                    for (int i = 0; i < 10; i++) {
//                        List<FourMessageDTO> fourMessageDTOS;
//                        try {
//                            fourMessageDTOS = JdInterfaceUtils.getFourMessage(token);
//                        } catch (Exception e) {
//                            ThreadUtil.sleep(500);
//                            try {
//                                log.warn("商品上下架变更：第一次调用获取京东推送信息中的商品上下架变更消息接口异常重试第二次调用");
//                                XxlJobHelper.log("商品上下架变更：第一次调用获取京东推送信息中的商品上下架变更消息接口异常重试第二次调用");
//                                fourMessageDTOS = JdInterfaceUtils.getFourMessage(token);
//                            } catch (Exception e1) {
//                                ThreadUtil.sleep(1000);
//                                try {
//                                    log.warn("商品上下架变更：第二次调用获取京东推送信息中的商品上下架变更消息接口异常重试第三次调用");
//                                    XxlJobHelper.log("商品上下架变更：第二次调用获取京东推送信息中的商品上下架变更消息接口异常重试第三次调用");
//                                    fourMessageDTOS = JdInterfaceUtils.getFourMessage(token);
//                                } catch (Exception e2) {
//                                    log.error("商品上下架变更：第三次调用获取京东推送信息中的商品上下架变更消息接口失败", e2);
//                                    XxlJobHelper.log("商品上下架变更：第三次调用获取京东推送信息中的商品上下架变更消息接口失败", e2);
//                                    throw e2;
//                                }
//                            }
//                        }
//
//                        if (CollectionUtils.isEmpty(fourMessageDTOS)) {
//                            break;
//                        }
//                        messageDTOS.addAll((List<T>) fourMessageDTOS);
//                        List<Long> delMsgIds = fourMessageDTOS.stream().map(FourMessageDTO::getId).collect(Collectors.toList());
//                        String ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
//                        // 调用接口删除推送信息
//                        try {
//                            JdInterfaceUtils.delMessage(token, ids);
//                        } catch (Exception e) {
//                            ThreadUtil.sleep(500);
//                            try {
//                                log.warn("商品上下架变更：第一次调用删除推送信息接口异常重试第二次调用");
//                                XxlJobHelper.log("商品上下架变更：第一次调用删除推送信息接口异常重试第二次调用");
//                                JdInterfaceUtils.delMessage(token, ids);
//                            } catch (Exception e1) {
//                                ThreadUtil.sleep(1000);
//                                try {
//                                    log.warn("商品上下架变更：第二次调用删除推送信息接口异常重试第三次调用");
//                                    XxlJobHelper.log("商品上下架变更：第二次调用删除推送信息接口异常重试第三次调用");
//                                    JdInterfaceUtils.delMessage(token, ids);
//                                } catch (Exception e2) {
//                                    log.error("商品上下架变更：第三次调用删除推送信息接口失败", e2);
//                                    XxlJobHelper.log("商品上下架变更：第三次调用删除推送信息接口失败", e2);
//                                    throw e2;
//                                }
//                            }
//                        }
//                    }
//                    break;
//                case ADD_DELETE_CHANGE:  // 商品添加、删除
//                    for (int i = 0; i < 100; i++) {
//                        List<SixMessageDTO> sixMessageDTOS;
//                        try {
//                            sixMessageDTOS = JdInterfaceUtils.getSixMessage(token);
//                        } catch (Exception e) {
//                            ThreadUtil.sleep(500);
//                            try {
//                                log.warn("商品添加、删除：第一次调用获取京东信息推送信息中的商品池内商品添加、删除消息消息接口异常重试第二次调用");
//                                XxlJobHelper.log("商品添加、删除：第一次调用获取京东信息推送信息中的商品池内商品添加、删除消息消息接口异常重试第二次调用");
//                                sixMessageDTOS = JdInterfaceUtils.getSixMessage(token);
//                            } catch (Exception e1) {
//                                ThreadUtil.sleep(1000);
//                                try {
//                                    log.warn("商品添加、删除：第二次调用获取京东信息推送信息中的商品池内商品添加、删除消息消息接口异常重试第三次调用");
//                                    XxlJobHelper.log("商品添加、删除：第二次调用获取京东信息推送信息中的商品池内商品添加、删除消息消息接口异常重试第三次调用");
//                                    sixMessageDTOS = JdInterfaceUtils.getSixMessage(token);
//                                } catch (Exception e2) {
//                                    log.error("商品添加、删除：第三次调用获取京东信息推送信息中的商品池内商品添加、删除消息接口失败", e2);
//                                    XxlJobHelper.log("商品添加、删除：第三次调用获取京东信息推送信息中的商品池内商品添加、删除消息接口失败", e2);
//                                    throw e2;
//                                }
//                            }
//                        }
//
//                        if (CollectionUtils.isEmpty(sixMessageDTOS)) {
//                            break;
//                        }
//                        messageDTOS.addAll((List<T>) sixMessageDTOS);
//                        List<Long> delMsgIds = sixMessageDTOS.stream().map(SixMessageDTO::getId).collect(Collectors.toList());
//                        String ids = delMsgIds.stream().map(String::valueOf).collect(Collectors.joining(","));
//                        // 调用接口删除推送信息
//                        try {
//                            JdInterfaceUtils.delMessage(token, ids);
//                        } catch (Exception e) {
//                            ThreadUtil.sleep(500);
//                            try {
//                                log.warn("商品添加、删除：第一次调用删除推送信息接口异常重试第二次调用");
//                                XxlJobHelper.log("商品添加、删除：第一次调用删除推送信息接口异常重试第二次调用");
//                                JdInterfaceUtils.delMessage(token, ids);
//                            } catch (Exception e1) {
//                                ThreadUtil.sleep(1000);
//                                try {
//                                    log.warn("商品添加、删除：第二次调用删除推送信息接口异常重试第三次调用");
//                                    XxlJobHelper.log("商品添加、删除：第二次调用删除推送信息接口异常重试第三次调用");
//                                    JdInterfaceUtils.delMessage(token, ids);
//                                } catch (Exception e2) {
//                                    log.error("商品添加、删除：第三次调用删除推送信息接口失败", e2);
//                                    XxlJobHelper.log("商品添加、删除：第三次调用删除推送信息接口失败", e2);
//                                    throw e2;
//                                }
//                            }
//                        }
//                    }
//                    break;
//            }
//        } catch (Exception e) {
//            XxlJobHelper.log("调用京东处理推送消息时出现异常：", e);
//            return messageDTOS;
//        }
//        return messageDTOS;
//    }
}
