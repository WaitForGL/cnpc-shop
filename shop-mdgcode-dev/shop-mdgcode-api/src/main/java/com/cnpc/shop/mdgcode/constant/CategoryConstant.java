package com.cnpc.shop.mdgcode.constant;

/**
 * @author Created by liu2Yuan
 * @description  分类编码常量
 * @date Created in 2024/12/11 9:46
 * @modified by ***
 */
public class CategoryConstant {

    private CategoryConstant(){
        throw new IllegalStateException("常量不允许被实例化");
    }

    /**
     * mdg编码常量
     */
    public static final String MDG_CODE_DETAILS = "mdg_code_details";

    /**
     * mdg编码常量-业务使用
     */
    public static final String MDG_CODE_DETAILS_BUSINESS = "mdg_code_details_business";

    /**
     * mdm编码常量
     */
    public static final String MDM_CODE_DETAILS = "mdm_code_details";

    /**
     * 供应商字段标识
     */
    public static final String DICT_SHOP_SUPPLIER = "shop_supplier";

    /**
     * 商品类别redisKey
     */
    public static final String REDIS_KEY = "_category_cache";

    /**
     * 分类树相关标志
     */
    public static final String TOP_LEVEL_KEY = "0";

    /**
     * 角色编号
     */
    public static final String ROLE_CODE_REQUEST_SUBMISSION_OFFICER = "OPERATION_CLERK";

    /**
     * 默认列表展示数量
     */
    public static final Integer DEFAULT_LIST_NUMBER = 100;

    /**
     * MQ消息京东分类编码字段
     */
    public static final String JD_CATEGORY_KEY = "jdCategory";

    /**
     * MQ消息京东分类名称字段
     */
    public static final String JD_CATEGORY_NAME_KEY = "jdCategoryName";

    /**
     * MQ消息西域分类编码字段
     */
    public static final String XY_CATEGORY_KEY = "xyCategory";

    /**
     * MQ消息西域分类名称字段
     */
    public static final String XY_CATEGORY_NAME_KEY = "xyCategoryName";

    /**
     * mdg【其他状态】特定字符串
     */
    public static final String MDG_OTHER_STATUS_INDICATORS = "-XXXXXXX";
}
