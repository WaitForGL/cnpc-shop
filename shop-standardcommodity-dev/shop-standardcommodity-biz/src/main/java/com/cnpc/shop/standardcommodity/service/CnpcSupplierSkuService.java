package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.standardcommodity.entity.CnpcSupplierSku;
import com.cnpc.shop.standardcommodity.query.MdmProductEsQuery;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 *
 * @author wq
 * @date 2025-12-23
 */
public interface CnpcSupplierSkuService {

    /**
     * 根据CNPC编码查询供应商SKU列表
     * @param cnpcCode CNPC编码
     * @return 供应商SKU列表
     */
    IPage<CnpcSupplierSku> listByCnpcCode(Page<CnpcSupplierSku> page,String cnpcCode);

    /**
     * 更新供应商SKU
     * @param cnpcSupplierSku 供应商SKU
     */
    void update(CnpcSupplierSku cnpcSupplierSku);

    /**
     * 删除供应商SKU
     * @param id 主键
     */
    void delete(Long id);

    /**
     * 导入供应商SKU
     * @param file 导入文件
     * @throws IOException IO异常
     */
    void importSku(MultipartFile file) throws IOException;

    void exportSku(MdmProductEsQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException;
}
