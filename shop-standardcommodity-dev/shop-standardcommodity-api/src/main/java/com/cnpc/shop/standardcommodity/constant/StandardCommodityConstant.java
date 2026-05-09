package com.cnpc.shop.standardcommodity.constant;

public interface StandardCommodityConstant {
    //需求提报状态常量
    String NEEDSREQUESTS_STATUS_CANCELED = "-1";
    String NEEDSREQUESTS_STATUS_UNSUBMITTED = "0";
    String NEEDSREQUESTS_STATUS_PENDING = "1";
    String NEEDSREQUESTS_STATUS_APPROVED = "2";
    String NEEDSREQUESTS_STATUS_REJECTED = "3";
    String NEEDSREQUESTS_STATUS_BOUNCED_BACK = "4";
    String NEEDSREQUESTS_STATUS_REVIEW_REJECTED = "5";
    String NEEDSREQUESTS_STATUS_PUBLIC_NOTICE_WITHDRAWAL = "6";
    String NEEDSREQUESTS_STATUS_PUBLIC_NOTICE_APPROVED = "7";
    String NEEDSREQUESTS_STATUS_CANCELED_VALUE = "已取消";
    String NEEDSREQUESTS_STATUS_UNSUBMITTED_VALUE = "未提交";
    String NEEDSREQUESTS_STATUS_PENDING_VALUE = "审核中";
    String NEEDSREQUESTS_STATUS_APPROVED_VALUE = "审核通过";
    String NEEDSREQUESTS_STATUS_REJECTED_VALUE = "拒绝";
    String NEEDSREQUESTS_STATUS_BOUNCED_BACK_VALUE = "驳回";
    String NEEDSREQUESTS_STATUS_REVIEW_REJECTED_VALUE = "评审退回";
    String NEEDSREQUESTS_STATUS_PUBLIC_NOTICE_WITHDRAWAL_VALUE = "公示退回";
    String NEEDSREQUESTS_STATUS_PUBLIC_NOTICE_APPROVED_VALUE = "公示通过";

    //需求提报提报类型
    String NEEDSREQUESTS_TYPE_WITH_PRODUCT = "1";
    String NEEDSREQUESTS_TYPE_WITHOUT_PRODUCT = "2";
    String NEEDSREQUESTS_TYPE_WITH_PRODUCT_VALUE = "有商品填报";
    String NEEDSREQUESTS_TYPE_WITHOUT_PRODUCT_VALUE = "第三方商品池无商品填报";

    String ROLE_DEMAND_REPORTER = "DEMAND_REPORTER";//电商采购专员
    String ROLE_ENTERPRISE_EC_ADMIN = "ENTERPRISE_EC_ADMIN";//电商采购管理员
    String ROLE_OPERATION_CLERK = "OPERATION_CLERK";  //电商运营专员
    String ROLE_OPERATION_PRE = "ROLE_OPERATION_PRE";  //品类组
    String ROLE_OPERATION_MANAGER = "OPERATION_MANAGER";//电商运营管理员
    String ROLE_LEADER_UNIT = "TEAM_LEADER_UNIT";//组长单位
    String ROLE_MANAGEMENT_TEAM = "MANAGEMENT_TEAM";//管理小组
    String ROLE_EQUIPMENT_MANAGEMENT = "EQUIPMENT_MANAGEMENT";//物装管理部
    String ROLE_YUNYING_FUHE = "YUNYING_FUHE";//运营复核岗


    String ROLE_NO_FLAG = "0";//无电商角色身份
    String ROLE_DEMAND_REPORTER_FLAG = "1";//电商采购专员
    String ROLE_ENTERPRISE_EC_ADMIN_FLAG = "2";//电商采购管理员
    String ROLE_OPERATION_CLERK_FLAG = "3";  //电商运营专员
    String ROLE_OPERATION_MANAGER_FLAG = "4";//电商运营管理员
    String ROLE_LEADER_UNIT_FLAG = "5";//组长单位
    String ROLE_MANAGEMENT_TEAM_FLAG = "6";//管理小组
    String ROLE_EQUIPMENT_MANAGEMENT_FLAG = "7";//物装管理部
    String ROLE_YUNYING_FUHE_FLAG = "8";//运营复核岗

