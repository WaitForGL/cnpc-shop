package com.cnpc.shop.mdgcode.api.feign;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.entity.MdmCategory;
import com.cnpc.shop.mdgcode.query.CategoryRemoteQuery;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author Created by liu2Yuan
 * @description  品类远程业务
 * @date Created in 2024/11/14 14:29
 * @modified by ***
 */
@FeignClient(contextId = "remoteMdmCategoryService", value = "shop-mdgcode-biz")
public interface RemoteMdmCategoryService {

    /**
     * 根据编码列表查询a码品类集合
     * @param query 查询条件
     * @param from 标识
     * @return map
     */
    @PostMapping("/mdmcategory/getCategoryMapRemote")
    R<Map<String, MdmCategory>> getCategoryMapRemote(@RequestBody CategoryRemoteQuery query, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据编码列表查询a码品类集合
     * @param query 查询条件
     * @param from 标识
     * @return map
     */
    @PostMapping("/mdmcategory/getOnlyCategoryMapRemote")
    R<Map<String, MdmCategory>> getOnlyCategoryMapRemote(@RequestBody CategoryRemoteQuery query, @RequestHeader(SecurityConstants.FROM) String from);

    @PostMapping("/mdmcategory/getCategoryPageRemote")
    R<Page<Category>> getCategoryPageRemote(@RequestBody CategoryRemoteQuery query, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 获取当前品类所有涵盖的下级的mdm品类
     * @param catCode
     * @return
     */
    @GetMapping("/mdmcategory/queryCurrentCatAllUnderlying")
    R<List<StandardCategoryDTO>> queryCurrentCatAllUnderlying(@RequestParam("catCode") String catCode, @RequestHeader(SecurityConstants.FROM) String from);

    @GetMapping("/mdmcategory/getCompleteDescription")
    R<String> getCompleteDescription(@RequestParam("catCode") String catCode, @RequestHeader(SecurityConstants.FROM) String from);

    @PostMapping("/mdmcategory/getManyCompleteDescription")
    R<Map<String, String>> getManyCompleteDescription(@RequestBody Set<String> catCodes, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 查询MDM分类
     * @param query
     * @return
     */
    @PostMapping("/mdmcategory/getMdmCategoryList")
    R<List<MdmCategory>> getMdmCategoryList(@RequestBody MdmCategory query, @RequestHeader(SecurityConstants.FROM) String from);
}
