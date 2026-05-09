package com.cnpc.shop.xiyu.listener;

import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.MD5Utils;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.xiyu.constant.EsConstant;
import com.cnpc.shop.xiyu.constant.MqConstant;
import com.cnpc.shop.xiyu.dto.*;
import com.cnpc.shop.xiyu.entity.EsXyProduct;
import com.cnpc.shop.xiyu.enums.ProductStateEnum;
import com.cnpc.shop.xiyu.mapper.EsXyProductMapper;
import com.cnpc.shop.xiyu.service.InterfaceCallService;
import com.cnpc.shop.xiyu.utils.XyInterfaceUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.dromara.easyes.core.conditions.update.LambdaEsUpdateWrapper;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author zjw
 * @description 商品消费者
 * @date 2024/11/14 19:15:00
 */
@Slf4j
@Component
@AllArgsConstructor
public class GoodsConsumer {

    private final EsXyProductMapper esXyProductMapper;
    private final RedisTemplate<String, String> redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final InterfaceCallService interfaceCallService;
    private final RestHighLevelClient restHighLevelClient;

    // ==================== Redis 防重配置 ====================
    private static final String MQ_CONSUME_LOCK_PREFIX = "mq:consume:xy_lock:";
    // 商品同步失败消息
    private static final String MQ_XY_ERR_MSG = "mq:product:err_msg:xy:";
    // 锁过期时间：24小时（根据你的业务消息有效期调整）
    private static final long LOCK_EXPIRE_HOURS = 12;
    // 批次数量
    private static final int BATCH_SIZE = 500;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 商品新增消费者
     *
     * @param message 消息
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConstant.GOODS_SYNC_EXCHANGE, durable = "true", type = "direct"),
            value = @Queue(
                    name = MqConstant.ADD_GOODS_QUEUE,
                    durable = "true",
                    arguments = @Argument(name = "x-queue-mode", value = "lazy")),
            key = MqConstant.ADD_ROUTING_KEY
    ), concurrency = "6")
    public void addGoodsHandler(List<String> message) {
        ThreadUtil.sleep(5000);
        log.info("添加商品消费者skuIds：{}", message);

        // [[md5,message],[md5,message],]
        List<List<String>> md5MessageList = new ArrayList<>();
        List<String> skus = new ArrayList<>();

        // 批量去重校验
        for (String msg : message) {
            // 生成唯一MD5
            String md5 = MD5Utils.md5Hex(msg.concat(MqConstant.ADD_GOODS_QUEUE), "UTF-8");
            String redisKey = MQ_CONSUME_LOCK_PREFIX + md5;

            // Redis原子操作：不存在则设置，返回true；存在则返回false
            Boolean lockSuccess = redisTemplate.opsForValue()
                    .setIfAbsent(redisKey, "locked", LOCK_EXPIRE_HOURS, TimeUnit.HOURS);

            // 重复消息：直接跳过
            if (lockSuccess == null || !lockSuccess) {
                log.warn("[Redis防重] 消息已消费/正在消费，直接跳过，md5:{}", md5);
                continue;
            }

            md5MessageList.add(new ArrayList<String>(2) {{
                add(md5);
                add(msg);
            }});
            skus.addAll(JSON.parseArray(msg, String.class));
        }

        // 无需要处理的消息，直接返回
        if (md5MessageList.isEmpty() || skus.isEmpty()) {
            return;
        }

        try {
            // 去重
            skus = skus.stream().distinct().collect(Collectors.toList());
            // 获取token
            String token = interfaceCallService.getXyToken();
            // 获取所有商品上下架状态
            Map<String, String> shelfStatusMap = new HashMap<>();
            // 获取所有商品价格
            Map<String, CommodityPriceDTO> commodityPriceMap = new HashMap<>();
            // 获取所有商品图片
            Map<String, List<ProductImageDTO>> productImageMap = new HashMap<>();

            for (int i = 0; i < skus.size(); i += BATCH_SIZE) {
                List<String> batchSkus = skus.subList(i, Math.min(i + BATCH_SIZE, skus.size()));
                // 获取商品上下架
                List<SkuStateDTO> statusDTOS;
                try {
                    statusDTOS = XyInterfaceUtils.getSkuState(token, batchSkus);
                } catch (Exception e) {
                    log.error("添加商品：第三次调用上下架状态接口异常", e);
                    throw e;
                }
                if (!CollectionUtils.isEmpty(statusDTOS)) {
                    for (SkuStateDTO statusDTO : statusDTOS) {
                        shelfStatusMap.put(statusDTO.getSku(), statusDTO.getState());
                    }
                }

                // 获取商品价格
                List<CommodityPriceDTO> priceDTOS;
                try {
                    priceDTOS = XyInterfaceUtils.getSellPrice(token, batchSkus);
                } catch (Exception e) {
                    log.error("添加商品：调用获取商品价格接口异常", e);
                    throw e;
                }
                if (!CollectionUtils.isEmpty(priceDTOS)) {
                    for (CommodityPriceDTO priceDTO : priceDTOS) {
                        commodityPriceMap.put(priceDTO.getSkuId(), priceDTO);
                    }
                }

                // 获取商品图片
                List<SkuImageDTO> skuImage;
                try {
                    skuImage = XyInterfaceUtils.getSkuImage(token, batchSkus);
                } catch (Exception e) {
                    log.error("添加商品：调用获取商品图片接口异常", e);
                    throw e;
                }
                if (!CollectionUtils.isEmpty(skuImage)) {
                    for (SkuImageDTO skuImageDTO : skuImage) {
                        List<SkuPicDTO> skuPic = skuImageDTO.getSkuPic();
                        if (!CollectionUtils.isEmpty(skuPic)) {
                            List<ProductImageDTO> imageDTOS = new ArrayList<>();
                            for (SkuPicDTO skuPicDTO : skuPic) {
                                ProductImageDTO imageDTO = new ProductImageDTO();
                                imageDTO.setSku(skuImageDTO.getSku());
                                imageDTO.setIsPrimary(skuPicDTO.getIsPrimary().toString());
                                String imgUri = "";
                                try {
                                    imgUri = skuPicDTO.getPath().split(",")[0];
                                } catch (Exception e) {
                                    log.warn("获取图片路径为空", e);
                                }
                                imageDTO.setPath(imgUri);
                                if (StringUtils.hasText(imgUri)) {
                                    imageDTOS.add(imageDTO);
                                }
                            }
                            if (!CollectionUtils.isEmpty(imageDTOS)) {
                                productImageMap.put(skuImageDTO.getSku(), imageDTOS);
                            }
                        }
                    }
                }
            }

            // 西域品类映射
            Map<String, String> xyCatCodeMap = new HashMap<>();
            //需要新增的西域品类映射
            List<JSONObject> addCategoryList = new ArrayList<>();

            // 3.获取skuId列表,调用西域接口获取商品详情信息，组装后存入es中。
            List<EsXyProduct> insertEsXyProduct = new ArrayList<>();
            for (String sku : skus) {
                ThreadUtil.sleep(50);
                ProductDetailDTO productDetailDTO;
                try {
                    productDetailDTO = XyInterfaceUtils.getProductDetail(token, sku);
                } catch (Exception e) {
                    log.error("添加商品：调用商品详情接口异常", e);
                    throw e;
                }

                // 西域商品品类处理
                String categoryCodeStr = null;
                String categoryName = null;
                // 从缓存中取出西域品类
                if (!CollectionUtils.isEmpty(productDetailDTO.getCategory())) {
                    categoryCodeStr = String.join(";", productDetailDTO.getCategory());
                    Object categoryValue = redisTemplate.opsForHash().get("xy_category_cache", categoryCodeStr);
                    if (ObjectUtil.isNotNull(categoryValue)) {
                        categoryName = (String) categoryValue;
                    } else {
                        // 3.匹配不上的，调用西域接口获取品类信息，再存入品类映射库的西域品类表中
                        categoryName = xyCategoryMapHandler(productDetailDTO.getCategory(), xyCatCodeMap, token);
                        JSONObject addCategoryJSONObject = new JSONObject();
                        addCategoryJSONObject.put("xyCategoryName", categoryName);
                        addCategoryJSONObject.put("xyCategory", categoryCodeStr);
                        addCategoryList.add(addCategoryJSONObject);
                    }
                }

                insertEsXyProduct.add(buildXyProduct(productDetailDTO, shelfStatusMap, commodityPriceMap, productImageMap, categoryCodeStr, categoryName));
            }
            if (!CollectionUtils.isEmpty(addCategoryList)) {
                 // 将需要新增的西域品类列表通过MQ消息同步到品类映射库，发送消息更新品类
                rabbitTemplate.convertAndSend(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.CATEGORY_ROUTING_KEY, JSON.toJSONString(addCategoryList));
            }
            // 4.保存第三方商品数据(jd)
            if (!CollectionUtils.isEmpty(insertEsXyProduct)) {
                // 过滤已存入es的商品
                productFilteredDuplicate(insertEsXyProduct);
                if (!CollectionUtils.isEmpty(insertEsXyProduct)) {
                    Integer i = esXyProductMapper.insertBatch(insertEsXyProduct);
                    if (i == 0) {
                        throw new ValidateCodeException("es执行添加商品影响条数为0!");
                    }
                    if (i != insertEsXyProduct.size()) {
                        throw new ValidateCodeException("es执行添加商品影响条数" + i + "与待插入数据量" + insertEsXyProduct.size() + "不符!");
                    }
                }
            }
        } catch (Exception e) {
            log.error("处理添加商品消费者出现异常：", e);
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.ADD_GOODS_QUEUE, MqConstant.ADD_ROUTING_KEY, skus, "失败", errMsg, md5MessageList);
            log.warn("已将 {} 条失败消息存入 Redis 失败队列，失败原因: {}", md5MessageList.size(), errMsg);
        }
    }

    /**
     * 删除商品消费者
     *
     * @param message
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConstant.GOODS_SYNC_EXCHANGE, durable = "true", type = "direct"),
            value = @Queue(
                    name = MqConstant.DEL_GOODS_QUEUE,
                    durable = "true",
                    arguments = @Argument(name = "x-queue-mode", value = "lazy")),
            key = MqConstant.DEL_ROUTING_KEY
    ), concurrency = "4")
    public void delGoodsHandler(List<String> message) {
        System.out.println("进入删除商品消费者");
        ThreadUtil.sleep(4000);
        log.info("删除商品消费者skuIds：{}", message);
        // [[md5,message],[md5,message],]
        List<List<String>> md5MessageList = new ArrayList<>();
        List<String> skus = new ArrayList<>();
        for (String msg : message) {
            // 生成唯一MD5
            String md5 = MD5Utils.md5Hex(msg.concat(MqConstant.DEL_GOODS_QUEUE), "UTF-8");
            String redisKey = MQ_CONSUME_LOCK_PREFIX + md5;

            // Redis原子操作：不存在则设置，返回true；存在则返回false
            Boolean lockSuccess = redisTemplate.opsForValue()
                    .setIfAbsent(redisKey, "locked", LOCK_EXPIRE_HOURS, TimeUnit.HOURS);

            // 重复消息：直接跳过
            if (lockSuccess == null || !lockSuccess) {
                log.warn("[Redis防重] 消息已消费/正在消费，直接跳过，md5:{}", md5);
                continue;
            }

            md5MessageList.add(new ArrayList<String>(2) {{
                add(md5);
                add(msg);
            }});
            skus.addAll(JSON.parseArray(msg, String.class));
        }
        if (md5MessageList.isEmpty() || skus.isEmpty()) {
            return;
        }
        try {
            // 更新第三方商品信息状态为已删除
            LambdaEsQueryWrapper<EsXyProduct> selectWrapper = new LambdaEsQueryWrapper<>();
            selectWrapper.in(EsXyProduct::getWareId, skus);
            List<EsXyProduct> products = esXyProductMapper.selectList(selectWrapper);
            if (CollectionUtils.isEmpty(products)) {
                saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.DEL_GOODS_QUEUE, MqConstant.DEL_ROUTING_KEY, skus, "未消费", "", md5MessageList);
                return;
            }
            List<String> wareIds = products.stream().map(EsXyProduct::getId).distinct().collect(Collectors.toList());
            LambdaEsUpdateWrapper<EsXyProduct> updateWrapper = new LambdaEsUpdateWrapper<>();
            updateWrapper.in(EsXyProduct::getWareId, wareIds);
            updateWrapper.set(EsXyProduct::getState, ProductStateEnum.STATE_DELETED.getCode())
                    .set(EsXyProduct::getUpdatedTime, LocalDateTime.now().format(formatter));
            esXyProductMapper.update(null, updateWrapper);
        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.DEL_GOODS_QUEUE, MqConstant.DEL_ROUTING_KEY, skus, "失败", errMsg, md5MessageList);
        }
    }

    /**
     * 更新商品价格消费者
     *
     * @param message
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConstant.GOODS_SYNC_EXCHANGE, durable = "true", type = "direct"),
            value = @Queue(
                    name = MqConstant.PRICE_UPDATE_GOODS_QUEUE,
                    durable = "true",
                    arguments = @Argument(name = "x-queue-mode", value = "lazy")),
            key = MqConstant.PRICE_UPDATE_ROUTING_KEY
    ), concurrency = "4")
    public void updateGoodsPriceHandler(List<String> message) {
        ThreadUtil.sleep(5000);
        log.info("更新商品价格消费者skuIds：{}", message);
        // [[md5,message],[md5,message],]
        List<List<String>> md5MessageList = new ArrayList<>();
        List<String> skus = new ArrayList<>();
        for (String msg : message) {
            // 生成唯一MD5
            String md5 = MD5Utils.md5Hex(msg.concat(MqConstant.PRICE_UPDATE_GOODS_QUEUE), "UTF-8");
            String redisKey = MQ_CONSUME_LOCK_PREFIX + md5;

            // Redis原子操作：不存在则设置，返回true；存在则返回false
            Boolean lockSuccess = redisTemplate.opsForValue()
                    .setIfAbsent(redisKey, "locked", LOCK_EXPIRE_HOURS, TimeUnit.HOURS);

            // 重复消息：直接跳过
            if (lockSuccess == null || !lockSuccess) {
                log.warn("[Redis防重] 消息已消费/正在消费，直接跳过，md5:{}", md5);
                continue;
            }

            md5MessageList.add(new ArrayList<String>(2) {{
                add(md5);
                add(msg);
            }});
            skus.addAll(JSON.parseArray(msg, String.class));
        }
        if (md5MessageList.isEmpty() || skus.isEmpty()) {
            return;
        }

        try {
            String token = interfaceCallService.getXyToken();
            Map<String, CommodityPriceDTO> commodityPriceMap = new HashMap<>();
            for (int i = 0; i < skus.size(); i += BATCH_SIZE) {
                List<String> batchSkus = skus.subList(i, Math.min(i + BATCH_SIZE, skus.size()));
                // 获取价格
                List<CommodityPriceDTO> priceDTOS;
                try {
                    priceDTOS = XyInterfaceUtils.getSellPrice(token, batchSkus);
                } catch (Exception e) {
                    log.error("变更商品：调用查询商品价格接口失败", e);
                    throw e;
                }
                if (!CollectionUtils.isEmpty(priceDTOS)) {
                    for (CommodityPriceDTO priceDTO : priceDTOS) {
                        commodityPriceMap.put(priceDTO.getSkuId(), priceDTO);
                    }
                }
            }

            // 处理sku是否存在
            Set<String> skuSet = commodityPriceMap.keySet();
            LambdaEsQueryWrapper<EsXyProduct> wrapper = new LambdaEsQueryWrapper<>();
            wrapper.in(EsXyProduct::getWareId, skuSet);
            if (CollectionUtils.isEmpty(commodityPriceMap.keySet())) {
                return;
            }
            // 存在es数据库中的商品
            List<EsXyProduct> products = esXyProductMapper.selectList(wrapper);
            if (CollectionUtils.isEmpty(products)) {
                saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.PRICE_UPDATE_GOODS_QUEUE, MqConstant.PRICE_UPDATE_ROUTING_KEY, skus, "未消费", null, md5MessageList);
                return;
            }
            // 存在es库中的sku
            Set<String> esWareIds = products.stream().map(EsXyProduct::getWareId).collect(Collectors.toSet());

            // 过滤出不存在的sku的消息
            List<String> msgData = skus.stream().filter(sku -> !esWareIds.contains(sku)).collect(Collectors.toList());
            if (!msgData.isEmpty()) {
                saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.PRICE_UPDATE_GOODS_QUEUE, MqConstant.PRICE_UPDATE_ROUTING_KEY, msgData, "未消费", null, null);
            }
            // 更新价格
            List<EsXyProduct> updatelist = new ArrayList<>();
            Map<String, String> map = products.stream().collect(Collectors.toMap(EsXyProduct::getWareId, EsXyProduct::getId));
            commodityPriceMap.forEach((key, value) -> {
                EsXyProduct esXyProduct = new EsXyProduct();
                String id = map.get(key);
                if (!ObjectUtils.isEmpty(id)) {
                    esXyProduct.setId(id);
                    esXyProduct.setUpdatedTime(LocalDateTime.now());
                    esXyProduct.setPrice(value.getPrice());
                    esXyProduct.setEcPrice(value.getEcPrice());
                    esXyProduct.setUntaxedPrice(value.getUntaxedPrice());
                    esXyProduct.setTax(value.getTax());
                    updatelist.add(esXyProduct);
                }
            });
            if (!CollectionUtils.isEmpty(updatelist)) {
                Integer i = esXyProductMapper.updateBatchByIds(updatelist);
                if (i == 0) {
                    throw new ValidateCodeException("es执行更新商品价格影响条数为0!");
                }
                if (i != updatelist.size()) {
                    throw new ValidateCodeException("es执行更新商品价格影响条数" + i + "与待更新数据量" + updatelist.size() + "不符!");
                }
            }
        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.PRICE_UPDATE_GOODS_QUEUE, MqConstant.PRICE_UPDATE_ROUTING_KEY, skus, "失败", errMsg, md5MessageList);
        }
    }

    /**
     * 更新商品上下架消费者
     *
     * @param message
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConstant.GOODS_SYNC_EXCHANGE, durable = "true", type = "direct"),
            value = @Queue(
                    name = MqConstant.SHELF_UPDATE_GOODS_QUEUE,
                    durable = "true",
                    arguments = @Argument(name = "x-queue-mode", value = "lazy")),
            key = MqConstant.SHELF_UPDATE_ROUTING_KEY
    ), concurrency = "4")
    public void updateGoodsShelfHandler(List<String> message) {
        ThreadUtil.sleep(5000);
        log.info("更新商品上下架消费者skuIds：{}", message);
        // [[md5,message],[md5,message],]
        List<List<String>> md5MessageList = new ArrayList<>();
        List<String> skus = new ArrayList<>();
        for (String msg : message) {
            // 生成唯一MD5
            String md5 = MD5Utils.md5Hex(msg.concat(MqConstant.SHELF_UPDATE_GOODS_QUEUE), "UTF-8");
            String redisKey = MQ_CONSUME_LOCK_PREFIX + md5;

            // Redis原子操作：不存在则设置，返回true；存在则返回false
            Boolean lockSuccess = redisTemplate.opsForValue()
                    .setIfAbsent(redisKey, "locked", LOCK_EXPIRE_HOURS, TimeUnit.HOURS);

            // 重复消息：直接跳过
            if (lockSuccess == null || !lockSuccess) {
                log.warn("[Redis防重] 消息已消费/正在消费，直接跳过，md5:{}", md5);
                continue;
            }

            md5MessageList.add(new ArrayList<String>(2) {{
                add(md5);
                add(msg);
            }});
            skus.addAll(JSON.parseArray(msg, String.class));
        }
        if (md5MessageList.isEmpty() || skus.isEmpty()) {
            return;
        }

        try {
            // 获取上下架状态
            String token = interfaceCallService.getXyToken();
            Map<String, String> shelfStatusMap = new HashMap<>();
            for (int i = 0; i < skus.size(); i += BATCH_SIZE) {
                List<String> batchSkus = skus.subList(i, Math.min(i + BATCH_SIZE, skus.size()));
                // 获取商品上下架
                List<SkuStateDTO> statusDTOS;
                try {
                    statusDTOS = XyInterfaceUtils.getSkuState(token, batchSkus);
                } catch (Exception e) {
                    log.error("添加商品：调用上下架状态接口异常", e);
                    throw e;
                }
                if (!CollectionUtils.isEmpty(statusDTOS)) {
                    for (SkuStateDTO statusDTO : statusDTOS) {
                        shelfStatusMap.put(statusDTO.getSku(), statusDTO.getState());
                    }
                }
            }

            Set<String> skuSet = shelfStatusMap.keySet();
            LambdaEsQueryWrapper<EsXyProduct> wrapper = new LambdaEsQueryWrapper<>();
            wrapper.in(EsXyProduct::getWareId, skuSet);
            // 查询出存在es库中的商品
            List<EsXyProduct> products = esXyProductMapper.selectList(wrapper);
            if (CollectionUtils.isEmpty(products)) {
                // 所有sku都不存在，直接修改消息类型为未消费，并结束
                saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.SHELF_UPDATE_GOODS_QUEUE, MqConstant.SHELF_UPDATE_ROUTING_KEY, skus, "未消费", null, md5MessageList);
                return;
            }
            // 存在es库中的sku
            Set<String> esWareIds = products.stream().map(EsXyProduct::getWareId).collect(Collectors.toSet());
            // 过滤出不存在的sku的消息
            List<String> msgData = skus.stream().filter(sku -> !esWareIds.contains(sku)).collect(Collectors.toList());
            if (!msgData.isEmpty()) {
                saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.SHELF_UPDATE_GOODS_QUEUE, MqConstant.SHELF_UPDATE_ROUTING_KEY, msgData, "未消费", null, null);
            }
            // 更新上下架状态
            List<EsXyProduct> updateList = new ArrayList<>();
            Map<String, String> map = products.stream().collect(Collectors.toMap(EsXyProduct::getWareId, EsXyProduct::getId));

            shelfStatusMap.forEach((key, value) -> {
                String id = map.get(key);
                EsXyProduct esXyProduct = new EsXyProduct();
                esXyProduct.setId(id);
                esXyProduct.setUpdatedTime(LocalDateTime.now());
                if ("1".equals(value)) {
                    esXyProduct.setState(ProductStateEnum.STATE_NORMAL.getCode());
                } else if ("0".equals(value)) {
                    esXyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
                } else {
                    esXyProduct.setState(ProductStateEnum.STATE_ABNORMAL.getCode());
                }
                updateList.add(esXyProduct);
            });
            if (!CollectionUtils.isEmpty(updateList)) {
                Integer i = esXyProductMapper.updateBatchByIds(updateList);
                if (i == 0) {
                    throw new ValidateCodeException("es执行更新上下架状态影响条数为0!");
                }
                if (i != updateList.size()) {
                    throw new ValidateCodeException("es执行更新上下架状态影响条数" + i + "与待更新数据量" + updateList.size() + "不符!");
                }
            }
        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.SHELF_UPDATE_GOODS_QUEUE, MqConstant.SHELF_UPDATE_ROUTING_KEY, skus, "失败", errMsg, md5MessageList);
        }
    }

    /**
     * 更新商品信息消费者
     *
     * @param message
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConstant.GOODS_SYNC_EXCHANGE, durable = "true", type = "direct"),
            value = @Queue(
                    name = MqConstant.INFO_UPDATE_GOODS_QUEUE,
                    durable = "true",
                    arguments = @Argument(name = "x-queue-mode", value = "lazy")),
            key = MqConstant.INFO_UPDATE_ROUTING_KEY
    ), concurrency = "6")
    public void updateGoodsInfoHandler(List<String> message) {
        ThreadUtil.sleep(5000);
        log.info("更新商品信息消费者skuIds：{}", message);
        // [[md5,message],[md5,message],]
        List<List<String>> md5MessageList = new ArrayList<>();
        List<String> skus = new ArrayList<>();
        for (String msg : message) {
            // 生成唯一MD5
            String md5 = MD5Utils.md5Hex(msg.concat(MqConstant.INFO_UPDATE_GOODS_QUEUE), "UTF-8");
            String redisKey = MQ_CONSUME_LOCK_PREFIX + md5;

            // Redis原子操作：不存在则设置，返回true；存在则返回false
            Boolean lockSuccess = redisTemplate.opsForValue()
                    .setIfAbsent(redisKey, "locked", LOCK_EXPIRE_HOURS, TimeUnit.HOURS);

            // 重复消息：直接跳过
            if (lockSuccess == null || !lockSuccess) {
                log.warn("[Redis防重] 消息已消费/正在消费，直接跳过，md5:{}", md5);
                continue;
            }

            md5MessageList.add(new ArrayList<String>(2) {{
                add(md5);
                add(msg);
            }});
            skus.addAll(JSON.parseArray(msg, String.class));
        }

        // 无需要处理的消息，直接返回
        if (md5MessageList.isEmpty() || skus.isEmpty()) {
            return;
        }

        try {
            skus = skus.stream().distinct().collect(Collectors.toList());
            List<EsXyProduct> updateList = new ArrayList<>();
            String token = interfaceCallService.getXyToken();

            // 获取所有商品图片
            Map<String, List<ProductImageDTO>> productImageMap = new HashMap<>();

            for (int i = 0; i < skus.size(); i += BATCH_SIZE) {
                List<String> batchSkus = skus.subList(i, Math.min(i + BATCH_SIZE, skus.size()));
                // 获取商品图片
                List<SkuImageDTO> skuImage;
                try {
                    skuImage = XyInterfaceUtils.getSkuImage(token, batchSkus);
                } catch (Exception e) {
                    log.error("添加商品：调用获取商品图片接口异常", e);
                    throw e;
                }
                if (!CollectionUtils.isEmpty(skuImage)) {
                    for (SkuImageDTO skuImageDTO : skuImage) {
                        List<SkuPicDTO> skuPic = skuImageDTO.getSkuPic();
                        if (!CollectionUtils.isEmpty(skuPic)) {
                            List<ProductImageDTO> imageDTOS = new ArrayList<>();
                            for (SkuPicDTO skuPicDTO : skuPic) {
                                ProductImageDTO imageDTO = new ProductImageDTO();
                                imageDTO.setSku(skuImageDTO.getSku());
                                imageDTO.setIsPrimary(skuPicDTO.getIsPrimary().toString());
                                String imgUri = "";
                                try {
                                    imgUri = skuPicDTO.getPath().split(",")[0];
                                } catch (Exception e) {
                                    log.warn("获取图片路径为空", e);
                                }
                                imageDTO.setPath(imgUri);
                                if (StringUtils.hasText(imgUri)) {
                                    imageDTOS.add(imageDTO);
                                }
                            }
                            if (!CollectionUtils.isEmpty(imageDTOS)) {
                                productImageMap.put(skuImageDTO.getSku(), imageDTOS);
                            }
                        }
                    }
                }
            }

            // 处理sku是否存在
            LambdaEsQueryWrapper<EsXyProduct> wrapper = new LambdaEsQueryWrapper<>();
            wrapper.in(EsXyProduct::getWareId, skus);
            // 存在es数据库中的商品
            List<EsXyProduct> products = esXyProductMapper.selectList(wrapper);
            // 全都不存在es数据库中
            if (CollectionUtils.isEmpty(products)) {
                // 所有sku都不存在，直接修改消息类型为未消费，并结束
                saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.INFO_UPDATE_GOODS_QUEUE, MqConstant.INFO_UPDATE_ROUTING_KEY, skus, "未消费", "", md5MessageList);
                return;
            }
            // 存在es库中的sku
            Set<String> wareIds = products.stream().map(EsXyProduct::getWareId).collect(Collectors.toSet());
            // 过滤出不存在的sku的消息
            List<String> msgData = skus.stream().filter(sku -> !wareIds.contains(sku)).collect(Collectors.toList());
            if (!msgData.isEmpty()) {
                saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.INFO_UPDATE_GOODS_QUEUE, MqConstant.INFO_UPDATE_ROUTING_KEY, msgData, "未消费", null, null);
            }
            // 更新商品信息
            Map<String, String> map = products.stream().collect(Collectors.toMap(EsXyProduct::getWareId, EsXyProduct::getId));
            map.forEach((sku, esId) -> {
                ThreadUtil.sleep(50);
                // 调用jd接口获取商品详情信息
                ProductDetailDTO productDetailDTO;
                try {
                    productDetailDTO = XyInterfaceUtils.getProductDetail(token, sku);
                } catch (Exception e) {
                    log.error("更新商品：调用获取商品详情信息接口异常", e);
                    throw e;
                }
                EsXyProduct esXyProduct = new EsXyProduct();
                esXyProduct.setId(esId);
                esXyProduct.setUpdatedTime(LocalDateTime.now());
                esXyProduct.setWareId(productDetailDTO.getSku());
                esXyProduct.setWareName(productDetailDTO.getName());
                esXyProduct.setSpuId(productDetailDTO.getSpu());
                esXyProduct.setParamJson(productDetailDTO.getParam());
                esXyProduct.setImagePath(productDetailDTO.getImagePath());
                esXyProduct.setBrandId(productDetailDTO.getBrandId());
                esXyProduct.setBrandName(productDetailDTO.getBrandName());
                esXyProduct.setBrandPic(productDetailDTO.getBrandPic());
                esXyProduct.setSaleUnit(productDetailDTO.getSaleUnit());
                esXyProduct.setWareQd(productDetailDTO.getWareQD());
                esXyProduct.setIsReturn(productDetailDTO.getIsReturn());
                esXyProduct.setWareNum(productDetailDTO.getWareNum());
                esXyProduct.setMoq(productDetailDTO.getMoq());
                esXyProduct.setMop(productDetailDTO.getMop());
                esXyProduct.setWareType(productDetailDTO.getSkuType());
                esXyProduct.setWeight(productDetailDTO.getWeight());
                esXyProduct.setProductArea(productDetailDTO.getProductArea());
                esXyProduct.setIntroduction(productDetailDTO.getIntroduction());
                esXyProduct.setTaxCode(productDetailDTO.getTaxCode());
                esXyProduct.setSeoModel(productDetailDTO.getMfgSku());
                List<ProductImageDTO> productImageDTOS = productImageMap.get(productDetailDTO.getSku());
                if (!CollectionUtils.isEmpty(productImageDTOS)) {
                    esXyProduct.setShowImages(productImageDTOS);
                }
                updateList.add(esXyProduct);
            });
            if (!CollectionUtils.isEmpty(updateList)) {
                // 更新西域商品信息
                Integer i = esXyProductMapper.updateBatchByIds(updateList);
                if (i == 0) {
                    throw new ValidateCodeException("es执行更新商品信息影响条数为0!");
                }
                if (i != updateList.size()) {
                    throw new ValidateCodeException("es执行更新商品信息影响条数" + i + "与待更新数据量" + updateList.size() + "不符!");
                }
            }
        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            saveFailedRecordOnRedis(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.INFO_UPDATE_GOODS_QUEUE, MqConstant.INFO_UPDATE_ROUTING_KEY, skus, "失败", errMsg, md5MessageList);
        }
    }

    /**
     * 构建西域商品对象
     *
     * @param productDetailDTO 商品详情信息
     * @param shelfStatusMap 上下架map
     * @param commodityPriceMap 价格map
     * @param productImageMap 商品图片map
     * @param categoryCodeStr 品类code
     * @param categoryName 品类名称
     * @return 西域商品对象
     */
    private EsXyProduct buildXyProduct(ProductDetailDTO productDetailDTO, Map<String, String> shelfStatusMap, Map<String, CommodityPriceDTO> commodityPriceMap, Map<String, List<ProductImageDTO>> productImageMap, String categoryCodeStr, String categoryName) {
        EsXyProduct esXyProduct = new EsXyProduct();
        esXyProduct.setCreatedTime(LocalDateTime.now());
        esXyProduct.setUpdatedTime(LocalDateTime.now());
        esXyProduct.setWareId(productDetailDTO.getSku());
        esXyProduct.setWareName(productDetailDTO.getName());
        esXyProduct.setSpuId(productDetailDTO.getSpu());
        esXyProduct.setParamJson(productDetailDTO.getParam());
        esXyProduct.setCategory(categoryCodeStr);
        esXyProduct.setCategoryName(categoryName);
        esXyProduct.setImagePath(productDetailDTO.getImagePath());
        esXyProduct.setBrandId(productDetailDTO.getBrandId());
        esXyProduct.setBrandName(productDetailDTO.getBrandName());
        esXyProduct.setBrandPic(productDetailDTO.getBrandPic());
        esXyProduct.setSaleUnit(productDetailDTO.getSaleUnit());
        esXyProduct.setWareQd(productDetailDTO.getWareQD());

        if (commodityPriceMap.containsKey(productDetailDTO.getSku())) {
            CommodityPriceDTO priceDTO = commodityPriceMap.get(productDetailDTO.getSku());
            esXyProduct.setPrice(priceDTO.getPrice());
            esXyProduct.setEcPrice(priceDTO.getEcPrice());
            esXyProduct.setUntaxedPrice(priceDTO.getUntaxedPrice());
            esXyProduct.setTax(priceDTO.getTax());
        }
        esXyProduct.setSource("xy");
        esXyProduct.setIsReturn(productDetailDTO.getIsReturn());
        esXyProduct.setWareNum(productDetailDTO.getWareNum());
        esXyProduct.setMoq(productDetailDTO.getMoq());
        esXyProduct.setMop(productDetailDTO.getMop());
        esXyProduct.setWareType(productDetailDTO.getSkuType());

        if (shelfStatusMap.containsKey(productDetailDTO.getSku())) {
            String state = shelfStatusMap.get(productDetailDTO.getSku());
            if ("1".equals(state)) {
                esXyProduct.setState(ProductStateEnum.STATE_NORMAL.getCode());
            } else if ("0".equals(state)) {
                esXyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
            } else {
                esXyProduct.setState(ProductStateEnum.STATE_ABNORMAL.getCode());
            }
        }

        esXyProduct.setWeight(productDetailDTO.getWeight());
        esXyProduct.setProductArea(productDetailDTO.getProductArea());
        esXyProduct.setIntroduction(productDetailDTO.getIntroduction());
        esXyProduct.setTaxCode(productDetailDTO.getTaxCode());
        esXyProduct.setSeoModel(productDetailDTO.getMfgSku());

        if (productImageMap.containsKey(productDetailDTO.getSku())) {
            List<ProductImageDTO> productImageDTOS = productImageMap.get(productDetailDTO.getSku());
            esXyProduct.setShowImages(productImageDTOS);
        }
        return esXyProduct;
    }

    /**
     * 过滤已存入es的商品,,返回不存在的skuSet
     *
     * @param esXyProducts 商品数据
     */
    private void productFilteredDuplicate(List<EsXyProduct> esXyProducts) {
//        _search
//        {
//            "size": 10000,
//            "_source": ["wareId"],
//            "query": {
//                "bool": {
//                    "must": [
//                        {
//                        "terms": {"wareId": ["100102427592","100102299714"]}
//                        }
//                    ]
//                }
//            }
//        }
        Set<String> filteredIdSet = new HashSet<>();
        List<String> wareIds = esXyProducts.stream().map(EsXyProduct::getWareId).collect(Collectors.toList());
        // 构建bool查询
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.termsQuery("wareId", wareIds));
        // 构建搜索请求
        SearchRequest searchRequest = new SearchRequest(EsConstant.INDEX_XY_PARTY_PRODUCT);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQuery);
        searchSourceBuilder.fetchSource("wareId", null);
        searchSourceBuilder.size(10000);
        searchRequest.source(searchSourceBuilder);
        // 执行搜索请求
        SearchResponse searchResponse;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            e.printStackTrace();
            throw new ValidateCodeException("请求es根据西域商品sku批量获取商品信息失败！");
        }
        // 处理搜索结果，将命中的文档内容添加到结果列表
        SearchHit[] hits = searchResponse.getHits().getHits();
        if (null != hits && hits.length > 0) {
            for (SearchHit hit : hits) {
                // 将查询到的结果集添加到过滤商品sku中
                filteredIdSet.add((String) hit.getSourceAsMap().get("wareId"));
            }
            // 从 esXyProducts 商品信息列表中，过滤出已经存在es中的商品
            esXyProducts.removeIf(o -> filteredIdSet.contains(o.getWareId()));
        }
    }


    /**
     * 将消息对象存入redis
     * @param exchange 交换机
     * @param queue 队列
     * @param routing 路由
     * @param message 消息
     * @param type 类型：失败、暂无商品
     * @param errMsg 错误信息
     */
    private void saveFailedRecordOnRedis(String exchange, String queue, String routing, List<String> message, String type, String errMsg, List<List<String>> md5MessageList) {
        String failedQueueKey = MQ_XY_ERR_MSG + queue;
        // 构建消息对象
        Map<String, Object> obj = new HashMap<>();
        obj.put("exchange", exchange);
        obj.put("queue", queue);
        obj.put("routingKey", routing);
        obj.put("message", message);
        obj.put("type", type);
        obj.put("time", LocalDateTime.now().format(formatter));
        obj.put("errorMsg", errMsg);
        // 使用 Fastjson 序列化
        String json = JSON.toJSONString(obj);
        // 将 JSON 字符串存入 Redis List（右推，先进先出）
        if (!CollectionUtils.isEmpty(md5MessageList)) {
            for (List<String> md5Message : md5MessageList) {
                String md5 = md5Message.get(0);
                String redisKey = MQ_CONSUME_LOCK_PREFIX + md5;
                // 1.将重复消费存储的redis的key删除
                redisTemplate.delete(redisKey);
            }
        }
        // 2.将失败的消息存储到redis中，等待下一次执行
        redisTemplate.opsForList().rightPush(failedQueueKey, json);
    }

    /**
     * 批量标记消息消费成功（Redis）
     */
    private void markConsumeSuccess(Set<String> md5Set) {
        for (String md5 : md5Set) {
            String redisKey = MQ_CONSUME_LOCK_PREFIX + md5;
            redisTemplate.opsForValue().set(redisKey, "SUCCESS", LOCK_EXPIRE_HOURS, TimeUnit.HOURS);
        }
    }

    /**
     * 西域品类映射处理
     *
     * @param categoryCode 西域品类
     * @param xyCatCodeMap 映射map
     * @param token        token
     * @return 品类名称
     */
    private String xyCategoryMapHandler(List<String> categoryCode, Map<String, String> xyCatCodeMap, String token) {
        StringBuilder catNames = new StringBuilder();
        List<String> queriedCodes = categoryCode.stream().filter(code -> !xyCatCodeMap.containsKey(code)).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(queriedCodes)) {
            // 调用西域接口获取分类名称
            List<CategoryDTO> categoryInfo = XyInterfaceUtils.getCategoryInfo(token, queriedCodes);
            if (!CollectionUtils.isEmpty(categoryInfo)) {
                for (CategoryDTO categoryDTO : categoryInfo) {
                    xyCatCodeMap.put(categoryDTO.getId(), categoryDTO.getName());
                }
            }
        }
        for (String code : categoryCode) {
            // 使用;拼接分类名称
            String name = xyCatCodeMap.get(code);
            catNames.append(StringUtils.hasText(name) ? name : "").append(";");
        }
        if (catNames.length() > 0) {
            catNames.deleteCharAt(catNames.length() - 1);
        }
        return catNames.toString();
    }
}