    //批次审核状态
    String BATCH_STATUS_PENDING = "0";
    String BATCH_STATUS_APPROVED = "1";
    String BATCH_STATUS_REJECTED = "2";

    /**
     * 批次定价类型 0调价池明细 1新增定价 2调价 3新增定价池明细
     */
    String PRICE_BATCH_TYPE_POOL = "0";
    String PRICE_BATCH_TYPE_ADD = "1";
    String PRICE_BATCH_TYPE_ADJUST = "2";
    String PRICE_BATCH_TYPE_ADD_POOL = "3";

    /**
     * 用户角色代码
     */
    String ROLE_OPERATION_CLERK_CODE = "94";
    String ROLE_OPERATION_MANAGER_CODE = "95";

    /**
     * 与前端约定的角色标识
     */
    String ROLE_OPERATION_CLERK_SIGN = "1";
    String ROLE_OPERATION_MANAGER_SIGN = "2";
    String ROLE_BOTH_SIGN = "3";

    /**
     * 批次编码
     */
    String BATCH_TYPE_UPDATE = "1";
    String BATCH_TYPE_PUBLISH = "2";

    /**
     * 批次操作类型
     */
    String OPERATION_ADD_BATCH = "1";
    String OPERATION_APPROVE_BATCH = "2";
    String OPERATION_REJECT_BATCH = "3";
    String OPERATION_MODIFY_BATCH = "4";
    String OPERATION_SUBMIT_BATCH = "5";

    /**
     * 采购商品流水号抬头
     */
    String PURCHASE_PRE = "ORD";

    /**
     * 调价批次抬头
     */
    String ADJUST_BATCH_PRE = "TJ";

    /**
     * 限制库商品状态 1生效 2已提出
     */
    String REJECTED_PRODUCT_STATE_TAKE_EFFECT = "1";
    String REJECTED_PRODUCT_STATE_REMOVED = "2";

    /**
     * 限制库商品状态 1生效 2已提出
     */
    String ES_INDEX_MDM_PRODUCT = "cnpc_mdm_product";
    String ES_INDEX_REJECTED_PRODUCT = "rejected_product";
    String ES_INDEX_IMPORT_ERROR_MSG = "mdm_product_import_error_msg";

    /**
     * 前端约定code。【电商采购专员】提交时，返回mdm商品库已存在的数据
     */
    int MDM_INFO_CODE = 26;

    /**
     * mdg【其他状态】特定字符串
     */
    String MDG_OTHER_STATUS_INDICATORS = "-XXXXXXX";

    /**
     * 1上架 0下架 2暂不上架
     */
    String PUT_ON_SHELF = "1";
    String REMOVE_FROM_SHELF = "0";
    String PENDING_ON_SHELF = "2";

    /**
     * 是否需要补充a码 26码
     */
    String CODE_ADJUST_FLAG_YES = "1";
    String CODE_ADJUST_FLAG_NO = "0";

    /**
     * 需求提报补充a码 26码-完成
     */
    String CODE_MAKE_UP_COMPLETE = "1";
    String CODE_MAKE_UP_INCOMPLETE = "0";

    /**
     * 下架原因字典类型
     */
    String DELISTING_REMARK = "delisting_remark";

    /**
     * 物资分类字典类型
     */
    String DICT_PROD_INFO_GOODS_TYPE = "prod_info_goods_type";

    /**
     * 商品来源字典类型
     */
    String DICT_REFERENCE_GOODS_PLATFORM = "reference_goods_platform";

    /**
     * 基准价商品是否选中【0否 1是】
     */
    String TEAM_LEADER_SELECTED_YES = "1";

    /**
     * mdg拆分字符串
     */
    String MDG_SPLIT_PATTERN = "-(?=A\\d+)";

    /**
     * MDG拆分字符串获取头部CODE
     */
    String MDG_SPLIT_PATTERN_TOP_CODE = "A\\d+";
}
