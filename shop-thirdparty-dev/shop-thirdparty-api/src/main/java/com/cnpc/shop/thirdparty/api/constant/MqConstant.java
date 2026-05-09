package com.cnpc.shop.thirdparty.api.constant;

public interface MqConstant {

    /**
     * 京东商品同步交换机
     */
    String JD_GOODS_SYNC_EXCHANGE = "jd-goods-sync.exchange";

    /**
     * jd商品添加队列
     */
    String ADD_GOODS_QUEUE = "add_goods_queue";

    /**
     * 添加商品路由键
     */
    String ADD_ROUTING_KEY = "add";

    /**
     * jd商品删除队列
     */
    String DEL_GOODS_QUEUE = "del_goods_queue";

    /**
     * 删除商品路由键
     */
    String DEL_ROUTING_KEY = "del";

    /**
     * jd商品更新队列
     */
    String UPDATE_GOODS_QUEUE = "update_goods_queue";

    /**
     * jd商品价格更新队列
     */
    String PRICE_UPDATE_GOODS_QUEUE = "price_update_goods_queue";

    /**
     * jd商品上下架更新队列
     */
    String SHELF_UPDATE_GOODS_QUEUE = "shelf_update_goods_queue";

    /**
     * jd商品信息更新队列
     */
    String INFO_UPDATE_GOODS_QUEUE = "info_update_goods_queue";

    /**
     * 更新商品路由键
     */
    String UPDATE_ROUTING_KEY = "update";

    /**
     * 更新商品价格路由键
     */
    String PRICE_UPDATE_ROUTING_KEY = "price_update";

    /**
     * 更新商品上下架路由键
     */
    String SHELF_UPDATE_ROUTING_KEY = "shelf_update";

    /**
     * 更新商品信息路由键
     */
    String INFO_UPDATE_ROUTING_KEY = "info_update";

    /**
     * 错误队列
     */
    String ERROR_QUEUE = "third_party_error_queue";

    /**
     * 商品发布路由键
     */
    String JD_CATEGORY_ROUTING_KEY = "jd_category";
}
