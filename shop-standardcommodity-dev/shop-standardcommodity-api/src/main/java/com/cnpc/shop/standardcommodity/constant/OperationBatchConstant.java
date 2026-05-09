package com.cnpc.shop.standardcommodity.constant;

/**
 * @author gongzhenhuan
 * @date 2025-02-20
 */
public interface OperationBatchConstant {
    /**
     * 页面类型 0、运营机构业务员二次排重 1、运营机构管理员提交基准定价 2、组长单位待审核 3、组长单位评审 4、管理小组评审 5、物装部 6、组长单位开始公示批次 7、组长单位公示完成批次
     */
    String OPERATION_INSTITUTION_BUSINESS_STAFF_SECONDARY_DEDUPLICATION = "0";
    String OPERATION_INSTITUTION_ADMINISTRATOR_SUBMIT_BASE_PRICE = "1";
    String TEAM_LEADER_UNIT_PENDING_REVIEW = "2";
    String TEAM_LEADER_UNIT_EVALUATION = "3";
    String MANAGEMENT_TEAM_REVIEW = "4";
    String MATERIAL_EQUIPMENT_DEPARTMENT = "5";
    String LEADER_UNIT_START_PUBLICATION = "6";
    String LEADER_UNIT_FINISH_PUBLICATION = "7";

    /**
     * 批次类型 10.报审，20.评审
     */
    String APPROVAL_INSTANCE = "10";
    String EVALUATION_INSTANCE = "20";

    /**
     * 批次状态 :0.待提交，1.已提交，2已完成，3驳回
     */
    String PENDING_SUBMISSION = "0";
    String SUBMITTED = "1";
    String FINSH = "2";
    String SEND_BACK = "3";
}
