package com.cnpc.shop.xiyu.utils;

import cn.hutool.core.thread.ThreadUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.xiyu.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateFormatUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.List;

/**
 * 西域接口工具类
 */
@Slf4j
public class XyInterfaceUtils {

    /**
     * 编码规则
     */
    private static final String ENCODE = "UTF-8";

    private static final String DEV_BASE_URL = "https://sp-test4.ehsy.com";

    /**
     * 西域获取token接口
     */
    private static final String ACCESS_TOKEN_URL = "/accessToken";

    /**
     * 获取商品池编号
     */
    private static final String GET_PAGE_NUM = "/mall/getPageNum";

    /**
     * 5.2.2.获取池内商品编号
     */
    private static final String GET_SKU_BY_PAGE = "/mall/getSkuByPage";

    /**
     * 获取商品详情信息接口
     */
    private static final String PRODUCT_DETAIL_URL = "/mall/getDetail";

    /**
     * 5.2.5.获取所有图片信息
     */
    private static final String GET_SKU_IMAGE = "/mall/skuImage";

    /**
     * 查询商品上下架状态
     */
    private static final String QUERY_SHELF_STATUS = "/mall/skuState";

    /**
     * 批量查询商品价格
     */
    private static final String QUERY_COMMODITY_PRICES = "/mall/getSellPrice";

    /**
     * 西域推送信息接口
     */
    private static final String GET_MESSAGE_URL = "/mall/get";

    /**
     * 5.7.2.删除消息接口
     */
    private static final String DELETE_MESSAGE_URL = "/mall/delete";

    /**
     * 查询分类信息
     */
    private static final String GET_CATEGORY_URL = "/mall/getCategory";

    /**
     * 时间格式
     */
    private static final String TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 获取西域鉴权token
     *
     * @return token
     */
    public static String accessToken() {
        // 构建JSON请求体参数
        JSONObject params = new JSONObject();

        // 固定值 access_token
        String grantType = "access_token";
        params.put("grant_type", grantType);

        // 用户名
        String username = "planform_zsy";
        params.put("username", username);

        // 密码（新要求中直接使用明文，无需MD5加密）
        String password = "EHSY2026";
        params.put("password", password);

        // 当前时间 格式yyyy-MM-dd HH:mm:ss
        String timestamp = DateFormatUtils.format(System.currentTimeMillis(), TIME_FORMAT);
        params.put("timestamp", timestamp);

        // 对接账号
        String clientId = "planform_zsy";
        params.put("client_id", clientId);

        // 对接账号密钥
        String clientSecret = "XT5dry32pzZgtcZ3q2AOc66cZScUy2ck";
        params.put("client_secret", clientSecret);

        // 执行请求
        System.out.println("params = " + params);
        String rs = httpPost(DEV_BASE_URL + ACCESS_TOKEN_URL, params);

        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONObject result = (JSONObject) jsonObject.get("result");
            return result.get("access_token").toString();
        } else {
            throw new ValidateCodeException("获取token失败！返回信息：" + rs);
        }
    }

    /**
     * 5.2.1.获取商品池编号
     * 获取对接双方划定的商品池列表
     *
     * @param token 西域鉴权token
     * @return 商品池列表 包含商品池名称name、商品池编码page_num
     */
    public static List<CommodityPoolDTO> getPageNum(String token) {
        // 构建JSON请求体参数（接口要求只传token+timestamp）
        JSONObject params = new JSONObject();
        // 接口必填token
        params.put("token", token);
        // 当前时间 格式yyyy-MM-dd HH:mm:ss（接口示例包含此字段）
        String timestamp = DateFormatUtils.format(System.currentTimeMillis(), TIME_FORMAT);
        params.put("timestamp", timestamp);

        log.info("调用西域获取商品池编号接口，请求参数：{}", params);
        // 执行POST请求
        String rs = httpPost(DEV_BASE_URL + GET_PAGE_NUM, params);

        // 解析响应结果
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.getString("resultCode"))) {
            // 获取商品池数组
            JSONArray resultArray = jsonObject.getJSONArray("result");
            // 转换为DTO集合
            return JSONArray.parseArray(resultArray.toJSONString(), CommodityPoolDTO.class);
        } else {
            log.error("获取商品池编号失败，接口返回：{}", rs);
            throw new ValidateCodeException("获取商品池编号失败！返回信息：" + rs);
        }
    }

    /**
     * 5.2.2.获取池内商品编号
     * 通过池编码获取商品池内的SKU编码
     *
     * @param token   西域token
     * @param pageNum 池编码
     * @param pageNo  页码 从1开始
     * @return 池内SKU列表 + 总页数
     */
    public static CommodityPoolSkuPageDTO getSkuByPage(String token, String pageNum, Integer pageNo) {
        // 构建请求
        JSONObject params = new JSONObject();
        params.put("token", token);
        params.put("pageNum", pageNum);
        params.put("pageNo", pageNo);

        // 关键：域名 + 接口地址
        String url = DEV_BASE_URL + GET_SKU_BY_PAGE;

        log.info("调用获取池内商品接口：{}", url);
        String rs = httpPost(url, params);

        // 解析返回
        JSONObject json = JSONObject.parseObject(rs);
        if (json == null || !"0000".equals(json.getString("resultCode"))) {
            log.error("获取池商品失败：{}", rs);
            throw new ValidateCodeException("获取池内商品编号失败");
        }

        JSONObject result = json.getJSONObject("result");
        return JSONObject.parseObject(result.toJSONString(), CommodityPoolSkuPageDTO.class);
    }

