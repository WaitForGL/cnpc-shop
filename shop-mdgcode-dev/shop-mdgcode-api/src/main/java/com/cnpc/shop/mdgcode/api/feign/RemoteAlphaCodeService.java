package com.cnpc.shop.mdgcode.api.feign;

import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.mdgcode.entity.AlphaCodeLibrary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.Map;

/**
 * @author Created by liu2Yuan
 * @description 品类远程业务
 * @date Created in 2024/11/14 14:29
 * @modified by ***
 */
@FeignClient(contextId = "remoteAlphaCodeService", value = "shop-mdgcode-biz")
public interface RemoteAlphaCodeService {
    /**
     * 远程接口查询指定A码
     *
     * @param descriptionList 短描述
     * @param from    标识
     * @return 完整描述字符串
     */
    @PostMapping("/alphaCodeLibrary/getAlphaCodeByDescription")
    R<Map<String, AlphaCodeLibrary>> getAlphaCodeByDescription(@RequestBody List<String> descriptionList, @RequestHeader(SecurityConstants.FROM) String from);
}
