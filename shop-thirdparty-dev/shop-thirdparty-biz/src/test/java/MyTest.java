import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.thirdparty.ShopThirdpartyApplication;
import com.cnpc.shop.thirdparty.api.constant.MqConstant;
import com.cnpc.shop.thirdparty.api.dto.jd.*;
import com.cnpc.shop.thirdparty.api.entity.EsThirdPartyProduct;
import com.cnpc.shop.thirdparty.api.entity.MqRecord;
import com.cnpc.shop.thirdparty.mapper.MqRecordMapper;
import com.cnpc.shop.thirdparty.mapper.es.EsThirdPartyProductMapper;
import com.cnpc.shop.thirdparty.util.JdInterfaceUtils;
import lombok.extern.slf4j.Slf4j;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AutoConfigureMockMvc
@Slf4j
@SpringBootTest(classes = {ShopThirdpartyApplication.class})
public class MyTest {

    @Autowired
    public RabbitTemplate rabbitTemplate;

    public static final Integer MESSAGE_SIZE = 1000;

    @Autowired
    public EsThirdPartyProductMapper esThirdPartyProductMapper;

    @Autowired
    public MqRecordMapper mqRecordMapper;

    @Test
    public void test01() {
//        esThirdPartyProductMapper.createIndex();
//        GetIndexResponse name = esThirdPartyProductMapper.getIndex("name");
        // 调用京东推送信息接口获取数据
        String token = JdInterfaceUtils.accessToken();
        System.out.println("token = " + token);
    }

    @Test
    public void errorMsgRetry() {
        List<MqRecord> mqRecordList = mqRecordMapper.selectList(Wrappers.<MqRecord>lambdaQuery()
                .in(MqRecord::getState, "失败", "处理中")
        );
        for (MqRecord mqRecord : mqRecordList) {
            rabbitTemplate.convertAndSend(mqRecord.getExchange(), mqRecord.getRoutingKey(), mqRecord.getMessage());
        }
    }

    //    token = 503VmQsXRSu3W4PXqCFjnOXm6
//    productNum = 13247892 + 209648 + 451422 + 375418
//    errorPageNums = [[14989, 100129191244], [14962, 10095349057739], [34717, 100026063884], [34685, 100057196481], [7375, 100143403998], [21079, 100047181827], [14112, 100152593774]]
//[[34685, 100121845227], [21079, 100047714160]]
//[21079, 100098638097]
    @Test
    public void jdPushBatchSku2() {
        // 商品总数量
        int productNum = 0;
        // 错误的pageNum和对应的offset
        // 调用京东推送信息接口获取数据
        String token = JdInterfaceUtils.accessToken();
        List<List<String>> errorPageNums = new ArrayList<>();
        // 获取所有商品池编号
        String[] pageNums = {"14988"};
        Long[] offsets = {100097258174L};

        for (int i = 0; i < pageNums.length; i++) {
            String pageNum = pageNums[i];
            Long offset = offsets[i];
            while (true) {
                CommodityPoolSkuPageDTO poolSkuPageDTO = null;
                try {
                    poolSkuPageDTO = JdInterfaceUtils.queryCommodityPoolSkuPage(token, pageNum, 1000, offset);
                } catch (Exception e) {
                    // 出现异常记录下来跳过商品池继续执行
                    List<String> list = new ArrayList<>();
                    list.add(pageNum);
                    list.add(offset.toString());
                    errorPageNums.add(list);
                    break;
                }
                if (ObjectUtils.isEmpty(poolSkuPageDTO)) {
                    // 该商品池以无sku
                    break;
                }
                // 处理本次skuList
                // 最大1000一条
                List<Long> skus = poolSkuPageDTO.getSkus();
                if (!CollectionUtils.isEmpty(skus)) {
                    productNum += skus.size();
                    // 发送mq消息新增商品
                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(skus));
                }
                if (poolSkuPageDTO.getRemainPage() == 0) {
                    // 商品池已经查完
                    break;
                }
                offset = poolSkuPageDTO.getOffset();
            }
        }

