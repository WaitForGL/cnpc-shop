package com.cnpc.shop.purchaseorder.listener;

import com.alibaba.fastjson.JSONObject;
import com.cnpc.shop.purchaseorder.constant.MetaDataSyncConstant;
import com.cnpc.shop.purchaseorder.constant.MqConstant;
import com.cnpc.shop.purchaseorder.dto.MetaDataSyncDTO;
import com.cnpc.shop.purchaseorder.entity.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.cnpc.shop.purchaseorder.service.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.rabbitmq.client.Channel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 元数据同步消费者
 */
@Slf4j
@Component
@AllArgsConstructor
public class MetaDataSyncConsumer {

    private final RabbitTemplate rabbitTemplate;
    private final MainMetaVerificationService mainMetaVerificationService;
    private final MainMetaLogisticsService mainMetaLogisticsService;
    private final MainMetaOrderService mainMetaOrderService;
    private final MetaVerificationFlowService metaVerificationFlowService;
    private final MainMetaStatementService mainMetaStatementService;
    private final MetaAfterSalesOrderGoodsService metaAfterSalesOrderGoodsService;
    private final MetaAfterSalesOrderService metaAfterSalesOrderService;
    private final MetaLogisticsGoodsService metaLogisticsGoodsService;
    private final MetaLogisticsSignService metaLogisticsSignService;
    private final MetaLogisticsTrackingService metaLogisticsTrackingService;
    private final MetaOrderGoodsService metaOrderGoodsService;
    private final MetaStatementInvoiceService metaStatementInvoiceService;
    private final MetaStatementOrderService metaStatementOrderService;

    // 注入 RedisTemplate
    private final RedisTemplate<String, Object> redisTemplate;
    // 批量处理阈值
    private static final int BATCH_SIZE = 1000;
    // 定时处理间隔(毫秒)
    private static final long SCHEDULE_INTERVAL = 60000;
    // Redis 缓存 key 前缀（避免与其他 key 冲突）
    private static final String REDIS_KEY_PREFIX = "meta_data_sync:";

