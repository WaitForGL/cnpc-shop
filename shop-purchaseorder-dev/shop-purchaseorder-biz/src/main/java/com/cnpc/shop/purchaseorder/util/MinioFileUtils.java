package com.cnpc.shop.purchaseorder.util;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * minio文件操作
 */
@Slf4j
@RequiredArgsConstructor
public class MinioFileUtils {

    /**
     * 清除已处理文件
     * @param fileUrl 文件地址
     */
    public static void clearMinioFile(String fileUrl, String minioDelUrl, String minioLoginUrl, String minioAccessKey, String minioSecretKey) {
        //获取文件地址
        String[] reportPath = CharSequenceUtil.split(fileUrl, StringPool.SLASH);
        //文件名称
        String reportFileName = reportPath[reportPath.length - 1];
        //组装参数
        Map<String, String> params = new HashMap<>(6);
        params.put("recursive", "false");
        params.put("all_versions", "false");
        //文件名转Base64
        params.put("prefix", Base64.encode(reportFileName));
        // 执行请求
        httpDel(minioDelUrl, getMinioCookie(minioLoginUrl,minioAccessKey,minioSecretKey), params);
        log.info("文件{}已清除", reportFileName);
    }

    /**
     * 执行HttpDel请求
     *
     * @param url    请求路径
     * @param params 参数
     * @return 结果
     */
    private static String httpDel(String url, String token, Map<String, String> params) {
        // 生产环境，无需使用代理
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;
        String result = null;
        try {
            // 拼接请求参数到 URL
            if (null != params && !params.isEmpty()) {
                List<NameValuePair> nameValuePairs = new ArrayList<>();
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    String key = entry.getKey();
                    String value = entry.getValue();
                    if (key == null || value == null) {
                        continue;
                    }
                    NameValuePair pair = new BasicNameValuePair(key, value);
                    nameValuePairs.add(pair);
                }
                String paramString = EntityUtils.toString(new UrlEncodedFormEntity(nameValuePairs, "UTF-8"));
                if (url.contains("?")) {
                    url = url + "&" + paramString;
                } else {
                    url = url + "?" + paramString;
                }
            }
            HttpDelete httpDelete = new HttpDelete(url);
            httpDelete.setHeader("cookie", token);
            response = httpClient.execute(httpDelete);
            HttpEntity entity = response.getEntity();
            if (null != entity) {
                result = EntityUtils.toString(entity, ContentType.getOrDefault(entity).getCharset());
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
                log.error("请求通信[" + url + "]时网络时，关闭异常,堆栈轨迹如下", e);
            }
        }
        return result;
    }

    /**
     * 获取minio cookie
     * @return cookie
     */
    @SneakyThrows
    public static String getMinioCookie(String minioLoginUrl, String minioAccessKey, String minioSecretKey) {
        String cookie = null;
        Map<String, Object> params = new HashMap<>(6);
        params.put("accessKey", minioAccessKey);
        params.put("secretKey", minioSecretKey);
        // 无需使用代理
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(minioLoginUrl);
        CloseableHttpResponse response = null;
        String result = null;
        try {
            // 将参数转换为 JSON 字符串
            String jsonStr = JSONObject.toJSONString(params);
            // 设置请求体为 JSON 格式
            StringEntity entity = new StringEntity(jsonStr, ContentType.APPLICATION_JSON);
            httpPost.setEntity(entity);
            // 设置请求头
            httpPost.setHeader("Content-type", "application/json");
            // 执行请求
            response = httpClient.execute(httpPost);
            HttpEntity responseEntity = response.getEntity();
            cookie = response.getHeaders("Set-Cookie")[0].getValue();
            if (responseEntity != null) {
                result = EntityUtils.toString(responseEntity, ContentType.getOrDefault(responseEntity).getCharset());
                EntityUtils.consume(responseEntity);
            }
        } catch (IOException e) {
            log.error(e.getMessage());
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                log.error("请求通信时网络时，关闭异常,堆栈轨迹如下", e);
            }
            httpPost.releaseConnection();
        }
        return cookie;
    }
}
