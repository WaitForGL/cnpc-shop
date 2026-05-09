package com.cnpc.shop.mdgcode.api.feign.mapping;

import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;


/**
 * @author gongzhenhuan
 */
@FeignClient(contextId = "remoteProductCategoryMapService", value = "shop-mdgcode-biz")
public interface RemoteProductCategoryMapService {

    /**
     * 获取分类对应的京东品类编码List
     *
     * @param standardCategoryDTO
     * @param from
     * @return
     */
    @PostMapping("/productClass/queryThirdPartyCategoryMapping")
    R<List<String>> queryThirdPartyCategoryMapping(@RequestBody StandardCategoryDTO standardCategoryDTO, @RequestHeader(SecurityConstants.FROM) String from);

}