//    /**
//     * 获取商品详情信息
//     *
//     * @param token token
//     * @param skuId 商品编号，只支持单个查询
//     */
//    public static ProductDetailDTO getProductDetail(String token, String skuId) {
//        Map<String, String> params = new HashMap<>(6);
//        // token
//        params.put("token", token);
//        // 商品编号，只支持单个查询
//        params.put("sku", skuId);
//        // 扩展字段
//        params.put("queryExts", "nappintroduction,nintroduction,wxintroduction,contractSkuExt,isFactoryShip,isEnergySaving,taxCode,LowestBuy,capacity,spuId,pName,isJDLogistics,taxInfo,ChinaCatalog,contractSkuPoolExt,productFeatures,seoModel,paramDetailJson,paramJson,wserve,isSelf,categoryAttrs,saleAttr,sizeDesc,preDays,entityPickUpCode");
//        // 执行请求
//        String rs = httpPost(PRODUCT_DETAIL_URL, params);
//        JSONObject jsonObject = JSONObject.parseObject(rs);
//        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
//            JSONObject result = (JSONObject) jsonObject.get("result");
//            return JSONObject.parseObject(result.toJSONString(), ProductDetailDTO.class);
//        } else {
//            throw new ValidateCodeException("获取商品详情信息失败！");
//        }
//    }

    /**
     * 5.2.3.获取商品详细信息
     * 通过sku编码查询sku的详细信息，包括商品名称、品牌、上下架状态、商品介绍等
     *
     * @param token 西域鉴权token
     * @param sku   商品编号
     * @return 商品详细信息
     */
    public static ProductDetailDTO getProductDetail(String token, String sku) {
        // 构建JSON请求体
        JSONObject params = new JSONObject();
        params.put("token", token);
        params.put("sku", sku);

        log.info("调用西域获取商品详细信息接口，请求参数：{}", params);
        // 执行请求
        String rs = httpPost(DEV_BASE_URL + PRODUCT_DETAIL_URL, params);

        // 解析响应
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.getString("resultCode"))) {
            JSONObject result = jsonObject.getJSONObject("result");
            return JSONObject.parseObject(result.toJSONString(), ProductDetailDTO.class);
        } else {
            log.error("获取商品详细信息失败，接口返回：{}", rs);
            throw new ValidateCodeException("获取商品详细信息失败！返回信息：" + rs);
        }
    }

    /**
     * 5.2.4.获取商品上下架状态
     * 通过sku编码查询该SKU当前的上下架状态
     *
     * @param token   西域鉴权token
     * @param skuList 商品编号列表（支持批量）
     * @return 商品上下架状态列表
     */
    public static List<SkuStateDTO> getSkuState(String token, List<String> skuList) {
        // 构建JSON请求体
        JSONObject params = new JSONObject();
        params.put("token", token);
        params.put("sku", skuList); // 接口接收数组类型

        log.info("调用西域获取商品上下架状态接口，请求参数：{}", params);
        // 执行请求
        String rs = httpPost(DEV_BASE_URL + QUERY_SHELF_STATUS, params);

        // 解析响应
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.getString("resultCode"))) {
            JSONArray resultArray = jsonObject.getJSONArray("result");
            return JSONArray.parseArray(resultArray.toJSONString(), SkuStateDTO.class);
        } else {
            log.error("获取商品上下架状态失败，接口返回：{}", rs);
            throw new ValidateCodeException("获取商品上下架状态失败！返回信息：" + rs);
        }
    }

    //    /**
