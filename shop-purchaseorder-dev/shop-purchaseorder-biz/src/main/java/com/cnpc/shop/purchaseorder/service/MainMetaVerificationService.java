package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MainMetaVerification;

import java.util.List;

/**
 * 订单核销主表
 *
 * @author yangmingquan
 * @date 2025-06-20 10:04:06
 */
public interface MainMetaVerificationService extends IService<MainMetaVerification> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpVerificationIds);

    void saveOrUpdateBatchBySourceIds(List<MainMetaVerification> metaVerificationList);

    List<MainMetaVerification> getVerificationInfoList(String sourceEcpOrderNo);
}
