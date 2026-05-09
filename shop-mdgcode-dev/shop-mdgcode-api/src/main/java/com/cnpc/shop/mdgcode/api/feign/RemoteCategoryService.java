package com.cnpc.shop.mdgcode.api.feign;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.query.CategoryRemoteQuery;
import com.cnpc.shop.mdgcode.vo.CategoryVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author Created by liu2Yuan
 * @description 品类远程业务
 * @date Created in 2024/11/14 14:29
 * @modified by ***
 */
@FeignClient(contextId = "remoteCategoryService", value = "shop-mdgcode-biz")
public interface RemoteCategoryService {

    /**
     * 根据编码列表查询a码品类集合
     *
     * @param query 查询条件
     * @param from  标识
     * @return map
     */
    @PostMapping("/category/getCategoryMapRemote")
    R<Map<String, Category>> getCategoryMapRemote(@RequestBody CategoryRemoteQuery query, @RequestHeader(SecurityConstants.FROM) String from);

    @PostMapping("/category/getCategoryPageRemote")
    R<Page<Category>> getCategoryPageRemote(@RequestBody CategoryRemoteQuery query, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 远程接口当前品类的下一级品类列表
     *
     * @param standardCategoryDTO 查询条件
     * @param from                标识
     * @return 下一级列表
     */
    @PostMapping("/category/queryNextLevelCategory")
    R<List<StandardCategoryDTO>> queryNextLevelCategory(@RequestBody StandardCategoryDTO standardCategoryDTO, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 远程接口生成完整描述
     *
     * @param catCode 分类名
     * @param from    标识
     * @return 完整描述字符串
     */
    @GetMapping("/category/getCompleteDescription")
    R<String> getCompleteDescription(@RequestParam("catCode") String catCode, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 远程接口生成完整描述
     *
     * @param catCodes 分类名
     * @param from     标识
     * @return 完整描述字符串
     */
    @PostMapping("/category/getManyCompleteDescription")
    R<Map<String, String>> getManyCompleteDescription(@RequestBody Set<String> catCodes, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 远程接口批量查询特性及特性值信息
     *
     * @param mdgCodeList 要查询的分类编码
     * @param from        标识
     * @return 完整描述字符串
     */
    @PostMapping("/category/getDetailBatchRemote")
    R<Map<String, CategoryVO>> getDetailBatchRemote(@RequestBody List<String> mdgCodeList, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 远程接口查询单个分类特性及特性值信息
     *
     * @param mdgCode 要查询的分类编码
     * @param from    标识
     * @return 完整描述字符串
     */
    @PostMapping("/category/getDetailRemote")
    R<CategoryVO> getDetailRemote(@RequestBody String mdgCode, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据品类code查询最下级分类codeList
     * @param codeList
     * @return
     */
    @PostMapping("/category/queryLastLevelByCodeList")
    R<List<String>> queryLastLevelByCodeList(@RequestBody List<String> codeList, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据A码大类查询最下级分类的mdgCodeList
     * @param majorCategoryList
     * @return
     */
    @PostMapping("/category/queryLastLevelByMdgCodeList")
    R<List<String>> queryLastLevelByMdgCodeList(@RequestBody List<String> majorCategoryList, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 查询MDG分类
     * @param category
     * @return
     */
    @PostMapping("/category/getCategoryList")
    R<List<Category>> getCategoryList(@RequestBody Category category, @RequestHeader(SecurityConstants.FROM) String from);
}
