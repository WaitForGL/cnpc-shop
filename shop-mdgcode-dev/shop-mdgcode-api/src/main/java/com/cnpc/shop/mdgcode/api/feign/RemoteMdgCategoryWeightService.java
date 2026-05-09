package com.cnpc.shop.mdgcode.api.feign;

import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.mdgcode.entity.MdgCategoryWeight;
import com.cnpc.shop.mdgcode.entity.MdmCategoryWeight;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.Map;

/**
 * @author Created by liu2Yuan
 * @description  加权参数远程业务
 * @date Created in 2024/12/13 16:38
 * @modified by ***
 */
@FeignClient(contextId = "remoteMdgCategoryWeightService", value = "shop-mdgcode-biz")
public interface RemoteMdgCategoryWeightService {

    /**
     * 查询mdg加权参数map
     * @param catCodes 品类编码列表
     * @return map
     */
    @PostMapping("/mdgcategoryweight/getMdgWeightMap")
    R<Map<String, List<MdgCategoryWeight>>> getMdgWeightMap(@RequestBody List<String> catCodes, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 查询mdm加权参数map
     * @param catCodes 品类编码列表
     * @return map
     */
    @PostMapping("/mdgcategoryweight/getMdmWeightMap")
    R<Map<String, List<MdmCategoryWeight>>> getMdmWeightMap(@RequestBody List<String> catCodes, @RequestHeader(SecurityConstants.FROM) String from);
}
