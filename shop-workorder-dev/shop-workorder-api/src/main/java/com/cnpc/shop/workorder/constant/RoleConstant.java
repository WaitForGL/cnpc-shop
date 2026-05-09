package com.cnpc.shop.workorder.constant;

/**
 * @title: RoleConstant
 * @Author: wangyangyang
 * @Data: 2025/4/28 11:18
 * @Version 1.0
 */
public class RoleConstant {

    private RoleConstant() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * 问题提报员：问题提报、投诉提报
     */
    public static final String QUESTION = "QUESTION";

    /**
     * 工单客服：处理问题单
     */
    public static final String CUSTOMER_SERVICE = "CUSTOMER_SERVICE";

    /**
     * 电商采购专员：问题提报、投诉提报
     */
    public static final String DEMAND_REPORTER = "DEMAND_REPORTER";

    /**
     * 电商采购管理员：投诉审核
     */
    public static final String ENTERPRISE_EC_ADMIN = "ENTERPRISE_EC_ADMIN";

    /**
     * 投诉专员：处理投诉单
     */
    public static final String COMPLAINT_SPECIALIST = "COMPLAINT_SPECIALIST";

    /**
     * 工单管理员：查看所有工单、投诉单
     */
    public static final String CUS_ADMIN  = "CUS_ADMIN";

    /**
     * 工单部门管理员：查看当前用户所在部门下的客服认领的工单、投诉单
     */
    public static final String CUS_DEPT_ADMIN  = "CUS_DEPT_ADMIN";
}
