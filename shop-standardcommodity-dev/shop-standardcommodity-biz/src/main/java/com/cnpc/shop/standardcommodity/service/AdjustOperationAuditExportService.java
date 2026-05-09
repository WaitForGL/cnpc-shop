package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.entity.AdjustOperationAudit;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.query.adjust.AdjustOperationProductQuery;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface AdjustOperationAuditExportService  extends IService<AdjustOperationAudit> {

    void export(AdjustOperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException;
}
