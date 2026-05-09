package com.cnpc.shop.workorder.constant;

/**
 * @title: WorkOrderConstant
 * @Author: wangyangyang
 * @Data: 2025/4/28 11:11
 * @Version 1.0
 */
public class WorkOrderConstant {

    private WorkOrderConstant() {
        throw new IllegalStateException("Utility class");
    }
    /**
     * 工单类型 1：问题
     */
    public static final String WORK_ORDER_PROBLEM = "1";

    /**
     * 工单类型 2：投诉
     */
    public static final String WORK_ORDER_COMPLAINT = "2";


    /**
     * 用户类型 1：客户
     */
    public static final String USER_TYPE_CUSTOMER = "1";

    /**
     * 用户类型 1：工程师
     */
    public static final String USER_TYPE_ENGINEER = "2";

    /**
     * 工单状态1：待审核
     */
    public static final String PENDING_REVIEW = "1";

    /**
     * 工单状态4：正在处理
     */
    public static final String BEING_PROCESSED = "4";

    /**
     * 工单状态6：待客户确认
     */
    public static final String WAITING_FOR_CUSTOMER_CONFIRMATION = "6";

    /**
     * 消息类型0：已读
     */
    public static final String MESSAGE_TYPE_READ = "0";

    /**
     * 是否可转投诉：1可转投诉
     */
    public static final String CAN_TRANSFER = "1";

    /**
     * 是否可转投诉：2不可转投诉
     */
    public static final String CANNOT_TRANSFER = "2";

    /**
     * 已评价状态，状态码为 1，描述为 "已评价"
     */
    public static final String EVALUATED = "1";

    /**
     * 未评价状态，状态码为 2，描述为 "未评价"
     */
    public static final String NOT_EVALUATED = "2";

    /**
     * 服务单类型(工单-服务单)
     */
    public static final String SERVICE_ORDER_TYPE_DICT = "service_order_type";
}
