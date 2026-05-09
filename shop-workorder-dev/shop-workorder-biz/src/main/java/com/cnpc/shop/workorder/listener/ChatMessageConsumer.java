//package com.cnpc.shop.workorder.listener;
//
//import cn.hutool.core.bean.BeanUtil;
//import cn.hutool.core.thread.ThreadUtil;
//import cn.hutool.core.util.ObjectUtil;
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import com.alibaba.nacos.common.utils.MD5Utils;
//import com.cnpc.shop.common.core.exception.ValidateCodeException;
//import com.cnpc.shop.workorder.constant.MqConstant;
//import lombok.AllArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.amqp.rabbit.annotation.Queue;
//import org.springframework.amqp.rabbit.annotation.*;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.stereotype.Component;
//import org.springframework.util.CollectionUtils;
//import org.springframework.util.ObjectUtils;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.*;
//import java.util.stream.Collectors;
//
///**
// * @author zjw
// * @description 商品消费者
// * @date 2024/11/14 19:15:00
// */
//@Slf4j
//@Component
//@AllArgsConstructor
//public class ChatMessageConsumer {
//
//    private final MqRecordService mqRecordService;
//    private final RedisTemplate<String, String> redisTemplate;
//    private final RabbitTemplate rabbitTemplate;
//
//    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//
//    @RabbitListener(bindings = @QueueBinding(
//            exchange = @Exchange(value = MqConstant.CNPC_SHOP_WORK_ORDER_EXCHANGE, durable = "true", type = "direct"),
//            value = @Queue(
//                    name = MqConstant.CHAT_MESSAGE_QUEUE,
//                    durable = "true",
//                    arguments = @Argument(name = "x-queue-mode", value = "lazy")),
//            key = MqConstant.CHAT_MESSAGE_ROUTING_KEY
//    ), concurrency = "1")
//    public void addGoodsHandler(List<String> message) {
//        log.info("聊天消息：{}", message);
//        // [[md5,message],[md5,message],]
//        List<List<String>> md5MessageList = new ArrayList<>();
//        List<Long> skuIds = new ArrayList<>();
//        for (String s : message) {
//            // 1.校验消息是否重复消费
//            String md5 = MD5Utils.md5Hex(s.concat(MqConstant.ADD_GOODS_QUEUE), "UTF-8");
//            if (Boolean.TRUE.equals(verifyRepeatedConsumption(md5))) {
//                // 如果已消费过，则不再继续执行消费消息
//                continue;
//            }
//            md5MessageList.add(new ArrayList<String>(2) {{
//                add(md5);
//                add(s);
//            }});
//            // 2.消息转换
//            skuIds.addAll(JSON.parseArray(s, Long.class));
//        }
//        if (CollectionUtils.isEmpty(skuIds)) {
//            return;
//        }
//        mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_GOODS_QUEUE, MqConstant.ADD_ROUTING_KEY, md5MessageList, "处理中", null);
//        try {
//            // 去重
//            skuIds = skuIds.stream().distinct().collect(Collectors.toList());
//            // 获取token
//            String token = interfaceCallService.getJdToken();
//            // 获取所有商品上下架状态
//            Map<String, Integer> shelfStatusMap = new HashMap<>();
//            // 获取所有商品价格
//            Map<String, BigDecimal> commodityPriceMap = new HashMap<>();
//            // 获取所有商品图片
//            Map<String, List<ProductImageDTO>> productImageMap = new HashMap<>();
//            int size = skuIds.size();
//            if (size < 100) {
//                String skus = skuIds.stream()
//                        .map(String::valueOf)
//                        .collect(Collectors.joining(","));
//                List<ShelfStatusDTO> statusDTOS;
//                try {
//                    statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                } catch (Exception e) {
//                    ThreadUtil.sleep(500);
//                    try {
//                        log.warn("添加商品：第一次调用上下架状态接口异常重试第二次调用");
//                        statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                    } catch (Exception e1) {
//                        ThreadUtil.sleep(2000);
//                        try {
//                            log.warn("添加商品：第二次调用上下架状态接口异常重试第三次调用");
//                            statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                        } catch (Exception e2) {
//                            log.error("添加商品：第三次调用上下架状态接口异常", e2);
//                            throw e2;
//                        }
//                    }
//                }
//                if (!CollectionUtils.isEmpty(statusDTOS)) {
//                    for (ShelfStatusDTO statusDTO : statusDTOS) {
//                        shelfStatusMap.put(statusDTO.getSku(), statusDTO.getState());
//                    }
//                }
//                List<CommodityPriceDTO> priceDTOS;
//                try {
//                    priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
//                } catch (Exception e) {
//                    ThreadUtil.sleep(100);
//                    try {
//                        log.warn("添加商品：第一次调用获取商品价格接口异常重试第二次调用");
//                        priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
//                    } catch (Exception e1) {
//                        ThreadUtil.sleep(2000);
//                        try {
//                            log.warn("添加商品：第二次调用获取商品价格接口异常重试第三次调用");
//                            priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
//                        } catch (Exception e2) {
//                            log.error("添加商品：第三次调用获取商品价格接口异常", e2);
//                            throw e2;
//                        }
//                    }
//                }
//                if (!CollectionUtils.isEmpty(priceDTOS)) {
//                    for (CommodityPriceDTO priceDTO : priceDTOS) {
//                        commodityPriceMap.put(priceDTO.getSkuId(), priceDTO.getJdPrice());
//                    }
//                }
//                Map<String, List<ProductImageDTO>> imageDTOS;
//                try {
//                    imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
//                } catch (Exception e) {
//                    ThreadUtil.sleep(100);
//                    try {
//                        log.warn("添加商品：第一次调用获取商品图片接口异常重试第二次调用");
//                        imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
//                    } catch (Exception e1) {
//                        ThreadUtil.sleep(2000);
//                        try {
//                            log.warn("添加商品：第二次调用获取商品图片接口异常重试第三次调用");
//                            imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
//                        } catch (Exception e2) {
//                            log.error("添加商品：第三次调用获取商品图片接口异常", e2);
//                            throw e2;
//                        }
//                    }
//                }
//                if (!CollectionUtils.isEmpty(imageDTOS)) {
//                    productImageMap.putAll(imageDTOS);
//                }
//            } else {
//                for (int i = 0; i <= size / 100; i++) {
//                    // 起始索引
//                    int startIndex = 100 * i;
//                    // 结束索引
//                    int endIndex = Math.min((100 * i) + 100, size);
//                    // 切分子列表
//                    List<Long> subList = skuIds.subList(startIndex, endIndex);
//                    if (CollectionUtils.isEmpty(subList)) {
//                        break;
//                    }
//                    String skus = subList.stream()
//                            .map(String::valueOf)
//                            .collect(Collectors.joining(","));
//                    ThreadUtil.sleep(50);
//                    List<ShelfStatusDTO> statusDTOS;
//                    try {
//                        statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                    } catch (Exception e) {
//                        ThreadUtil.sleep(500);
//                        try {
//                            log.warn("添加商品：第一次调用上下架状态接口异常重试第二次调用");
//                            statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                        } catch (Exception e1) {
//                            ThreadUtil.sleep(2000);
//                            try {
//                                log.warn("添加商品：第二次调用上下架状态接口异常重试第三次调用");
//                                statusDTOS = JdInterfaceUtils.queryShelfStatus(token, skus);
//                            } catch (Exception e2) {
//                                log.error("添加商品：第三次调用上下架状态接口异常", e2);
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
//                            log.warn("添加商品：第一次调用获取商品价格接口异常重试第二次调用");
//                            priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
//                        } catch (Exception e1) {
//                            ThreadUtil.sleep(2000);
//                            try {
//                                log.warn("添加商品：第二次调用获取商品价格接口异常重试第三次调用");
//                                priceDTOS = JdInterfaceUtils.queryCommodityPrices(token, skus);
//                            } catch (Exception e2) {
//                                log.error("添加商品：第三次调用获取商品价格接口异常", e2);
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
//                        ThreadUtil.sleep(100);
//                        try {
//                            log.warn("添加商品：第一次调用获取商品图片接口异常重试第二次调用");
//                            imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
//                        } catch (Exception e1) {
//                            ThreadUtil.sleep(2000);
//                            try {
//                                log.warn("添加商品：第二次调用获取商品图片接口异常重试第三次调用");
//                                imageDTOS = JdInterfaceUtils.batchQueryProductImages(token, skus);
//                            } catch (Exception e2) {
//                                log.error("添加商品：第三次调用获取商品图片接口异常", e2);
//                                throw e2;
//                            }
//                        }
//                    }
//                    if (!CollectionUtils.isEmpty(imageDTOS)) {
//                        productImageMap.putAll(imageDTOS);
//                    }
//                }
//            }
//            // 京东品类映射
//            Map<String, String> jdCatCodeMap = new HashMap<>();
//            //需要新增的京东品类映射
//            List<JSONObject> addCategoryList = new ArrayList<>();
//            // 3.获取skuId列表,调用jd接口获取商品详情信息，组装后存入es中。
//            List<EsThirdPartyProduct> insertEsThirdPartyProduct = new ArrayList<>();
//            for (Long skuId : skuIds) {
//                ThreadUtil.sleep(50);
//                ProductDetailDTO productDetailDTO;
//                try {
//                    productDetailDTO = JdInterfaceUtils.getProductDetail(token, skuId.toString());
//                } catch (Exception e) {
//                    ThreadUtil.sleep(1000);
//                    try {
//                        log.warn("添加商品：第一次调用商品详情接口异常重试第二次调用");
//                        productDetailDTO = JdInterfaceUtils.getProductDetail(token, skuId.toString());
//                    } catch (Exception e1) {
//                        ThreadUtil.sleep(3000);
//                        try {
//                            log.warn("添加商品：第二次调用商品详情接口异常重试第三次调用");
//                            productDetailDTO = JdInterfaceUtils.getProductDetail(token, skuId.toString());
//                        } catch (Exception e2) {
//                            log.error("添加商品：第三次调用商品详情接口异常", e2);
//                            throw e2;
//                        }
//                    }
//                }
//                // 京东商品品类处理
//                String categoryName;
//                // 从缓存中取出京东品类
//                Object categoryValue = redisTemplate.opsForHash().get("jd_category_cache", productDetailDTO.getCategory());
//                if (ObjectUtil.isNotNull(categoryValue)) {
//                    categoryName = categoryValue.toString();
//                } else {
//                    // 3.匹配不上调用jd接口获取品类信息，再存入品类映射库的京东品类表中
//                    categoryName = jdCategoryMapHandler(productDetailDTO.getCategory(), jdCatCodeMap, token);
//                    JSONObject addCategoryJSONObject = new JSONObject();
//                    addCategoryJSONObject.put("jdCategoryName", categoryName);
//                    addCategoryJSONObject.put("jdCategory", productDetailDTO.getCategory());
//                    addCategoryList.add(addCategoryJSONObject);
//                }
//                EsThirdPartyProduct esThirdPartyProduct = new EsThirdPartyProduct();
//                esThirdPartyProduct.setWareId(productDetailDTO.getSku());
//                esThirdPartyProduct.setWareName(productDetailDTO.getName());
//                esThirdPartyProduct.setWareQd(productDetailDTO.getWareQD());
//                BeanUtil.copyProperties(productDetailDTO, esThirdPartyProduct);
//                esThirdPartyProduct.setLowestBuy(productDetailDTO.getLowestBuy());
//                esThirdPartyProduct.setCreatedTime(LocalDateTime.now());
//                esThirdPartyProduct.setCategoryName(categoryName);
//                esThirdPartyProduct.setSource("jd");
//                esThirdPartyProduct.setState(ProductStateEnum.STATE_NORMAL.getCode());
//                Integer shelfState = shelfStatusMap.get(productDetailDTO.getSku());
//                if (!ObjectUtils.isEmpty(shelfState)) {
//                    esThirdPartyProduct.setWhetherShelf(shelfStatusMap.get(productDetailDTO.getSku()).toString());
//                } else {
//                    esThirdPartyProduct.setWhetherShelf("0");
//                    esThirdPartyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
//                }
//                BigDecimal price = commodityPriceMap.get(productDetailDTO.getSku());
//                if (!ObjectUtils.isEmpty(price)) {
//                    esThirdPartyProduct.setPrice(commodityPriceMap.get(productDetailDTO.getSku()));
//                    if (price.compareTo(BigDecimal.ZERO) <= 0) {
//                        esThirdPartyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
//                    }
//                } else {
//                    esThirdPartyProduct.setState(ProductStateEnum.STATE_EXPIRE.getCode());
//                }
//                List<ProductImageDTO> productImageDTOS = productImageMap.get(productDetailDTO.getSku());
//                if (!CollectionUtils.isEmpty(productImageDTOS)) {
//                    esThirdPartyProduct.setShowImages(productImageDTOS);
//                }
//                insertEsThirdPartyProduct.add(esThirdPartyProduct);
//            }
//            if (!CollectionUtils.isEmpty(addCategoryList)) {
//                // 将需要新增的京东品类列表通过MQ消息同步到品类映射库，发送消息更新品类
//                rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.JD_CATEGORY_ROUTING_KEY, JSON.toJSONString(addCategoryList));
//            }
//            // 4.保存第三方商品数据(jd)
//            if (!CollectionUtils.isEmpty(insertEsThirdPartyProduct)) {
//                // 过滤已存入es的商品
//                productFilteredDuplicate(insertEsThirdPartyProduct);
//                if (!CollectionUtils.isEmpty(insertEsThirdPartyProduct)) {
//                    Integer i = esThirdPartyProductMapper.insertBatch(insertEsThirdPartyProduct);
//                    if (i == 0) {
//                        throw new ValidateCodeException("es执行添加商品影响条数为0!");
//                    }
//                    if (i != insertEsThirdPartyProduct.size()) {
//                        throw new ValidateCodeException("es执行添加商品影响条数" + i + "与待插入数据量" + insertEsThirdPartyProduct.size() + "不符!");
//                    }
//                }
//            }
//            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_GOODS_QUEUE, MqConstant.ADD_ROUTING_KEY, md5MessageList, "成功", null);
//        } catch (Exception e) {
//            log.error("处理添加商品消费者出现异常：", e);
//            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
//            mqRecordService.batchSaveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_GOODS_QUEUE, MqConstant.ADD_ROUTING_KEY, md5MessageList, "失败", errMsg);
//        }
//    }
//}