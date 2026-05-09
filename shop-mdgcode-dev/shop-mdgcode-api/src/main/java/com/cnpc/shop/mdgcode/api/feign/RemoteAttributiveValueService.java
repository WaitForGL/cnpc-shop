package com.cnpc.shop.mdgcode.api.feign;

import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author Created by liu2Yuan
 * @description 特性值查询远程接口
 * @date Created in 2024/11/14 14:29
 * @modified by ***
 */
@FeignClient(contextId = "remoteAttributiveValueService", value = "shop-mdgcode-biz")
public interface RemoteAttributiveValueService {

    @PostMapping("/attributivevalue/getAttrValueMapRemote")
    R<Map<String, List<AttributiveValue>>> getAttrValueMapRemote(@RequestBody List<String> attrCodes,@RequestHeader(SecurityConstants.FROM) String from);
}