//     * 批量查询商品图片
//     * @param token token
//     * @param skus 商品编号，支持批量，以“,”（半角）分隔  (最高支持100个商品)
//     * @return
//     */
//    public static Map<String, List<ProductImageDTO>> batchQueryProductImages(String token, String skus) {
//        Map<String, String> params = new HashMap<>(6);
//        // token
//        params.put("token", token);
//        // 商品编号，支持批量，以“,”（半角）分隔  (最高支持100个商品)
//        params.put("sku", skus);
//        // 执行请求
//        String rs = httpPost(QUERY_PRODUCT_IMAGE, params);
//        JSONObject jsonObject = JSONObject.parseObject(rs);
//        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
//            JSONObject result = (JSONObject) jsonObject.get("result");
//            return convertJsonObjectToMap(result);
//        } else {
//            throw new ValidateCodeException("获取批量查询商品图片失败！");
//        }
//    }

    /**
     * 5.2.5.获取所有图片信息
     * 通过sku编码查询该sku的所有图片信息
     *
     * @param token   西域鉴权token
     * @param skuList 商品编号列表（支持批量）
     * @return 商品图片信息列表
     */
    public static List<SkuImageDTO> getSkuImage(String token, List<String> skuList) {
        // 构建JSON请求体
        JSONObject params = new JSONObject();
        params.put("token", token);
        params.put("sku", skuList); // 接口接收数组

        log.info("调用西域获取所有图片信息接口，请求参数：{}", params);
        // 执行请求
        String rs = httpPost(DEV_BASE_URL + GET_SKU_IMAGE, params);

        // 解析响应
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.getString("resultCode"))) {
            JSONArray resultArray = jsonObject.getJSONArray("result");
            return JSONArray.parseArray(resultArray.toJSONString(), SkuImageDTO.class);
        } else {
            log.error("获取商品图片信息失败，接口返回：{}", rs);
            throw new ValidateCodeException("获取商品图片信息失败！返回信息：" + rs);
        }
    }


//    /**
//     * 批量查询商品售卖价。查询在客户商品池中的商品价格
//     *
//     * @param token token
//     * @param skus  商品编号，支持批量，以“,”（半角）分隔  (最高支持100个商品)
//     */
//    public static List<CommodityPriceDTO> queryCommodityPrices(String token, String skus) {
//        Map<String, String> params = new HashMap<>(6);
//        // token
//        params.put("token", token);
//        // 商品编号
//        params.put("sku", skus);
//        // 执行请求
//        String rs = httpPost(QUERY_COMMODITY_PRICES, params);
//        JSONObject jsonObject = JSONObject.parseObject(rs);
//        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
//            JSONArray result = (JSONArray) jsonObject.get("result");
//            return JSONArray.parseArray(result.toJSONString(), CommodityPriceDTO.class);
//        } else {
//            throw new ValidateCodeException("批量查询商品售卖价。查询在客户商品池中的商品价格失败！");
//        }
//    }

    /**
     * 5.2.7.批量查询商品价格
     * 根据sku编码批量查询西域电商价和协议价
     * 不在商品池中的SKU不返回
     * 价格为null或<0表示暂无报价
     *
     * @param token   西域鉴权token
     * @param skuList 商品编号列表（支持批量）
     * @return 商品价格列表
     */
    public static List<CommodityPriceDTO> getSellPrice(String token, List<String> skuList) {
        // 构建JSON请求体
        JSONObject params = new JSONObject();
        params.put("token", token);
        params.put("sku", skuList); // 接口接收数组类型

        log.info("调用西域批量查询商品价格接口，请求参数：{}", params);
        // 执行请求
        String rs = httpPost(DEV_BASE_URL + QUERY_COMMODITY_PRICES, params);

        // 解析响应
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.getString("resultCode"))) {
            JSONArray resultArray = jsonObject.getJSONArray("result");
            return JSONArray.parseArray(resultArray.toJSONString(), CommodityPriceDTO.class);
        } else {
            log.error("批量查询商品价格失败，接口返回：{}", rs);
            throw new ValidateCodeException("批量查询商品价格失败！返回信息：" + rs);
        }
    }

