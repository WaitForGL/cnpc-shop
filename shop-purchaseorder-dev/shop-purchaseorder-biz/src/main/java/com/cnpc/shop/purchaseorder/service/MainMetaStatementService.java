package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MainMetaStatement;

import java.util.List;

/**
 * 全平台结算单信息表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
public interface MainMetaStatementService extends IService<MainMetaStatement> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpStatementIds);

    void saveOrUpdateBatchBySourceIds(List<MainMetaStatement> statementList);
}
