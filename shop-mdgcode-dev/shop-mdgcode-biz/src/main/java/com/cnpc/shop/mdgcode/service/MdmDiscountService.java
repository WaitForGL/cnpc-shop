package com.cnpc.shop.mdgcode.service;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.entity.MdmDiscount;
import com.cnpc.shop.mdgcode.query.MdmDiscountPageQuery;
import com.cnpc.shop.mdgcode.vo.mdmdiscount.MdmDiscountExcelVO;
import com.cnpc.shop.mdgcode.vo.mdmdiscount.MdmDiscountImportExcelVO;
import com.cnpc.shop.mdgcode.vo.mdmdiscount.MdmDiscountImportResult;

import java.io.InputStream;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  折扣率维护
 * @date Created in 2024/12/20 10:00
 * @modified by ***
 */
public interface MdmDiscountService extends IService<MdmDiscount> {

    /**
     * 查询折扣率分页信息
     * @param page  分页信息
     * @param query  查询参数
     * @return page
     */
    Page<MdmDiscount> getMdmDiscountPage(Page<MdmDiscount> page, MdmDiscountPageQuery query);

    /**
     * 获取折扣率导出列表
     * @param query  查询参数
     * @return list
     */
    List<MdmDiscountExcelVO> exportExcelList(MdmDiscountPageQuery query);

    /**
     * 导入折扣率信息excel
     * @param result 导入解析的列表
     * @return 导入结果
     */
    MdmDiscountImportResult importMdmDiscount(ExcelImportResult<MdmDiscountImportExcelVO> result);

    void dealImport(InputStream inputStream);
}