//    /**
//     * 查询商品的在主站商城上下架状态
//     *
//     * @param token token
//     * @param skus  商品编号，支持批量，以“,”（半角）分隔  (最高支持100个商品)
//     */
//    public static List<ShelfStatusDTO> queryShelfStatus(String token, String skus) {
//        Map<String, String> params = new HashMap<>(6);
//        // token
//        params.put("token", token);
//        // 商品编号
//        params.put("sku", skus);
//        // 执行请求
//        String rs = httpPost(QUERY_SHELF_STATUS, params);
//        JSONObject jsonObject = JSONObject.parseObject(rs);
//        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
//            JSONArray result = (JSONArray) jsonObject.get("result");
//            return JSONArray.parseArray(result.toJSONString(), ShelfStatusDTO.class);
//        } else {
//            throw new ValidateCodeException("查询商品的在主站商城上下架状态失败！");
//        }
//    }


//    /**
//     * 16:获取西域推送信息
//     *
//     * @param token token
//     * @return 结果
//     */
//    public static List<AllMessageDTO> getAllMessage(String token) {
//        Map<String, String> params = new HashMap<>(6);
//        // token
//        params.put("token", token);
//        // type:推送类型。支持多个组合，英文逗号间隔。例如1,2,3。 6:商品池内商品添加、删除消息;16:商品信息变更。
//        params.put("type", "2,4,6,16,48");
//        // 执行请求
//        String rs = httpPost(GET_MESSAGE_URL, params);
//        JSONObject jsonObject = JSONObject.parseObject(rs);
//        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
//            JSONArray result = (JSONArray) jsonObject.get("result");
//            return JSONArray.parseArray(result.toJSONString(), AllMessageDTO.class);
//        } else {
//            throw new ValidateCodeException("获取获取西域推送信息失败！");
//        }
//    }

    /**
     * 5.7.1.获取推送消息接口
     * 获取商品、价格、订单、发票、售后等变更消息
     *
     * @param token 西域鉴权token
     * @return 推送消息列表
     */
    public static List<MessageDTO> getAllMessage(String token) {
        JSONObject params = new JSONObject();
        params.put("token", token);
        params.put("type", "2,4,6,16");

        String rs = httpPost(DEV_BASE_URL + GET_MESSAGE_URL, params);

        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.getString("resultCode"))) {
            JSONArray resultArray = jsonObject.getJSONArray("result");
            return JSONArray.parseArray(resultArray.toJSONString(), MessageDTO.class);
        } else {
            log.error("获取推送消息失败，返回：{}", rs);
            throw new ValidateCodeException("获取推送消息失败！返回信息：" + rs);
        }
    }

    /**
     * 2:获取西域信息推送信息中的商品池内:商品价格变更
     *
     * @param token token
     * @return 结果
     */
    public static List<TwoMessageDTO> getTwoMessage(String token) {
        JSONObject params = new JSONObject();
        params.put("token", token);
        params.put("type", "2");

        log.info("调用西域获取推送消息接口，type：2(商品价格变更)");
        String rs = httpPost(DEV_BASE_URL + GET_MESSAGE_URL, params);

        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), TwoMessageDTO.class);
        } else {
            throw new ValidateCodeException("获取推送信息中的商品池内:商品价格变更失败！");
        }
    }

    /**
     * 4:获取西域信息推送信息中的商品池内商品上下架变更消息
     *
     * @param token token
     * @return 结果
     */
    public static List<FourMessageDTO> getFourMessage(String token) {
        JSONObject params = new JSONObject();
        params.put("token", token);
        params.put("type", "4");

        log.info("调用西域获取推送消息接口，type：4(商品上下架变更)");
        String rs = httpPost(DEV_BASE_URL + GET_MESSAGE_URL, params);

        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), FourMessageDTO.class);
        } else {
            throw new ValidateCodeException("获取推送信息中的商品池内:商品上下架变更失败！");
        }
    }

    /**
     * 6:获取西域信息推送信息中的商品池内商品添加、删除消息消息
     *
     * @param token token
     * @return 结果
     */
    public static List<SixMessageDTO> getSixMessage(String token) {
        JSONObject params = new JSONObject();
        params.put("token", token);
        params.put("type", "6");

        log.info("调用西域获取推送消息接口，type：6(池内商品添加、删除变更)");
        String rs = httpPost(DEV_BASE_URL + GET_MESSAGE_URL, params);

        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), SixMessageDTO.class);
        } else {
            throw new ValidateCodeException("获取推送信息中的商品池内:商品添加、删除变更失败！");
        }
    }

    /**
     * 16:获取西域信息推送信息中的商品介绍及规格参数变更
     *
     * @param token token
     * @return 结果
     */
    public static List<SixteenMessageDTO> getSixteenMessage(String token) {
        JSONObject params = new JSONObject();
        params.put("token", token);
        params.put("type", "16");

        log.info("调用西域获取推送消息接口，type：16(商品介绍及规格参数变更)");
        String rs = httpPost(DEV_BASE_URL + GET_MESSAGE_URL, params);

        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), SixteenMessageDTO.class);
        } else {
            throw new ValidateCodeException("获取推送信息中的商品信息变更失败！");
        }
    }

