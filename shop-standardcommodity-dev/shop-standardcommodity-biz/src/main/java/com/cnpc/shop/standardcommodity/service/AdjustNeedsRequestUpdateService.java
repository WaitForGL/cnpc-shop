package com.cnpc.shop.standardcommodity.service;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.dto.AdjustNeedsRequestExportDTO;
import com.cnpc.shop.standardcommodity.dto.AdjustNeedsRequestUpdateDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequest;
import com.cnpc.shop.standardcommodity.vo.ImportAdjustNeedsRequestResultVO;

/**
 * 采购申请表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
public interface AdjustNeedsRequestUpdateService extends IService<AdjustNeedsRequest> {

    Boolean batchAdjustNeedsRequest(AdjustNeedsRequestUpdateDTO adjustNeedsRequestUpdateDTO);

    ImportAdjustNeedsRequestResultVO excelImport(ExcelImportResult<AdjustNeedsRequestExportDTO> result);
}
