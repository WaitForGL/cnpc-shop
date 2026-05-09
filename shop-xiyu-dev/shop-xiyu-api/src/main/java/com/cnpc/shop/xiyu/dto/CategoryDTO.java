package com.cnpc.shop.xiyu.dto;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 商品分类信息
 *
 * @author zjw
 * @date 2024-11-05 08:35:38
 */
@Data
@Accessors(chain = true)
public class CategoryDTO {
    /**
     * 分类ID
     */
    private String id;
    /**
     * 分类名称
     */
    private String name;
    /**
     * 1：一级分类；2：二级分类；3：三级分类；4：四级分类；
     */
    private String cateLevel;
    /**
     * 父分类ID
     */
    private String parentId;
}
