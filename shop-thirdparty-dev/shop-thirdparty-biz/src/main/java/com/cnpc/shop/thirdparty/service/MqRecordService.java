package com.cnpc.shop.thirdparty.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.thirdparty.api.entity.MqRecord;

import java.util.List;

/**
 * 
 *
 * @author yangmingquan
 * @date 2024-11-14 15:45:47
 */
public interface MqRecordService extends IService<MqRecord> {
    void saveRecord(String exchange, String queue, String routingKey, String message, String md5, String state, String errMsg);

    void batchSaveRecord(String exchange, String queue, String routingKey, List<List<String>> md5Massages, String state, String errMsg);

    void exceptionMqMessageHandler();
}
