package com.cnpc.shop.purchaseorder.api.feign;

import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(contextId = "remoteThirdPartyOrderService", value = "shop-purchaseorder-biz")
public interface RemoteThirdPartyOrderService {
    /**
     * 用id列表获取订单列表
     * @param idList 查询的id列表
     * @param from 远程调用标识
     * @return R<List<EsPurchaseOrder>>
     */
    @PostMapping("/order/getOrderListByIds")
    R<List<EsPurchaseOrder>> getOrderListByIds(@RequestBody List<String> idList, @RequestHeader(SecurityConstants.FROM) String from);
}
