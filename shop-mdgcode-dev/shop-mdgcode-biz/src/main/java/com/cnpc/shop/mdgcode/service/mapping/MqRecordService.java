package com.cnpc.shop.mdgcode.service.mapping;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.entity.mapping.MqRecord;

/**
 * 
 *
 * @author yangmingquan
 * @date 2024-12-06 09:30:55
 */
public interface MqRecordService extends IService<MqRecord> {
    /**
     * 保存消息处理数据
     * @param billingExchange 交换机
     * @param queue 队列
     * @param routingKey 路由键
     * @param message 消息本体
     * @param md5 md5唯一码
     */
    void saveRecord(String billingExchange, String queue, String routingKey, String message, String md5);

    /**
     * 保存消息处理数据（报错数据）
     * @param billingExchange 交换机
     * @param queue 队列
     * @param routingKey 路由键
     * @param message 消息本体
     * @param errMsg 报错信息
     * @param md5 md5唯一码
     */
    void saveRecord(String billingExchange, String queue, String routingKey, String message, String errMsg, String md5);

}
