package com.cnpc.shop.xiyu.constant;

public interface MqConstant {

    /**
     * 西域商品同步交换机
     */
    String GOODS_SYNC_EXCHANGE = "xy-goods-sync.exchange";

    /**
     * 西域商品添加队列
     */
    String ADD_GOODS_QUEUE = "xy_add_goods_queue";

    /**
     * 添加商品路由键
     */
    String ADD_ROUTING_KEY = "xy_add";

    /**
     * 西域商品删除队列
     */
    String DEL_GOODS_QUEUE = "xy_del_goods_queue";

    /**
     * 删除商品路由键
     */
    String DEL_ROUTING_KEY = "xy_del";

    /**
     * 西域商品更新队列
     */
    String UPDATE_GOODS_QUEUE = "xy_update_goods_queue";

    /**
     * 西域商品价格更新队列
     */
    String PRICE_UPDATE_GOODS_QUEUE = "xy_price_update_goods_queue";

    /**
     * 西域商品上下架更新队列
     */
    String SHELF_UPDATE_GOODS_QUEUE = "xy_shelf_update_goods_queue";

    /**
     * 西域商品信息更新队列
     */
    String INFO_UPDATE_GOODS_QUEUE = "xy_info_update_goods_queue";

    /**
     * 更新商品路由键
     */
    String UPDATE_ROUTING_KEY = "xy_update";

    /**
     * 更新商品价格路由键
     */
    String PRICE_UPDATE_ROUTING_KEY = "xy_price_update";

    /**
     * 更新商品上下架路由键
     */
    String SHELF_UPDATE_ROUTING_KEY = "xy_shelf_update";

    /**
     * 更新商品信息路由键
     */
    String INFO_UPDATE_ROUTING_KEY = "xy_info_update";

    /**
     * 错误队列
     */
    String ERROR_QUEUE = "xy_third_party_error_queue";

    /**
     * 商品发布路由键
     */
    String CATEGORY_ROUTING_KEY = "xy_category";
}
