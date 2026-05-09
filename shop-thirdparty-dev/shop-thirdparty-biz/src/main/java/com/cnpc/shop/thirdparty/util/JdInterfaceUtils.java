package com.cnpc.shop.thirdparty.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.thirdparty.api.dto.jd.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateFormatUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 京东接口工具类
 */
@Slf4j
public class JdInterfaceUtils {

    /**
     * 编码规则
     */
    private static final String ENCODE = "UTF-8";

    /**
     * 京东获取token接口
     */
    private static final String ACCESS_TOKEN_URL = "https://bizapi.jd.com/oauth2/access_token";

    /**
     * 京东推送信息接口
     */
    private static final String GET_MESSAGE_URL = "https://bizapi.jd.com/api/message/get";

    /**
     * 京东删除推送信息接口
     */
    private static final String DEL_MESSAGE_URL = "https://bizapi.jd.com/api/message/del";

    /**
     * 获取商品详情信息接口
     */
    private static final String PRODUCT_DETAIL_URL = "https://bizapi.jd.com/api/product/getDetail";

    /**
     * 根据分类id查询对应分类信息
     */
    private static final String GET_CATEGORY_URL = "https://bizapi.jd.com/api/product/getCategory";

    /**
     * 下单前商品校验
     */
    private static final String CHECK_GOODS_URL = "https://bizapi.jd.com/api/stock/checkSkuSaleStateAndStock";

    /**
     * 验证商品可售性
     */
    private static final String VERIFY_PRODUCT_URL = "https://bizapi.jd.com/api/product/check";

    /**
     * 查询商品上下架状态
     */
    private static final String QUERY_SHELF_STATUS = "https://bizapi.jd.com/api/product/skuState";

    /**
     * 批量查询商品售卖价
     */
    private static final String QUERY_COMMODITY_PRICES = "https://bizapi.jd.com/api/price/getSellPrice";

    /**
     * 查询所有商品池编号
     */
    private static final String QUERY_COMMODITY_POOL = "https://bizapi.jd.com/api/product/getPageNum";

    /**
     * 查询单个商品池下的商品列表
     */
    private static final String QUERY_COMMODITY_POOL_SKU = "https://bizapi.jd.com/api/product/querySkuByPage";

    /**
     * 查询商品图片
     */
    private static final String QUERY_PRODUCT_IMAGE = "https://bizapi.jd.com/api/product/skuImage";

    /**
     * 获得商品评价
     */
    private static final String QUERY_COMMENT_EVALUATION = "https://bizapi.jd.com/api/product/getCommentSummarys";

    /**
     * 时间格式
     */
    private static final String TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 获取京东鉴权token
     *
     * @return token
     */
    public static String accessToken() {
        Map<String, String> params = new HashMap<>(6);
        // 固定值 access_token
        String grantType = "access_token";
        params.put("grant_type", grantType);
        // 用户名
        String username = "中油物采数据对接";
        params.put("username", username);
        // 加密后的密码
        String password = getMD5Str("qwe32100");
        params.put("password", password);
        // 当前时间 格式yyyy-MM-dd HH:mm:ss
        String timestamp = DateFormatUtils.format(System.currentTimeMillis(), TIME_FORMAT);
        params.put("timestamp", timestamp);
        // 对接账号
        String clientId = "IvSUiBjMSfHTBI5WwwYv";
        params.put("client_id", clientId);
        // 对接账号密钥
        String clientSecret = "PmtxO23k32QCbhH0nVqr";
        // 认证标识
        String sign = clientSecret + timestamp + clientId + username + password + grantType + clientSecret;
        System.out.println("加密前的sign=" + sign);
        sign = getMD5Str(sign).toUpperCase();
        params.put("sign", sign);
        System.out.println("加密后的sign=" + sign);
        // 执行请求
        System.out.println("params = " + params);
        String rs = httpPost(ACCESS_TOKEN_URL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONObject result = (JSONObject) jsonObject.get("result");
            return result.get("access_token").toString();
        } else {
            throw new ValidateCodeException("获取token失败！");
        }
    }

