package com.cnpc.shop.standardcommodity.service;


import com.cnpc.shop.standardcommodity.dto.needsrequestimport.ImportNeedsRequestAddResult;
import org.springframework.web.multipart.MultipartFile;

/**
 * 企业电商管理员-采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
public interface NeedsRequestImportService {

    ImportNeedsRequestAddResult importNoGoodsProduct(MultipartFile upload, String fileName) throws Exception;
}
