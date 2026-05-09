import com.alibaba.fastjson.JSON;
import com.cnpc.shop.xiyu.ShopXiyuApplication;
import com.cnpc.shop.xiyu.constant.MqConstant;
import com.cnpc.shop.xiyu.dto.*;
import com.cnpc.shop.xiyu.entity.EsXyProduct;
import com.cnpc.shop.xiyu.mapper.EsXyProductMapper;
import com.cnpc.shop.xiyu.utils.XyInterfaceUtils;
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

/**
 * @author liu2Yuan
 * @date 2025/6/10 16:49
 * @description: token获取测试
 */
@AutoConfigureMockMvc
@SpringBootTest(classes = {ShopXiyuApplication.class})
public class TokenTest {

    @Autowired
    public RabbitTemplate rabbitTemplate;

    @Autowired
    public EsXyProductMapper esXyProductMapper;

    @Test
    public void indexText() {
        Boolean index = esXyProductMapper.createIndex();
        System.out.println("index = " + index);
    }

    @Test
    public void interfaceTest() {
        String token = XyInterfaceUtils.accessToken();
        System.out.println("token = " + token);

        List<CommodityPoolDTO> pageNum = XyInterfaceUtils.getPageNum(token);
        System.out.println("pageNum = " + pageNum);

        ProductDetailDTO productDetail = XyInterfaceUtils.getProductDetail(token, "MAD480");
        System.out.println("productDetail = " + productDetail);

        List<SkuStateDTO> skuState = XyInterfaceUtils.getSkuState(token, new ArrayList<String>() {{
            add("MAD480");
        }});
        System.out.println("skuState = " + skuState);

        List<SkuImageDTO> skuImage = XyInterfaceUtils.getSkuImage(token, new ArrayList<String>() {{
            add("MAD480");
        }});
        System.out.println("skuImage = " + skuImage);

        List<CommodityPriceDTO> sellPrice = XyInterfaceUtils.getSellPrice(token, new ArrayList<String>() {{
            add("MAD480");
        }});
        System.out.println("sellPrice = " + sellPrice);

        List<MessageDTO> message = XyInterfaceUtils.getAllMessage(token);
        System.out.println("message = " + message);

        List<TwoMessageDTO> twoMessage = XyInterfaceUtils.getTwoMessage(token);
        System.out.println("twoMessage = " + twoMessage);

        List<FourMessageDTO> fourMessage = XyInterfaceUtils.getFourMessage(token);
        System.out.println("fourMessage = " + fourMessage);

        List<SixMessageDTO> sixMessage = XyInterfaceUtils.getSixMessage(token);
        System.out.println("sixMessage = " + sixMessage);

        List<SixteenMessageDTO> sixteenMessage = XyInterfaceUtils.getSixteenMessage(token);
        System.out.println("sixteenMessage = " + sixteenMessage);

        CommodityPoolSkuPageDTO skuByPage = XyInterfaceUtils.getSkuByPage(token, "2", 2);
        System.out.println("skuByPage = " + skuByPage);

        List<String> catIds = new ArrayList<>();
        catIds.add("8");
        catIds.add("44");
        catIds.add("16006");
        catIds.add("50487");
        List<CategoryDTO> categoryInfo = XyInterfaceUtils.getCategoryInfo(token, catIds);
        System.out.println("categoryInfo = " + categoryInfo);
    }

