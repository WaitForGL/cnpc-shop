package com.cnpc.shop.thirdparty.api.dto.jd;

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
    private String catId;
    /**
     * 父分类ID
     */
    private String parentId;
    /**
     * 分类名称
     */
    private String name;
    /**
     * 0：一级分类；1：二级分类；2：三级分类；
     */
    private String catClass;
    /**
     * 1：有效；0：无效；
     */
    private String state;
}
