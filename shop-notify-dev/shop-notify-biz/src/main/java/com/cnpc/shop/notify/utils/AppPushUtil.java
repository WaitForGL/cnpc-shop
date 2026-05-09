package com.cnpc.shop.notify.utils;


import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import lombok.experimental.UtilityClass;

import java.util.Map;

/**
 * @author wuzhenyong
 * ClassName:AppPushUtil.java
 * date:2022-10-12 15:44
 * Description: APP推送工具类
 */
@UtilityClass
public class AppPushUtil {

    public void pushByCid(String cid, Map<String, String> data) {
        data.put("cid", cid);
        String result = HttpRequest.post("https://df284fee-ccb5-4488-94f9-5d50ba8f18f5.bspapp.com/pushByCid")
                .body(JSON.toJSONString(data), "application/json")
                .contentType("application/json")
                .execute()
                .body();
    }
}