//    /**
//     * 根据推送id，删除推送信息接口
//     *
//     * @param token token
//     * @param ids   getMessage中获取的id，支持批量删除，英文逗号间隔，最大100个
//     */
//    public static void delMessage(String token, String ids) {
//        Map<String, String> params = new HashMap<>(6);
//        // token
//        params.put("token", token);
//        // https://bizapi.jd.com/api/message/get 中获取的id，支持批量删除，英文逗号间隔，最大100个
//        params.put("id", ids);
//        // 执行请求
//        String rs = httpPost(DEL_MESSAGE_URL, params);
//        JSONObject jsonObject = JSONObject.parseObject(rs);
//        if (null == jsonObject || !"0000".equals(jsonObject.get("resultCode"))) {
//            throw new ValidateCodeException("删除推送信息接口失败：" + (jsonObject == null ? "" : jsonObject.toJSONString()));
//        }
//    }

    /**
     * 5.7.2.删除消息接口
     * 处理完推送消息后调用，删除已读消息
     *
     * @param token 西域token
     * @param id    推送消息ID 500
     * @return true=删除成功
     */
    public static boolean deleteMessage(String token, String id) {
        JSONObject params = new JSONObject();
        params.put("token", token);
        params.put("id", id);

        log.info("调用西域删除消息接口，消息ID：{}", id);
        String rs = httpPost(DEV_BASE_URL + DELETE_MESSAGE_URL, params);

        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (jsonObject == null) {
            throw new ValidateCodeException("删除消息失败，接口返回空");
        }

        String code = jsonObject.getString("resultCode");
        boolean success = jsonObject.getBooleanValue("success");
        boolean result = jsonObject.getBooleanValue("result");

        if ("0000".equals(code) && success && result) {
            log.info("消息{}删除成功", id);
            return true;
        } else {
            String msg = jsonObject.getString("resultMessage");
            log.error("消息{}删除失败，原因：{}", id, msg);
            throw new ValidateCodeException("删除消息失败：" + msg);
        }
    }

