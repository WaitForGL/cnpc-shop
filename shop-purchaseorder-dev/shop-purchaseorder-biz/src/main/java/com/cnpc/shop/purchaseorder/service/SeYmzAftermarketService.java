package com.cnpc.shop.purchaseorder.service;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.dto.FailExportYmzAftermarketDTO;
import com.cnpc.shop.purchaseorder.dto.SeYmzAftermarketExportDTO;
import com.cnpc.shop.purchaseorder.dto.SeYmzAftermarketQuantityDTO;
import com.cnpc.shop.purchaseorder.dto.ymzAftermarket.FailExportYmzAfterSetLineItemNoDTO;
import com.cnpc.shop.purchaseorder.dto.ymzAftermarket.YmzAfterSetLineItemNoExportDTO;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationBatch;
import com.cnpc.shop.purchaseorder.entity.SeYmzAftermarket;
import com.cnpc.shop.purchaseorder.query.SeYmzAftermarketQuery;
import com.cnpc.shop.purchaseorder.vo.ImportSeYmzAftermarketResultVO;
import com.cnpc.shop.purchaseorder.vo.YmzAftermarketExportVO;
import com.cnpc.shop.purchaseorder.vo.ymzAftermarket.ImportYmzAfterSetLineItemNoResultVO;
import com.cnpc.shop.purchaseorder.vo.ymzAftermarket.YmzAfterExportVO;
import com.cnpc.shop.purchaseorder.vo.ymzAftermarket.YmzAfterStatisticsVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 云梦泽售后订单表
 *
 * @author yangmingquan
 * @date 2025-08-20 13:42:21
 */
public interface SeYmzAftermarketService extends IService<SeYmzAftermarket> {

    ImportSeYmzAftermarketResultVO excelImport(ExcelImportResult<SeYmzAftermarketExportDTO> result);

    Boolean batchDelete(List<Long> ids);

    /**
     * 导入的云梦泽售后订单行项目的售后数量
     * @param supplierCode 供应商编码
     * @return
     */
    List<SeYmzAftermarketQuantityDTO> getSaleQuantityOnSupplierCode(String supplierCode);

    /**
     * 导入的云梦泽售后订单行项目的售后数量
     * @param purchaseOrderNos 订单号
     * @return
     */
    List<SeYmzAftermarketQuantityDTO> getSaleQuantityOnPurchaseOrderNos(List<String> purchaseOrderNos);

    List<YmzAftermarketExportVO> failExportYmzAftermarket(FailExportYmzAftermarketDTO dto);

    /**
     * 修改云梦泽售后数据的行项目
     * @param seYmzAftermarket 要更新的数据
     * @return Boolean
     */
    Boolean editById(SeYmzAftermarket seYmzAftermarket);

    List<YmzAfterExportVO> exportYmzAftermarket(SeYmzAftermarketQuery query);

    IPage<SeYmzAftermarket> getSeYmzAftermarketPage(Page<SeYmzAftermarket> page, SeYmzAftermarketQuery query);

    /**
     * 导入云梦泽售后设置商品行项目
     * @param result 数据
     * @return 结果
     */
    ImportYmzAfterSetLineItemNoResultVO importSetLineItemNo(ExcelImportResult<YmzAfterSetLineItemNoExportDTO> result);

    List<YmzAfterExportVO> failExportSetLineItemNo(FailExportYmzAfterSetLineItemNoDTO dto);

    IPage<SeYmzAftermarket> queryYmzAfterPageByBatchCode(Page<SeYmzAftermarket> page, String batchCode, LocalDateTime startImportTime, LocalDateTime endImportTime);

    List<SeYmzAftermarket> queryYmzAfterListOnOrderNoLineNo(List<String> orderNoAndLineNos, String startImportTime, String endImportTime);

    ImportSeYmzAftermarketResultVO importYmzAftermarket(MultipartFile file) throws IOException;
}
