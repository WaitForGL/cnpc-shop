package com.cnpc.shop.mdgcode.service.mapping.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.mdgcode.entity.mapping.MqRecord;
import com.cnpc.shop.mdgcode.mapper.mapping.MqRecordMapper;
import com.cnpc.shop.mdgcode.service.mapping.MqRecordService;
import org.springframework.stereotype.Service;

/**
 * 
 *
 * @author yangmingquan
 * @date 2024-12-06 09:30:55
 */
@Service
public class MqRecordServiceImpl extends ServiceImpl<MqRecordMapper, MqRecord> implements MqRecordService {
    @Override
    public void saveRecord(String exchange, String queue, String routingKey, String message, String md5) {
        MqRecord one = this.getOne(Wrappers.<MqRecord>lambdaQuery()
                .eq(MqRecord::getMd5, md5)
                .orderByDesc(MqRecord::getCreatedTime)
                .last("limit 1")
        );
        if (ObjectUtil.isEmpty(one)){
            MqRecord mqRecord = new MqRecord();
            mqRecord.setMd5(md5);
            mqRecord.setExchange(exchange);
            mqRecord.setQueue(queue);
            mqRecord.setState("成功");
            mqRecord.setRoutingKey(routingKey);
            mqRecord.setMessage(message);
            mqRecord.setExceptionMessage(null);
            this.getBaseMapper().insert(mqRecord);
        } else {
            one.setExchange(exchange);
            one.setQueue(queue);
            one.setRoutingKey(routingKey);
            one.setMessage(message);
            one.setState("成功");
            one.setPurchasesNumber(one.getPurchasesNumber()+1);
            one.setExceptionMessage(null);
            this.getBaseMapper().updateById(one);
        }
    }

    @Override
    public void saveRecord(String exchange, String queue, String routingKey, String message, String errMsg, String md5) {
        MqRecord one = this.getOne(Wrappers.<MqRecord>lambdaQuery()
                .eq(MqRecord::getMd5, md5)
                .orderByDesc(MqRecord::getCreatedTime)
                .last("limit 1")
        );
        if (ObjectUtil.isEmpty(one)){
            MqRecord mqRecord = new MqRecord();
            mqRecord.setMd5(md5);
            mqRecord.setExchange(exchange);
            mqRecord.setQueue(queue);
            mqRecord.setRoutingKey(routingKey);
            mqRecord.setMessage(message);
            mqRecord.setState("失败");
            mqRecord.setExceptionMessage(errMsg);
            this.getBaseMapper().insert(mqRecord);
        } else {
            one.setPurchasesNumber(one.getPurchasesNumber()+1);
            one.setExchange(exchange);
            one.setQueue(queue);
            one.setRoutingKey(routingKey);
            one.setMessage(message);
            one.setState("失败");
            one.setExceptionMessage(errMsg);
            this.getBaseMapper().updateById(one);
        }
    }

}