    @RabbitListener(queues = MqConstant.MAIN_MEAT_ORDER_QUEUE)
    public void processOrderMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MEAT_ORDER_GOODS_QUEUE)
    public void processOrderGoodsMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MEAT_AFTER_SALES_ORDER_QUEUE)
    public void processAfterSalesMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MEAT_AFTER_SALES_ORDER_GOODS_QUEUE)
    public void processAfterSalesGoodsMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MAIN_MEAT_STATEMENT_QUEUE)
    public void processMetaStatementMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MEAT_STATEMENT_INVOICE_QUEUE)
    public void processStatementInvoiceMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MEAT_STATEMENT_ORDER_QUEUE)
    public void processStatementOrderMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MAIN_MEAT_LOGISTICS_QUEUE)
    public void processMeatLogisticsMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MEAT_LOGISTICS_GOODS_QUEUE)
    public void processMeatLogisticsGoodsMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MEAT_LOGISTICS_SIGN_QUEUE)
    public void processMeatLogisticsSignMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MEAT_LOGISTICS_TRACKING_QUEUE)
    public void processMeatLogisticsTrackingMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MEAT_VERIFICATION_QUEUE)
    public void processVerificationMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = MqConstant.MEAT_VERIFICATION_FLOW_QUEUE)
    public void processVerificationFlowMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        log.info("收到数据同步消息: {}", message);
        if (StringUtils.isBlank(message)) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        MetaDataSyncDTO metaData = JSONObject.parseObject(message, MetaDataSyncDTO.class);
        if (ObjectUtils.isEmpty(metaData) || StringUtils.isBlank(metaData.getTableName()) || StringUtils.isBlank(metaData.getType()) || ObjectUtils.isEmpty(metaData.getFields())) {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            return;
        }
        try {
            processMetaDataSyncHandler(metaData);
            // 2. 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("订单消息处理完成并确认");
        } catch (Exception e) {
            log.error("处理订单消息失败: {}", e.getMessage(), e);
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * 处理死信队列消息
     */
    @RabbitListener(queues = MqConstant.DEAD_LETTER_QUEUE)
    public void processDeadLetterMessage(String message, Channel channel, Message amqpMessage) throws IOException {
        try {

            int retryCount = getRetryCount(amqpMessage);

            List<Map<String, ?>> xDeathHeader = amqpMessage.getMessageProperties().getXDeathHeader();
            if (xDeathHeader == null || xDeathHeader.isEmpty()) {
                return;
            }
            Map<String, ?> deathInfo = xDeathHeader.get(0);
            // 从消息的x-death头部获取原始队列信息
            List<String> list = (List) deathInfo.get("routing-keys");
            String routingKey = list.get(0);
            log.info("处理死信消息 (重试次数: {}), 路由键: {}", retryCount, routingKey);

            if (retryCount < 3) {
                forwardToOriginalQueue(message, routingKey);
            } else {
                log.error("消息重试次数已达上限，进入人工处理流程: {}", message);
            }
        } finally {
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
        }
    }

    /**
     * 处理死信消息转发
     */
    private void forwardToOriginalQueue(String message, String routingKey) {
        if (routingKey != null && routingKey.startsWith("retry.")) {
            String originalRoutingKey = routingKey.substring("retry.".length());
            rabbitTemplate.convertAndSend(
                    MqConstant.SHOP_MEAT_DATA_EXCHANGE,
                    originalRoutingKey,
                    message
            );
            log.info("死信消息已重新发送到原队列，路由键: {}", originalRoutingKey);
        } else {
            log.error("无法转发死信消息，未知路由键格式: {}", routingKey);
        }
    }

    /**
     * 从消息属性中安全获取全局重试次数（所有死亡记录的count之和）
     */
    private int getRetryCount(Message message) {
        List<Map<String, ?>> xDeathHeader = message.getMessageProperties().getXDeathHeader();
        if (xDeathHeader == null || xDeathHeader.isEmpty()) {
            return 0;
        }

        int totalRetryCount = 0;
        for (Map<String, ?> deathInfo : xDeathHeader) {
            Object countObj = deathInfo.get("count");
            if (countObj instanceof Number) {
                totalRetryCount += ((Number) countObj).intValue();
            }
        }

        log.info("消息全局重试次数: {}", totalRetryCount);
        return totalRetryCount;
    }

    /**
     * 业务处理逻辑
     */
    private void processMetaDataSyncHandler(MetaDataSyncDTO metaData) {
        ObjectMapper objectService = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();

        // 自定义 LocalDateTime 反序列化器，指定格式
        LocalDateTimeDeserializer localDateTimeDeserializer =
                new LocalDateTimeDeserializer(
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                );
        javaTimeModule.addDeserializer(LocalDateTime.class, localDateTimeDeserializer);
        objectService.registerModule(javaTimeModule);
        try {
            // 1. 生成 Redis key（前缀+表名+操作类型，如"meta_data_sync:order_insert"）
            String redisKey = REDIS_KEY_PREFIX + metaData.getTableName() + "#" + metaData.getType();
            // 2. 转换实体（同原有逻辑）
            Object entity = convertToEntity(metaData, objectService);
            if (ObjectUtils.isEmpty(entity)) {
                log.error("实体转换失败，跳过处理: {}", metaData);
                return;
            }

            // 3. 将实体添加到 Redis List（左推，保证顺序）
            redisTemplate.opsForList().leftPush(redisKey, entity);
            log.debug("实体添加到 Redis 缓存，key: {}", redisKey);

            // 4. 检查 List 长度，达到阈值则触发批量处理
            Long size = redisTemplate.opsForList().size(redisKey);
            if (size != null && size >= BATCH_SIZE) {
                batchProcessByRedisKey(redisKey); // 批量处理该 key 的数据
            }
        } catch (Exception e) {
            log.error("实体添加到 Redis 失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 按 Redis key 批量处理实体
     */
    private void batchProcessByRedisKey(String redisKey) {
        try {
            // 1. 从 Redis 中获取所有元素（原子操作：获取并删除，避免重复处理）
            List<Object> entities = getAndRemoveAllFromRedis(redisKey);
            if (entities.isEmpty()) {
                log.debug("Redis key 对应数据为空，跳过处理: {}", redisKey);
                return;
            }
            log.info("开始批量处理 Redis 数据，key: {}，共 {} 条", redisKey, entities.size());

            // 2. 解析 key（表名+操作类型）
            String[] keyParts = redisKey.replace(REDIS_KEY_PREFIX, "").split("#");
            String tableName = keyParts[0];
            String type = keyParts[1];

            // 3. 执行原有批量处理逻辑（同之前的 saveOrUpdate 或 delete）
            switch (type) {
                case MetaDataSyncConstant.TYPE_INSERT:
                case MetaDataSyncConstant.TYPE_UPDATE:
                    batchSaveOrUpdate(tableName, entities);
                    break;
                case MetaDataSyncConstant.TYPE_DELETE:
                    batchDelete(tableName, entities);
                    break;
                default:
                    log.warn("未知操作类型: {}", type);
            }
            log.info("批量处理 Redis 数据完成，key: {}", redisKey);
        } catch (Exception e) {
            log.error("批量处理 Redis 数据失败，key: {}", redisKey, e);
        }
    }

    /**
     * 原子操作：从 Redis 中获取所有元素并删除 key（避免多线程重复处理）
     */
    private List<Object> getAndRemoveAllFromRedis(String redisKey) {
        // 使用 Redis 事务或 Lua 脚本确保原子性
        return redisTemplate.execute(new SessionCallback<List<Object>>() {
            @Override
            @SuppressWarnings("unchecked")
            public List<Object> execute(RedisOperations operations) throws DataAccessException {
                operations.multi(); // 开启事务
                // 1. 获取所有元素（0 到 -1 表示所有）
                operations.opsForList().range(redisKey, 0, -1);
                // 2. 删除该 key（清除数据）
                operations.delete(redisKey);
                // 3. 执行事务并获取结果
                List<Object> results = operations.exec();
                if (!results.isEmpty()) {
                    return (List<Object>) results.get(0); // 第一个结果是 range 的返回值
                }
                return Collections.emptyList();
            }
        });
    }

    /**
     * 将MetaDataSyncDTO转换为对应实体（抽取原有转换逻辑）
     */
    private Object convertToEntity(MetaDataSyncDTO metaData, ObjectMapper objectService) {
        switch (metaData.getType()) {
            case MetaDataSyncConstant.TYPE_INSERT:
            case MetaDataSyncConstant.TYPE_UPDATE:
                switch (metaData.getTableName()) {
                    case MetaDataSyncConstant.TABLE_NAME_ORDER: // 订单
                        return objectService.convertValue(metaData.getFields(), MainMetaOrder.class);
                    case MetaDataSyncConstant.TABLE_NAME_ORDER_GOODS: // 订单商品信息
                        return objectService.convertValue(metaData.getFields(), MetaOrderGoods.class);
                    case MetaDataSyncConstant.TABLE_NAME_AFTER_SALES_ORDER: // 订单的售后单
                        return objectService.convertValue(metaData.getFields(), MetaAfterSalesOrder.class);
                    case MetaDataSyncConstant.TABLE_NAME_AFTER_SALES_ORDER_GOODS: // 订单的售后单-商品信息
                        return objectService.convertValue(metaData.getFields(), MetaAfterSalesOrderGoods.class);

                    case MetaDataSyncConstant.TABLE_NAME_STATEMENT: // 结算单信息表
                        return objectService.convertValue(metaData.getFields(), MainMetaStatement.class);
                    case MetaDataSyncConstant.TABLE_NAME_STATEMENT_INVOICE: // 结算单的发票信息
                        return objectService.convertValue(metaData.getFields(), MetaStatementInvoice.class);
                    case MetaDataSyncConstant.TABLE_NAME_STATEMENT_ORDER: // 结算单订单关联表
                        return objectService.convertValue(metaData.getFields(), MetaStatementOrder.class);

                    case MetaDataSyncConstant.TABLE_NAME_LOGISTICS: // 物流信息
                        return objectService.convertValue(metaData.getFields(), MainMetaLogistics.class);
                    case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_GOODS: // 订单物流商品表
                        return objectService.convertValue(metaData.getFields(), MetaLogisticsGoods.class);
                    case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_SIGN: // 物流签收信息表
                        return objectService.convertValue(metaData.getFields(), MetaLogisticsSign.class);
                    case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_TRACKING: // 物流轨迹
                        return objectService.convertValue(metaData.getFields(), MetaLogisticsTracking.class);
                    case MetaDataSyncConstant.TABLE_NAME_VERIFICATION: // 订单核销主表
                        return objectService.convertValue(metaData.getFields(), MainMetaVerification.class);
                    case MetaDataSyncConstant.TABLE_NAME_VERIFICATION_FLOW: // 订单核销流水表
                        return objectService.convertValue(metaData.getFields(), MetaVerificationFlow.class);
                    default:
                        return null;
                }

            case MetaDataSyncConstant.TYPE_DELETE:
                switch (metaData.getTableName()) {
                    case MetaDataSyncConstant.TABLE_NAME_ORDER: // 订单
                        return metaData.getFields().get("delete_id");
                    case MetaDataSyncConstant.TABLE_NAME_ORDER_GOODS: // 订单商品信息
                        return metaData.getFields().get("delete_id");
                    case MetaDataSyncConstant.TABLE_NAME_AFTER_SALES_ORDER: // 订单的售后单
                        return metaData.getFields().get("delete_id");
                    case MetaDataSyncConstant.TABLE_NAME_AFTER_SALES_ORDER_GOODS: // 订单的售后单-商品信息
                        return metaData.getFields().get("delete_id");

                    case MetaDataSyncConstant.TABLE_NAME_STATEMENT: // 结算单信息表
                        return metaData.getFields().get("delete_id");
                    case MetaDataSyncConstant.TABLE_NAME_STATEMENT_INVOICE: // 结算单的发票信息
                        return metaData.getFields().get("delete_id");
                    case MetaDataSyncConstant.TABLE_NAME_STATEMENT_ORDER: // 结算单订单关联表
                        return metaData.getFields().get("delete_id");

                    case MetaDataSyncConstant.TABLE_NAME_LOGISTICS: // 物流信息
                        return metaData.getFields().get("delete_id");
                    case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_GOODS: // 订单物流商品表
                        return metaData.getFields().get("delete_id");
                    case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_SIGN: // 物流签收信息表
                        return metaData.getFields().get("delete_id");
                    case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_TRACKING: // 物流轨迹
                        return metaData.getFields().get("delete_id");
                    case MetaDataSyncConstant.TABLE_NAME_VERIFICATION: // 订单核销主表
                        return metaData.getFields().get("delete_id");
                    case MetaDataSyncConstant.TABLE_NAME_VERIFICATION_FLOW: // 订单核销流水表
                        return metaData.getFields().get("delete_id");
                    default:
                        return null;
                }
            default:
                return null;
        }
    }


    /**
     * 批量保存或更新
     */
    private void batchSaveOrUpdate(String tableName, List<Object> entities) {
        switch (tableName) {
            case MetaDataSyncConstant.TABLE_NAME_ORDER:  // 订单
                List<MainMetaOrder> orderList = entities.stream()
                        .filter(entity -> entity instanceof MainMetaOrder)
                        .map(entity -> (MainMetaOrder) entity)
                        .collect(Collectors.toList());
                mainMetaOrderService.saveOrUpdateBatchBySourceIds(orderList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_ORDER_GOODS: // 订单商品
                List<MetaOrderGoods> metaOrderGoodsList = entities.stream()
                        .filter(entity -> entity instanceof MetaOrderGoods)
                        .map(entity -> (MetaOrderGoods) entity)
                        .collect(Collectors.toList());
                metaOrderGoodsService.saveOrUpdateBatchBySourceIds(metaOrderGoodsList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_AFTER_SALES_ORDER: // 订单的售后单
                List<MetaAfterSalesOrder> metaAfterSalesOrderList = entities.stream()
                        .filter(entity -> entity instanceof MetaAfterSalesOrder)
                        .map(entity -> (MetaAfterSalesOrder) entity)
                        .collect(Collectors.toList());
                metaAfterSalesOrderService.saveOrUpdateBatchBySourceIds(metaAfterSalesOrderList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_AFTER_SALES_ORDER_GOODS: // 订单的售后单-商品信息
                List<MetaAfterSalesOrderGoods> metaAfterSalesOrderGoodsList = entities.stream()
                        .filter(entity -> entity instanceof MetaAfterSalesOrderGoods)
                        .map(entity -> (MetaAfterSalesOrderGoods) entity)
                        .collect(Collectors.toList());
                metaAfterSalesOrderGoodsService.saveOrUpdateBatchBySourceIds(metaAfterSalesOrderGoodsList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_STATEMENT: // 结算单信息表
                List<MainMetaStatement> statementList = entities.stream()
                        .filter(entity -> entity instanceof MainMetaStatement)
                        .map(entity -> (MainMetaStatement) entity)
                        .collect(Collectors.toList());
                mainMetaStatementService.saveOrUpdateBatchBySourceIds(statementList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_STATEMENT_INVOICE: // 结算单的发票信息
                List<MetaStatementInvoice> statementInvoiceList = entities.stream()
                        .filter(entity -> entity instanceof MetaStatementInvoice)
                        .map(entity -> (MetaStatementInvoice) entity)
                        .collect(Collectors.toList());
                metaStatementInvoiceService.saveOrUpdateBatchBySourceIds(statementInvoiceList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_STATEMENT_ORDER: // 结算单订单关联表
                List<MetaStatementOrder> statementOrderList = entities.stream()
                        .filter(entity -> entity instanceof MetaStatementOrder)
                        .map(entity -> (MetaStatementOrder) entity)
                        .collect(Collectors.toList());
                metaStatementOrderService.saveOrUpdateBatchBySourceIds(statementOrderList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_LOGISTICS: // 物流信息
                List<MainMetaLogistics> metaLogisticsList = entities.stream()
                        .filter(entity -> entity instanceof MainMetaLogistics)
                        .map(entity -> (MainMetaLogistics) entity)
                        .collect(Collectors.toList());
                mainMetaLogisticsService.saveOrUpdateBatchBySourceIds(metaLogisticsList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_GOODS: // 订单物流商品表
                List<MetaLogisticsGoods> logisticsGoodsList = entities.stream()
                        .filter(entity -> entity instanceof MetaLogisticsGoods)
                        .map(entity -> (MetaLogisticsGoods) entity)
                        .collect(Collectors.toList());
                metaLogisticsGoodsService.saveOrUpdateBatchBySourceIds(logisticsGoodsList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_SIGN: // 物流签收信息表
                List<MetaLogisticsSign> logisticsSignList = entities.stream()
                        .filter(entity -> entity instanceof MetaLogisticsSign)
                        .map(entity -> (MetaLogisticsSign) entity)
                        .collect(Collectors.toList());
                metaLogisticsSignService.saveOrUpdateBatchBySourceIds(logisticsSignList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_TRACKING: // 物流轨迹
                List<MetaLogisticsTracking> logisticsTrackingList = entities.stream()
                        .filter(entity -> entity instanceof MetaLogisticsTracking)
                        .map(entity -> (MetaLogisticsTracking) entity)
                        .collect(Collectors.toList());
                metaLogisticsTrackingService.saveOrUpdateBatchBySourceIds(logisticsTrackingList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_VERIFICATION: // 订单核销主表
                List<MainMetaVerification> metaVerificationList = entities.stream()
                        .filter(entity -> entity instanceof MainMetaVerification)
                        .map(entity -> (MainMetaVerification) entity)
                        .collect(Collectors.toList());
                mainMetaVerificationService.saveOrUpdateBatchBySourceIds(metaVerificationList);
                break;
            case MetaDataSyncConstant.TABLE_NAME_VERIFICATION_FLOW: // 订单核销流水表
                List<MetaVerificationFlow> verificationFlowList = entities.stream()
                        .filter(entity -> entity instanceof MetaVerificationFlow)
                        .map(entity -> (MetaVerificationFlow) entity)
                        .collect(Collectors.toList());
                metaVerificationFlowService.saveOrUpdateBatchBySourceIds(verificationFlowList);
                break;
            default:
                log.warn("未知表名: {}", tableName);
        }
    }

    /**
     * 批量删除（entities中存的是deleteId列表）
     */
    private void batchDelete(String tableName, List<Object> deleteIds) {
        // 转换为String类型的ID列表
        List<String> ids = deleteIds.stream().map(String::valueOf).collect(Collectors.toList());
        switch (tableName) {
            case MetaDataSyncConstant.TABLE_NAME_ORDER: // 订单
                mainMetaOrderService.physicalDelOnEcpIdAndSource(ids); // 需Service实现批量删除方法
                break;
            case MetaDataSyncConstant.TABLE_NAME_ORDER_GOODS: // 订单商品信息
                metaOrderGoodsService.physicalDelOnEcpIdAndSource(ids);
                break;
            case MetaDataSyncConstant.TABLE_NAME_AFTER_SALES_ORDER: // 订单的售后单
                metaAfterSalesOrderService.physicalDelOnEcpIdAndSource(ids);
                break;
            case MetaDataSyncConstant.TABLE_NAME_AFTER_SALES_ORDER_GOODS: // 订单的售后单-商品信息
                metaAfterSalesOrderGoodsService.physicalDelOnEcpIdAndSource(ids);
                break;
            case MetaDataSyncConstant.TABLE_NAME_STATEMENT: // 结算单信息表
                mainMetaStatementService.physicalDelOnEcpIdAndSource(ids);
                break;
            case MetaDataSyncConstant.TABLE_NAME_STATEMENT_INVOICE: // 结算单的发票信息
                metaStatementInvoiceService.physicalDelOnEcpIdAndSource(ids);
                break;
            case MetaDataSyncConstant.TABLE_NAME_STATEMENT_ORDER: // 结算单订单关联表
                metaStatementOrderService.physicalDelOnEcpIdAndSource(ids);
                break;
            case MetaDataSyncConstant.TABLE_NAME_LOGISTICS: // 物流信息
                mainMetaLogisticsService.physicalDelOnEcpIdAndSource(ids);
                break;
            case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_GOODS: // 订单物流商品表
                metaLogisticsGoodsService.physicalDelOnEcpIdAndSource(ids);
                break;
            case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_SIGN: // 物流签收信息表
                metaLogisticsSignService.physicalDelOnEcpIdAndSource(ids);
                break;
            case MetaDataSyncConstant.TABLE_NAME_LOGISTICS_TRACKING: // 物流轨迹
                metaLogisticsTrackingService.physicalDelOnEcpIdAndSource(ids);
                break;
            case MetaDataSyncConstant.TABLE_NAME_VERIFICATION: // 订单核销主表
                mainMetaVerificationService.physicalDelOnEcpIdAndSource(ids);
                break;
            case MetaDataSyncConstant.TABLE_NAME_VERIFICATION_FLOW: // 订单核销流水表
                metaVerificationFlowService.physicalDelOnEcpIdAndSource(ids);
                break;
            default:
                log.warn("未知表名: {}", tableName);
        }
    }

    /**
     * 定时任务：每10秒处理缓存中所有未达批量阈值的数据
     */
    @Scheduled(fixedRate = SCHEDULE_INTERVAL)
    public void scheduledBatchProcess() {
        log.info("定时任务触发，开始处理 Redis 中剩余数据");
        try {
            // 1. 扫描所有相关的 Redis key（前缀匹配）
            Set<String> redisKeys = scanRedisKeys(REDIS_KEY_PREFIX + "*");
            if (redisKeys.isEmpty()) {
                log.debug("没有需要处理的 Redis 缓存 key");
                return;
            }

            // 2. 逐个处理 key
            for (String redisKey : redisKeys) {
                batchProcessByRedisKey(redisKey);
            }
        } catch (Exception e) {
            log.error("定时任务处理 Redis 数据失败", e);
        }
    }

    /**
     * 扫描 Redis 中匹配前缀的 key
     */
    private Set<String> scanRedisKeys(String pattern) {
        return redisTemplate.execute((RedisCallback<Set<String>>) connection -> {
            Set<String> keys = new HashSet<>();
            Cursor<byte[]> cursor = connection.scan(ScanOptions.scanOptions().match(pattern).count(1000).build());
            while (cursor.hasNext()) {
                keys.add(new String(cursor.next(), StandardCharsets.UTF_8));
            }
            return keys;
        });
    }
}