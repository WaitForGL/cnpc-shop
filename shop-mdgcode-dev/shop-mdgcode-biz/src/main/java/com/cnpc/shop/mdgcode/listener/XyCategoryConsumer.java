package com.cnpc.shop.mdgcode.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.MD5Utils;
import com.alibaba.nacos.common.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.constant.MqConstant;
import com.cnpc.shop.mdgcode.entity.mapping.MqRecord;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyCategory;
import com.cnpc.shop.mdgcode.service.mapping.MqRecordService;
import com.cnpc.shop.mdgcode.service.mapping.ThirdPartyCategoryService;
import com.rabbitmq.client.Channel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 西域新增分类消息处理
 *
 * @author User
 * @date 2024-12-31 09:56:41
 */
@Slf4j
@Component
@AllArgsConstructor
public class XyCategoryConsumer {
    private final MqRecordService mqRecordService;

    private final ThirdPartyCategoryService thirdPartyCategoryService;

    /**
     * 发布商品消费者
     *
     * @param message Mq消息
     * @param channel MQ消息通道
     * @param deliveryTag MQ消息识别码
     */
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConstant.XY_GOODS_SYNC_EXCHANGE),
            value = @Queue(
                    name = MqConstant.XY_CATEGORY_QUEUE,
                    durable = "true",
                    arguments = @Argument(name = "x-queue-mode", value = "lazy")),
            key = MqConstant.XY_CATEGORY_ROUTING_KEY
    ))
    public void productReleaseHandler(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        log.info("添加西域商品分类：{}", message);
        String md5 = MD5Utils.md5Hex(message.concat(MqConstant.XY_CATEGORY_QUEUE), "UTF-8");
        // 1.校验消息是否重复消费
        if (Boolean.TRUE.equals(verifyRepeatedConsumption(md5))) {
            // 如果已消费过，则不再继续执行消费消息
            channel.basicAck(deliveryTag, false);
            return;
        }
        mqRecordService.saveRecord(MqConstant.XY_GOODS_SYNC_EXCHANGE, MqConstant.XY_CATEGORY_QUEUE, MqConstant.XY_CATEGORY_ROUTING_KEY, message, md5);
        try {
            // 2.消息转换
            List<JSONObject> jsonObjectList = JSON.parseArray(message, JSONObject.class);
            List<ThirdPartyCategory> categoryList = new ArrayList<>();
            // 补全品类信息
            for (JSONObject jsonObject : jsonObjectList) {
                if (StringUtils.isEmpty(jsonObject.getString(CategoryConstant.XY_CATEGORY_KEY)) || StringUtils.isEmpty(jsonObject.getString(CategoryConstant.XY_CATEGORY_NAME_KEY))) {
                    log.warn("新增商品失败：{}，没有对应的数据",jsonObject);
                    return;
                }
                String[] category = jsonObject.getString(CategoryConstant.XY_CATEGORY_KEY).split(";");
                String[] categoryName = jsonObject.getString(CategoryConstant.XY_CATEGORY_NAME_KEY).split(";");
                if (category.length != 4 || categoryName.length != 4) {
                    log.warn("新增商品失败：{}，数据格式有错",jsonObject);
                    return;
                }
                //为每一层级新建新增对象
                //最下层
                ThirdPartyCategory smallThirdPartyCategory = new ThirdPartyCategory();
                smallThirdPartyCategory.setSource("xy");
                smallThirdPartyCategory.setThirdPartyCategory(jsonObject.getString(CategoryConstant.XY_CATEGORY_KEY));
                smallThirdPartyCategory.setThirdPartyCategoryName(jsonObject.getString(CategoryConstant.XY_CATEGORY_NAME_KEY));
                smallThirdPartyCategory.setThirdPartyCatId(category[3]);
                smallThirdPartyCategory.setThirdPartyCatName(categoryName[3]);
                smallThirdPartyCategory.setCatLevel(4);
                smallThirdPartyCategory.setParentCode(category[2]);
                smallThirdPartyCategory.setIsLeaf("1");
                categoryList.add(smallThirdPartyCategory);

                //中间层
                ThirdPartyCategory middle2ThirdPartyCategory = new ThirdPartyCategory();
                middle2ThirdPartyCategory.setSource("xy");
                middle2ThirdPartyCategory.setThirdPartyCatId(category[2]);
                middle2ThirdPartyCategory.setThirdPartyCatName(categoryName[2]);
                middle2ThirdPartyCategory.setParentCode(category[1]);
                middle2ThirdPartyCategory.setCatLevel(3);
                middle2ThirdPartyCategory.setIsLeaf("0");
                categoryList.add(middle2ThirdPartyCategory);

                //中间层
                ThirdPartyCategory middle1ThirdPartyCategory = new ThirdPartyCategory();
                middle1ThirdPartyCategory.setSource("xy");
                middle1ThirdPartyCategory.setThirdPartyCatId(category[1]);
                middle1ThirdPartyCategory.setThirdPartyCatName(categoryName[1]);
                middle1ThirdPartyCategory.setParentCode(category[0]);
                middle1ThirdPartyCategory.setCatLevel(2);
                middle1ThirdPartyCategory.setIsLeaf("0");
                categoryList.add(middle1ThirdPartyCategory);

                //中间层
                ThirdPartyCategory largeThirdPartyCategory = new ThirdPartyCategory();
                largeThirdPartyCategory.setSource("xy");
                largeThirdPartyCategory.setThirdPartyCatId(category[0]);
                largeThirdPartyCategory.setThirdPartyCatName(categoryName[0]);
                largeThirdPartyCategory.setParentCode("0");
                largeThirdPartyCategory.setCatLevel(1);
                largeThirdPartyCategory.setIsLeaf("0");
                categoryList.add(largeThirdPartyCategory);
            }
            // 3.与数据库中的数据进行判断，去除重复项
            List<ThirdPartyCategory> oldList = thirdPartyCategoryService.list(Wrappers.<ThirdPartyCategory>lambdaQuery()
                    .eq(ThirdPartyCategory::getSource, "xy"));
            List<String> oldJdCatCodeList = oldList.stream().map(ThirdPartyCategory::getThirdPartyCatId).collect(Collectors.toList());
            categoryList = categoryList.stream().filter(i -> !oldJdCatCodeList.contains(i.getThirdPartyCatId())).collect(Collectors.toList());

            Map<String, ThirdPartyCategory> finalJdCatList = new HashMap<>(20);
            for (ThirdPartyCategory thirdPartyCategory : categoryList) {
                if (finalJdCatList.containsKey(thirdPartyCategory.getThirdPartyCatId())) {
                    continue;
                }
                finalJdCatList.put(thirdPartyCategory.getThirdPartyCatId(), thirdPartyCategory);
            }

            // 将Set转换回List
            List<ThirdPartyCategory> uniquecategoryList = new ArrayList<>(finalJdCatList.values());

            // 4.进行分类更新，并且更新redis
            uniquecategoryList = uniquecategoryList.stream().filter(jdCategory -> StringUtils.isNotEmpty(jdCategory.getThirdPartyCatId())).collect(Collectors.toList());
            thirdPartyCategoryService.saveBatch(uniquecategoryList);
            thirdPartyCategoryService.updateRedis("xy");
            channel.basicAck(deliveryTag, false);

        } catch (Exception e) {
            String errMsg = org.apache.commons.lang3.StringUtils.substring("errorMsg:" + e.getMessage() + "\n" + "stackTrace:" + Arrays.toString(e.getStackTrace()), 0, 3000);
            mqRecordService.saveRecord(MqConstant.XY_GOODS_SYNC_EXCHANGE, MqConstant.XY_CATEGORY_QUEUE, MqConstant.XY_CATEGORY_ROUTING_KEY, message, errMsg, md5);
        }
    }

    private Boolean verifyRepeatedConsumption(String md5) {
        LambdaQueryWrapper<MqRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MqRecord::getMd5, md5)
                .eq(MqRecord::getState, "成功");
        return mqRecordService.count(wrapper) > 0;
    }
}
