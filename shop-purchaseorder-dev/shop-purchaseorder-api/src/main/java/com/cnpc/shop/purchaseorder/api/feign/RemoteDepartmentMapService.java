package com.cnpc.shop.purchaseorder.api.feign;

import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.entity.DepartmentMap;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(contextId = "remoteDepartmentMapService", value = "shop-purchaseorder-biz")
public interface RemoteDepartmentMapService {

    @PostMapping("/departmentMap/getDepartmentMapList")
    R<List<DepartmentMap>> getDepartmentMapList(@RequestBody List<Integer> deptIds, @RequestHeader(SecurityConstants.FROM) String from);
}
