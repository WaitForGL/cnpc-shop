package com.cnpc.shop.standardcommodity.api.feign;

import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.CategoryNeedsRequestDTO;
import com.cnpc.shop.standardcommodity.query.CategoryNeedsRequestQuery;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Created by gongzhenhuan
 * @description  需求提报远程业务
 * @date Created in 2025/1/7 16:33
 * @modified by ***
 */
@FeignClient(contextId = "remoteNeedsRequestService", value = "shop-standardcommodity-biz")
public interface RemoteNeedsRequestService {

    /**
     * 通过第三方分类，MDM分类，MDG三者中的两者确定是否有相关提报及其状态
     * @param query 查询条件
     * @param from 远程调用标识
     * @return R<List<CategoryNeedsRequestDTO>>
     */
    @PostMapping("/needsRequest/getNeedsRequestListByCategoryRemote")
    R<List<CategoryNeedsRequestDTO>> getNeedsRequestListByCategoryRemote(@RequestBody CategoryNeedsRequestQuery query, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 获取已配置的A码大类
     * @return
     */
    @GetMapping("/categoryReviewTeam/queryCategoryReviewTeamCatCodes")
   R<List<String>> queryCategoryReviewTeamCatCodes(@RequestParam("reviewTeamId") Long reviewTeamId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 远程接口-处理A码冻结状态
     * @return
     */
    @PostMapping("/needsRequest/aCodeFrozenStatusHandler")
    R<Void> aCodeFrozenStatusHandler(@RequestBody List<String> aCodes);
}
