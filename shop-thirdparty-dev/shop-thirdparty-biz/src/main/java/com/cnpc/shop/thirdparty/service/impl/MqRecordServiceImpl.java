package com.cnpc.shop.thirdparty.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.MD5Utils;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.thirdparty.api.constant.MqConstant;
import com.cnpc.shop.thirdparty.api.dto.jd.FourMessageDTO;
import com.cnpc.shop.thirdparty.api.dto.jd.SixteenMessageDTO;
import com.cnpc.shop.thirdparty.api.dto.jd.TwoMessageDTO;
import com.cnpc.shop.thirdparty.api.entity.MqRecord;
import com.cnpc.shop.thirdparty.mapper.MqRecordMapper;
import com.cnpc.shop.thirdparty.service.MqRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author yangmingquan
 * @date 2024-11-14 15:45:47
 */
@Service
public class MqRecordServiceImpl extends ServiceImpl<MqRecordMapper, MqRecord> implements MqRecordService {
    @Override
    public void saveRecord(String exchange, String queue, String routingKey, String message, String md5, String state, String errMsg) {
        MqRecord one = this.getOne(Wrappers.<MqRecord>lambdaQuery()
                .eq(MqRecord::getMd5, md5)
                .orderByDesc(MqRecord::getCreatedTime)
                .last("limit 1")
        );
        switch (state) {
            case "处理中":
                if (ObjectUtil.isEmpty(one)) {
                    MqRecord mqRecord = new MqRecord();
                    mqRecord.setMd5(md5);
                    mqRecord.setExchange(exchange);
                    mqRecord.setQueue(queue);
                    mqRecord.setState(state);
                    mqRecord.setRoutingKey(routingKey);
                    mqRecord.setMessage(message);
                    mqRecord.setExceptionMessage("");
                    this.getBaseMapper().insert(mqRecord);
                } else {
                    one.setExchange(exchange);
                    one.setQueue(queue);
                    one.setRoutingKey(routingKey);
                    one.setMessage(message);
                    one.setState(state);
                    one.setPurchasesNumber(one.getPurchasesNumber() + 1);
                    one.setExceptionMessage("");
                    this.getBaseMapper().updateById(one);
                }
                break;
            case "未消费":
                if (ObjectUtil.isEmpty(one)) {
                    MqRecord mqRecord = new MqRecord();
                    mqRecord.setMd5(md5);
                    mqRecord.setExchange(exchange);
                    mqRecord.setQueue(queue);
                    mqRecord.setState(state);
                    mqRecord.setRoutingKey(routingKey);
                    mqRecord.setMessage(message);
                    mqRecord.setExceptionMessage(null);
                    this.getBaseMapper().insert(mqRecord);
                } else {
                    one.setExchange(exchange);
                    one.setQueue(queue);
                    one.setRoutingKey(routingKey);
                    one.setMessage(message);
                    one.setState(state);
                    one.setPurchasesNumber(one.getPurchasesNumber() + 1);
                    one.setExceptionMessage(null);
                    this.getBaseMapper().updateById(one);
                }
                break;
            case "成功":
                one.setExchange(exchange);
                one.setQueue(queue);
                one.setRoutingKey(routingKey);
                one.setMessage(message);
                one.setState(state);
                one.setPurchasesNumber(one.getPurchasesNumber());
                one.setExceptionMessage("");
                this.getBaseMapper().updateById(one);
                break;
            case "失败":
                one.setPurchasesNumber(one.getPurchasesNumber());
                one.setExchange(exchange);
                one.setQueue(queue);
                one.setRoutingKey(routingKey);
                one.setMessage(message);
                one.setState(state);
                one.setExceptionMessage(errMsg);
                this.getBaseMapper().updateById(one);
                break;
            default:
                break;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveRecord(String exchange, String queue, String routingKey, List<List<String>> md5Messages, String state, String errMsg) {
        List<String> md5s = md5Messages.stream().map(o -> o.get(0)).collect(Collectors.toList());
        List<MqRecord> mqRecordList = this.list(Wrappers.<MqRecord>lambdaQuery()
                .in(MqRecord::getMd5, md5s)
                .orderByDesc(MqRecord::getCreatedTime)
        );
        Map<String, MqRecord> mqRecordMap = null;
        if (CollectionUtils.isNotEmpty(mqRecordList)) {
            mqRecordMap = mqRecordList.stream().collect(Collectors.toMap(MqRecord::getMd5, o -> o, (o1, o2) -> o1));
        }
        // 插入更新list
        List<MqRecord> updates = new ArrayList<>();
        for (List<String> md5Message : md5Messages) {
            String md5 = md5Message.get(0);
            String message = md5Message.get(1);
            MqRecord one = null;
            if (null != mqRecordMap && mqRecordMap.containsKey(md5)) {
                one = mqRecordMap.get(md5);
            }
            switch (state) {
                case "处理中":
                    if (ObjectUtil.isEmpty(one)) {
                        MqRecord mqRecord = new MqRecord();
                        mqRecord.setMd5(md5);
                        mqRecord.setExchange(exchange);
                        mqRecord.setQueue(queue);
                        mqRecord.setState(state);
                        mqRecord.setRoutingKey(routingKey);
                        mqRecord.setMessage(message);
                        mqRecord.setExceptionMessage("");
                        updates.add(mqRecord);
                    } else {
                        one.setExchange(exchange);
                        one.setQueue(queue);
                        one.setRoutingKey(routingKey);
                        one.setMessage(message);
                        one.setState(state);
                        one.setPurchasesNumber(one.getPurchasesNumber() + 1);
                        one.setExceptionMessage("");
                        updates.add(one);
                    }
                    break;
                case "未消费":
                    if (ObjectUtil.isEmpty(one)) {
                        MqRecord mqRecord = new MqRecord();
                        mqRecord.setMd5(md5);
                        mqRecord.setExchange(exchange);
                        mqRecord.setQueue(queue);
                        mqRecord.setState(state);
                        mqRecord.setRoutingKey(routingKey);
                        mqRecord.setMessage(message);
                        mqRecord.setExceptionMessage(null);
                        updates.add(mqRecord);
                    } else {
                        one.setExchange(exchange);
                        one.setQueue(queue);
                        one.setRoutingKey(routingKey);
                        one.setMessage(message);
                        one.setState(state);
                        one.setPurchasesNumber(one.getPurchasesNumber());
                        one.setExceptionMessage(null);
                        updates.add(one);
                    }
                    break;
                case "成功":
                    one.setExchange(exchange);
                    one.setQueue(queue);
                    one.setRoutingKey(routingKey);
                    one.setMessage(message);
                    one.setState(state);
                    one.setPurchasesNumber(one.getPurchasesNumber());
                    one.setExceptionMessage("");
                    updates.add(one);
                    break;
                case "失败":
                    one.setPurchasesNumber(one.getPurchasesNumber());
                    one.setExchange(exchange);
                    one.setQueue(queue);
                    one.setRoutingKey(routingKey);
                    one.setMessage(message);
                    one.setState(state);
                    one.setExceptionMessage(errMsg);
                    updates.add(one);
                    break;
                default:
                    break;
            }
        }
        if (CollectionUtils.isNotEmpty(updates)) {
            this.saveOrUpdateBatch(updates);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void exceptionMqMessageHandler() {
        // 1.查询所有重试次数大于300次的数据，状态是未消费的数据
        List<MqRecord> mqRecordList = this.list(Wrappers.<MqRecord>lambdaQuery()
                .eq(MqRecord::getState, "未消费")
                .gt(MqRecord::getPurchasesNumber, 300)
                .orderByAsc(MqRecord::getCreatedTime)
        );
        // 2.原消息删除，添加新的新增消息
        List<MqRecord> insertMqRecords = new ArrayList<>(mqRecordList.size());
        for (MqRecord mqRecord : mqRecordList) {
            MqRecord insertRecord = new MqRecord();
            String message = mqRecord.getMessage();
            String jsonMessage = getJsonMessageSkuIds(message, mqRecord.getRoutingKey());
            if (null == jsonMessage) {
                log.warn("消息提取skuId失败！【" + message + "|" + mqRecord.getRoutingKey() + "】");
                return;
            }
            insertRecord.setMd5(MD5Utils.md5Hex(jsonMessage.concat(MqConstant.ADD_GOODS_QUEUE), "UTF-8"));
            insertRecord.setExchange(mqRecord.getExchange());
            insertRecord.setQueue(MqConstant.ADD_GOODS_QUEUE);
            insertRecord.setRoutingKey(MqConstant.ADD_ROUTING_KEY);
            insertRecord.setMessage(jsonMessage);
            insertRecord.setState("未消费");
            insertRecord.setPurchasesNumber(0);
            insertRecord.setRemark(
                    "由id【" + mqRecord.getId() + "】,交换机【" + mqRecord.getExchange() + "】," +
                            "队列【" + mqRecord.getQueue() + "】,路由【" + mqRecord.getRoutingKey() + "】" +
                            "重试了【" + mqRecord.getPurchasesNumber() + "】次后还是未消费，添加到新增商品！");
            insertMqRecords.add(insertRecord);
        }
        if (CollectionUtils.isNotEmpty(insertMqRecords)) {
            List<Long> ids = mqRecordList.stream().map(MqRecord::getId).collect(Collectors.toList());
            this.removeByIds(ids);
            this.saveBatch(insertMqRecords);
        }
    }

    /**
     * 提取消息中skuids的json字符串，作为添加商品队列的消息
     *
     * @param message    消息
     * @param routingKey 路由
     * @return json
     */
    private String getJsonMessageSkuIds(String message, String routingKey) {
        String jsonMessage = null;
        List<Long> skuIds;
        JSONObject parsedJson;
        Object data;
        switch (routingKey) {
            case MqConstant.ADD_ROUTING_KEY: // 添加
                jsonMessage = message;
                break;
            case MqConstant.DEL_ROUTING_KEY: // 删除
                jsonMessage = message;
                break;
            case MqConstant.INFO_UPDATE_ROUTING_KEY: // 商品信息变更
                skuIds = new ArrayList<>();
                parsedJson = JSONObject.parseObject(message);
                // 检查 data 字段是否存在且不为 null
                data = parsedJson.get("data");
                if (data == null) {
                    return jsonMessage; // 如果 data 字段为空，返回空列表的 JSON 字符串
                }
                List<SixteenMessageDTO.SixteenResult> sixteenResultList = JSONArray.parseArray(data.toString(), SixteenMessageDTO.SixteenResult.class);
                if (CollectionUtils.isNotEmpty(sixteenResultList)) {
                    for (SixteenMessageDTO.SixteenResult sixteenResult : sixteenResultList) {
                        if (sixteenResult != null && sixteenResult.getSkuId() != null) {
                            skuIds.add(sixteenResult.getSkuId());
                        }
                    }
                }
                jsonMessage = JSONObject.toJSONString(skuIds);
                break;
            case MqConstant.PRICE_UPDATE_ROUTING_KEY: // 商品价格变更
                skuIds = new ArrayList<>();
                parsedJson = JSONObject.parseObject(message);
                // 检查 data 字段是否存在且不为 null
                data = parsedJson.get("data");
                if (data == null) {
                    return jsonMessage; // 如果 data 字段为空，返回空列表的 JSON 字符串
                }
                List<TwoMessageDTO.TwoResult> twoResultList = JSONArray.parseArray(data.toString(), TwoMessageDTO.TwoResult.class);
                if (CollectionUtils.isNotEmpty(twoResultList)) {
                    for (TwoMessageDTO.TwoResult twoResult : twoResultList) {
                        if (twoResult != null && twoResult.getSkuId() != null) {
                            skuIds.add(twoResult.getSkuId());
                        }
                    }
                }
                jsonMessage = JSONObject.toJSONString(skuIds);
                break;
            case MqConstant.SHELF_UPDATE_ROUTING_KEY: // 商品上下架变更
                skuIds = new ArrayList<>();
                parsedJson = JSONObject.parseObject(message);
                // 检查 data 字段是否存在且不为 null
                data = parsedJson.get("data");
                if (data == null) {
                    return jsonMessage; // 如果 data 字段为空，返回空列表的 JSON 字符串
                }
                List<FourMessageDTO.FourResult> fourResultList = JSONArray.parseArray(data.toString(), FourMessageDTO.FourResult.class);
                if (CollectionUtils.isNotEmpty(fourResultList)) {
                    for (FourMessageDTO.FourResult fourResult : fourResultList) {
                        if (fourResult != null && fourResult.getSkuId() != null) {
                            skuIds.add(fourResult.getSkuId());
                        }
                    }
                }
                jsonMessage = JSONObject.toJSONString(skuIds);
                break;
            default:
                break;
        }
        return jsonMessage;
    }
}