        System.out.println("token = " + token);
        System.out.println("productNum = " + productNum);
        System.out.println("errorPageNums = " + errorPageNums);
    }


    /**
     * 将 errorPageNums 的二元组：第一项放到String [] pageNums中，第二项放到Long [] offsets中。注意索引顺序一定要一一对应匹配。然后再执行，如果errorPageNums还有数据，重复这个操作直到errorPageNums为空
     * * //    token = 503VmQsXRSu3W4PXqCFjnOXm6
     * * //    productNum = 13247892 + 209648 + 451422 + 375418
     * * //    errorPageNums = [[14989, 100129191244], [14962, 10095349057739], [34717, 100026063884], [34685, 100057196481], [7375, 100143403998], [21079, 100047181827], [14112, 100152593774]]
     * * //[[34685, 100121845227], [21079, 100047714160]]
     * * //[21079, 100098638097]
     */
    @Test
    public void jdPushBatchSku1() {
        // 商品总数量
        int productNum = 0;
        // 错误的pageNum和对应的offset
        // 调用京东推送信息接口获取数据
        String token = JdInterfaceUtils.accessToken();
        List<List<String>> errorPageNums = new ArrayList<>();
        // 获取所有商品池编号
        String[] pageNums = {"14095", "34854", "14136", "15817", "14105", "14135", "34685", "13117", "18581", "4839", "14131", "16779", "14988", "15666",
        "14104", "15828", "5010", "14117", "34271", "4837", "1047", "21079", "35802", "14109", "15661", "6199", "38129", "9918", "15937", "1473", "30560"};
        Long[] offsets = {100116300574L, 100132226950L, 100050637249L, 10078911551023L, 100130589596L, 100040416849L, 100141956123L, 100150342522L, 100105335219L,
                100101149953L, 100104980501L, 100105297741L, 100026714191L, 0L, 100023743418L, 100037774569L, 100078180283L, 100011329051L, 100035504247L, 100112788418L,
                100108326950L, 100121910602L, 100066822018L, 100107361612L, 100039813675L, 100130291583L, 100071513952L, 100124433877L, 0L, 100125720855L, 100063652589L
        };

        for (int i = 0; i < pageNums.length; i++) {
            String pageNum = pageNums[i];
            Long offset = offsets[i];
            while (true) {
                CommodityPoolSkuPageDTO poolSkuPageDTO = null;
                try {
                    poolSkuPageDTO = JdInterfaceUtils.queryCommodityPoolSkuPage(token, pageNum, 1000, offset);
                } catch (Exception e) {
                    // 出现异常记录下来跳过商品池继续执行
                    List<String> list = new ArrayList<>();
                    list.add(pageNum);
                    list.add(offset.toString());
                    errorPageNums.add(list);
                    break;
                }
                if (ObjectUtils.isEmpty(poolSkuPageDTO)) {
                    // 该商品池以无sku
                    break;
                }
                // 处理本次skuList
                // 最大1000一条
                List<Long> skus = poolSkuPageDTO.getSkus();
                if (!CollectionUtils.isEmpty(skus)) {
                    productNum += skus.size();
                    // 发送mq消息新增商品
                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(skus));
                }
                if (poolSkuPageDTO.getRemainPage() == 0) {
                    // 商品池已经查完
                    break;
                }
                offset = poolSkuPageDTO.getOffset();
            }
        }

        System.out.println("token = " + token);
        System.out.println("productNum = " + productNum);
        System.out.println("errorPageNums = " + errorPageNums);
    }

    /**
     * 消息生产者
     * 先执行它 111111111111111111111111111111111111111111111
     * //    token = 503VmQsXRSu3W4PXqCFjnOXm6
     * //    productNum = 13247892 + 209648 + 451422 + 375418
     * //    errorPageNums = [[14989, 100129191244], [14962, 10095349057739], [34717, 100026063884], [34685, 100057196481], [7375, 100143403998], [21079, 100047181827], [14112, 100152593774]]
     * //[[34685, 100121845227], [21079, 100047714160]]
     * //[21079, 100098638097]
     */
    @Test
    public void jdPushBatchSku() {
        // 商品总数量
        int productNum = 0;
        // 错误的pageNum和对应的offset
        List<List<String>> errorPageNums = new ArrayList<>();
        // 调用京东推送信息接口获取数据
        String token = JdInterfaceUtils.accessToken();
        System.out.println("token = " + token);
        // 获取所有商品池编号
        List<CommodityPoolDTO> commodityPoolDTOS = JdInterfaceUtils.queryCommodityPool(token);
        if (!CollectionUtils.isEmpty(commodityPoolDTOS)) {
            for (CommodityPoolDTO commodityPoolDTO : commodityPoolDTOS) {
                Long offset = 0L;
                String pageNum = commodityPoolDTO.getPageNum();
                while (true) {
                    CommodityPoolSkuPageDTO poolSkuPageDTO = null;
                    try {
                        poolSkuPageDTO = JdInterfaceUtils.queryCommodityPoolSkuPage(token, pageNum, 1000, offset);
                    } catch (Exception e) {
                        // 出现异常记录下来跳过商品池继续执行
                        List<String> list = new ArrayList<>();
                        list.add(pageNum);
                        list.add(offset.toString());
                        errorPageNums.add(list);
                        break;
                    }
                    if (ObjectUtils.isEmpty(poolSkuPageDTO)) {
                        // 该商品池以无sku
                        break;
                    }
                    // 处理本次skuList
                    // 最大1000一条
                    List<Long> skus = poolSkuPageDTO.getSkus();
                    List<Long> list = skuVerify(new HashSet<>(skus));
                    if (!CollectionUtils.isEmpty(skus)) {
                        productNum += list.size();
                        // 发送mq消息新增商品
                        rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(list));
                    }
                    if (poolSkuPageDTO.getRemainPage() == 0) {
                        // 商品池已经查完
                        break;
                    }
                    offset = poolSkuPageDTO.getOffset();
                }
            }
        }
        System.out.println("token = " + token);
        System.out.println("productNum = " + productNum);
        System.out.println("errorPageNums = " + errorPageNums);
    }

    private List<Long> skuVerify(Set<Long> skus) {
        LambdaEsQueryWrapper<EsThirdPartyProduct> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.in(EsThirdPartyProduct::getWareId, skus);
        List<EsThirdPartyProduct> products = esThirdPartyProductMapper.selectList(wrapper);
        if (!CollectionUtils.isEmpty(products)) {
            Set<Long> set = products.stream().map(EsThirdPartyProduct::getWareId).map(Long::parseLong).collect(Collectors.toSet());
            if (!CollectionUtils.isEmpty(set)) {
                skus.removeAll(set);
            }
        }
        return new ArrayList<>(skus);
    }

    /**
     * 商品新增删除
     *
     * @param token
     * @param delMsgIdParams
     */
    public void jdPushMessageSix(String token, List<Long> delMsgIdParams) {
        // 获取新增、删除的商品
        // todo 考虑一次接口消息数据量是否过大，如果很大则需要换方式处理
        List<SixMessageDTO> sixMessage = JdInterfaceUtils.getSixMessage(token);
        if (!CollectionUtils.isEmpty(sixMessage)) {
            // 过滤出新增 和 删除的商品
            List<Long> addSkuIds = new ArrayList<>();
            List<Long> addMsgIds = new ArrayList<>();
            List<Long> delSkuIds = new ArrayList<>();
            List<Long> delMsgIds = new ArrayList<>();
            for (SixMessageDTO sixMessageDTO : sixMessage) {
                Integer state = sixMessageDTO.getResult().getState();
                // 添加
                if (1 == state) {
                    addSkuIds.add(sixMessageDTO.getResult().getSkuId());
                    addMsgIds.add(sixMessageDTO.getId());
                }
                // 删除
                if (2 == state) {
                    delSkuIds.add(sixMessageDTO.getResult().getSkuId());
                    delMsgIds.add(sixMessageDTO.getId());
                }
            }

            // 处理新增的商品
            if (!CollectionUtils.isEmpty(addSkuIds)) {
                int addSize = addSkuIds.size();
                // 每1000个组成一个mq消息
                if (addSize < MESSAGE_SIZE) {
                    // 发送消息添加商品
                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(addSkuIds));
                    log.warn("发送添加商品信息的数量:" + addSkuIds.size());
                    // 记录需要删除的消息
                    delMsgIdParams.addAll(addMsgIds);
                } else {
                    for (int i = 0; i < addSize / 1000; i++) {
                        // 起始索引
                        int startIndex = MESSAGE_SIZE * i;
                        // 结束索引
                        int endIndex = (MESSAGE_SIZE * i) + MESSAGE_SIZE;
                        // 切分子列表
                        List<Long> subList = addSkuIds.subList(startIndex, endIndex);
                        List<Long> subList1 = addMsgIds.subList(startIndex, endIndex);
                        // 发送消息添加商品
                        rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(subList));
                        log.warn("发送添加商品信息的数量:" + addSkuIds.size());
                        delMsgIdParams.addAll(subList1);
                    }
                }
            }
            // 处理删除的商品
            if (!CollectionUtils.isEmpty(delSkuIds)) {
                int delSize = delSkuIds.size();
                // 每1000个组成一个mq消息
                if (delSize < MESSAGE_SIZE) {
                    // 发送删除商品
                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.DEL_ROUTING_KEY, JSON.toJSONString(delSkuIds));
                    log.warn("发送删除商品信息的数量:" + delSize);
                    // 记录需要删除的消息
                    delMsgIdParams.addAll(delMsgIds);
                } else {
                    for (int i = 0; i < delSize / 1000; i++) {
                        // 起始索引
                        int startIndex = MESSAGE_SIZE * i;
                        // 结束索引
                        int endIndex = (MESSAGE_SIZE * i) + MESSAGE_SIZE;
                        // 切分子列表
                        List<Long> subList = delSkuIds.subList(startIndex, endIndex);
                        List<Long> subList1 = delMsgIds.subList(startIndex, endIndex);
                        // 发送消息删除商品
                        rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.DEL_ROUTING_KEY, JSON.toJSONString(subList));
                        log.warn("发送删除商品信息的数量:" + subList.size());
                        delMsgIdParams.addAll(subList1);
                    }
                }
            }
        }
    }

    @Test
    public void delAllMessage1() {
        String token = JdInterfaceUtils.accessToken();
        List<AllMessageDTO> allMessage = new ArrayList<>(100);
        while (true) {
            allMessage = JdInterfaceUtils.getAllMessage(token);
            if (CollectionUtils.isEmpty(allMessage)) {
                break;
            }
            String ids = allMessage.stream().map(AllMessageDTO::getId).map(String::valueOf).collect(Collectors.joining(","));
            allMessage.clear();
            // 调用接口删除推送信息
            JdInterfaceUtils.delMessage(token, ids);
            log.info("删除的消息：token：" + token + "ids：" + ids);
        }
    }

    @Test
    public void delAllMessage2() {
        String token = JdInterfaceUtils.accessToken();
        while (true) {
            try {
                List<AllMessageDTO> allMessage = JdInterfaceUtils.getAllMessage(token);
                if (CollectionUtils.isEmpty(allMessage)) {
                    break;
                }
                String ids = allMessage.stream().map(AllMessageDTO::getId).map(String::valueOf).collect(Collectors.joining(","));
                // 调用接口删除推送信息
                JdInterfaceUtils.delMessage(token, ids);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}