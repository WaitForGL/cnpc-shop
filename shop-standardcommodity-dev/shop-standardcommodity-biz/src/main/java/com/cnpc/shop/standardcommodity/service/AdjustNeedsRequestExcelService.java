package com.cnpc.shop.standardcommodity.service;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.cnpc.shop.standardcommodity.dto.ReportDataDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustExcelDTO;
import com.cnpc.shop.standardcommodity.query.adjust.AdjustOperationProductQuery;
import com.cnpc.shop.standardcommodity.vo.ImportReportDataVO;
import com.cnpc.shop.standardcommodity.vo.adjust.ImportAdjustResultVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author liu2Yuan
 * @date 2025/8/15 18:33
 * @description: 调价excel导入导出业务
 */
public interface AdjustNeedsRequestExcelService {

    /**
     * excel导入
     * @param result r
     * @return v
     */
    ImportAdjustResultVO excelImport(ExcelImportResult<AdjustExcelDTO> result);

    /**
     * 调价数据导出
     * @param query
     * @param req
     * @param resp
     * @throws IOException
     */
    void export(AdjustOperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException;


    /**
     * 需求提报维护26码导入
     * @param result r
     * @return v
     */
    ImportReportDataVO import26CodeForReqReport(ExcelImportResult<ReportDataDTO> result);

    /**
     * 需求提报维护26码导出
     * @param query             查询条件
     * @param req               请求
     * @param resp              响应
     * @throws IOException      异常
     */
    void export26CodeForReqReport(AdjustOperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException;


}
