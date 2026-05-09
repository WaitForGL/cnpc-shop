package com.cnpc.shop.thirdparty.listener;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.MD5Utils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.thirdparty.api.constant.EsConstant;
import com.cnpc.shop.thirdparty.api.constant.MqConstant;
import com.cnpc.shop.thirdparty.api.dto.jd.*;
import com.cnpc.shop.thirdparty.api.entity.EsThirdPartyProduct;
import com.cnpc.shop.thirdparty.api.entity.MqRecord;
import com.cnpc.shop.thirdparty.api.enums.ProductStateEnum;
import com.cnpc.shop.thirdparty.mapper.es.EsThirdPartyProductMapper;
import com.cnpc.shop.thirdparty.service.InterfaceCallService;
import com.cnpc.shop.thirdparty.service.MqRecordService;
import com.cnpc.shop.thirdparty.util.JdInterfaceUtils;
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
import org.springframework.amqp.rabbit.annotation.Argument;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
public class GoodsConsumer {

    private final MqRecordService mqRecordService;
    private final EsThirdPartyProductMapper esThirdPartyProductMapper;
    private final RedisTemplate<String, String> redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final RestHighLevelClient restHighLevelClient;
    private final InterfaceCallService interfaceCallService;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 全量更新商品消费者专用
     *
     * @param message
     */
//    @RabbitListener(bindings = @QueueBinding(
//            exchange = @Exchange(value = MqConstant.JD_GOODS_SYNC_EXCHANGE, durable = "true", type = "direct"),
//            value = @Queue(
//                    name = MqConstant.UPDATE_GOODS_QUEUE,
//                    durable = "true",
//                    arguments = @Argument(name = "x-queue-mode", value = "lazy")),
//            key = MqConstant.UPDATE_ROUTING_KEY
//    ), concurrency = "1")
//    public void updateGoodsHandler(List<String> message) {
//        ThreadUtil.sleep(5000);
//        log.info("更新商品消费者skuIds：{}", message);
//        String md5 = MD5Utils.md5Hex(message.concat(MqConstant.UPDATE_GOODS_QUEUE), "UTF-8");
//        // 1.校验消息是否重复消费
//        if (Boolean.TRUE.equals(verifyRepeatedConsumption(md5))) {
//            // 如果已消费过，则不再继续执行消费消息
//            return;
//        }
//        mqRecordService.saveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.UPDATE_GOODS_QUEUE, MqConstant.UPDATE_ROUTING_KEY, message, md5, "处理中", null);
//        String token = interfaceCallService.getJdToken();
//        try {
//            // 2.消息转换
//            List<String> skuIds = JSON.parseArray(message, String.class);
//
//            List<EsThirdPartyProduct> updateList = new ArrayList<>();
//                // 获取所有商品上下架状态
//                Map<String, Integer> shelfStatusMap = new HashMap<>();
//                // 获取所有商品价格
//                Map<String, BigDecimal> commodityPriceMap = new HashMap<>();
//                // 获取所有商品图片
//                Map<String, List<ProductImageDTO>> productImageMap = new HashMap<>();
//                // 拉取京东接口信息
//                if (skuIds.size() < 90) {
//                    String skus = String.join(",", skuIds);
//                    List<ShelfStatusDTO> statusDTOS;
//                    try {
//                        statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                    } catch (Exception e) {
//                        ThreadUtil.sleep(500);
//                        try {
//                            log.warn("更新商品：第一次调用上下架状态接口异常重试第二次调用");
//                            statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                        } catch (Exception e1) {
//                            ThreadUtil.sleep(2000);
//                            try {
//                                log.warn("更新商品：第二次调用上下架状态接口异常重试第三次调用");
//                                statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                            } catch (Exception e2) {
//                                log.error("更新商品：第三次调用上下架状态接口异常", e2);
//                                throw e2;
//                            }
//                        }
//                    }
//                    if (!CollectionUtils.isEmpty(statusDTOS)) {
//                        for (ShelfStatusDTO statusDTO : statusDTOS) {
//                            shelfStatusMap.put(statusDTO.getSku(), statusDTO.getState());
//                        }
//                    }
//                    List<CommodityPriceDTO> priceDTOS;
//                    try {
//                        priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
//                    } catch (Exception e) {
//                        ThreadUtil.sleep(100);
//                        try {
//                            log.warn("更新商品：第一次调用获取商品价格接口异常重试第二次调用");
//                            priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
//                        } catch (Exception e1) {
//                            ThreadUtil.sleep(2000);
//                            try {
//                                log.warn("更新商品：第二次调用获取商品价格接口异常重试第三次调用");
//                                priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
//                            } catch (Exception e2) {
//                                log.error("更新商品：第三次调用获取商品价格接口异常", e2);
//                                throw e2;
//                            }
//                        }
//                    }
//                    if (!CollectionUtils.isEmpty(priceDTOS)) {
//                        for (CommodityPriceDTO priceDTO : priceDTOS) {
//                            commodityPriceMap.put(priceDTO.getSkuId(), priceDTO.getJdPrice());
//                        }
//                    }
//                    Map<String, List<ProductImageDTO>> imageDTOS;
//                    try {
//                        imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
//                    } catch (Exception e) {
//                        try {
//                            log.warn("更新商品：第一次调用获取商品图片接口异常重试第二次调用");
//                            ThreadUtil.sleep(500);
//                            imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
//                        } catch (Exception e1) {
//                            try {
//                                log.warn("更新商品：第二次调用获取商品图片接口异常重试第三次调用");
//                                ThreadUtil.sleep(1000);
//                                imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
//                            } catch (Exception e2) {
//                                log.error("更新商品：第三次调用获取商品图片接口异常", e2);
//                                throw e2;
//                            }
//                        }
//                    }
//                    if (!CollectionUtils.isEmpty(imageDTOS)) {
//                        productImageMap.putAll(imageDTOS);
//                    }
//                } else {
//                    for (int i = 0; i <= skuIds.size() / 90; i++) {
//                        // 起始索引
//                        int startIndex = 90 * i;
//                        // 结束索引
//                        int endIndex = Math.min((90 * i) + 90, skuIds.size());
//                        // 切分子列表
//                        List<String> subList = skuIds.subList(startIndex, endIndex);
//                        if (CollectionUtils.isEmpty(subList)) {
//                            break;
//                        }
//                        String skus = String.join(",", subList);
//                        ThreadUtil.sleep(50);
//                        List<ShelfStatusDTO> statusDTOS;
//                        try {
//                            statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                        } catch (Exception e) {
//                            ThreadUtil.sleep(500);
//                            try {
//                                log.warn("更新商品：第一次调用上下架状态接口异常重试第二次调用");
//                                statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                            } catch (Exception e1) {
//                                ThreadUtil.sleep(2000);
//                                try {
//                                    log.warn("更新商品：第二次调用上下架状态接口异常重试第三次调用");
//                                    statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                                } catch (Exception e2) {
//                                    log.error("更新商品：第三次调用上下架状态接口异常", e2);
//                                    throw e2;
//                                }
//                            }
//                        }
//                        if (!CollectionUtils.isEmpty(statusDTOS)) {
//                            for (ShelfStatusDTO statusDTO : statusDTOS) {
//                                shelfStatusMap.put(statusDTO.getSku(), statusDTO.getState());
//                            }
//                        }
//                        List<CommodityPriceDTO> priceDTOS;
//                        try {
//                            priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
//                        } catch (Exception e) {
//                            ThreadUtil.sleep(100);
//                            try {
//                                log.warn("更新商品：第一次调用获取商品价格接口异常重试第二次调用");
//                                priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
//                            } catch (Exception e1) {
//                                ThreadUtil.sleep(2000);
//                                try {
//                                    log.warn("更新商品：第二次调用获取商品价格接口异常重试第三次调用");
//                                    priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
//                                } catch (Exception e2) {
//                                    log.error("更新商品：第三次调用获取商品价格接口异常", e2);
//                                    throw e2;
//                                }
//                            }
//                        }
//                        if (!CollectionUtils.isEmpty(priceDTOS)) {
//                            for (CommodityPriceDTO priceDTO : priceDTOS) {
//                                commodityPriceMap.put(priceDTO.getSkuId(), priceDTO.getJdPrice());
//                            }
//                        }
//                        Map<String, List<ProductImageDTO>> imageDTOS;
//                        try {
//                            imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
//                        } catch (Exception e) {
//                            try {
//                                log.warn("更新商品：第一次调用获取商品图片接口异常重试第二次调用");
//                                ThreadUtil.sleep(500);
//                                imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
//                            } catch (Exception e1) {
//                                try {
//                                    log.warn("更新商品：第二次调用获取商品图片接口异常重试第三次调用");
//                                    ThreadUtil.sleep(1000);
//                                    imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
//                                } catch (Exception e2) {
//                                    log.error("更新商品：第三次调用获取商品图片接口异常", e2);
//                                    throw e2;
//                                }
//                            }
//                        }
//                        if (!CollectionUtils.isEmpty(imageDTOS)) {
//                            productImageMap.putAll(imageDTOS);
//                        }
//                    }
//                }
//                // 处理sku是否存在
//                LambdaEsQueryWrapper<EsThirdPartyProduct> wrapper = new LambdaEsQueryWrapper<>();
//                wrapper.in(EsThirdPartyProduct::getWareId, skuIds);
//                // 存在es数据库中的商品
//                List<EsThirdPartyProduct> products = esThirdPartyProductMapper.selectList(wrapper);
//                // 更新商品信息
//                Map<String, String> map = products.stream().collect(Collectors.toMap(EsThirdPartyProduct::getWareId, EsThirdPartyProduct::getId));
//
//                for (String sku : skuIds) {
//                    String id = map.get(sku);
//                    if (ObjectUtils.isEmpty(id)) {
//                        continue;
//                    }
//                    // 调用jd接口获取商品详情信息
//                    ProductDetailDTO productDetailDTO;
//                    try {
//                        productDetailDTO = JdInterfaceUtils.getProductDetail(token, sku);
//                        ThreadUtil.sleep(50);
//                    } catch (Exception e) {
//                        try {
//                            log.warn("更新商品：第一次调用获取商品详情信息接口异常重试第二次调用");
//                            ThreadUtil.sleep(1000);
//                            productDetailDTO = JdInterfaceUtils.getProductDetail(token, sku);
//                        } catch (Exception e1) {
//                            try {
//                                log.warn("更新商品：第二次调用获取商品详情信息接口异常重试第三次调用");
//                                ThreadUtil.sleep(2000);
//                                productDetailDTO = JdInterfaceUtils.getProductDetail(token, sku);
//                            } catch (Exception e2) {
//                                log.error("更新商品：第三次调用获取商品详情信息接口异常", e2);
//                                throw e2;
//                            }
//                        }
//                    }
//
//                    EsThirdPartyProduct esThirdPartyProduct = new EsThirdPartyProduct();
//                    esThirdPartyProduct.setId(id);
//                    esThirdPartyProduct.setWareId(productDetailDTO.getSku());
//                    esThirdPartyProduct.setWareName(productDetailDTO.getName());
//                    esThirdPartyProduct.setWareQd(productDetailDTO.getWareQD());
//                    BeanUtil.copyProperties(productDetailDTO, esThirdPartyProduct);
//                    esThirdPartyProduct.setLowestBuy(productDetailDTO.getLowestBuy());
//                    esThirdPartyProduct.setUpdatedTime(LocalDateTime.now());
//                    esThirdPartyProduct.setSource("jd");
//                    esThirdPartyProduct.setState(ProductStateEnum.STATE_NORMAL.getCode());
//                    Integer shelfState = shelfStatusMap.get(productDetailDTO.getSku());
//                    if (!ObjectUtils.isEmpty(shelfState)) {
//                        esThirdPartyProduct.setWhetherShelf(shelfStatusMap.get(productDetailDTO.getSku()).toString());
//                    } else {
//                        esThirdPartyProduct.setWhetherShelf("0");
//                        esThirdPartyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
//                    }
//                    BigDecimal price = commodityPriceMap.get(productDetailDTO.getSku());
//                    if (!ObjectUtils.isEmpty(price)) {
//                        esThirdPartyProduct.setPrice(commodityPriceMap.get(productDetailDTO.getSku()));
//                        if (price.compareTo(BigDecimal.ZERO) <= 0) {
//                            esThirdPartyProduct.setWhetherShelf("0");
//                            esThirdPartyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
//                        }
//                    } else {
//                        esThirdPartyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
//                    }
//                    List<ProductImageDTO> productImageDTOS = productImageMap.get(productDetailDTO.getSku());
//                    if (!CollectionUtils.isEmpty(productImageDTOS)) {
//                        esThirdPartyProduct.setShowImages(productImageDTOS);
//                    }
//                    updateList.add(esThirdPartyProduct);
//                }
//                if (!CollectionUtils.isEmpty(updateList)) {
//                    // 更新第三方商品信息
//                    Integer i = esThirdPartyProductMapper.updateBatchByIds(updateList);
//                    if (i == 0) {
//                        throw new ValidateCodeException("es执行更新商品信息影响条数为0!");
//                    }
//                    if (i != updateList.size()) {
//                        throw new ValidateCodeException("es执行更新商品信息影响条数" + i + "与待更新数据量" + updateList.size() + "不符!");
//                    }
//                }
//            mqRecordService.saveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.UPDATE_GOODS_QUEUE, MqConstant.UPDATE_ROUTING_KEY, message, md5, "成功", null);
//        } catch (Exception e) {
//            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//            mqRecordService.saveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.UPDATE_GOODS_QUEUE, MqConstant.UPDATE_ROUTING_KEY, message, md5, "失败", errMsg);
//        }
//    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * 商品新增消费者
     *
     * @param message 消息
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConstant.JD_GOODS_SYNC_EXCHANGE, durable = "true", type = "direct"),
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
        List<Long> skuIds = new ArrayList<>();
        for (String s : message) {
            // 1.校验消息是否重复消费
            String md5 = MD5Utils.md5Hex(s.concat(MqConstant.ADD_GOODS_QUEUE), "UTF-8");
            if (Boolean.TRUE.equals(verifyRepeatedConsumption(md5))) {
                // 如果已消费过，则不再继续执行消费消息
                continue;
            }
            md5MessageList.add(new ArrayList<String>(2) {{
                add(md5);
                add(s);
            }});
            // 2.消息转换
            skuIds.addAll(JSON.parseArray(s, Long.class));
        }
        if (CollectionUtils.isEmpty(skuIds)) {
            return;
        }
        mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_GOODS_QUEUE, MqConstant.ADD_ROUTING_KEY, md5MessageList, "处理中", null);
        try {
            // 去重
            skuIds = skuIds.stream().distinct().collect(Collectors.toList());
            // 获取token
            String token = interfaceCallService.getJdToken();
            // 获取所有商品上下架状态
            Map<String, Integer> shelfStatusMap = new HashMap<>();
            // 获取所有商品价格
            Map<String, BigDecimal> commodityPriceMap = new HashMap<>();
            // 获取所有商品图片
            Map<String, List<ProductImageDTO>> productImageMap = new HashMap<>();
            int size = skuIds.size();
            if (size < 100) {
                String skus = skuIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                List<ShelfStatusDTO> statusDTOS;
                try {
                    statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
                } catch (Exception e) {
                    ThreadUtil.sleep(500);
                    try {
                        log.warn("添加商品：第一次调用上下架状态接口异常重试第二次调用");
                        statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
                    } catch (Exception e1) {
                        ThreadUtil.sleep(2000);
                        try {
                            log.warn("添加商品：第二次调用上下架状态接口异常重试第三次调用");
                            statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
                        } catch (Exception e2) {
                            log.error("添加商品：第三次调用上下架状态接口异常", e2);
                            throw e2;
                        }
                    }
                }
                if (!CollectionUtils.isEmpty(statusDTOS)) {
                    for (ShelfStatusDTO statusDTO : statusDTOS) {
                        shelfStatusMap.put(statusDTO.getSku(), statusDTO.getState());
                    }
                }
                List<CommodityPriceDTO> priceDTOS;
                try {
                    priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                } catch (Exception e) {
                    ThreadUtil.sleep(100);
                    try {
                        log.warn("添加商品：第一次调用获取商品价格接口异常重试第二次调用");
                        priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                    } catch (Exception e1) {
                        ThreadUtil.sleep(2000);
                        try {
                            log.warn("添加商品：第二次调用获取商品价格接口异常重试第三次调用");
                            priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                        } catch (Exception e2) {
                            log.error("添加商品：第三次调用获取商品价格接口异常", e2);
                            throw e2;
                        }
                    }
                }
                if (!CollectionUtils.isEmpty(priceDTOS)) {
                    for (CommodityPriceDTO priceDTO : priceDTOS) {
                        commodityPriceMap.put(priceDTO.getSkuId(), priceDTO.getJdPrice());
                    }
                }
                Map<String, List<ProductImageDTO>> imageDTOS;
                try {
                    imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                } catch (Exception e) {
                    ThreadUtil.sleep(100);
                    try {
                        log.warn("添加商品：第一次调用获取商品图片接口异常重试第二次调用");
                        imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                    } catch (Exception e1) {
                        ThreadUtil.sleep(2000);
                        try {
                            log.warn("添加商品：第二次调用获取商品图片接口异常重试第三次调用");
                            imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                        } catch (Exception e2) {
                            log.error("添加商品：第三次调用获取商品图片接口异常", e2);
                            throw e2;
                        }
                    }
                }
                if (!CollectionUtils.isEmpty(imageDTOS)) {
                    productImageMap.putAll(imageDTOS);
                }
            } else {
                for (int i = 0; i <= size / 100; i++) {
                    // 起始索引
                    int startIndex = 100 * i;
                    // 结束索引
                    int endIndex = Math.min((100 * i) + 100, size);
                    // 切分子列表
                    List<Long> subList = skuIds.subList(startIndex, endIndex);
                    if (CollectionUtils.isEmpty(subList)) {
                        break;
                    }
                    String skus = subList.stream()
                            .map(String::valueOf)
                            .collect(Collectors.joining(","));
                    ThreadUtil.sleep(50);
                    List<ShelfStatusDTO> statusDTOS;
                    try {
                        statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
                    } catch (Exception e) {
                        ThreadUtil.sleep(500);
                        try {
                            log.warn("添加商品：第一次调用上下架状态接口异常重试第二次调用");
                            statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
                        } catch (Exception e1) {
                            ThreadUtil.sleep(2000);
                            try {
                                log.warn("添加商品：第二次调用上下架状态接口异常重试第三次调用");
                                statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
                            } catch (Exception e2) {
                                log.error("添加商品：第三次调用上下架状态接口异常", e2);
                                throw e2;
                            }
                        }
                    }
                    if (!CollectionUtils.isEmpty(statusDTOS)) {
                        for (ShelfStatusDTO statusDTO : statusDTOS) {
                            shelfStatusMap.put(statusDTO.getSku(), statusDTO.getState());
                        }
                    }
                    List<CommodityPriceDTO> priceDTOS;
                    try {
                        priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                    } catch (Exception e) {
                        ThreadUtil.sleep(100);
                        try {
                            log.warn("添加商品：第一次调用获取商品价格接口异常重试第二次调用");
                            priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                        } catch (Exception e1) {
                            ThreadUtil.sleep(2000);
                            try {
                                log.warn("添加商品：第二次调用获取商品价格接口异常重试第三次调用");
                                priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                            } catch (Exception e2) {
                                log.error("添加商品：第三次调用获取商品价格接口异常", e2);
                                throw e2;
                            }
                        }
                    }
                    if (!CollectionUtils.isEmpty(priceDTOS)) {
                        for (CommodityPriceDTO priceDTO : priceDTOS) {
                            commodityPriceMap.put(priceDTO.getSkuId(), priceDTO.getJdPrice());
                        }
                    }
                    Map<String, List<ProductImageDTO>> imageDTOS;
                    try {
                        imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                    } catch (Exception e) {
                        ThreadUtil.sleep(100);
                        try {
                            log.warn("添加商品：第一次调用获取商品图片接口异常重试第二次调用");
                            imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                        } catch (Exception e1) {
                            ThreadUtil.sleep(2000);
                            try {
                                log.warn("添加商品：第二次调用获取商品图片接口异常重试第三次调用");
                                imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                            } catch (Exception e2) {
                                log.error("添加商品：第三次调用获取商品图片接口异常", e2);
                                throw e2;
                            }
                        }
                    }
                    if (!CollectionUtils.isEmpty(imageDTOS)) {
                        productImageMap.putAll(imageDTOS);
                    }
                }
            }
            // 京东品类映射
            Map<String, String> jdCatCodeMap = new HashMap<>();
            //需要新增的京东品类映射
            List<JSONObject> addCategoryList = new ArrayList<>();
            // 3.获取skuId列表,调用jd接口获取商品详情信息，组装后存入es中。
            List<EsThirdPartyProduct> insertEsThirdPartyProduct = new ArrayList<>();
            for (Long skuId : skuIds) {
                ThreadUtil.sleep(50);
                ProductDetailDTO productDetailDTO;
                try {
                    productDetailDTO = JdInterfaceUtils.getProductDetail(token, skuId.toString());
                } catch (Exception e) {
                    ThreadUtil.sleep(1000);
                    try {
                        log.warn("添加商品：第一次调用商品详情接口异常重试第二次调用");
                        productDetailDTO = JdInterfaceUtils.getProductDetail(token, skuId.toString());
                    } catch (Exception e1) {
                        ThreadUtil.sleep(3000);
                        try {
                            log.warn("添加商品：第二次调用商品详情接口异常重试第三次调用");
                            productDetailDTO = JdInterfaceUtils.getProductDetail(token, skuId.toString());
                        } catch (Exception e2) {
                            log.error("添加商品：第三次调用商品详情接口异常", e2);
                            throw e2;
                        }
                    }
                }
                // 京东商品品类处理
                String categoryName;
                // 从缓存中取出京东品类
                Object categoryValue = redisTemplate.opsForHash().get("jd_category_cache", productDetailDTO.getCategory());
                if (ObjectUtil.isNotNull(categoryValue)) {
                    categoryName = categoryValue.toString();
                } else {
                    // 3.匹配不上调用jd接口获取品类信息，再存入品类映射库的京东品类表中
                    categoryName = jdCategoryMapHandler(productDetailDTO.getCategory(), jdCatCodeMap, token);
                    JSONObject addCategoryJSONObject = new JSONObject();
                    addCategoryJSONObject.put("jdCategoryName", categoryName);
                    addCategoryJSONObject.put("jdCategory", productDetailDTO.getCategory());
                    addCategoryList.add(addCategoryJSONObject);
                }
                EsThirdPartyProduct esThirdPartyProduct = new EsThirdPartyProduct();
                esThirdPartyProduct.setWareId(productDetailDTO.getSku());
                esThirdPartyProduct.setWareName(productDetailDTO.getName());
                esThirdPartyProduct.setWareQd(productDetailDTO.getWareQD());
                BeanUtil.copyProperties(productDetailDTO, esThirdPartyProduct);
                esThirdPartyProduct.setLowestBuy(productDetailDTO.getLowestBuy());
                esThirdPartyProduct.setCreatedTime(LocalDateTime.now());
                esThirdPartyProduct.setCategoryName(categoryName);
                esThirdPartyProduct.setSource("jd");
                esThirdPartyProduct.setState(ProductStateEnum.STATE_NORMAL.getCode());
                Integer shelfState = shelfStatusMap.get(productDetailDTO.getSku());
                if (!ObjectUtils.isEmpty(shelfState)) {
                    esThirdPartyProduct.setWhetherShelf(shelfStatusMap.get(productDetailDTO.getSku()).toString());
                } else {
                    esThirdPartyProduct.setWhetherShelf("0");
                    esThirdPartyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
                }
                BigDecimal price = commodityPriceMap.get(productDetailDTO.getSku());
                if (!ObjectUtils.isEmpty(price)) {
                    esThirdPartyProduct.setPrice(commodityPriceMap.get(productDetailDTO.getSku()));
                    if (price.compareTo(BigDecimal.ZERO) <= 0) {
                        esThirdPartyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
                    }
                } else {
                    esThirdPartyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
                }
                List<ProductImageDTO> productImageDTOS = productImageMap.get(productDetailDTO.getSku());
                if (!CollectionUtils.isEmpty(productImageDTOS)) {
                    esThirdPartyProduct.setShowImages(productImageDTOS);
                }
                insertEsThirdPartyProduct.add(esThirdPartyProduct);
            }
            if (!CollectionUtils.isEmpty(addCategoryList)) {
                // 将需要新增的京东品类列表通过MQ消息同步到品类映射库，发送消息更新品类
                rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.JD_CATEGORY_ROUTING_KEY, JSON.toJSONString(addCategoryList));
            }
            // 4.保存第三方商品数据(jd)
            if (!CollectionUtils.isEmpty(insertEsThirdPartyProduct)) {
                // 过滤已存入es的商品
                productFilteredDuplicate(insertEsThirdPartyProduct);
                if (!CollectionUtils.isEmpty(insertEsThirdPartyProduct)) {
                    Integer i = esThirdPartyProductMapper.insertBatch(insertEsThirdPartyProduct);
                    if (i == 0) {
                        throw new ValidateCodeException("es执行添加商品影响条数为0!");
                    }
                    if (i != insertEsThirdPartyProduct.size()) {
                        throw new ValidateCodeException("es执行添加商品影响条数" + i + "与待插入数据量" + insertEsThirdPartyProduct.size() + "不符!");
                    }
                }
            }
            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_GOODS_QUEUE, MqConstant.ADD_ROUTING_KEY, md5MessageList, "成功", null);
        } catch (Exception e) {
            log.error("处理添加商品消费者出现异常：", e);
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_GOODS_QUEUE, MqConstant.ADD_ROUTING_KEY, md5MessageList, "失败", errMsg);
        }
    }

    /**
     * 删除商品消费者
     *
     * @param message
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConstant.JD_GOODS_SYNC_EXCHANGE, durable = "true", type = "direct"),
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
        List<String> wareIds = new ArrayList<>();
        for (String s : message) {
            // 1.校验消息是否重复消费
            String md5 = MD5Utils.md5Hex(s.concat(MqConstant.DEL_GOODS_QUEUE), "UTF-8");
            if (Boolean.TRUE.equals(verifyRepeatedConsumption(md5))) {
                // 如果已消费过，则不再继续执行消费消息
                continue;
            }
            md5MessageList.add(new ArrayList<String>(2) {{
                add(md5);
                add(s);
            }});
            // 2.消息转换
            wareIds.addAll(JSON.parseArray(s, String.class));
        }
        if (CollectionUtils.isEmpty(wareIds)) {
            return;
        }
        mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.DEL_GOODS_QUEUE, MqConstant.DEL_ROUTING_KEY, md5MessageList, "处理中", null);
        try {
            // 更新第三方商品信息状态为已删除
            LambdaEsUpdateWrapper<EsThirdPartyProduct> wrapper = new LambdaEsUpdateWrapper<>();
            wrapper.in(EsThirdPartyProduct::getWareId, wareIds);
            wrapper.set(EsThirdPartyProduct::getState, ProductStateEnum.STATE_DELETED.getCode())
                    .set(EsThirdPartyProduct::getWhetherShelf, "0")
                    .set(EsThirdPartyProduct::getUpdatedTime, LocalDateTime.now().format(formatter));
            Integer update = esThirdPartyProductMapper.update(null, wrapper);
            if (update == 0) {
                throw new ValidateCodeException("es执行删除商品影响条数为0！");
            }
            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.DEL_GOODS_QUEUE, MqConstant.DEL_ROUTING_KEY, md5MessageList, "成功", null);
        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.DEL_GOODS_QUEUE, MqConstant.DEL_ROUTING_KEY, md5MessageList, "失败", errMsg);
        }
    }

    /**
     * 更新商品价格消费者
     *
     * @param message
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConstant.JD_GOODS_SYNC_EXCHANGE, durable = "true", type = "direct"),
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
        List<TwoMessageDTO.TwoResult> priceResults = new ArrayList<>();
        for (String s : message) {
            // 1.校验消息是否重复消费
            String md5 = MD5Utils.md5Hex(s.concat(MqConstant.PRICE_UPDATE_GOODS_QUEUE), "UTF-8");
            if (Boolean.TRUE.equals(verifyRepeatedConsumption(md5))) {
                // 如果已消费过，则不再继续执行消费消息
                continue;
            }
            md5MessageList.add(new ArrayList<String>(2) {{
                add(md5);
                add(s);
            }});
            // 2.消息转换
            JSONObject json = JSON.parseObject(s);
            List<TwoMessageDTO.TwoResult> twoResultList = JSON.parseArray(json.getString("data"), TwoMessageDTO.TwoResult.class);
            if (!CollectionUtils.isEmpty(twoResultList)) {
                priceResults.addAll(twoResultList);
            }
        }
        if (CollectionUtils.isEmpty(priceResults)) {
            return;
        }
        mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.PRICE_UPDATE_GOODS_QUEUE, MqConstant.PRICE_UPDATE_ROUTING_KEY, md5MessageList, "处理中", null);
        String token = interfaceCallService.getJdToken();
        try {
            Map<String, BigDecimal> commodityPriceMap = new HashMap<>();
            // 获取价格
            int size = priceResults.size();
            if (size < 100) {
                String skus = priceResults.stream().map(TwoMessageDTO.TwoResult::getSkuId).map(String::valueOf).collect(Collectors.joining(","));
                List<CommodityPriceDTO> priceDTOS;
                try {
                    priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                } catch (Exception e) {
                    try {
                        log.warn("变更商品：第一次调用查询商品价格接口异常重试第二次调用");
                        ThreadUtil.sleep(1000);
                        priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                    } catch (Exception e1) {
                        try {
                            log.warn("变更商品：第二次调用查询商品价格接口异常重试第三次调用");
                            ThreadUtil.sleep(2000);
                            priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                        } catch (Exception e2) {
                            log.error("变更商品：第三次调用查询商品价格接口失败", e2);
                            throw e2;
                        }
                    }
                }
                if (!CollectionUtils.isEmpty(priceDTOS)) {
                    for (CommodityPriceDTO priceDTO : priceDTOS) {
                        commodityPriceMap.put(priceDTO.getSkuId(), priceDTO.getJdPrice());
                    }
                }
            } else {
                for (int i = 0; i <= size / 100; i++) {
                    // 起始索引
                    int startIndex = 100 * i;
                    // 结束索引
                    int endIndex = Math.min((100 * i) + 100, size);
                    // 切分子列表
                    List<TwoMessageDTO.TwoResult> subList = priceResults.subList(startIndex, endIndex);
                    if (CollectionUtils.isEmpty(subList)) {
                        break;
                    }
                    String skus = subList.stream().map(TwoMessageDTO.TwoResult::getSkuId).map(String::valueOf).collect(Collectors.joining(","));
                    List<CommodityPriceDTO> priceDTOS;
                    try {
                        priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                    } catch (Exception e) {
                        try {
                            log.warn("变更商品：第一次调用查询商品价格接口异常重试第二次调用");
                            ThreadUtil.sleep(1000);
                            priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                        } catch (Exception e1) {
                            try {
                                log.warn("变更商品：第二次调用查询商品价格接口异常重试第三次调用");
                                ThreadUtil.sleep(2000);
                                priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
                            } catch (Exception e2) {
                                log.error("变更商品：第三次调用查询商品价格接口失败", e2);
                                throw e2;
                            }
                        }
                    }
                    if (!CollectionUtils.isEmpty(priceDTOS)) {
                        for (CommodityPriceDTO priceDTO : priceDTOS) {
                            commodityPriceMap.put(priceDTO.getSkuId(), priceDTO.getJdPrice());
                        }
                    }
                }
            }
            // 处理sku是否存在
            LambdaEsQueryWrapper<EsThirdPartyProduct> wrapper = new LambdaEsQueryWrapper<>();
            wrapper.in(EsThirdPartyProduct::getWareId, commodityPriceMap.keySet());
            // 全都不存在es数据库中
            if (CollectionUtils.isEmpty(commodityPriceMap.keySet())) {
                // 所有sku都不存在，直接修改消息类型为未消费，并结束
                mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.PRICE_UPDATE_GOODS_QUEUE, MqConstant.PRICE_UPDATE_ROUTING_KEY, md5MessageList, "未消费", null);
                return;
            }
            // 存在es数据库中的商品
            List<EsThirdPartyProduct> products = esThirdPartyProductMapper.selectList(wrapper);
            // 存在es库中的sku
            List<String> wareIds = products.stream().map(EsThirdPartyProduct::getWareId).collect(Collectors.toList());
            // 过滤出不存在的sku的消息
            List<TwoMessageDTO.TwoResult> msgData = priceResults.stream().filter(o -> !wareIds.contains(String.valueOf(o.getSkuId()))).collect(Collectors.toList());
            if (!msgData.isEmpty()) {
                List<List<String>> insertRecords = new ArrayList<>();
                // 切分成100条一个处理
                for (int i = 0; i < msgData.size(); i += 100) {
                    int endIndex = Math.min(i + 100, msgData.size());
                    List<TwoMessageDTO.TwoResult> twoResultList = msgData.subList(i, endIndex);
                    if (CollectionUtils.isEmpty(twoResultList)) {
                        continue;
                    }
                    // 发送mq消息
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("type", "2");
                    jsonObject.put("data", twoResultList);
                    String nonentityMessage = jsonObject.toJSONString();
                    String nonentityMd5 = MD5Utils.md5Hex(nonentityMessage.concat(MqConstant.PRICE_UPDATE_GOODS_QUEUE), "UTF-8");
                    insertRecords.add(new ArrayList<String>() {{
                        add(nonentityMd5);
                        add(nonentityMessage);
                    }});
                }
                if (!CollectionUtils.isEmpty(insertRecords)) {
                    mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.PRICE_UPDATE_GOODS_QUEUE, MqConstant.PRICE_UPDATE_ROUTING_KEY, insertRecords, "未消费", null);
                }
            }
            // 更新价格
            List<EsThirdPartyProduct> updatelist = new ArrayList<>();
            Map<String, String> map = products.stream().collect(Collectors.toMap(EsThirdPartyProduct::getWareId, EsThirdPartyProduct::getId));
            commodityPriceMap.forEach((key, value) -> {
                EsThirdPartyProduct esThirdPartyProduct = new EsThirdPartyProduct();
                String id = map.get(key);
                if (!ObjectUtils.isEmpty(id)) {
                    esThirdPartyProduct.setId(id);
                    esThirdPartyProduct.setPrice(value);
                    esThirdPartyProduct.setUpdatedTime(LocalDateTime.now());
                    updatelist.add(esThirdPartyProduct);
                }
            });
            if (!CollectionUtils.isEmpty(updatelist)) {
                Integer i = esThirdPartyProductMapper.updateBatchByIds(updatelist);
                if (i == 0) {
                    throw new ValidateCodeException("es执行更新商品价格影响条数为0!");
                }
                if (i != updatelist.size()) {
                    throw new ValidateCodeException("es执行更新商品价格影响条数" + i + "与待更新数据量" + updatelist.size() + "不符!");
                }
            }
            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.PRICE_UPDATE_GOODS_QUEUE, MqConstant.PRICE_UPDATE_ROUTING_KEY, md5MessageList, "成功", null);
        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.PRICE_UPDATE_GOODS_QUEUE, MqConstant.PRICE_UPDATE_ROUTING_KEY, md5MessageList, "失败", errMsg);
        }
    }

    /**
     * 更新商品上下架消费者
     *
     * @param message
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConstant.JD_GOODS_SYNC_EXCHANGE, durable = "true", type = "direct"),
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
        List<FourMessageDTO.FourResult> shelfResults = new ArrayList<>();
        for (String s : message) {
            // 1.校验消息是否重复消费
            String md5 = MD5Utils.md5Hex(s.concat(MqConstant.SHELF_UPDATE_GOODS_QUEUE), "UTF-8");
            if (Boolean.TRUE.equals(verifyRepeatedConsumption(md5))) {
                // 如果已消费过，则不再继续执行消费消息
                continue;
            }
            md5MessageList.add(new ArrayList<String>(2) {{
                add(md5);
                add(s);
            }});
            // 2.消息转换
            JSONObject json = JSON.parseObject(s);
            List<FourMessageDTO.FourResult> fourResultList = JSON.parseArray(json.getString("data"), FourMessageDTO.FourResult.class);
            if (!CollectionUtils.isEmpty(fourResultList)) {
                shelfResults.addAll(fourResultList);
            }
        }
        if (CollectionUtils.isEmpty(shelfResults)) {
            return;
        }
        mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.SHELF_UPDATE_GOODS_QUEUE, MqConstant.SHELF_UPDATE_ROUTING_KEY, md5MessageList, "处理中", null);
        try {
            // 2.消息转换
            List<Long> skuIds = shelfResults.stream().map(FourMessageDTO.FourResult::getSkuId).collect(Collectors.toList());
            LambdaEsQueryWrapper<EsThirdPartyProduct> wrapper = new LambdaEsQueryWrapper<>();
            wrapper.in(EsThirdPartyProduct::getWareId, skuIds);
            // 查询出存在es库中的商品
            List<EsThirdPartyProduct> products = esThirdPartyProductMapper.selectList(wrapper);
            if (CollectionUtils.isEmpty(products)) {
                // 所有sku都不存在，直接修改消息类型为未消费，并结束
                mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.SHELF_UPDATE_GOODS_QUEUE, MqConstant.SHELF_UPDATE_ROUTING_KEY, md5MessageList, "未消费", null);
                return;
            }
            // 存在es库中的sku
            List<String> wareIds = products.stream().map(EsThirdPartyProduct::getWareId).collect(Collectors.toList());
            // 过滤出不存在的sku的消息
            List<FourMessageDTO.FourResult> msgData = shelfResults.stream().filter(o -> !wareIds.contains(String.valueOf(o.getSkuId()))).collect(Collectors.toList());
            if (!msgData.isEmpty()) {
                List<List<String>> insertRecords = new ArrayList<>();
                // 切分成100条一个处理
                for (int i = 0; i < msgData.size(); i += 100) {
                    int endIndex = Math.min(i + 100, msgData.size());
                    List<FourMessageDTO.FourResult> fourResultList = msgData.subList(i, endIndex);
                    if (CollectionUtils.isEmpty(fourResultList)) {
                        continue;
                    }
                    // 发送mq消息
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("type", "4");
                    jsonObject.put("data", fourResultList);
                    String nonentityMessage = jsonObject.toJSONString();
                    String nonentityMd5 = MD5Utils.md5Hex(nonentityMessage.concat(MqConstant.SHELF_UPDATE_GOODS_QUEUE), "UTF-8");
                    insertRecords.add(new ArrayList<String>() {{
                        add(nonentityMd5);
                        add(nonentityMessage);
                    }});
                }
                if (!CollectionUtils.isEmpty(insertRecords)) {
                    mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.SHELF_UPDATE_GOODS_QUEUE, MqConstant.SHELF_UPDATE_ROUTING_KEY, insertRecords, "未消费", null);
                }
            }
            // 更新上下架状态
            List<EsThirdPartyProduct> updateList = new ArrayList<>();
            Map<String, String> map = products.stream().collect(Collectors.toMap(EsThirdPartyProduct::getWareId, EsThirdPartyProduct::getId));
            for (FourMessageDTO.FourResult result : shelfResults) {
                String id = map.get(result.getSkuId().toString());
                if (ObjectUtils.isEmpty(id)) {
                    continue;
                }
                EsThirdPartyProduct esThirdPartyProduct = new EsThirdPartyProduct();
                esThirdPartyProduct.setId(id);
                esThirdPartyProduct.setWhetherShelf(result.getState().toString());
                esThirdPartyProduct.setUpdatedTime(LocalDateTime.now());
                if (result.getState().compareTo(0) == 0) {
                    esThirdPartyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
                } else {
                    esThirdPartyProduct.setState(ProductStateEnum.STATE_NORMAL.getCode());
                }
                updateList.add(esThirdPartyProduct);
            }
            if (!CollectionUtils.isEmpty(updateList)) {
                Integer i = esThirdPartyProductMapper.updateBatchByIds(updateList);
                if (i == 0) {
                    throw new ValidateCodeException("es执行更新上下架状态影响条数为0!");
                }
                if (i != updateList.size()) {
                    throw new ValidateCodeException("es执行更新上下架状态影响条数" + i + "与待更新数据量" + updateList.size() + "不符!");
                }
            }
            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.SHELF_UPDATE_GOODS_QUEUE, MqConstant.SHELF_UPDATE_ROUTING_KEY, md5MessageList, "成功", null);
        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.SHELF_UPDATE_GOODS_QUEUE, MqConstant.SHELF_UPDATE_ROUTING_KEY, md5MessageList, "失败", errMsg);
        }
    }

    /**
     * 更新商品信息消费者
     *
     * @param message
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConstant.JD_GOODS_SYNC_EXCHANGE, durable = "true", type = "direct"),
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
        List<SixteenMessageDTO.SixteenResult> infoResults = new ArrayList<>();
        for (String s : message) {
            // 1.校验消息是否重复消费
            String md5 = MD5Utils.md5Hex(s.concat(MqConstant.INFO_UPDATE_GOODS_QUEUE), "UTF-8");
            if (Boolean.TRUE.equals(verifyRepeatedConsumption(md5))) {
                // 如果已消费过，则不再继续执行消费消息
                continue;
            }
            md5MessageList.add(new ArrayList<String>(2) {{
                add(md5);
                add(s);
            }});
            // 2.消息转换
            JSONObject json = JSON.parseObject(s);
            List<SixteenMessageDTO.SixteenResult> sixteenResultList = JSON.parseArray(json.getString("data"), SixteenMessageDTO.SixteenResult.class);
            if (!CollectionUtils.isEmpty(sixteenResultList)) {
                infoResults.addAll(sixteenResultList);
            }
        }
        if (CollectionUtils.isEmpty(infoResults)) {
            return;
        }
        mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.INFO_UPDATE_GOODS_QUEUE, MqConstant.INFO_UPDATE_ROUTING_KEY, md5MessageList, "处理中", null);
        String token = interfaceCallService.getJdToken();
        try {
            List<EsThirdPartyProduct> updateList = new ArrayList<>();
            List<String> skuIds = infoResults.stream().map(SixteenMessageDTO.SixteenResult::getSkuId).map(String::valueOf).collect(Collectors.toList());
            // 获取所有商品图片
            Map<String, List<ProductImageDTO>> productImageMap = new HashMap<>();
            // 拉取京东接口信息
            if (skuIds.size() < 100) {
                String skus = String.join(",", skuIds);
                Map<String, List<ProductImageDTO>> imageDTOS;
                try {
                    imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                } catch (Exception e) {
                    try {
                        log.warn("更新商品：第一次调用获取商品图片接口异常重试第二次调用");
                        ThreadUtil.sleep(500);
                        imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                    } catch (Exception e1) {
                        try {
                            log.warn("更新商品：第二次调用获取商品图片接口异常重试第三次调用");
                            ThreadUtil.sleep(1000);
                            imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                        } catch (Exception e2) {
                            log.error("更新商品：第三次调用获取商品图片接口异常", e2);
                            throw e2;
                        }
                    }
                }
                if (!CollectionUtils.isEmpty(imageDTOS)) {
                    productImageMap.putAll(imageDTOS);
                }
            } else {
                for (int i = 0; i <= skuIds.size() / 100; i++) {
                    // 起始索引
                    int startIndex = 100 * i;
                    // 结束索引
                    int endIndex = Math.min((100 * i) + 100, skuIds.size());
                    // 切分子列表
                    List<String> subList = skuIds.subList(startIndex, endIndex);
                    if (CollectionUtils.isEmpty(subList)) {
                        break;
                    }
                    String skus = String.join(",", subList);
                    Map<String, List<ProductImageDTO>> imageDTOS;
                    try {
                        imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                    } catch (Exception e) {
                        try {
                            log.warn("更新商品：第一次调用获取商品图片接口异常重试第二次调用");
                            ThreadUtil.sleep(500);
                            imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                        } catch (Exception e1) {
                            try {
                                log.warn("更新商品：第二次调用获取商品图片接口异常重试第三次调用");
                                ThreadUtil.sleep(1000);
                                imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
                            } catch (Exception e2) {
                                log.error("更新商品：第三次调用获取商品图片接口异常", e2);
                                throw e2;
                            }
                        }
                    }
                    if (!CollectionUtils.isEmpty(imageDTOS)) {
                        productImageMap.putAll(imageDTOS);
                    }
                }
            }
            // 处理sku是否存在
            LambdaEsQueryWrapper<EsThirdPartyProduct> wrapper = new LambdaEsQueryWrapper<>();
            wrapper.in(EsThirdPartyProduct::getWareId, skuIds);
            // 存在es数据库中的商品
            List<EsThirdPartyProduct> products = esThirdPartyProductMapper.selectList(wrapper);
            // 全都不存在es数据库中
            if (CollectionUtils.isEmpty(products)) {
                // 所有sku都不存在，直接修改消息类型为未消费，并结束
                mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.INFO_UPDATE_GOODS_QUEUE, MqConstant.INFO_UPDATE_ROUTING_KEY, md5MessageList, "未消费", null);
                return;
            }
            // 存在es库中的sku
            List<String> wareIds = products.stream().map(EsThirdPartyProduct::getWareId).collect(Collectors.toList());
            // 过滤出不存在的sku的消息
            List<SixteenMessageDTO.SixteenResult> msgData = infoResults.stream().filter(o -> !wareIds.contains(String.valueOf(o.getSkuId()))).collect(Collectors.toList());
            if (!msgData.isEmpty()) {
                List<List<String>> insertRecords = new ArrayList<>();
                // 切分成100条一个处理
                for (int i = 0; i < msgData.size(); i += 100) {
                    int endIndex = Math.min(i + 100, msgData.size());
                    List<SixteenMessageDTO.SixteenResult> sixteenResultList = msgData.subList(i, endIndex);
                    if (CollectionUtils.isEmpty(sixteenResultList)) {
                        continue;
                    }
                    // 发送mq消息
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("type", "16");
                    jsonObject.put("data", sixteenResultList);
                    String nonentityMessage = jsonObject.toJSONString();
                    String nonentityMd5 = MD5Utils.md5Hex(nonentityMessage.concat(MqConstant.INFO_UPDATE_GOODS_QUEUE), "UTF-8");
                    insertRecords.add(new ArrayList<String>() {{
                        add(nonentityMd5);
                        add(nonentityMessage);
                    }});
                }
                mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.INFO_UPDATE_GOODS_QUEUE, MqConstant.INFO_UPDATE_ROUTING_KEY, insertRecords, "未消费", null);
            }
            // 更新商品信息
            Map<String, String> map = products.stream().collect(Collectors.toMap(EsThirdPartyProduct::getWareId, EsThirdPartyProduct::getId));
            for (SixteenMessageDTO.SixteenResult result : infoResults) {
                String id = map.get(result.getSkuId().toString());
                if (ObjectUtils.isEmpty(id)) {
                    continue;
                }
                ThreadUtil.sleep(50);
                // 调用jd接口获取商品详情信息
                ProductDetailDTO productDetailDTO;
                try {
                    productDetailDTO = JdInterfaceUtils.getProductDetail(token, result.getSkuId().toString());
                } catch (Exception e) {
                    try {
                        log.warn("更新商品：第一次调用获取商品详情信息接口异常重试第二次调用");
                        ThreadUtil.sleep(1000);
                        productDetailDTO = JdInterfaceUtils.getProductDetail(token, result.getSkuId().toString());
                    } catch (Exception e1) {
                        try {
                            log.warn("更新商品：第二次调用获取商品详情信息接口异常重试第三次调用");
                            ThreadUtil.sleep(3000);
                            productDetailDTO = JdInterfaceUtils.getProductDetail(token, result.getSkuId().toString());
                        } catch (Exception e2) {
                            log.error("更新商品：第三次调用获取商品详情信息接口异常", e2);
                            throw e2;
                        }
                    }
                }
                EsThirdPartyProduct esThirdPartyProduct = new EsThirdPartyProduct();
                esThirdPartyProduct.setId(id);
                esThirdPartyProduct.setWareId(productDetailDTO.getSku());
                esThirdPartyProduct.setWareName(productDetailDTO.getName());
                esThirdPartyProduct.setWareQd(productDetailDTO.getWareQD());
                BeanUtil.copyProperties(productDetailDTO, esThirdPartyProduct);
                esThirdPartyProduct.setLowestBuy(productDetailDTO.getLowestBuy());
                esThirdPartyProduct.setUpdatedTime(LocalDateTime.now());
                esThirdPartyProduct.setSource("jd");
                List<ProductImageDTO> productImageDTOS = productImageMap.get(productDetailDTO.getSku());
                if (!CollectionUtils.isEmpty(productImageDTOS)) {
                    esThirdPartyProduct.setShowImages(productImageDTOS);
                }
                updateList.add(esThirdPartyProduct);
            }
            if (!CollectionUtils.isEmpty(updateList)) {
                // 更新第三方商品信息
                Integer i = esThirdPartyProductMapper.updateBatchByIds(updateList);
                if (i == 0) {
                    throw new ValidateCodeException("es执行更新商品信息影响条数为0!");
                }
                if (i != updateList.size()) {
                    throw new ValidateCodeException("es执行更新商品信息影响条数" + i + "与待更新数据量" + updateList.size() + "不符!");
                }
            }
            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.INFO_UPDATE_GOODS_QUEUE, MqConstant.INFO_UPDATE_ROUTING_KEY, md5MessageList, "成功", null);
        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.INFO_UPDATE_GOODS_QUEUE, MqConstant.INFO_UPDATE_ROUTING_KEY, md5MessageList, "失败", errMsg);
        }
    }

    /**
     * 过滤已存入es的商品,,返回不存在的skuSet
     *
     * @param esThirdPartyProducts 商品数据
     */
    private void productFilteredDuplicate(List<EsThirdPartyProduct> esThirdPartyProducts) {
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
        List<String> wareIds = esThirdPartyProducts.stream().map(EsThirdPartyProduct::getWareId).collect(Collectors.toList());
        // 构建bool查询
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.termsQuery("wareId", wareIds));
        // 构建搜索请求
        SearchRequest searchRequest = new SearchRequest(EsConstant.INDEX_THIRD_PARTY_PRODUCT);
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
            throw new ValidateCodeException("请求es根据第三方商品sku批量获取商品信息失败！");
        }
        // 处理搜索结果，将命中的文档内容（此处简单处理为转成字符串，实际可按需更精细处理）添加到结果列表
        SearchHit[] hits = searchResponse.getHits().getHits();
        if (null != hits && hits.length > 0) {
            for (SearchHit hit : hits) {
                // 将查询到的结果集添加到过滤商品sku中
                filteredIdSet.add((String) hit.getSourceAsMap().get("wareId"));
            }
            // 从 esThirdPartyProducts 商品信息列表中，过滤出已经存在es中的商品
            esThirdPartyProducts.removeIf(o -> filteredIdSet.contains(o.getWareId()));
        }
    }

    /**
     * es商品数据重复校验,返回不存在的skuSet
     *
     * @param wareIds skuIds
     */
    private Set<String> skuDuplicateScreen(Set<String> wareIds) {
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
        Set<String> result = new HashSet<>(wareIds);
        // 构建bool查询
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.termsQuery("wareId", wareIds));
        // 构建搜索请求
        SearchRequest searchRequest = new SearchRequest(EsConstant.INDEX_THIRD_PARTY_PRODUCT);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource("wareId", null);
        searchSourceBuilder.size(10000);
        searchSourceBuilder.query(boolQuery);
        searchRequest.source(searchSourceBuilder);
        // 执行搜索请求
        SearchResponse searchResponse;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            e.printStackTrace();
            throw new ValidateCodeException("请求es根据第三方商品sku批量获取商品信息失败！");
        }
        // 处理搜索结果，将命中的文档内容（此处简单处理为转成字符串，实际可按需更精细处理）添加到结果列表
        SearchHit[] hits = searchResponse.getHits().getHits();
        if (null != hits && hits.length > 0) {
            for (SearchHit hit : hits) {
                // 将查询到的结果集添加到过滤商品sku中
                String wareId = (String) hit.getSourceAsMap().get("wareId");
                result.remove(wareId);
            }
        }
        return result;
    }

    /**
     * 校验消息是否重复消费，校验消息是否已存入账单明细表
     *
     * @param md5 md5
     * @return 结果
     */
    private Boolean verifyRepeatedConsumption(String md5) {
        LambdaQueryWrapper<MqRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MqRecord::getMd5, md5)
                .eq(MqRecord::getState, "成功");
        return mqRecordService.count(wrapper) > 0;
    }

    /**
     * 京东品类映射处理
     *
     * @param categoryCode 京东品类
     * @param jdCatCodeMap 映射map
     * @param token        token
     * @return 品类名称
     */
    private String jdCategoryMapHandler(String categoryCode, Map<String, String> jdCatCodeMap, String token) {
        StringBuilder catNames = new StringBuilder();
        // 如果在表中tb_third_party_category_map存在映射关系则不处理；不存在则处理存入表中
        String[] codes = categoryCode.split(";");
        // 670;686;690 以;拆分后调用jd接口获取分类名称
        for (String code : codes) {
            if (!jdCatCodeMap.containsKey(code)) {
                // 调用接口获取品类名称
                ThreadUtil.sleep(1000);
                // 接口调用数据, 查询分类信息需要一个一个调用
                CategoryDTO categoryDTO = JdInterfaceUtils.getCategoryInfo(token, code);
                if (!ObjectUtils.isEmpty(categoryDTO)) {
                    jdCatCodeMap.put(code, categoryDTO.getName());
                }
            }
            // 使用;拼接分类名称
            String name = jdCatCodeMap.get(code);
            catNames.append(StringUtils.hasText(name) ? name : "").append(";");
        }
        if (catNames.length() > 0) {
            catNames.deleteCharAt(catNames.length() - 1);
        }
        return catNames.toString();
    }
}