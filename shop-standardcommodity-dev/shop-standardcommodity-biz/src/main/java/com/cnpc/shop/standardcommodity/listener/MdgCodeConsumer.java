package com.cnpc.shop.standardcommodity.listener;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestMdgAttr;
import com.cnpc.shop.standardcommodity.entity.es.CnpcMdmProduct;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMdgAttrMapper;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcMdmProductMapper;
import com.rabbitmq.client.Channel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zjw
 * @description 商品消费者
 * @date 2024/11/14 19:15:00
 */
@Slf4j
@Component
@AllArgsConstructor
public class MdgCodeConsumer {
    private final RedisTemplate<String, String> redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final RestHighLevelClient restHighLevelClient;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final NeedsRequestMapper needsRequestMapper;
    private final NeedsRequestMdgAttrMapper needsRequestMdgAttrMapper;
    private final EsCnpcMdmProductMapper esCnpcMdmProductMapper;


    /**
     * 消费者
     *
     * @param message     Mq消息
     * @param channel     MQ消息通道
     * @param deliveryTag MQ消息识别码
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = "mdg-sync.exchange"),
            value = @Queue(
                    name = "stop_attr_queue",
                    durable = "true",
                    arguments = @Argument(name = "x-queue-mode", value = "lazy")),
            key = "stop"
    ))
    public void stopAttrHandler(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        log.info("消息处理开始,获得消息特征停用消息：{}", message);
        //1.消息转换
        List<AttributiveValue> attributiveValues = JSON.parseArray(message, AttributiveValue.class);
        if (attributiveValues.isEmpty()) {
            log.info("消息处理结束,没有需要处理的特性值。");
            return;
        }
        //2.查询被停用的商品mdg关联表
        Set<String> stopAttrValues = attributiveValues.stream().map(AttributiveValue::getAttrValue).collect(Collectors.toSet());
        List<NeedsRequestMdgAttr> attrs = needsRequestMdgAttrMapper.selectList(Wrappers.<NeedsRequestMdgAttr>lambdaQuery()
                .in(NeedsRequestMdgAttr::getAttrValue, stopAttrValues)
        );
        //3.查询指定的提报商品
        if (attrs.isEmpty()) {
            log.info("消息处理结束,没有需要处理的商品。");
            return;
        }
        List<Long> requestIds = attrs.stream().map(NeedsRequestMdgAttr::getNeedsRequestId).collect(Collectors.toList());
        List<NeedsRequest> needsRequests = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery()
                .in(NeedsRequest::getId, requestIds)
        );
        if (needsRequests.isEmpty()) {
            log.info("消息处理结束,没有需要处理的商品。");
        }
        List<NeedsRequestMdgAttr> attrAll = needsRequestMdgAttrMapper.selectList(Wrappers.<NeedsRequestMdgAttr>lambdaQuery()
                .in(NeedsRequestMdgAttr::getNeedsRequestId, requestIds)
        );
        Map<Long,List<NeedsRequestMdgAttr>> attrMap = attrAll.stream().collect(Collectors.groupingBy(NeedsRequestMdgAttr::getNeedsRequestId));

        //4.判断提报商品的状态
        Map<String, Long> idPurchaseRecordMap = new HashMap<>();
        Map<Long, NeedsRequest> idNeedRequestMap = new HashMap<>();
        List<Long> deleteIds = new ArrayList<>();
        List<Long> updateIds = new ArrayList<>();
        Set<String> updatePurchaseRecord = new HashSet<>();
        Set<String> deleteState = getDeleteState();
        Set<String> updateState = getUpdateState();
        for (NeedsRequest needsRequest : needsRequests) {
            String submitState = needsRequest.getSubmitState();
            if (updateState.contains(submitState)) {
                updateIds.add(needsRequest.getId());
                updatePurchaseRecord.add(needsRequest.getPurchaseRecord());
            }
            if (deleteState.contains(submitState)) {
                deleteIds.add(needsRequest.getId());
            }
            idPurchaseRecordMap.put(needsRequest.getPurchaseRecord(), needsRequest.getId());
            idNeedRequestMap.put(needsRequest.getId(), needsRequest);
        }
        //4.1.如果商品状态是运营专员审核之前的，清除指定的mdg信息
        if (!deleteIds.isEmpty()) {
            List<NeedsRequest> deleteMdgNeedRequests = new ArrayList<>();
            for (Long requestId : deleteIds) {
                List<NeedsRequestMdgAttr> mdgAttrList = attrMap.get(requestId);
                if (null == mdgAttrList) {
                    continue;
                }
                // 遍历并移除元素
                mdgAttrList.removeIf(member -> stopAttrValues.contains(member.getAttrValue()));
                NeedsRequest updateRequest = new NeedsRequest();
                updateRequest.setId(requestId);
                updateRequest.setMdgCategoryAttributiveJson(JSON.toJSONString(mdgAttrList));
                deleteMdgNeedRequests.add(updateRequest);
            }
            if (!deleteMdgNeedRequests.isEmpty()) {
                needsRequestMapper.updateBatchMdgAttrJson(deleteMdgNeedRequests);
            }
            needsRequestMdgAttrMapper.delete(Wrappers.<NeedsRequestMdgAttr>lambdaQuery()
                    .in(NeedsRequestMdgAttr::getNeedsRequestId, deleteIds)
                    .in(NeedsRequestMdgAttr::getAttrValue, stopAttrValues)
            );
        }
        //4.2.如果商品状态是运营专员审核之后的，打上过期标记
        if (!updateIds.isEmpty()) {
            List<CnpcMdmProduct> mdmProductList = esCnpcMdmProductMapper.selectList(EsWrappers.lambdaQuery(CnpcMdmProduct.class)
                    .in(CnpcMdmProduct::getPurchaseRecordCode, updatePurchaseRecord)
            );
            if (!mdmProductList.isEmpty()) {
                Set<String> upPurchaseRecord = mdmProductList.stream().map(CnpcMdmProduct::getPurchaseRecordCode).collect(Collectors.toSet());
                updatePurchaseRecord.removeAll(upPurchaseRecord);
                //收集未在标准库的商品
                updateIds = updatePurchaseRecord.stream().map(idPurchaseRecordMap::get).collect(Collectors.toList());
            }
            if (!updateIds.isEmpty()) {
                needsRequestMdgAttrMapper.update(null, Wrappers.<NeedsRequestMdgAttr>lambdaUpdate()
                        .set(NeedsRequestMdgAttr::getEnable, 0)
                        .in(NeedsRequestMdgAttr::getNeedsRequestId, updateIds)
                        .in(NeedsRequestMdgAttr::getAttrValue, stopAttrValues)
                );
            }

        }
        log.info("消息处理结束。");
    }

    public Set<String> getDeleteState() {
        String[] array = {
                NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode(),
                NeedRequestAuditEnum.STATE_PENDING.getCode(),
                NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode(),
                NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_REJECT.getCode(),
                NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getCode(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode(),
        };
        return new HashSet<>(Arrays.asList(array));
    }

    public Set<String> getUpdateState() {
        String[] array = {
                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(),
        };
        return new HashSet<>(Arrays.asList(array));
    }

}