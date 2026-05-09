package com.cnpc.shop.mdgcode.constant;

/**
 * @author zhangshuai
 * @date 2023/2/23
 * @description mq队列常量
 */
public class MqConstant {

    private MqConstant(){
        throw new IllegalStateException("常量不允许被实例化");
    }

    /**
     * 京东商品同步交换机
     */
    public static final String JD_GOODS_SYNC_EXCHANGE = "jd-goods-sync.exchange";

    /**
     * 商品类别路由键
     */
    public static final String JD_CATEGORY_ROUTING_KEY = "jd_category";

    /**
     * 商品类别队列
     */
    public static final String JD_CATEGORY_QUEUE = "jd_category";

    /**
     * mdg同步交换机
     */
    public static final String MDG_EXCHANGE = "mdg-sync.exchange";

    /**
     * mdg特征值停用队列
     */
    public static final String STOP_ATTR_QUEUE = "stop_attr_queue";

    /**
     * 特征值停用路由键
     */
    public static final String STOP_ROUTING_KEY = "stop";

    /**
     * 西域商品同步交换机
     */
    public static final String XY_GOODS_SYNC_EXCHANGE = "xy-goods-sync.exchange";
    /**
     * 商品发布路由键
     */
    public static final String XY_CATEGORY_ROUTING_KEY = "xy_category";
    /**
     * 西域商品类别队列
     */
    public static final String XY_CATEGORY_QUEUE = "xy_category_queue";
}