//    /**
//     * 获得商品评价，默认展示：平均分（总星数）、好评率、中评率、差评率
//     * @param token token
//     * @param sku
//     * @return
//     */
//    public static List<ProductEvaluateDTO> queryCommentEvaluation(String token, String sku) {
//        Map<String, String> params = new HashMap<>(6);
//        // token
//        params.put("token", token);
//        // sku
//        params.put("sku", sku);
//        // 执行请求
//        String rs = httpPost(QUERY_COMMENT_EVALUATION, params);
//        JSONObject jsonObject = JSONObject.parseObject(rs);
//        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
//            JSONArray result = (JSONArray) jsonObject.get("result");
//            return JSONArray.parseArray(result.toJSONString(), ProductEvaluateDTO.class);
//        } else {
//            throw new ValidateCodeException("获取token失败！");
//        }
//    }
//
//
//    public static Map<String, List<ProductImageDTO>> convertJsonObjectToMap(JSONObject jsonObject) {
//        Map<String, List<ProductImageDTO>> resultMap = new HashMap<>();
//        // 遍历JSONObject中的键值对
//        for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
//            String key = entry.getKey();
//            Object value = entry.getValue();
//            // 如果值是JSONArray类型，进行转换
//            if (value instanceof JSONArray) {
//                JSONArray jsonArray = (JSONArray) value;
//                List<ProductImageDTO> productImageDTOList = new ArrayList<>();
//
//                // 遍历JSONArray，将每个元素转换为ProductImageDTO并添加到列表
//                for (int i = 0; i < jsonArray.size(); i++) {
//                    JSONObject imageObject = jsonArray.getJSONObject(i);
//                    ProductImageDTO productImageDTO = JSONObject.parseObject(imageObject.toJSONString(), ProductImageDTO.class);
//                    productImageDTOList.add(productImageDTO);
//                }
//                resultMap.put(key, productImageDTOList);
//            }
//        }
//        return resultMap;
//    }

//    ------------------------------------------------------------------------------------------------------------------
//    /**
//     * 查询所有商品池编号
//     *
//     * @param token token
//     * @return 结果
//     */
//    public static List<CommodityPoolDTO> queryCommodityPool(String token) {
//        Map<String, String> params = new HashMap<>(6);
//        // token
//        params.put("token", token);
//        // 执行请求
//        String rs = httpPost(QUERY_COMMODITY_POOL, params);
//        JSONObject jsonObject = JSONObject.parseObject(rs);
//        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
//            JSONArray result = (JSONArray) jsonObject.get("result");
//            return JSONArray.parseArray(result.toJSONString(), CommodityPoolDTO.class);
//        } else {
//            throw new ValidateCodeException("获取商品池编号失败！");
//        }
//    }
//
//    /**
//     * 查询单个商品池下的商品列表
//     *
//     * @param token token
//     * @return 结果
//     */
//    public static CommodityPoolSkuPageDTO queryCommodityPoolSkuPage(String token, String pageNum, Integer pageSize, Long offset) {
//        Map<String, String> params = new HashMap<>(6);
//        // token
//        params.put("token", token);
//        // 商品池编码
//        params.put("pageNum", pageNum);
//        // 每页大小，默认20，最大1000。建议 50 ~200
//        params.put("pageSize", String.valueOf(pageSize));
//        // 偏移量，池id的首次查询传0，相同池id的后续请求赋值为上一次查询返回的偏移量
//        params.put("offset", String.valueOf(offset));
//        // 执行请求
//        String rs = httpPost(QUERY_COMMODITY_POOL_SKU, params);
//        JSONObject jsonObject = JSONObject.parseObject(rs);
//        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
//            JSONObject result = (JSONObject) jsonObject.get("result");
//            return JSONObject.parseObject(result.toJSONString(), CommodityPoolSkuPageDTO.class);
//        } else {
//            // 商品池内数据为空
//            return null;
//        }
//    }

    /**
     * 根据分类id查询对应分类信息（支持批量）
     * 请求体格式：
     * {
     * "categoryIdList": [8,44,16006,50487],
     * "token": "2b6ec1fd-0116-4f12-89e7-1c4b6d36b8d8"
     * }
     *
     * @param token          鉴权token
     * @param categoryIdList 分类ID列表
     * @return 分类信息列表
     */
    public static List<CategoryDTO> getCategoryInfo(String token, List<String> categoryIdList) {
        // 构建请求参数
        JSONObject params = new JSONObject();
        params.put("categoryIdList", categoryIdList);
        params.put("token", token);

        log.info("调用西域根据分类ID查询分类信息接口，请求参数：{}", params);
        // 执行请求
        String rs = httpPost(DEV_BASE_URL + GET_CATEGORY_URL, params);

        // 解析响应
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.getString("resultCode"))) {
            JSONArray resultArray = jsonObject.getJSONArray("result");
            return JSONArray.parseArray(resultArray.toJSONString(), CategoryDTO.class);
        } else {
            log.error("根据分类id查询对应分类信息失败，接口返回：{}", rs);
            throw new ValidateCodeException("根据分类id查询对应分类信息失败！返回信息：" + rs);
        }
    }

