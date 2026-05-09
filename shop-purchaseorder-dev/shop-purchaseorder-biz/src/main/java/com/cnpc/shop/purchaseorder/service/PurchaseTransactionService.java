package com.cnpc.shop.purchaseorder.service;

import com.cnpc.shop.purchaseorder.query.PurchaseTransactionQuery;
import com.cnpc.shop.purchaseorder.vo.PurchaseTransactionVO;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author wq
 * @date 2025-12-12
 */
public interface PurchaseTransactionService {

    List<PurchaseTransactionVO> transactionVolumeStatistics(PurchaseTransactionQuery query) throws IOException;

    void export(PurchaseTransactionQuery query, HttpServletResponse response) throws IOException;
}
