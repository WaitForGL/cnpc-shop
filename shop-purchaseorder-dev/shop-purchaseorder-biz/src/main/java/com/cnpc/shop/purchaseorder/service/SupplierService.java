package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.dto.SupplierDTO;
import com.cnpc.shop.purchaseorder.entity.Supplier;
import com.cnpc.shop.purchaseorder.query.SupplierPageQuery;
import com.cnpc.shop.purchaseorder.vo.SupplierVO;

/**
 * 供应商表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
public interface SupplierService extends IService<Supplier> {

    /**
     * 保存供应商信息
     * @param supplierDto dto
     * @return boolean
     */
    Boolean saveSupplier(SupplierDTO supplierDto);

    /**
     * 供应商分页查询
     * @param page 页面参数
     * @param query 自定义查询条件
     * @return page
     */
    IPage<SupplierVO> getSupplierPage(Page<Supplier> page, SupplierPageQuery query);
}