//    /**
//     * 执行HttpPost请求
//     *
//     * @param url    请求路径
//     * @param params 参数
//     * @return 结果
//     */
//    private static String httpPost(String url, JSONObject params) {
//        // 开发环境使用代理：创建代理服务器地址对象
//        HttpHost proxy = new HttpHost("proxy6.bj.petrochina", 8080);
//        // 创建请求配置，设置代理
//        RequestConfig config = RequestConfig.custom()
//                .setProxy(proxy)
//                .setConnectTimeout(5000)  // 添加连接超时
//                .setSocketTimeout(10000)   // 添加读取超时
//                .build();
//
//        CloseableHttpClient httpClient = HttpClients.custom()
//                .setDefaultRequestConfig(config)
//                .build();
//
//        // 生产环境，无需使用代理（取消注释即可切换）
//        // CloseableHttpClient httpClient = HttpClients.createDefault();
//
//        HttpPost httpPost = new HttpPost(url);
//        CloseableHttpResponse response = null;
//        String result = null;
//
//        try {
//            // 设置JSON请求体
//            StringEntity entity = new StringEntity(params.toString(), "UTF-8");
//            entity.setContentType("application/json");
//            httpPost.setEntity(entity);
//
//            // 设置请求头
//            httpPost.setHeader("Content-Type", "application/json;charset=UTF-8");
//            httpPost.setHeader("Accept", "application/json");
//
//            // 执行请求
//            response = httpClient.execute(httpPost);
//            HttpEntity responseEntity = response.getEntity();
//
//            if (null != responseEntity) {
//                result = EntityUtils.toString(responseEntity, ContentType.getOrDefault(responseEntity).getCharset());
//                EntityUtils.consume(responseEntity);
//            }
//
//            // 打印响应状态码，便于调试
//            System.out.println("响应状态码: " + response.getStatusLine().getStatusCode());
//
//        } catch (IOException e) {
//            log.error("HTTP请求异常", e);
//            throw new RuntimeException("调用接口失败：" + e.getMessage(), e);
//        } finally {
//            try {
//                if (response != null) {
//                    response.close();
//                }
//                if (httpClient != null) {
//                    httpClient.close();
//                }
//            } catch (IOException e) {
//                log.error("关闭HTTP连接异常", e);
//            }
//            httpPost.releaseConnection();
//        }
//        return result;
//    }

    private static String httpPost(String url, JSONObject params) {
        // 第一次
        try {
            return doHttpPost(url, params);
        } catch (Exception e) {
            log.warn("【第一次调用失败】{}，500ms后重试", url);
            ThreadUtil.sleep(500);

            // 第二次
            try {
                return doHttpPost(url, params);
            } catch (Exception e1) {
                log.warn("【第二次调用失败】{}，2000ms后重试", url);
                ThreadUtil.sleep(2000);

                // 第三次
                try {
                    return doHttpPost(url, params);
                } catch (Exception e2) {
                    log.error("【三次调用全部失败】{}", url, e2);
                    throw e2;
                }
            }
        }
    }

    /**
     * 真正执行请求的方法
     */
    private static String doHttpPost(String url, JSONObject params) {
        HttpHost proxy = new HttpHost("proxy6.bj.petrochina", 8080);
        RequestConfig config = RequestConfig.custom()
                .setProxy(proxy)
                .setConnectTimeout(5000)
                .setSocketTimeout(10000)
                .build();

        try (CloseableHttpClient httpClient = HttpClients.custom().setDefaultRequestConfig(config).build()) {
            HttpPost httpPost = new HttpPost(url);
            StringEntity entity = new StringEntity(params.toString(), "UTF-8");
            entity.setContentType("application/json");
            httpPost.setEntity(entity);
            httpPost.setHeader("Content-Type", "application/json;charset=UTF-8");
            httpPost.setHeader("Accept", "application/json");

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                HttpEntity responseEntity = response.getEntity();
                if (responseEntity == null) return null;
                String result = EntityUtils.toString(responseEntity, ContentType.getOrDefault(responseEntity).getCharset());
                EntityUtils.consume(responseEntity);
                return result;
            }
        } catch (IOException e) {
            throw new RuntimeException("接口请求异常：" + e.getMessage(), e);
        }
    }
}