    /**
     * 获得商品评价，默认展示：平均分（总星数）、好评率、中评率、差评率
     * @param token token
     * @param sku
     * @return
     */
    public static List<ProductEvaluateDTO> queryCommentEvaluation(String token, String sku) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // sku
        params.put("sku", sku);
        // 执行请求
        String rs = httpPost(QUERY_COMMENT_EVALUATION, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), ProductEvaluateDTO.class);
        } else {
            throw new ValidateCodeException("获取token失败！");
        }
    }

    /**
     * 批量查询商品图片
     * @param token token
     * @param skus 商品编号，支持批量，以“,”（半角）分隔  (最高支持100个商品)
     * @return
     */
    public static Map<String, List<ProductImageDTO>> batchQueryProductImages(String token, String skus) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // 商品编号，支持批量，以“,”（半角）分隔  (最高支持100个商品)
        params.put("sku", skus);
        // 执行请求
        String rs = httpPost(QUERY_PRODUCT_IMAGE, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONObject result = (JSONObject) jsonObject.get("result");
            return convertJsonObjectToMap(result);
        } else {
            throw new ValidateCodeException("获取批量查询商品图片失败！");
        }
    }

    public static Map<String, List<ProductImageDTO>> convertJsonObjectToMap(JSONObject jsonObject) {
        Map<String, List<ProductImageDTO>> resultMap = new HashMap<>();
        // 遍历JSONObject中的键值对
        for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            // 如果值是JSONArray类型，进行转换
            if (value instanceof JSONArray) {
                JSONArray jsonArray = (JSONArray) value;
                List<ProductImageDTO> productImageDTOList = new ArrayList<>();

                // 遍历JSONArray，将每个元素转换为ProductImageDTO并添加到列表
                for (int i = 0; i < jsonArray.size(); i++) {
                    JSONObject imageObject = jsonArray.getJSONObject(i);
                    ProductImageDTO productImageDTO = JSONObject.parseObject(imageObject.toJSONString(), ProductImageDTO.class);
                    productImageDTOList.add(productImageDTO);
                }
                resultMap.put(key, productImageDTOList);
            }
        }
        return resultMap;
    }

    /**
     * 查询所有商品池编号
     *
     * @param token token
     * @return 结果
     */
    public static List<CommodityPoolDTO> queryCommodityPool(String token) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // 执行请求
        String rs = httpPost(QUERY_COMMODITY_POOL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), CommodityPoolDTO.class);
        } else {
            throw new ValidateCodeException("获取商品池编号失败！");
        }
    }

    /**
     * 查询单个商品池下的商品列表
     *
     * @param token token
     * @return 结果
     */
    public static CommodityPoolSkuPageDTO queryCommodityPoolSkuPage(String token, String pageNum, Integer pageSize, Long offset) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // 商品池编码
        params.put("pageNum", pageNum);
        // 每页大小，默认20，最大1000。建议 50 ~200
        params.put("pageSize", String.valueOf(pageSize));
        // 偏移量，池id的首次查询传0，相同池id的后续请求赋值为上一次查询返回的偏移量
        params.put("offset", String.valueOf(offset));
        // 执行请求
        String rs = httpPost(QUERY_COMMODITY_POOL_SKU, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONObject result = (JSONObject) jsonObject.get("result");
            return JSONObject.parseObject(result.toJSONString(), CommodityPoolSkuPageDTO.class);
        } else {
            // 商品池内数据为空
            return null;
        }
    }

    /**
     * 2:获取京东信息推送信息中的商品池内:商品价格变更
     *
     * @param token token
     * @return 结果
     */
    public static List<TwoMessageDTO> getTwoMessage(String token) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // type:推送类型。支持多个组合，英文逗号间隔。例如1,2,3。 6:商品池内商品添加、删除消息;16:商品信息变更。
        params.put("type", "2");
        // 执行请求
        String rs = httpPost(GET_MESSAGE_URL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), TwoMessageDTO.class);
        } else {
            throw new ValidateCodeException("获取推送信息中的商品池内:商品价格变更失败！");
        }
    }

    /**
     * 4:获取京东信息推送信息中的商品池内商品上下架变更消息
     *
     * @param token token
     * @return 结果
     */
    public static List<FourMessageDTO> getFourMessage(String token) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // type:推送类型。支持多个组合，英文逗号间隔。例如1,2,3。 6:商品池内商品添加、删除消息;16:商品信息变更。
        params.put("type", "4");
        // 执行请求
        String rs = httpPost(GET_MESSAGE_URL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), FourMessageDTO.class);
        } else {
            throw new ValidateCodeException("获取推送信息中的商品池内商品上下架变更消息失败！");
        }
    }

    /**
     * 6:获取京东信息推送信息中的商品池内商品添加、删除消息消息
     *
     * @param token token
     * @return 结果
     */
    public static List<SixMessageDTO> getSixMessage(String token) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // type:推送类型。支持多个组合，英文逗号间隔。例如1,2,3。 6:商品池内商品添加、删除消息;16:商品信息变更。
        params.put("type", "6");
        // 执行请求
        String rs = httpPost(GET_MESSAGE_URL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), SixMessageDTO.class);
        } else {
            throw new ValidateCodeException("获取推送信息中的商品池内商品添加、删除消息消息失败！");
        }
    }

    /**
     * 16:获取京东信息推送信息中的商品信息变更
     *
     * @param token token
     * @return 结果
     */
    public static List<SixteenMessageDTO> getSixteenMessage(String token) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // type:推送类型。支持多个组合，英文逗号间隔。例如1,2,3。 6:商品池内商品添加、删除消息;16:商品信息变更。
        params.put("type", "16");
        // 执行请求
        String rs = httpPost(GET_MESSAGE_URL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), SixteenMessageDTO.class);
        } else {
            throw new ValidateCodeException("获取推送信息中的商品信息变更失败！");
        }
    }

    /**
     * 16:获取京东推送信息
     *
     * @param token token
     * @return 结果
     */
    public static List<AllMessageDTO> getAllMessage(String token) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // type:推送类型。支持多个组合，英文逗号间隔。例如1,2,3。 6:商品池内商品添加、删除消息;16:商品信息变更。
        params.put("type", "2,4,6,16,48");
        // 执行请求
        String rs = httpPost(GET_MESSAGE_URL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), AllMessageDTO.class);
        } else {
            throw new ValidateCodeException("获取获取京东推送信息失败！");
        }
    }

    /**
     * 根据推送id，删除推送信息接口
     *
     * @param token token
     * @param ids   getMessage中获取的id，支持批量删除，英文逗号间隔，最大100个
     */
    public static void delMessage(String token, String ids) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // https://bizapi.jd.com/api/message/get 中获取的id，支持批量删除，英文逗号间隔，最大100个
        params.put("id", ids);
        // 执行请求
        String rs = httpPost(DEL_MESSAGE_URL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null == jsonObject || !"0000".equals(jsonObject.get("resultCode"))) {
            throw new ValidateCodeException("删除推送信息接口失败：" + (jsonObject == null ? "" : jsonObject.toJSONString()));
        }
    }

    /**
     * 获取商品详情信息
     *
     * @param token token
     * @param skuId 商品编号，只支持单个查询
     */
    public static ProductDetailDTO getProductDetail(String token, String skuId) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // 商品编号，只支持单个查询
        params.put("sku", skuId);
        // 扩展字段
        params.put("queryExts", "nappintroduction,nintroduction,wxintroduction,contractSkuExt,isFactoryShip,isEnergySaving,taxCode,LowestBuy,capacity,spuId,pName,isJDLogistics,taxInfo,ChinaCatalog,contractSkuPoolExt,productFeatures,seoModel,paramDetailJson,paramJson,wserve,isSelf,categoryAttrs,saleAttr,sizeDesc,preDays,entityPickUpCode");
        // 执行请求
        String rs = httpPost(PRODUCT_DETAIL_URL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONObject result = (JSONObject) jsonObject.get("result");
            return JSONObject.parseObject(result.toJSONString(), ProductDetailDTO.class);
        } else {
            throw new ValidateCodeException("获取商品详情信息失败！");
        }
    }

    /**
     * 根据分类id查询对应分类信息
     *
     * @param token token
     * @param cid   分类id（可通过商品详情接口查询）
     */
    public static CategoryDTO getCategoryInfo(String token, String cid) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // 分类id（可通过商品详情接口查询）
        params.put("cid", cid);
        // 执行请求
        String rs = httpPost(GET_CATEGORY_URL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONObject result = (JSONObject) jsonObject.get("result");
            return JSONArray.parseObject(result.toJSONString(), CategoryDTO.class);
        } else {
            throw new ValidateCodeException("根据分类id查询对应分类信息失败！");
        }
    }

    /**
     * 查询商品的在主站商城上下架状态
     *
     * @param token token
     * @param skus  商品编号，支持批量，以“,”（半角）分隔  (最高支持100个商品)
     */
    public static List<ShelfStatusDTO> queryShelfStatus(String token, String skus) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // 商品编号
        params.put("sku", skus);
        // 执行请求
        String rs = httpPost(QUERY_SHELF_STATUS, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), ShelfStatusDTO.class);
        } else {
            throw new ValidateCodeException("查询商品的在主站商城上下架状态失败！");
        }
    }

    /**
     * 批量查询商品售卖价。查询在客户商品池中的商品价格
     *
     * @param token token
     * @param skus  商品编号，支持批量，以“,”（半角）分隔  (最高支持100个商品)
     */
    public static List<CommodityPriceDTO> queryCommodityPrices(String token, String skus) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        // 商品编号
        params.put("sku", skus);
        // 执行请求
        String rs = httpPost(QUERY_COMMODITY_PRICES, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            return JSONArray.parseArray(result.toJSONString(), CommodityPriceDTO.class);
        } else {
            throw new ValidateCodeException("批量查询商品售卖价。查询在客户商品池中的商品价格失败！");
        }
    }

    /**
     * 下单前对商品校验
     *
     * @param token   token
     * @param skuNums
     * @param area
     */
    public static List<CheckGoodsDTO> getCheckGoods(String token, String skuNums, String area) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        //商品、数量、价格
        params.put("skuNums", skuNums);
        //地址
        params.put("area", area);
        // 执行请求
        String rs = httpPost(CHECK_GOODS_URL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray resultArray = JSONArray.parseArray((String) jsonObject.get("result"));
            List<CheckGoodsDTO> checkGoodsDTOList = new ArrayList<>();
            for (int i = 0; i < resultArray.size(); i++) {
                JSONObject jsonObj = resultArray.getJSONObject(i);
                CheckGoodsDTO checkGoodsDTO = jsonObj.toJavaObject(CheckGoodsDTO.class);
                checkGoodsDTOList.add(checkGoodsDTO);
            }
            return checkGoodsDTOList;
        } else {
            throw new ValidateCodeException("下单前对商品校验失败！");
        }
    }

    /**
     * 验证商品可售性
     *
     * @param token     token
     * @param skuIds
     * @param queryExts
     */
    public static List<VerifyProductDTO> getVerifyProduct(String token, String skuIds, String queryExts) {
        Map<String, String> params = new HashMap<>(6);
        // token
        params.put("token", token);
        //商品、数量、价格
        params.put("skuIds", skuIds);
        //地址
        params.put("queryExts", queryExts);
        // 执行请求
        String rs = httpPost(VERIFY_PRODUCT_URL, params);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        if (null != jsonObject && "0000".equals(jsonObject.get("resultCode"))) {
            JSONArray result = (JSONArray) jsonObject.get("result");
            List<VerifyProductDTO> verifyProductDTOArrayList = new ArrayList<>();
            for (int i = 0; i < result.size(); i++) {
                JSONObject jsonObj = result.getJSONObject(i);
                VerifyProductDTO verifyProductDto = jsonObj.toJavaObject(VerifyProductDTO.class);
                verifyProductDTOArrayList.add(verifyProductDto);
            }
            return verifyProductDTOArrayList;
        } else {
            throw new ValidateCodeException("验证商品可售性失败！");
        }
    }

    /**
     * Md5加密
     *
     * @param str str
     * @return 加密str
     */
    private static String getMD5Str(String str) {
        MessageDigest messageDigest = null;
        try {
            messageDigest = MessageDigest.getInstance("MD5");
            messageDigest.reset();
            messageDigest.update(str.getBytes(ENCODE));
        } catch (NoSuchAlgorithmException e) {
            log.error("NoSuchAlgorithmException caught!");
            System.exit(-1);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        byte[] byteArray = messageDigest.digest();
        StringBuilder md5StrBuff = new StringBuilder();

        for (byte b : byteArray) {
            if (Integer.toHexString(0xFF & b).length() == 1) {
                md5StrBuff.append("0").append(Integer.toHexString(0xFF & b));
            } else {
                md5StrBuff.append(Integer.toHexString(0xFF & b));
            }
        }
        return md5StrBuff.toString();
    }

    /**
     * 执行HttpPost请求
     *
     * @param url    请求路径
     * @param params 参数
     * @return 结果
     */
    private static String httpPost(String url, Map<String, String> params) {
        // 开发环境使用代理：创建代理服务器地址对象
        HttpHost proxy = new HttpHost("proxy6.bj.petrochina", 8080);
        // 创建请求配置，设置代理
        RequestConfig config = RequestConfig.custom()
                .setProxy(proxy)
                .build();
        CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultRequestConfig(config)
                .build();
        HttpPost httpPost = new HttpPost(url);
        CloseableHttpResponse response = null;
        String result = null;

//        // 生产环境，无需使用代理
//        CloseableHttpClient httpClient = HttpClients.createDefault();
//        HttpPost httpPost =   new HttpPost(url);
//        CloseableHttpResponse response = null;
//        String result = null;

        try {
            List<NameValuePair> nameValuePairs = new ArrayList<>();
            if (null != params && params.size() > 0) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    String key = entry.getKey();
                    String value = entry.getValue();
                    if (key == null || value == null) {
                        continue;
                    }
                    NameValuePair pair = new BasicNameValuePair(key, value);
                    nameValuePairs.add(pair);
                }
            }
            httpPost.setEntity(new UrlEncodedFormEntity(nameValuePairs, "UTF-8"));
            httpPost.setHeader("Content-type", "application/x-www-form-urlencoded");
            // 执行请求
            response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();
            if (null != entity) {
                result = EntityUtils.toString(entity, ContentType.getOrDefault(entity).getCharset());
//                log.debug("执行请求方式:" + httpPost + params);
//                log.debug("执行请求完毕：" + result);
                EntityUtils.consume(entity);
            }
        } catch (IOException e) {
            log.error(e.getMessage());
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                log.error("请求通信[\" + reqURL + \"]时网络时，关闭异常,堆栈轨迹如下", e);
            }
            httpPost.releaseConnection();
        }
        return result;
    }
}