    /**
     * 消息生产者
     * 先执行它
     * //    token = 503VmQsXRSu3W4PXqCFjnOXm6
     * //    productNum = 13247892 + 209648 + 451422 + 375418
     * //    errorPageNums = [[14989, 100129191244], [14962, 10095349057739], [34717, 100026063884], [34685, 100057196481], [7375, 100143403998], [21079, 100047181827], [14112, 100152593774]]
     * //[[34685, 100121845227], [21079, 100047714160]]
     * //[21079, 100098638097]
     */
    @Test
    public void xyPushBatchSku() {
        // 商品总数量
        int productNum = 0;
        // 错误的pageNum和对应的offset
        List<List<String>> errorPageNums = new ArrayList<>();
        // 调用京东推送信息接口获取数据
        String token = XyInterfaceUtils.accessToken();
        System.out.println("token = " + token);
        // 获取所有商品池编号
        List<CommodityPoolDTO> commodityPoolDTOS = XyInterfaceUtils.getPageNum(token);
        if (!CollectionUtils.isEmpty(commodityPoolDTOS)) {
            for (CommodityPoolDTO commodityPoolDTO : commodityPoolDTOS) {
                Integer pageNo = 1;
                String pageNum = commodityPoolDTO.getPageNum();
                while (true) {
                    CommodityPoolSkuPageDTO poolSkuPageDTO;
                    try {
                        poolSkuPageDTO = XyInterfaceUtils.getSkuByPage(token, pageNum, pageNo);
                    } catch (Exception e) {
                        // 出现异常记录下来跳过商品池继续执行
                        List<String> list = new ArrayList<>();
                        list.add(pageNum);
                        list.add(pageNo.toString());
                        errorPageNums.add(list);
                        break;
                    }
                    if (ObjectUtils.isEmpty(poolSkuPageDTO)) {
                        // 该商品池以无sku
                        break;
                    }
                    // 处理本次skuList
                    List<String> skus = poolSkuPageDTO.getSkuIds();
                    List<String> list = skuVerify(new HashSet<>(skus));
                    if (!CollectionUtils.isEmpty(skus)) {
                        productNum += list.size();
                        // 发送mq消息新增商品
                        rabbitTemplate.convertAndSend(MqConstant.GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(list));
                    }
                    if (pageNo >= poolSkuPageDTO.getPageCount()) {
                        // 商品池已经查完
                        break;
                    }
                    pageNo++;
                }
            }
        }
        System.out.println("token = " + token);
        System.out.println("productNum = " + productNum);
        System.out.println("errorPageNums = " + errorPageNums);
    }


//    /**
//     * 将 errorPageNums 的二元组：第一项放到String [] pageNums中，第二项放到Long [] offsets中。注意索引顺序一定要一一对应匹配。然后再执行，如果errorPageNums还有数据，重复这个操作直到errorPageNums为空
//     * * //    token = 503VmQsXRSu3W4PXqCFjnOXm6
//     * * //    productNum = 13247892 + 209648 + 451422 + 375418
//     * * //    errorPageNums = [[14989, 100129191244], [14962, 10095349057739], [34717, 100026063884], [34685, 100057196481], [7375, 100143403998], [21079, 100047181827], [14112, 100152593774]]
//     * * //[[34685, 100121845227], [21079, 100047714160]]
//     * * //[21079, 100098638097]
//     */
//    @Test
//    public void xyPushBatchSku1() {
//        // 商品总数量
//        int productNum = 0;
//        // 错误的pageNum和对应的offset
//        // 调用京东推送信息接口获取数据
//        String token = XyInterfaceUtils.accessToken();
//        List<List<String>> errorPageNums = new ArrayList<>();
//        // 获取所有商品池编号
//        String[] pageNums = {"14095", "34854", "14136", "15817", "14105", "14135", "34685", "13117", "18581", "4839", "14131", "16779", "14988", "15666",
//                "14104", "15828", "5010", "14117", "34271", "4837", "1047", "21079", "35802", "14109", "15661", "6199", "38129", "9918", "15937", "1473", "30560"};
//        Long[] offsets = {100116300574L, 100132226950L, 100050637249L, 10078911551023L, 100130589596L, 100040416849L, 100141956123L, 100150342522L, 100105335219L,
//                100101149953L, 100104980501L, 100105297741L, 100026714191L, 0L, 100023743418L, 100037774569L, 100078180283L, 100011329051L, 100035504247L, 100112788418L,
//                100108326950L, 100121910602L, 100066822018L, 100107361612L, 100039813675L, 100130291583L, 100071513952L, 100124433877L, 0L, 100125720855L, 100063652589L
//        };
//
//        for (int i = 0; i < pageNums.length; i++) {
//            String pageNum = pageNums[i];
//            Long offset = offsets[i];
//            while (true) {
//                CommodityPoolSkuPageDTO poolSkuPageDTO = null;
//                try {
//                    poolSkuPageDTO = XyInterfaceUtils.queryCommodityPoolSkuPage(token, pageNum, 1000, offset);
//                } catch (Exception e) {
//                    // 出现异常记录下来跳过商品池继续执行
//                    List<String> list = new ArrayList<>();
//                    list.add(pageNum);
//                    list.add(offset.toString());
//                    errorPageNums.add(list);
//                    break;
//                }
//                if (ObjectUtils.isEmpty(poolSkuPageDTO)) {
//                    // 该商品池以无sku
//                    break;
//                }
//                // 处理本次skuList
//                // 最大1000一条
//                List<Long> skus = poolSkuPageDTO.getSkus();
//                if (!CollectionUtils.isEmpty(skus)) {
//                    productNum += skus.size();
//                    // 发送mq消息新增商品
//                    rabbitTemplate.convertAndSend(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_ROUTING_KEY, JSON.toJSONString(skus));
//                }
//                if (poolSkuPageDTO.getRemainPage() == 0) {
//                    // 商品池已经查完
//                    break;
//                }
//                offset = poolSkuPageDTO.getOffset();
//            }
//        }
//
//        System.out.println("token = " + token);
//        System.out.println("productNum = " + productNum);
//        System.out.println("errorPageNums = " + errorPageNums);
//    }


//    /**
//     * 失败消息重试
//     */
//    @Test
//    public void errorMsgRetry() {
//        List<MqRecord> mqRecordList = mqRecordMapper.selectList(Wrappers.<MqRecord>lambdaQuery()
//                .in(MqRecord::getState, "失败", "处理中")
//        );
//        for (MqRecord mqRecord : mqRecordList) {
//            rabbitTemplate.convertAndSend(mqRecord.getExchange(), mqRecord.getRoutingKey(), mqRecord.getMessage());
//        }
//    }

    private List<String> skuVerify(Set<String> skus) {
        LambdaEsQueryWrapper<EsXyProduct> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.in(EsXyProduct::getWareId, skus);
        List<EsXyProduct> products = esXyProductMapper.selectList(wrapper);
        if (!CollectionUtils.isEmpty(products)) {
            Set<String> set = products.stream().map(EsXyProduct::getWareId).collect(Collectors.toSet());
            if (!CollectionUtils.isEmpty(set)) {
                skus.removeAll(set);
            }
        }
        return new ArrayList<>(skus);
    }

//    /**
//     * 清空消息
//     */
//    @Test
//    public void delAllMessage() {
//        String token = XyInterfaceUtils.accessToken();
//        List<MessageDTO> allMessage;
//        while (true) {
//            allMessage = XyInterfaceUtils.getAllMessage(token);
//            if (CollectionUtils.isEmpty(allMessage)) {
//                break;
//            }
//            String ids = allMessage.stream().map(MessageDTO::getId).map(String::valueOf).collect(Collectors.joining(","));
//            allMessage.clear();
//            // 调用接口删除推送信息
//            boolean b = XyInterfaceUtils.deleteMessage(token, ids);
//            System.out.println("删除的消息：token：" + token + "ids：" + ids);
//        }
//    }
}